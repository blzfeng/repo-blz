package com.openclaw.monitor;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
public class ConsumableInsertMonitorAspect {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    // 同线程内将 SP 打印与 insertBatch 关联
    private final ThreadLocal<String> callIdHolder = new ThreadLocal<>();

    // ── insertBatch ────────────────────────────────────────────────

    @Around("execution(* com.openclaw.service.InsertConsumableXxlService.insertBatch(..))")
    public Object aroundInsertBatch(ProceedingJoinPoint pjp) throws Throwable {
        String callId = UUID.randomUUID().toString().substring(0, 8);
        callIdHolder.set(callId);

        // 解析入参
        int    itemCount = 0;
        String docType   = "";
        Object[] args    = pjp.getArgs();
        if (args.length > 0 && args[0] instanceof List) {
            List<?> items = (List<?>) args[0];
            itemCount = items.size();
            if (!items.isEmpty() && items.get(0) instanceof Map) {
                Object dt = ((Map<?, ?>) items.get(0)).get("DocType");
                docType = dt != null ? dt.toString() : "";
            }
        }

        System.out.println(now() + " [CONSUMABLE][" + callId + "] ▶ /api/consumable/insert 收到请求"
                + " | itemCount=" + itemCount + " | docType=" + docType);

        long t0 = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            long   dur    = System.currentTimeMillis() - t0;

            String status = "unknown";
            String rowid  = "";
            if (result instanceof Map) {
                Map<?, ?> res = (Map<?, ?>) result;
                Object s = res.get("status");
                Object r = res.get("rowid");
                status = s != null ? s.toString() : "unknown";
                rowid  = r != null ? r.toString() : "";
            }

            if ("success".equals(status)) {
                System.out.println(now() + " [CONSUMABLE][" + callId + "] ✔ insertBatch 成功"
                        + " | dur=" + dur + "ms | rowid=" + rowid);
            } else {
                Object msg = (result instanceof Map) ? ((Map<?, ?>) result).get("message") : "";
                System.out.println(now() + " [CONSUMABLE][" + callId + "] ✗ insertBatch 失败"
                        + " | dur=" + dur + "ms | msg=" + msg);
            }
            return result;

        } catch (Throwable ex) {
            long dur = System.currentTimeMillis() - t0;
            System.out.println(now() + " [CONSUMABLE][" + callId + "] ✗ insertBatch 异常"
                    + " | dur=" + dur + "ms | " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            throw ex;
        } finally {
            callIdHolder.remove();
        }
    }

    // ── 存储过程拦截 ───────────────────────────────────────────────

    @Around("execution(* com.openclaw.mapper.sqlserver.InsertConsumableXxlMapper.callSpCreate1304Form(..))")
    public Object aroundSp1304(ProceedingJoinPoint pjp) throws Throwable {
        return interceptSp(pjp, "sp_create1304form_claw");
    }

    @Around("execution(* com.openclaw.mapper.sqlserver.InsertConsumableXxlMapper.callSpCreate1105Form(..))")
    public Object aroundSp1105(ProceedingJoinPoint pjp) throws Throwable {
        return interceptSp(pjp, "sp_create1105form_claw");
    }

    private Object interceptSp(ProceedingJoinPoint pjp, String spName) throws Throwable {
        String callId = callIdHolder.get() != null ? callIdHolder.get() : "detached";
        String rowid  = pjp.getArgs().length > 0 ? String.valueOf(pjp.getArgs()[0]) : "";

        System.out.println(now() + " [CONSUMABLE][" + callId + "] ► 调用存储过程 " + spName
                + " | rowid=" + rowid);

        long t0 = System.currentTimeMillis();
        try {
            Object r   = pjp.proceed();
            long   dur = System.currentTimeMillis() - t0;
            System.out.println(now() + " [CONSUMABLE][" + callId + "] ✔ 存储过程 " + spName
                    + " 执行成功 | dur=" + dur + "ms");
            return r;
        } catch (Throwable ex) {
            long dur = System.currentTimeMillis() - t0;
            System.out.println(now() + " [CONSUMABLE][" + callId + "] ✗ 存储过程 " + spName
                    + " 执行失败 | dur=" + dur + "ms | " + ex.getMessage());
            throw ex;
        }
    }

    private static String now() {
        return LocalDateTime.now().format(FMT);
    }
}
