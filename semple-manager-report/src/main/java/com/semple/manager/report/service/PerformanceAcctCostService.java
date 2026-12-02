package com.semple.manager.report.service;

import com.semple.manager.report.bean.PerformanceUser;

import java.util.List;

public interface PerformanceAcctCostService {



    void acctCostCountRank(Long corporateId, List<PerformanceUser> userList);
}
