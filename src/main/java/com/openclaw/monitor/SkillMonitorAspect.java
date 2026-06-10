package com.openclaw.monitor;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 技能调用监控切面。
 * 自动拦截 com.openclaw.controller 包下所有 Controller 方法，
 * 记录调用时间、耗时、状态，异步上报到中央监控服务器。
 * 无需修改任何现有 Controller 代码。
 */
@Aspect
@Component
public class SkillMonitorAspect {

    @Autowired
    private SkillMonitorReporter reporter;

    /** 拦截 controller 包下所有方法 */
    @Pointcut("execution(* com.openclaw.controller..*(..))")
    public void anyControllerMethod() {}

    @Around("anyControllerMethod()")
    public Object monitor(ProceedingJoinPoint pjp) throws Throwable {
        String startTime = reporter.nowMs();
        long startMs = System.currentTimeMillis();

        // 提取技能名称（方法名）和 HTTP 请求信息
        String methodName  = pjp.getSignature().getName();
        String requestUri  = "";
        String queryString = "";

        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                requestUri  = req.getRequestURI();
                queryString = req.getQueryString() != null ? req.getQueryString() : "";
            }
        } catch (Exception ignored) {}

        String status        = "success";
        int    exitCode      = 0;
        String outputSummary = "";
        Object result        = null;

        try {
            result = pjp.proceed();

            // 抓取响应摘要（仅取前 500 字符，不影响性能）
            if (result instanceof ResponseEntity) {
                Object body = ((ResponseEntity<?>) result).getBody();
                if (body != null) {
                    String bodyStr = body.toString();
                    outputSummary = bodyStr.length() > 500 ? bodyStr.substring(0, 500) + "..." : bodyStr;
                }
            }
        } catch (Exception e) {
            status        = "error";
            exitCode      = 1;
            outputSummary = e.getClass().getSimpleName() + ": " +
                            (e.getMessage() != null ? e.getMessage() : "");
            throw e;
        } finally {
            long durationMs = System.currentTimeMillis() - startMs;
            String endTime  = reporter.nowMs();

            // 异步上报，不阻塞当前请求返回
            reporter.reportAsync(
                    methodName, requestUri, queryString,
                    status, exitCode, durationMs, outputSummary,
                    startTime, endTime
            );
        }

        return result;
    }
}