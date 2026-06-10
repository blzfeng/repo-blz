package com.openclaw.scheduler;

import com.openclaw.service.MesDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MesDataScheduler {

    private static final Logger log = LoggerFactory.getLogger(MesDataScheduler.class);

    @Autowired
    private MesDataService mesDataService;

    /** 每天 08:00 自动同步昨日批次数据 */
    @Scheduled(cron = "0 0 8 * * ?")
    public void syncYesterdayData() {
        log.info("【定时任务】开始同步昨日批次数据...");
        Map<String, Object> result = mesDataService.syncTodayData();
        log.info("【定时任务】同步完成: {}", result);
    }
}
