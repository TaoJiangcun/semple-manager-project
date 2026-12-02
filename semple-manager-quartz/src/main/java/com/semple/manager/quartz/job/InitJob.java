package com.semple.manager.quartz.job;

import com.semple.manager.quartz.service.SysJobService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * packageName com.semple.manager.quartz.job
 *
 * @author feilong
 * @version JDK 8
 * @className InitJob
 * @date 2024/7/30
 * @description TODO
 */
@Component
public class InitJob {
    @Resource
    private SysJobService sysJobService;

    private static boolean isInit = false;
    @Scheduled(initialDelay = 10000, fixedDelay = 10000)
    public void cronJob() {
        if (!isInit){
            sysJobService.initJob();
            isInit = true;
        } else {
            sysJobService.refreshJob();
        }
    }

}
