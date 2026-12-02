package com.semple.manager.data.service;

import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.vo.req.AddMonitorTaskReqVo;
import com.semple.manager.data.vo.req.AddTaskReqVo;

import java.util.List;

public interface OptLogMonitorJobService {





    void generateAdLog(String platform,String agentType, Long taskId, String generateType, List<AdvAcctMonitor> acctList,String startTime,String endTime);



    void addTask(AddMonitorTaskReqVo reqVo);
}
