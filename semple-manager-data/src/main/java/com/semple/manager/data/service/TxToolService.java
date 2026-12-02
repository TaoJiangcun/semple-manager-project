package com.semple.manager.data.service;

import com.semple.manager.data.bean.TxOptLog;
import com.semple.manager.data.entity.TxLogMonitorLogCountBean;

import java.util.List;

public interface TxToolService {





    void getOperationLog(Long accountId, Long agentId, String startDate, String endDate, Integer page, List<TxOptLog> planOptLogs, int retry);





    void getOperationCount(Long accountId, Long agentId, String startDate, String endDate,Integer page, TxLogMonitorLogCountBean txBean, String countType,List<String> authAccounts,String redisKey, int retry);

}
