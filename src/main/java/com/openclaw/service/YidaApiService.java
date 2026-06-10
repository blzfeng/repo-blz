package com.openclaw.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 钉钉宜搭 OpenAPI 服务
 * 支持：培训表 / 稽核表 / 绿享稽核表 / 员工信息表
 */
@Slf4j
@Service
public class YidaApiService {

    @Value("${yida.app-key}")
    private String appKey;

    @Value("${yida.app-secret}")
    private String appSecret;

    @Value("${yida.app-type}")
    private String appType;

    @Value("${yida.system-token}")
    private String systemToken;

    @Value("${yida.user-id}")
    private String userId;

    @Value("${yida.form-uuids.training:FORM-66F9AA86363A41C5BAE1AEC95F041A3B4GXC}")
    private String trainingFormUuid;

    @Value("${yida.form-uuids.audit:FORM-7DAB2143EFFD481BA31D52312C9BC5080K7U}")
    private String auditFormUuid;

    @Value("${yida.form-uuids.green-audit:FORM-DBEA7DD2A26C4915B30A06087D9AA6D6XZUP}")
    private String greenAuditFormUuid;

    @Value("${yida.form-uuids.employee-info:FORM-5C0722379B1F4AAF946F3009CAD8CF806EB4}")
    private String employeeInfoFormUuid;

    private static final String TOKEN_URL  = "https://oapi.dingtalk.com/gettoken";
    private static final String SEARCH_URL = "https://api.dingtalk.com/v1.0/yida/forms/instances/search";

    private static final int PAGE_SIZE       = 100;
    private static final int MAX_RETRIES     = 3;
    private static final int MAX_API_ERRORS  = 10;
    private static final int MAX_EMPTY_PAGES = 5;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private volatile String accessToken;
    private volatile long   tokenExpireAt  = 0L;
    private volatile long   tokenFailUntil = 0L;
    private final    Object tokenLock      = new Object();

    public YidaApiService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30_000);
        factory.setReadTimeout(60_000);
        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();
    }

    // ==================== Token ====================

    @SuppressWarnings("unchecked")
    public String getAccessToken() {
        long now = System.currentTimeMillis();
        if (accessToken != null && now < tokenExpireAt) return accessToken;
        if (tokenFailUntil > 0 && now < tokenFailUntil)  return null;

        synchronized (tokenLock) {
            now = System.currentTimeMillis();
            if (accessToken != null && now < tokenExpireAt) return accessToken;
            if (tokenFailUntil > 0 && now < tokenFailUntil)  return null;
            try {
                String url = TOKEN_URL + "?appkey=" + appKey + "&appsecret=" + appSecret;
                Map<String, Object> result = restTemplate.getForObject(url, Map.class);
                if (result != null && Integer.valueOf(0).equals(result.get("errcode"))) {
                    this.accessToken    = (String) result.get("access_token");
                    this.tokenExpireAt  = System.currentTimeMillis() + (7200L - 300L) * 1000L;
                    this.tokenFailUntil = 0L;
                    log.info("获取 access_token 成功");
                    return this.accessToken;
                }
                this.tokenFailUntil = System.currentTimeMillis() + 60_000L;
                log.error("获取 access_token 失败，响应: {}", result);
                return null;
            } catch (Exception e) {
                this.tokenFailUntil = System.currentTimeMillis() + 60_000L;
                log.error("获取 access_token 异常（冷却60s）: {}", e.getMessage());
                return null;
            }
        }
    }

    // ==================== 分页搜索 ====================

    @SuppressWarnings("unchecked")
    public Map<String, Object> searchPage(int currentPage, int pageSize, String formUuid,
                                           String modifiedFrom, String modifiedTo) {
        String token = getAccessToken();
        if (token == null) return pageResult(false, "无法获取access_token", true, null, 0);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-acs-dingtalk-access-token", token);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("systemToken", systemToken);
        body.put("userId",      userId);
        body.put("appType",     appType);
        body.put("formUuid",    formUuid);
        body.put("currentPage", currentPage);
        body.put("pageSize",    pageSize);
        body.put("language",    "zh_CN");
        if (modifiedFrom != null) body.put("modifiedFromTimeGMT", modifiedFrom);
        if (modifiedTo   != null) body.put("modifiedToTimeGMT",   modifiedTo);

        String lastError = null;
        for (int retry = 0; retry < MAX_RETRIES; retry++) {
            try {
                HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);
                ResponseEntity<Map> resp = restTemplate.postForEntity(SEARCH_URL, req, Map.class);
                Map<String, Object> rb = resp.getBody();
                if (rb != null && rb.containsKey("data")) {
                    return pageResult(true, null, false,
                            (List<Map<String, Object>>) rb.get("data"),
                            toInt(rb.getOrDefault("totalCount", 0)));
                }
                String errCode = rb != null ? safeStr(rb.get("code"))    : "";
                String errMsg  = rb != null ? safeStr(rb.get("message")) : "未知错误";
                if (("ServiceUnavailable".equals(errCode) || "InternalError".equals(errCode))
                        && retry < MAX_RETRIES - 1) {
                    log.warn("API 临时错误({})，第{}/{}次重试...", errCode, retry + 1, MAX_RETRIES);
                    sleep((retry + 1) * 1000L);
                    lastError = errCode + ": " + errMsg;
                    continue;
                }
                return pageResult(false, errMsg, false, null, 0);
            } catch (RestClientException e) {
                if (retry < MAX_RETRIES - 1) {
                    log.warn("请求异常，第{}/{}次重试: {}", retry + 1, MAX_RETRIES, e.getMessage());
                    sleep((retry + 1) * 1000L);
                    lastError = e.getMessage();
                    continue;
                }
                return pageResult(false, e.getMessage(), false, null, 0);
            }
        }
        return pageResult(false, lastError != null ? lastError : "超出最大重试次数", false, null, 0);
    }

    // ==================== 日期/时间 ====================

    public String extractDate(Object val) {
        if (val == null) return "";
        if (val instanceof Number) {
            return new SimpleDateFormat("yyyy-MM-dd").format(new Date(((Number) val).longValue()));
        }
        String s = val.toString().trim();
        if (s.isEmpty()) return "";
        if (s.contains("T")) return s.substring(0, 10);
        return s.length() >= 10 ? s.substring(0, 10) : s;
    }

    public String extractDatetime(Object val) {
        if (val == null) return "";
        if (val instanceof Number) {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(((Number) val).longValue()));
        }
        String s = val.toString().trim();
        if (s.isEmpty()) return "";
        if (s.contains("T")) {
            String[] parts  = s.split("T", 2);
            String timePart = parts[1].replace("Z", "").split("\\.")[0];
            if (timePart.split(":").length == 2) timePart += ":00";
            return parts[0] + " " + timePart;
        }
        return s.length() >= 19 ? s.substring(0, 19) : s;
    }

    // ==================== 字段提取 ====================

    @SuppressWarnings("unchecked")
    private String extractAuditPersonName(Object auditPerson) {
        if (auditPerson == null) return "";
        if (auditPerson instanceof String) return ((String) auditPerson).replaceAll("[\\[\\]'\"]+", "").trim();
        if (auditPerson instanceof List) {
            List<?> list = (List<?>) auditPerson;
            return list.isEmpty() ? "" : String.valueOf(list.get(0));
        }
        if (auditPerson instanceof Map) {
            Object name = ((Map<?, ?>) auditPerson).get("name");
            return name != null ? String.valueOf(name) : "";
        }
        return String.valueOf(auditPerson);
    }

    @SuppressWarnings("unchecked")
    private String extractSubmitter(Map<String, Object> item, Map<String, Object> formData) {
        Object originator = item.get("originator");
        String submitter  = "";
        if (originator instanceof Map) {
            Map<?, ?> oriMap = (Map<?, ?>) originator;
            Object userName  = oriMap.get("userName");
            if (userName instanceof Map) {
                Object cn = ((Map<?, ?>) userName).get("nameInChinese");
                submitter = cn != null ? String.valueOf(cn) : "";
            } else {
                Object name = oriMap.get("name");
                submitter   = name != null ? String.valueOf(name) : "";
            }
        } else if (originator != null) {
            submitter = String.valueOf(originator);
        }
        if (submitter.isEmpty()) {
            Object cn = formData.get("nameInChinese");
            submitter = cn != null ? String.valueOf(cn) : "";
        }
        return submitter;
    }

    private String safeStr(Object val) { return val != null ? String.valueOf(val) : ""; }

    private String photosToJson(Object val) {
        if (val == null) return "";
        try { return objectMapper.writeValueAsString(val); } catch (Exception e) { return String.valueOf(val); }
    }

    private int toInt(Object val) {
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(String.valueOf(val)); } catch (Exception e) { return 0; }
    }

    // ==================== 记录提取器 ====================

    @SuppressWarnings("unchecked")
    public LinkedHashMap<String, Object> extractTrainingFields(Map<String, Object> item) {
        Map<String, Object> fd = item.get("formData") instanceof Map
                ? (Map<String, Object>) item.get("formData") : Collections.emptyMap();
        LinkedHashMap<String, Object> r = new LinkedHashMap<>();
        r.put("授课老师",       safeStr(fd.get("teacher")));
        r.put("老师工号",       safeStr(fd.get("textField_lv54r5yn")));
        r.put("学员姓名",       safeStr(fd.get("textField_lv54r5yp")));
        r.put("学员工号",       safeStr(fd.get("textField_lv54r5yo")));
        r.put("所属车间",       safeStr(fd.get("textField_lvyo121h")));
        r.put("培训主题",       safeStr(fd.get("selectField_lv61nhow")));
        r.put("培训日期",       extractDate(fd.get("dateField_lupdiqyv")));
        r.put("教材编号",       safeStr(fd.get("textField_lvyo121j")));
        r.put("岗位名称",       safeStr(fd.get("textField_m83y6y0r")));
        r.put("班组",           safeStr(fd.get("textField_lwlvc6bf")));
        r.put("修改时间",       extractDatetime(item.get("modifiedTimeGMT")));
        r.put("成绩",           safeStr(fd.get("textField_lvc28omh")));
        r.put("是否及格",       safeStr(fd.get("textField_lvc28omi")));
        r.put("随机数",         safeStr(fd.get("textField_lvhqsk2e")));
        r.put("培训完拍照上传", photosToJson(fd.get("imageField_lva9ddtz")));
        r.put("培训时常(min)",  safeStr(fd.get("numberField_lzxlej3u")));
        r.put("详情",           "详情");
        r.put("实例ID",         safeStr(item.get("formInstanceId")));
        r.put("开始培训时间",   extractDatetime(fd.get("dateField_lzxlej3s")));
        r.put("开始考试时间",   extractDatetime(fd.get("dateField_lzxlej3t")));
        return r;
    }

    @SuppressWarnings("unchecked")
    public LinkedHashMap<String, Object> extractAuditFields(Map<String, Object> item) {
        Map<String, Object> fd = item.get("formData") instanceof Map
                ? (Map<String, Object>) item.get("formData") : Collections.emptyMap();
        LinkedHashMap<String, Object> r = new LinkedHashMap<>();
        r.put("实例标题",     safeStr(item.get("title")));
        r.put("选择学员",     safeStr(fd.get("selectField_m8f71hh7")));
        r.put("员工工号",     safeStr(fd.get("textField_m8f71hh8")));
        r.put("岗位",         safeStr(fd.get("textField_m8f71hha")));
        r.put("课室",         safeStr(fd.get("textField_m8f71hhb")));
        r.put("行为改变效果", safeStr(fd.get("numberField_m8f71hia")));
        r.put("行为是否合格", safeStr(fd.get("textField_m8icyi2v")));
        r.put("稽核人员",     extractAuditPersonName(fd.get("employeeField_m8rbhea1")));
        r.put("稽核人工号",   safeStr(fd.get("textField_martptl1")));
        r.put("提交人",       extractSubmitter(item, fd));
        r.put("修改时间",     extractDatetime(item.get("modifiedTimeGMT")));
        r.put("创建时间",     extractDatetime(item.get("createdTimeGMT")));
        return r;
    }

    @SuppressWarnings("unchecked")
    public LinkedHashMap<String, Object> extractEmployeeInfoFields(Map<String, Object> item) {
        Map<String, Object> fd = item.get("formData") instanceof Map
                ? (Map<String, Object>) item.get("formData") : Collections.emptyMap();
        LinkedHashMap<String, Object> r = new LinkedHashMap<>();
        r.put("人员",               safeStr(fd.get("textField_3z8ygbg")));
        r.put("工号",               safeStr(fd.get("textField_rozkmkc")));
        r.put("部门",               safeStr(fd.get("textField_f0znqqm")));
        r.put("课室",               safeStr(fd.get("textField_iqi0did")));
        r.put("级别",               safeStr(fd.get("textField_egvg3ml")));
        r.put("班组",               safeStr(fd.get("textField_0ppift3")));
        r.put("岗位",               safeStr(fd.get("textField_1h79wra")));
        r.put("班次",               safeStr(fd.get("textField_lwrkug91")));
        r.put("在职情况",           safeStr(fd.get("selectField_lwvxnfg1")));
        r.put("提交人",             extractSubmitter(item, fd));
        r.put("提交人组织",         "金牌家居");
        r.put("创建时间",           extractDatetime(item.get("createdTimeGMT")));
        r.put("修改时间",           extractDatetime(item.get("modifiedTimeGMT")));
        r.put("员工培训权重",       safeStr(fd.get("numberField_lvg1be5u")));
        r.put("推送次数",           safeStr(fd.get("numberField_m28z8vz3")));
        r.put("上次培训日期",       extractDate(fd.get("dateField_m2liwoym")));
        r.put("员工红牌浪费点培训次数",  safeStr(fd.get("numberField_m7n471s0")));
        r.put("员工设备培训次数",        safeStr(fd.get("numberField_m7n471s1")));
        r.put("当月安全是否培训",        safeStr(fd.get("numberField_m8y62zl9")));
        r.put("当月品质是否培训",        safeStr(fd.get("numberField_m8y62zla")));
        r.put("当月5S是培训",            safeStr(fd.get("numberField_m9xycir1")));
        r.put("当月关键对话是否培训",    safeStr(fd.get("numberField_ma0ppvft")));
        r.put("当月全员持续改善是否培训", safeStr(fd.get("numberField_ma3pdpjd")));
        r.put("当月工艺是否培训",        safeStr(fd.get("numberField_ma3pdpje")));
        r.put("当月红牌浪费点是否培训",  safeStr(fd.get("numberField_ma3pdpjf")));
        r.put("当月设备是否培训",        safeStr(fd.get("numberField_ma3pdpjg")));
        r.put("当月是否培训",            safeStr(fd.get("numberField_ma3pdpjh")));
        r.put("当月稽核次数",            safeStr(fd.get("numberField_mjb6h7nt")));
        return r;
    }

    // ==================== 通用分页拉取（修复：致命错误返回 success:false） ====================

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchAllPages(
            String formUuid,
            String modifiedFrom,
            String modifiedTo,
            Predicate<Map<String, Object>> clientFilter,
            Function<Map<String, Object>, LinkedHashMap<String, Object>> extractor) {

        List<Map<String, Object>> allData       = new ArrayList<>();
        int page                  = 1;
        int consecutiveEmptyPages = 0;
        int consecutiveApiErrors  = 0;
        int lastValidPage         = 0;
        boolean fatalError        = false;
        String  fatalErrorMsg     = null;

        while (true) {
            log.info("查询第 {} 页...", page);
            Map<String, Object> pr = searchPage(page, PAGE_SIZE, formUuid, modifiedFrom, modifiedTo);

            if (!Boolean.TRUE.equals(pr.get("success"))) {
                if (Boolean.TRUE.equals(pr.get("fatal"))) {
                    // ★ 致命错误（如 token 失败）：标记并停止，不再静默返回空
                    fatalError    = true;
                    fatalErrorMsg = safeStr(pr.get("error"));
                    log.error("致命错误，停止查询: {}", fatalErrorMsg);
                    break;
                }
                consecutiveApiErrors++;
                log.warn("API 错误(第{}次): {}，重试第 {} 页...", consecutiveApiErrors, pr.get("error"), page);
                if (consecutiveApiErrors >= MAX_API_ERRORS) {
                    // ★ 连续 N 次错误：同样视为致命错误
                    fatalError    = true;
                    fatalErrorMsg = "API 连续 " + consecutiveApiErrors + " 次错误: " + pr.get("error");
                    log.error("连续 {} 次 API 错误，终止查询", consecutiveApiErrors);
                    break;
                }
                sleep(2_000L);
                continue;
            }

            consecutiveApiErrors = 0;
            List<Map<String, Object>> pageData = (List<Map<String, Object>>) pr.get("data");

            if (pageData == null || pageData.isEmpty()) {
                if (++consecutiveEmptyPages >= MAX_EMPTY_PAGES) {
                    log.info("连续 {} 页为空，停止查询", consecutiveEmptyPages);
                    break;
                }
                page++;
                continue;
            }

            List<Map<String, Object>> filteredItems = new ArrayList<>();
            for (Map<String, Object> item : pageData) {
                if (clientFilter == null || clientFilter.test(item)) {
                    filteredItems.add(extractor.apply(item));
                }
            }

            if (!filteredItems.isEmpty()) {
                allData.addAll(filteredItems);
                consecutiveEmptyPages = 0;
                lastValidPage = page;
                log.info("第 {} 页: 符合 {} 条，累计 {} 条", page, filteredItems.size(), allData.size());
            } else {
                if (++consecutiveEmptyPages >= MAX_EMPTY_PAGES && lastValidPage > 0) {
                    log.info("连续 {} 页无匹配数据，停止查询", consecutiveEmptyPages);
                    break;
                }
            }

            if (pageData.size() < PAGE_SIZE) break;
            page++;
            sleep(200L);
        }

        // ★ 致命错误时返回 success:false，让调用方感知并触发重试
        if (fatalError) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("success",    false);
            err.put("error",      fatalErrorMsg);
            err.put("totalCount", allData.size());
            err.put("data",       allData);
            return err;
        }

        Map<String, Object> ok = new LinkedHashMap<>();
        ok.put("success",    true);
        ok.put("totalCount", allData.size());
        ok.put("data",       allData);
        return ok;
    }

    // ==================== 公开数据获取方法 ====================

    public Map<String, Object> getTrainingData(String targetDate) {
        log.info("开始查询培训表，筛选修改时间: {}", targetDate);
        Map<String, Object> raw = fetchAllPages(
                trainingFormUuid,
                targetDate + " 00:00:00", targetDate + " 23:59:59",
                item -> targetDate.equals(extractDate(item.get("modifiedTimeGMT"))),
                this::extractTrainingFields);
        if (!Boolean.TRUE.equals(raw.get("success"))) { raw.put("targetDate", targetDate); return raw; }
        return buildResult((List<Map<String, Object>>) raw.get("data"), "targetDate", targetDate);
    }

    public Map<String, Object> getTrainingDataRange(String startDate, String endDate) {
        log.info("开始查询培训表，筛选范围: {} ~ {}", startDate, endDate);
        Map<String, Object> raw = fetchAllPages(
                trainingFormUuid,
                startDate + " 00:00:00", endDate + " 23:59:59",
                item -> { String d = extractDate(item.get("modifiedTimeGMT"));
                    return d != null && !d.isEmpty() && d.compareTo(startDate) >= 0 && d.compareTo(endDate) <= 0; },
                this::extractTrainingFields);
        if (!Boolean.TRUE.equals(raw.get("success"))) { raw.put("startDate", startDate); raw.put("endDate", endDate); return raw; }
        Map<String, Object> r = buildResult((List<Map<String, Object>>) raw.get("data"), null, null);
        r.put("startDate", startDate); r.put("endDate", endDate);
        return r;
    }

    public Map<String, Object> getAuditData(String targetDate) {
        log.info("开始查询稽核表，筛选修改时间: {}", targetDate);
        Map<String, Object> raw = fetchAllPages(
                auditFormUuid,
                targetDate + " 00:00:00", targetDate + " 23:59:59",
                item -> targetDate.equals(extractDate(item.get("modifiedTimeGMT"))),
                this::extractAuditFields);
        if (!Boolean.TRUE.equals(raw.get("success"))) { raw.put("targetDate", targetDate); return raw; }
        return buildResult((List<Map<String, Object>>) raw.get("data"), "targetDate", targetDate);
    }

    public Map<String, Object> getGreenAuditData(String targetDate) {
        log.info("开始查询绿享稽核表，筛选修改时间: {}", targetDate);
        Map<String, Object> raw = fetchAllPages(
                greenAuditFormUuid,
                targetDate + " 00:00:00", targetDate + " 23:59:59",
                item -> targetDate.equals(extractDate(item.get("modifiedTimeGMT"))),
                this::extractAuditFields);
        if (!Boolean.TRUE.equals(raw.get("success"))) { raw.put("targetDate", targetDate); return raw; }
        return buildResult((List<Map<String, Object>>) raw.get("data"), "targetDate", targetDate);
    }

    public Map<String, Object> getEmployeeInfoData() {
        log.info("开始查询员工信息表（全量）");
        Map<String, Object> raw = fetchAllPages(
                employeeInfoFormUuid, null, null, null, this::extractEmployeeInfoFields);
        if (!Boolean.TRUE.equals(raw.get("success"))) { raw.put("description", "员工信息表全部数据"); return raw; }
        Map<String, Object> r = buildResult((List<Map<String, Object>>) raw.get("data"), null, null);
        r.put("description", "员工信息表全部数据");
        return r;
    }

    // ==================== 工具 ====================

    @SuppressWarnings("unchecked")
    private Map<String, Object> buildResult(List<Map<String, Object>> data, String k, Object v) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("success",    true);
        r.put("totalCount", data.size());
        if (k != null) r.put(k, v);
        r.put("data", data);
        return r;
    }

    private Map<String, Object> pageResult(boolean success, String error, boolean fatal,
                                            List<Map<String, Object>> data, int totalCount) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("success",    success);
        r.put("fatal",      fatal);
        r.put("error",      error);
        r.put("data",       data != null ? data : Collections.emptyList());
        r.put("totalCount", totalCount);
        return r;
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}