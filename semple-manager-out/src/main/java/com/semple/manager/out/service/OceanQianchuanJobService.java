package com.semple.manager.out.service;

/**
 * @ClassName OceanQianchuanJobService
 * @Description 巨量千川定时任务servcie
 * @Author aofaming
 * @Date 2024/4/7 14:52
 * @Version 1.0
 */
public interface OceanQianchuanJobService {
    
    
    
    
    /***
     * 生成巨量千川广告计划操作日志文档
     * @author aofaming
     * @date 2024/4/7 14:54


     */
    void  generateAdLog();




    /***
     * 批量更新广告计划投放时段
     * @author aofaming
     * @date 2024/4/7 14:55
       
       
     */
    void updateScheduleTime();
}
