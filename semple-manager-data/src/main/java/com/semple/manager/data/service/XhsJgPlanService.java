package com.semple.manager.data.service;

import java.util.List;
import java.util.Map;

public interface XhsJgPlanService {

    void getCampaignList(Long advertiserId, Long appId, String startTime, String endTime, int page, List<Long> reportList);



    void getUnitList(Long advertiserId, Long appId, String startTime, String endTime, int page, List<Long> reportList);




    void getCreativityList(Long advertiserId, Long appId, String startTime, String endTime, int page, List<Long> reportList);



    /**
     * 刷新token
     * @param appId
     * @return
     */
    String refreshToken(Long appId);
}
