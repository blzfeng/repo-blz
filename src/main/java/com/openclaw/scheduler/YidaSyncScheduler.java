package com.openclaw.scheduler;

import com.openclaw.service.YidaSyncService;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 宜搭数据每日定时同步调度器
 *
 * <p>默认执行时间（可在 application.yml 通过 yida.sync.schedule.* 覆盖）：
 * <pre>
 *   01:00  HMC       — 员工花名册全量刷新
 *   01:15  ONETOONE  — 培训数据（前一天）
 *   01:30  JH        — 稽核数据（前一天）
 *   01:45  LVJH      — 绿享稽核（前一天）
 * </pre>
 * 各任务均异步提交，实际同步在后台线程中执行，不影响调度线程。
 * </p>
 */
@Slf4j
@Component
public class YidaSyncScheduler {

    @Autowired
    private YidaSyncService yidaSyncService;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * HMC — 员工花名册全量刷新
     * 默认每天 01:00，可通过 yida.sync.schedule.hmc 覆盖
     */
    @Scheduled(cron = "${yida.sync.schedule.hmc:0 0 1 * * ?}")
    @SchedulerLock(name = "yida_sync_hmc", lockAtMostFor = "PT2H", lockAtLeastFor = "PT30M")
    public void scheduledHmc() {
        log.info("======== [调度] HMC 定时任务触发 ========");
        try {
            yidaSyncService.triggerHmc();
            log.info("[调度] HMC 任务已提交异步执行");
        } catch (Exception e) {
            log.error("[调度] HMC 触发失败: {}", e.getMessage(), e);
        }
    }

    /**
     * ONETOONE — 培训数据（前一天）
     * 默认每天 01:15
     */
    @Scheduled(cron = "${yida.sync.schedule.onetoone:0 15 1 * * ?}")
    @SchedulerLock(name = "yida_sync_onetoone", lockAtMostFor = "PT2H", lockAtLeastFor = "PT30M")
    public void scheduledOnetoone() {
        String date = LocalDate.now().minusDays(1).format(FMT);
        log.info("======== [调度] ONETOONE 定时任务触发，日期: {} ========", date);
        try {
            yidaSyncService.triggerOnetoone(date);
            log.info("[调度] ONETOONE 任务已提交异步执行，日期: {}", date);
        } catch (Exception e) {
            log.error("[调度] ONETOONE 触发失败: {}", e.getMessage(), e);
        }
    }

    /**
     * JH — 稽核数据（前一天）
     * 默认每天 01:30
     */
    @Scheduled(cron = "${yida.sync.schedule.jh:0 30 1 * * ?}")
    @SchedulerLock(name = "yida_sync_jh", lockAtMostFor = "PT2H", lockAtLeastFor = "PT30M")
    public void scheduledJh() {
        String date = LocalDate.now().minusDays(1).format(FMT);
        log.info("======== [调度] JH 定时任务触发，日期: {} ========", date);
        try {
            yidaSyncService.triggerJh(date);
            log.info("[调度] JH 任务已提交异步执行，日期: {}", date);
        } catch (Exception e) {
            log.error("[调度] JH 触发失败: {}", e.getMessage(), e);
        }
    }

    /**
     * LVJH — 绿享稽核（前一天）
     * 默认每天 01:45
     */
    @Scheduled(cron = "${yida.sync.schedule.lvjh:0 45 1 * * ?}")
    @SchedulerLock(name = "yida_sync_lvjh", lockAtMostFor = "PT2H", lockAtLeastFor = "PT30M")
    public void scheduledLvjh() {
        String date = LocalDate.now().minusDays(1).format(FMT);
        log.info("======== [调度] LVJH 定时任务触发，日期: {} ========", date);
        try {
            yidaSyncService.triggerLvjh(date);
            log.info("[调度] LVJH 任务已提交异步执行，日期: {}", date);
        } catch (Exception e) {
            log.error("[调度] LVJH 触发失败: {}", e.getMessage(), e);
        }
    }
}