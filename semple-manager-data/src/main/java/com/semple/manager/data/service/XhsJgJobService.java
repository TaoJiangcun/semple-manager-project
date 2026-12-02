package com.semple.manager.data.service;

import com.semple.manager.data.vo.req.AddTaskReqVo;

import java.util.List;

public interface XhsJgJobService {





    void generateAdLog(String agentType, Long taskId, String generateType, List<String> acctList, String startTime, String endTime);



    void addTask(AddTaskReqVo reqVo);
}
