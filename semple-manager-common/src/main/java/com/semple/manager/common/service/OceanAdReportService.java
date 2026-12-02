package com.semple.manager.common.service;

import java.util.List;

/**
 * @ClassName OceanAdReportService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/2 19:04
 * @Version 1.0
 */
public interface OceanAdReportService {





    void getAdReport(Long advertiserId, String userId, String agentType, int page, List<Long> reportList);
}
