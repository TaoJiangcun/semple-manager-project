package com.semple.manager.out.service;

/**
 * @ClassName OceanAdJobService
 * @Description 巨量广告定时任务service
 * @Author aofaming
 * @Date 2024/4/7 14:48
 * @Version 1.0
 */
public interface OceanAdJobService {





    /***
     * 生成巨量广告广告计划操作日志
     * @author aofaming
     * @date 2024/4/7 14:49


     */
    void generateAdLog();



    /***
     * 批量更新广告计划投放时段
     * @author aofaming
     * @date 2024/4/7 14:50

     */
    void updateScheduleTime();
}
