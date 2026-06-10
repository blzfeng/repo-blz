package com.openclaw.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 钉钉一对一消息推送服务
 *
 * <p>使用钉钉新版 API（api.dingtalk.com v1.0），纯 RestTemplate 实现，无需额外 SDK。</p>
 *
 * <pre>
 * Token 接口：POST https://api.dingtalk.com/v1.0/oauth2/accessToken
 * 发送接口：  POST https://api.dingtalk.com/v1.0/robot/oToMessages/batchSend
 * </pre>
 *
 * <p>对应 DailyProjectManage 项目中的 DingTalkUtil.java。</p>
 */
@Slf4j
@Service
public class DingTalkNotifyService {

    @Value("${dingtalk.robot.client-id}")
    private String robotCode;

    @Value("${dingtalk.robot.client-secret}")
    private String clientSecret;

    /** 推送目标工号，多个用英文逗号分隔 */
    @Value("${dingtalk.notify.users:202603020026}")
    private String notifyUsersConfig;

    private static final String TOKEN_URL = "https://api.dingtalk.com/v1.0/oauth2/accessToken";
    private static final String SEND_URL  = "https://api.dingtalk.com/v1.0/robot/oToMessages/batchSend";

    private final RestTemplate restTemplate;

    // Token 缓存（线程安全，双重检查锁定）
    private volatile String cachedToken;
    private volatile long   tokenExpireAt = 0L;
    private final    Object tokenLock     = new Object();

    // 各任务类型的中文说明和目标表
    private static final Map<String, String[]> TASK_META = new LinkedHashMap<>();
    static {
        TASK_META.put("HMC",      new String[]{"员工花名册全量刷新", "cweifugai_ry"});
        TASK_META.put("JH",       new String[]{"稽核数据按日期追加", "cjihedetail_data"});
        TASK_META.put("LVJH",     new String[]{"绿享稽核数据按日期追加", "cjihedetail_data"});
        TASK_META.put("ONETOONE", new String[]{"培训数据按日期追加", "cpeixun_data"});
    }

    public DingTalkNotifyService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(15_000);
        this.restTemplate = new RestTemplate(factory);
    }

    // ==================== 公开方法 ====================

    /**
     * 推送同步任务结果给目标用户（工号 202603020026）
     * 调用方捕获全部异常，保证推送失败不影响主业务。
     *
     * @param jobStatus jobStore 中的任务状态 Map
     */
    public void notifySyncResult(Map<String, Object> jobStatus) {
        if (jobStatus == null) {
            log.warn("[钉钉推送] jobStatus 为 null，跳过");
            return;
        }
        try {
            String type     = safeStr(jobStatus.get("type"));
            String date     = safeStr(jobStatus.get("date"));
            String status   = safeStr(jobStatus.get("status"));
            int    fetched  = toInt(jobStatus.get("fetched"));
            int    inserted = toInt(jobStatus.get("inserted"));
            int    failed   = toInt(jobStatus.get("failed"));
            int    retries  = toInt(jobStatus.get("retries"));
            String endTime  = safeStr(jobStatus.get("endTime"));
            String error    = safeStr(jobStatus.get("error"));

            if (endTime.isEmpty()) {
                endTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            }

            String[] meta     = TASK_META.getOrDefault(type, new String[]{type, "-"});
            String taskDesc   = meta[0];
            String tableName  = meta[1];
            boolean isSuccess = "SUCCESS".equals(status);

            String title   = (isSuccess ? "✅" : "❌") + " 宜搭同步 " + type;
            String content = buildMarkdown(type, taskDesc, tableName, date, isSuccess,
                                           fetched, inserted, failed, retries, endTime, error);

            sendToUsers(title, content);
            log.info("[钉钉推送] {} 同步结果已推送给: {}", type, notifyUsersConfig);

        } catch (Exception e) {
            // 推送失败只打日志，不抛出，不影响同步业务
            log.error("[钉钉推送] 发送失败: {}", e.getMessage());
        }
    }

    // ==================== Token 管理 ====================

    @SuppressWarnings("unchecked")
    private String getAccessToken() throws Exception {
        long now = System.currentTimeMillis();
        if (cachedToken != null && now < tokenExpireAt) return cachedToken;

        synchronized (tokenLock) {
            now = System.currentTimeMillis();
            if (cachedToken != null && now < tokenExpireAt) return cachedToken;

            Map<String, String> body = new LinkedHashMap<>();
            body.put("appKey",    robotCode);
            body.put("appSecret", clientSecret);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> req = new HttpEntity<>(body, headers);

            ResponseEntity<Map> resp = restTemplate.postForEntity(TOKEN_URL, req, Map.class);
            Map<String, Object> rb = resp.getBody();

            if (rb == null || !rb.containsKey("accessToken")) {
                throw new RuntimeException("获取钉钉机器人 token 失败，响应: " + rb);
            }
            this.cachedToken   = (String) rb.get("accessToken");
            long expireIn      = toLong(rb.getOrDefault("expireIn", 7200));
            this.tokenExpireAt = System.currentTimeMillis() + (expireIn - 300) * 1000L;
            log.info("[钉钉推送] 获取机器人 access_token 成功");
            return this.cachedToken;
        }
    }

    // ==================== 消息发送 ====================

    @SuppressWarnings("unchecked")
    private void sendToUsers(String title, String content) throws Exception {
        String token = getAccessToken();
        List<String> userIds = Arrays.asList(notifyUsersConfig.split(","));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("robotCode", robotCode);
        body.put("userIds",   userIds);
        body.put("msgKey",    "sampleMarkdown");
        body.put("msgParam",  buildMsgParam(title, content));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-acs-dingtalk-access-token", token);
        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);

        ResponseEntity<Map> resp = restTemplate.postForEntity(SEND_URL, req, Map.class);
        Map<String, Object> rb = resp.getBody();
        log.info("[钉钉推送] 发送响应: {}", rb);

        // 检查是否有错误码
        if (rb != null && rb.containsKey("code") && !"0".equals(String.valueOf(rb.get("code")))) {
            log.error("[钉钉推送] 接口返回错误: {}", rb);
        }
    }

    // ==================== 消息内容构建 ====================

    private String buildMarkdown(String type, String taskDesc, String tableName, String date,
                                  boolean success, int fetched, int inserted, int failed,
                                  int retries, String endTime, String error) {
        StringBuilder sb = new StringBuilder();

        if (success) {
            sb.append("## ✅ 宜搭同步完成 - ").append(type).append("\n\n");
        } else {
            sb.append("## ❌ 宜搭同步失败 - ").append(type).append("\n\n");
        }

        sb.append("**任务：** ").append(taskDesc).append("  \n");

        if (!date.isEmpty() && !"-".equals(date)) {
            sb.append("**日期：** ").append(date).append("  \n");
        }
        sb.append("**写入表：** `").append(tableName).append("`  \n");
        sb.append("\n---\n\n");

        if (success) {
            sb.append("| 获取条数 | 入库条数 | 失败条数 |\n");
            sb.append("| :---: | :---: | :---: |\n");
            sb.append("| **").append(fetched).append("** ");
            sb.append("| **").append(inserted).append("** ");
            sb.append("| **").append(failed).append("** |\n\n");
        } else {
            sb.append("**重试次数：** ").append(retries).append(" 次  \n\n");
            sb.append("> **错误原因：** ").append(error.isEmpty() ? "未知错误" : error).append("\n\n");
        }

        sb.append("**").append(success ? "完成" : "失败").append("时间：** ").append(endTime);
        return sb.toString();
    }

    /** 构建 sampleMarkdown msgParam JSON */
    private String buildMsgParam(String title, String content) {
        String t = title.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        String c = content.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        return "{\"title\":\"" + t + "\",\"text\":\"" + c + "\"}";
    }

    // ==================== 工具 ====================

    private String safeStr(Object val) { return val != null ? String.valueOf(val) : ""; }

    private int toInt(Object val) {
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(String.valueOf(val)); } catch (Exception e) { return 0; }
    }

    private long toLong(Object val) {
        if (val instanceof Number) return ((Number) val).longValue();
        try { return Long.parseLong(String.valueOf(val)); } catch (Exception e) { return 7200L; }
    }
}