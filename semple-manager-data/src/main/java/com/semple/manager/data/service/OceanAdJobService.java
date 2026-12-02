package com.semple.manager.data.service;

import com.semple.manager.data.vo.req.AddTaskReqVo;

import java.util.List;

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
    void generateAdLog(String agentType, Long taskId,String generateType, List<String> acctList, String startTime, String endTime);



    void addTask(AddTaskReqVo reqVo);
}
