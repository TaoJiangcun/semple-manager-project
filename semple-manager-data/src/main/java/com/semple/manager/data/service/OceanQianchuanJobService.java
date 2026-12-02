package com.semple.manager.data.service;

import com.semple.manager.data.vo.req.AddTaskReqVo;

import java.util.List;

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
    void  generateAdLog(String agentType, Long taskId,String generateType, List<String> acctList, String startTime, String endTime);



    void addTask(AddTaskReqVo reqVo);
}
