package com.semple.manager.report.service;

import com.semple.manager.report.bean.PerformanceUser;

import java.util.List;

public interface PerformanceNewSubjectService {




    /**
     * 新开主体数据统计排名
     * @param corporateId
     */
    void newSubjectCountRank(Long corporateId, List<PerformanceUser> userList );
}
