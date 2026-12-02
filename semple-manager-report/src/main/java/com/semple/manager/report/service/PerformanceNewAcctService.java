package com.semple.manager.report.service;

import com.semple.manager.report.bean.PerformanceUser;

import java.util.List;

public interface PerformanceNewAcctService {


    /***
     * 新开账户排名统计
     * @param corporateId
     */
    void newAcctCountRank(Long corporateId, List<PerformanceUser> userList);
}
