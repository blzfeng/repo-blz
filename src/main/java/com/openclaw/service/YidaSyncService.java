package com.openclaw.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 宜搭数据同步服务
 *
 * <p>稳定性设计：
 * <ul>
 *   <li>所有同步操作通过 {@link #submitXxxJobAsync} 异步提交，HTTP 立即返回 jobId，不会客户端超时。</li>
 *   <li>每次同步内置 3 次上层重试（30s/60s 退避），覆盖宜搭 API 短暂不可用场景。</li>
 *   <li>YidaApiService 页级已有 3 次重试，两层重试合计最多可容忍 9 次连续失败。</li>
 *   <li>JobStore 记录最近 100 条任务状态，随时可通过接口查询进度。</li>
 * </ul>
 * </p>
 */
@Slf4j
@Service
public class YidaSyncService {

    @Autowired
    private YidaApiService yidaApiService;

    @Autowired
    private DingTalkNotifyService dingTalkNotifyService;

    @Autowired
    @Qualifier("mysqlJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    // @Lazy 自注入：通过 Spring 代理对象调用，确保 @Async 生效（避免同 bean 自调用绕过 AOP）
    @Lazy
    @Autowired
    private YidaSyncService self;

    // ==================== 字段映射 ====================

    private static final Map<String, String> HMC_MAPPING      = new LinkedHashMap<>();
    private static final Map<String, String> JH_MAPPING        = new LinkedHashMap<>();
    private static final Map<String, String> ONETOONE_MAPPING  = new LinkedHashMap<>();

    static {
        HMC_MAPPING.put("工号",    "GONGHAO");
        HMC_MAPPING.put("人员",    "RENYUAN");
        HMC_MAPPING.put("部门",    "BUMEN");
        HMC_MAPPING.put("课室",    "KESHI");
        HMC_MAPPING.put("班组",    "BANZU");
        HMC_MAPPING.put("岗位",    "GANGWEI");
        HMC_MAPPING.put("在职情况","ZAIZHI");
        HMC_MAPPING.put("修改时间","UPTIME");

        JH_MAPPING.put("实例标题",    "TITLE");
        JH_MAPPING.put("选择学员",    "XUEYUAN");
        JH_MAPPING.put("员工工号",    "GONGHAO");
        JH_MAPPING.put("岗位",        "GANGWEI");
        JH_MAPPING.put("课室",        "KESHI");
        JH_MAPPING.put("行为改变效果","CHANGE");
        JH_MAPPING.put("行为是否合格","HEGE");
        JH_MAPPING.put("稽核人员",    "JIHE");
        JH_MAPPING.put("稽核人工号",  "JIHENUM");
        JH_MAPPING.put("提交人",      "TIJIAO");
        JH_MAPPING.put("修改时间",    "UPTIMEKESHI");

        ONETOONE_MAPPING.put("修改时间",       "UPTIME");
        ONETOONE_MAPPING.put("培训主题",       "ZHUTI");
        ONETOONE_MAPPING.put("培训完拍照上传", "IMGADRESS");
        ONETOONE_MAPPING.put("培训日期",       "RIQI");
        ONETOONE_MAPPING.put("培训时常(min)",  "PEIXUNTIME");
        ONETOONE_MAPPING.put("授课老师",       "TEACHNAME");
        ONETOONE_MAPPING.put("老师工号",       "TEACHNUM");
        ONETOONE_MAPPING.put("学员姓名",       "STUDENTNAME");
        ONETOONE_MAPPING.put("学员工号",       "STUDENTNUM");
        ONETOONE_MAPPING.put("所属车间",       "CHEJIAN");
        ONETOONE_MAPPING.put("教材编号",       "BOOKNUM");
        ONETOONE_MAPPING.put("岗位名称",       "GANGWEINUM");
        ONETOONE_MAPPING.put("班组",           "BANZU");
        ONETOONE_MAPPING.put("成绩",           "SCORE");
        ONETOONE_MAPPING.put("是否及格",       "JIGE");
        ONETOONE_MAPPING.put("随机数",         "SUIJINUM");
        ONETOONE_MAPPING.put("详情",           "DETAIL");
        ONETOONE_MAPPING.put("实例ID",         "SHILIID");
        ONETOONE_MAPPING.put("开始培训时间",   "STARTTIME");
        ONETOONE_MAPPING.put("开始考试时间",   "KAOSHITIME");
    }

    // ==================== JobStore（最近 100 条，线程安全）====================

    private static final int MAX_JOBS = 100;

    @SuppressWarnings("serial")
    private final Map<String, Map<String, Object>> jobStore = Collections.synchronizedMap(
            new LinkedHashMap<String, Map<String, Object>>(MAX_JOBS * 2, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Map<String, Object>> eldest) {
                    return size() > MAX_JOBS;
                }
            });

    /** 生成唯一 jobId */
    private String newJobId(String type) {
        return type.toLowerCase() + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    }

    private void markRunning(String jobId, String type, String date) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("jobId",     jobId);
        s.put("type",      type);
        s.put("date",      date != null ? date : "-");
        s.put("status",    "RUNNING");
        s.put("startTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        s.put("fetched",   0);
        s.put("inserted",  0);
        s.put("failed",    0);
        s.put("retries",   0);
        jobStore.put(jobId, s);
    }

    private void markDone(String jobId, Map<String, Object> result, int retries) {
        Map<String, Object> s = jobStore.get(jobId);
        if (s == null) return;
        boolean success = Boolean.TRUE.equals(result.get("success"));
        s.put("status",   success ? "SUCCESS" : "FAILED");
        s.put("endTime",  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        s.put("fetched",  result.getOrDefault("fetched",  0));
        s.put("inserted", result.getOrDefault("inserted", 0));
        s.put("failed",   result.getOrDefault("failed",   0));
        s.put("retries",  retries);
        if (!success) s.put("error", result.getOrDefault("message", "未知错误"));
    }

    private void markError(String jobId, String msg) {
        Map<String, Object> s = jobStore.get(jobId);
        if (s == null) return;
        s.put("status",  "FAILED");
        s.put("endTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        s.put("error",   msg);
    }

    /** 返回所有 job 状态（最近的在前）*/
    public List<Map<String, Object>> getJobStatuses() {
        List<Map<String, Object>> list;
        synchronized (jobStore) {
            list = new ArrayList<>(jobStore.values());
        }
        Collections.reverse(list);
        return list;
    }

    public Map<String, Object> getJobStatus(String jobId) {
        return jobStore.getOrDefault(jobId, Collections.singletonMap("error", "job not found: " + jobId));
    }

    // ==================== 异步提交入口（HTTP 立即返回，同步在后台执行）====================

    /** HMC 异步提交 */
    @Async
    public void submitHmcJobAsync(String jobId) {
        markRunning(jobId, "HMC", null);
        try {
            Map<String, Object> result = retrySync(() -> syncHmc(), "HMC", 3);
            markDone(jobId, result, (int) result.getOrDefault("_retries", 0));
        } catch (Exception e) {
            log.error("[HMC] 异步任务异常: {}", e.getMessage(), e);
            markError(jobId, e.getMessage());
        }
        dingTalkNotifyService.notifySyncResult(jobStore.get(jobId));
    }

    /** JH 异步提交 */
    @Async
    public void submitJhJobAsync(String jobId, String date) {
        markRunning(jobId, "JH", date);
        try {
            Map<String, Object> result = retrySync(() -> syncJh(date), "JH", 3);
            markDone(jobId, result, (int) result.getOrDefault("_retries", 0));
        } catch (Exception e) {
            log.error("[JH] 异步任务异常: {}", e.getMessage(), e);
            markError(jobId, e.getMessage());
        }
        dingTalkNotifyService.notifySyncResult(jobStore.get(jobId));
    }

    /** LVJH 异步提交 */
    @Async
    public void submitLvjhJobAsync(String jobId, String date) {
        markRunning(jobId, "LVJH", date);
        try {
            Map<String, Object> result = retrySync(() -> syncLvjh(date), "LVJH", 3);
            markDone(jobId, result, (int) result.getOrDefault("_retries", 0));
        } catch (Exception e) {
            log.error("[LVJH] 异步任务异常: {}", e.getMessage(), e);
            markError(jobId, e.getMessage());
        }
        dingTalkNotifyService.notifySyncResult(jobStore.get(jobId));
    }

    /** ONETOONE 异步提交 */
    @Async
    public void submitOnetooneJobAsync(String jobId, String date) {
        markRunning(jobId, "ONETOONE", date);
        try {
            Map<String, Object> result = retrySync(() -> syncOnetoone(date), "ONETOONE", 3);
            markDone(jobId, result, (int) result.getOrDefault("_retries", 0));
        } catch (Exception e) {
            log.error("[ONETOONE] 异步任务异常: {}", e.getMessage(), e);
            markError(jobId, e.getMessage());
        }
        dingTalkNotifyService.notifySyncResult(jobStore.get(jobId));
    }

    /** 生成 jobId 并提交异步任务，返回初始状态给 Controller */
    public Map<String, Object> triggerHmc() {
        String jobId = newJobId("hmc");
        self.submitHmcJobAsync(jobId);          // 通过代理调用，@Async 生效
        return pendingResponse(jobId, "HMC", null);
    }

    public Map<String, Object> triggerJh(String date) {
        String jobId = newJobId("jh");
        self.submitJhJobAsync(jobId, date);
        return pendingResponse(jobId, "JH", date);
    }

    public Map<String, Object> triggerLvjh(String date) {
        String jobId = newJobId("lvjh");
        self.submitLvjhJobAsync(jobId, date);
        return pendingResponse(jobId, "LVJH", date);
    }

    public Map<String, Object> triggerOnetoone(String date) {
        String jobId = newJobId("onetoone");
        self.submitOnetooneJobAsync(jobId, date);
        return pendingResponse(jobId, "ONETOONE", date);
    }

    private Map<String, Object> pendingResponse(String jobId, String type, String date) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("jobId",   jobId);
        r.put("type",    type);
        r.put("date",    date != null ? date : "-");
        r.put("status",  "RUNNING");
        r.put("message", "任务已提交，通过 GET /api/yida/sync/status/" + jobId + " 查询进度");
        return r;
    }

    // ==================== 上层重试（解决宜搭短暂不可用）====================

    /**
     * 最多重试 maxRetries 次；退避策略 30s → 60s → 90s...
     * success:false 才触发重试，success:true（包括无数据）直接返回。
     */
    private Map<String, Object> retrySync(Supplier<Map<String, Object>> op, String label, int maxRetries) {
        Map<String, Object> lastResult = null;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                lastResult = op.get();
                if (Boolean.TRUE.equals(lastResult.get("success"))) {
                    if (attempt > 1) log.info("[{}] 第 {} 次重试成功 ✅", label, attempt);
                    lastResult.put("_retries", attempt - 1);
                    return lastResult;
                }
                log.warn("[{}] 第 {}/{} 次同步失败: {}", label, attempt, maxRetries,
                        lastResult.getOrDefault("message", lastResult.getOrDefault("error", "unknown")));
            } catch (Exception e) {
                log.error("[{}] 第 {}/{} 次异常: {}", label, attempt, maxRetries, e.getMessage());
                lastResult = failResult("异常: " + e.getMessage());
            }
            if (attempt < maxRetries) {
                long waitMs = 30_000L * attempt;  // 30s, 60s, 90s
                log.info("[{}] {}s 后开始第 {} 次重试...", label, waitMs / 1000, attempt + 1);
                sleep(waitMs);
            }
        }
        if (lastResult == null) lastResult = failResult("重试 " + maxRetries + " 次后仍失败");
        lastResult.put("_retries", maxRetries);
        return lastResult;
    }

    // ==================== 4 个核心同步方法（供重试包装器和调度器调用）====================

    @SuppressWarnings("unchecked")
    public Map<String, Object> syncHmc() {
        long start = System.currentTimeMillis();
        log.info("=== [HMC] 开始同步员工花名册 → cweifugai_ry ===");

        Map<String, Object> apiResult = yidaApiService.getEmployeeInfoData();
        if (!Boolean.TRUE.equals(apiResult.get("success"))) {
            log.error("[HMC] API 失败: {}", apiResult.get("error"));
            return failResult("API 失败: " + apiResult.get("error"));
        }

        List<Map<String, Object>> records = (List<Map<String, Object>>) apiResult.get("data");
        if (records == null || records.isEmpty()) {
            log.warn("[HMC] 员工数据为空");
            return failResult("员工数据为空，不执行清空");
        }
        log.info("[HMC] 获取到 {} 条员工信息", records.size());
        sortByModifyTime(records);

        try {
            jdbcTemplate.execute("TRUNCATE TABLE `cweifugai_ry`");
            log.info("[HMC] 已清空 cweifugai_ry");
        } catch (Exception e) {
            log.error("[HMC] 清空表失败: {}", e.getMessage());
            return failResult("清空表失败: " + e.getMessage());
        }

        int[] counts = batchInsert("cweifugai_ry", HMC_MAPPING, records);
        log.info("=== [HMC] 完成，获取 {}，插入 {}，失败 {}，耗时 {}ms ===",
                records.size(), counts[0], counts[1], System.currentTimeMillis() - start);
        return okResult(records.size(), counts[0], counts[1]);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> syncJh(String date) {
        long start = System.currentTimeMillis();
        log.info("=== [JH] 开始同步稽核数据 date={} → cjihedetail_data ===", date);

        Map<String, Object> apiResult = yidaApiService.getAuditData(date);
        if (!Boolean.TRUE.equals(apiResult.get("success"))) {
            log.error("[JH] API 失败: {}", apiResult.get("error"));
            return failResult("API 失败: " + apiResult.get("error"));
        }

        List<Map<String, Object>> records = (List<Map<String, Object>>) apiResult.get("data");
        if (records == null || records.isEmpty()) {
            log.info("[JH] 日期 {} 无稽核数据", date);
            return okResult(0, 0, 0);
        }
        log.info("[JH] 获取到 {} 条稽核记录", records.size());
        sortByModifyTime(records);

        int[] counts = batchInsert("cjihedetail_data", JH_MAPPING, records);
        log.info("=== [JH] 完成，获取 {}，插入 {}，失败 {}，耗时 {}ms ===",
                records.size(), counts[0], counts[1], System.currentTimeMillis() - start);
        return okResult(records.size(), counts[0], counts[1]);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> syncLvjh(String date) {
        long start = System.currentTimeMillis();
        log.info("=== [LVJH] 开始同步绿享稽核数据 date={} → cjihedetail_data ===", date);

        Map<String, Object> apiResult = yidaApiService.getGreenAuditData(date);
        if (!Boolean.TRUE.equals(apiResult.get("success"))) {
            log.error("[LVJH] API 失败: {}", apiResult.get("error"));
            return failResult("API 失败: " + apiResult.get("error"));
        }

        List<Map<String, Object>> records = (List<Map<String, Object>>) apiResult.get("data");
        if (records == null || records.isEmpty()) {
            log.info("[LVJH] 日期 {} 无绿享稽核数据", date);
            return okResult(0, 0, 0);
        }
        log.info("[LVJH] 获取到 {} 条绿享稽核记录", records.size());
        sortByModifyTime(records);

        int[] counts = batchInsert("cjihedetail_data", JH_MAPPING, records);
        log.info("=== [LVJH] 完成，获取 {}，插入 {}，失败 {}，耗时 {}ms ===",
                records.size(), counts[0], counts[1], System.currentTimeMillis() - start);
        return okResult(records.size(), counts[0], counts[1]);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> syncOnetoone(String date) {
        long start = System.currentTimeMillis();
        log.info("=== [ONETOONE] 开始同步培训数据 date={} → cpeixun_data ===", date);

        Map<String, Object> apiResult = yidaApiService.getTrainingData(date);
        if (!Boolean.TRUE.equals(apiResult.get("success"))) {
            log.error("[ONETOONE] API 失败: {}", apiResult.get("error"));
            return failResult("API 失败: " + apiResult.get("error"));
        }

        List<Map<String, Object>> records = (List<Map<String, Object>>) apiResult.get("data");
        if (records == null || records.isEmpty()) {
            log.info("[ONETOONE] 日期 {} 无培训数据", date);
            return okResult(0, 0, 0);
        }
        log.info("[ONETOONE] 获取到 {} 条培训记录", records.size());
        sortByModifyTime(records);

        int[] counts = batchInsert("cpeixun_data", ONETOONE_MAPPING, records);
        log.info("=== [ONETOONE] 完成，获取 {}，插入 {}，失败 {}，耗时 {}ms ===",
                records.size(), counts[0], counts[1], System.currentTimeMillis() - start);
        return okResult(records.size(), counts[0], counts[1]);
    }

    // ==================== 通用批量插入 ====================

    private int[] batchInsert(String tableName, Map<String, String> fieldMapping,
                               List<Map<String, Object>> data) {
        List<String> apiFields = new ArrayList<>(fieldMapping.keySet());
        List<String> dbCols    = new ArrayList<>(fieldMapping.values());

        String colsPart = dbCols.stream().map(c -> "`" + c + "`").collect(Collectors.joining(", "));
        String valsPart = dbCols.stream().map(c -> "?").collect(Collectors.joining(", "));
        String sql      = String.format("INSERT INTO `%s` (%s) VALUES (%s)", tableName, colsPart, valsPart);

        List<Object[]> batchArgs = new ArrayList<>(data.size());
        for (Map<String, Object> record : data) {
            Object[] row = new Object[dbCols.size()];
            for (int i = 0; i < apiFields.size(); i++) {
                Object val = record.get(apiFields.get(i));
                row[i] = (val != null && !val.toString().isEmpty()) ? val.toString() : null;
            }
            batchArgs.add(row);
        }

        int inserted = 0, failed = 0;
        int batchSize = 100;
        for (int i = 0; i < batchArgs.size(); i += batchSize) {
            List<Object[]> batch = batchArgs.subList(i, Math.min(i + batchSize, batchArgs.size()));
            try {
                jdbcTemplate.batchUpdate(sql, batch);
                inserted += batch.size();
                log.info("已插入 {}/{} 条", inserted, batchArgs.size());
            } catch (Exception e) {
                log.error("批量插入失败，降级为逐条: {}", e.getMessage());
                for (Object[] row : batch) {
                    try {
                        jdbcTemplate.update(sql, row);
                        inserted++;
                    } catch (Exception e2) {
                        failed++;
                        log.error("单条插入失败: {}", e2.getMessage());
                    }
                }
            }
        }
        return new int[]{inserted, failed};
    }

    // ==================== 工具 ====================

    private void sortByModifyTime(List<Map<String, Object>> records) {
        records.sort(Comparator.comparing(
                r -> String.valueOf(r.getOrDefault("修改时间", "")),
                Comparator.nullsFirst(Comparator.naturalOrder())));
    }

    private Map<String, Object> okResult(int fetched, int inserted, int failed) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("success",  true);
        r.put("fetched",  fetched);
        r.put("inserted", inserted);
        r.put("failed",   failed);
        return r;
    }

    private Map<String, Object> failResult(String msg) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("success",  false);
        r.put("fetched",  0);
        r.put("inserted", 0);
        r.put("failed",   0);
        r.put("message",  msg);
        return r;
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}