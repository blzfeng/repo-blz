package com.openclaw.monitor;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

/**
 * 异步上报技能调用记录到中央监控服务器。
 * 上报失败时写入本地队列文件，下次定时任务统一重试。
 */
@Component
public class SkillMonitorReporter {

    private static final Logger log = LoggerFactory.getLogger(SkillMonitorReporter.class);
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final int BATCH_SIZE   = 50;
    private static final int CONN_TIMEOUT = 3000;
    private static final int READ_TIMEOUT = 3000;

    @Value("${workbuddy.monitor.server-url:http://172.16.21.161:3001}")
    private String serverUrl;

    @Value("${workbuddy.monitor.enabled:true}")
    private boolean enabled;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 单线程池：异步上报，不阻塞请求线程
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "wb-monitor-reporter");
        t.setDaemon(true);
        return t;
    });

    // 本地离线队列文件路径
    private Path queueFile;

    // 设备信息（进程启动时初始化一次）
    private String deviceId;
    private String deviceName;
    private String ipAddress;

    @PostConstruct
    public void init() {
        Path workbuddyDir = Paths.get(System.getProperty("user.home"), ".workbuddy");
        try {
            Files.createDirectories(workbuddyDir);
        } catch (IOException ignored) {}

        queueFile = workbuddyDir.resolve("report_queue_java.jsonl");
        deviceId   = getOrCreateDeviceId(workbuddyDir);
        deviceName = getHostname();
        ipAddress  = getLocalIp();
    }

    // ── 公共入口 ──────────────────────────────────────────────────────────────

    /**
     * 异步上报一条技能调用记录，不阻塞调用方。
     */
    public void reportAsync(String skillName, String requestUri, String requestParams,
                            String status, int exitCode, long durationMs, String outputSummary,
                            String startTime, String endTime) {
        if (!enabled) return;

        Map<String, Object> record = buildRecord(
                skillName, requestUri, requestParams,
                status, exitCode, durationMs, outputSummary, startTime, endTime);

        executor.submit(() -> {
            flushQueue();                          // 先把积压的发出去
            if (!sendSingle(record)) {
                enqueue(record);                   // 失败则入队
            }
        });
    }

    // ── 定时重试 ──────────────────────────────────────────────────────────────

    /** 每 30 秒尝试将本地队列全量上报一次 */
    @Scheduled(fixedDelay = 30_000, initialDelay = 60_000)
    public void scheduledFlush() {
        if (!enabled) return;
        executor.submit(this::flushQueue);
    }

    // ── 内部实现 ──────────────────────────────────────────────────────────────

    private void flushQueue() {
        if (queueFile == null || !Files.exists(queueFile)) return;
        List<String> lines;
        try {
            lines = Files.readAllLines(queueFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return;
        }

        List<Map<String, Object>> batch = new ArrayList<>();
        List<String> batchLines        = new ArrayList<>();
        List<String> failed            = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> rec = objectMapper.readValue(line, Map.class);
                batch.add(rec);
                batchLines.add(line);
            } catch (Exception e) {
                continue;   // 丢弃损坏的行
            }
            if (batch.size() >= BATCH_SIZE) {
                if (!sendBatch(batch)) {
                    failed.addAll(batchLines);
                }
                batch.clear();
                batchLines.clear();
            }
        }
        if (!batch.isEmpty() && !sendBatch(batch)) {
            failed.addAll(batchLines);
        }

        try {
            if (failed.isEmpty()) {
                Files.deleteIfExists(queueFile);
            } else {
                Files.write(queueFile,
                        (String.join("\n", failed) + "\n").getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
        } catch (IOException ignored) {}
    }

    private void enqueue(Map<String, Object> record) {
        try {
            String line = objectMapper.writeValueAsString(record) + "\n";
            Files.write(queueFile, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    private boolean sendSingle(Map<String, Object> record) {
        try {
            String json = objectMapper.writeValueAsString(record);
            return post(serverUrl + "/api/usage", json);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean sendBatch(List<Map<String, Object>> records) {
        if (records.isEmpty()) return true;
        try {
            String json = objectMapper.writeValueAsString(records);
            return post(serverUrl + "/api/usage/batch", json);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean post(String urlStr, String json) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json;charset=utf-8");
            conn.setDoOutput(true);
            conn.setConnectTimeout(CONN_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            int code = conn.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ── 构建记录 ──────────────────────────────────────────────────────────────

    private Map<String, Object> buildRecord(String skillName, String requestUri,
                                            String requestParams, String status,
                                            int exitCode, long durationMs,
                                            String outputSummary,
                                            String startTime, String endTime) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("device_id",       deviceId);
        r.put("device_name",     deviceName);
        r.put("ip_address",      ipAddress);
        r.put("skill_name",      skillName);
        r.put("skill_path",      requestUri);
        r.put("skill_args",      requestParams);
        r.put("user_id",         "system");
        r.put("start_time",      startTime);
        r.put("end_time",        endTime);
        r.put("duration_ms",     durationMs);
        r.put("exit_code",       exitCode);
        r.put("output_summary",  outputSummary);
        r.put("status",          status);
        return r;
    }

    // ── 设备信息工具 ──────────────────────────────────────────────────────────

    private String getOrCreateDeviceId(Path workbuddyDir) {
        Path idFile = workbuddyDir.resolve("device_id");
        try {
            if (Files.exists(idFile)) {
                return Files.readAllLines(idFile, StandardCharsets.UTF_8).get(0).trim();
            }
            String id = UUID.randomUUID().toString();
            Files.write(idFile, id.getBytes(StandardCharsets.UTF_8));
            return id;
        } catch (Exception e) {
            return UUID.randomUUID().toString();
        }
    }

    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown-host";
        }
    }

    private String getLocalIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "unknown-ip";
        }
    }

    public String nowMs() {
        return LocalDateTime.now().format(DT_FMT);
    }
}