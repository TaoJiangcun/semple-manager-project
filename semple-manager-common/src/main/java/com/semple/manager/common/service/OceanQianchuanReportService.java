package com.semple.manager.common.service;

import java.util.List;

/**
 * @ClassName OceanQianchuanReportService
 * @Description 巨量千川数据报表接口
 * @Author aofaming
 * @Date 2024/3/14 14:53
 * @Version 1.0
 */
public interface OceanQianchuanReportService {








    /***
     * 获取千川广告计划数据报表
     * @author aofaming
     * @date 2024/3/15 10:06
       * @param advertiserId 
 * @param userId 
 * @param agentType 
 * @param page 
 * @param reportList 
       
     */
    void getAdReport(Long advertiserId, String userId, String agentType, int page, List<Long> reportList);


}
