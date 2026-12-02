package com.semple.manager.report.service;

import com.semple.common.core.constants.enums.PeriodType;
import com.semple.manager.report.bean.PerformanceUser;

import java.util.List;

public interface PerformanceFirstRechargeSubjectService {


    /***
     * 获取首充主体统计排名数据
     * @param corporateId
     */
    void firstRechargeSubjectCountRank(Long corporateId, List<PerformanceUser> userList);

}
