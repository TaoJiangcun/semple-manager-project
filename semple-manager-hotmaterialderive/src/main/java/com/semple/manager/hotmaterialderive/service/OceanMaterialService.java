package com.semple.manager.hotmaterialderive.service;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public interface OceanMaterialService {


    /***
     * 提交爆款裂变任务
     * @param accessToken
     * @param materialId
     * @param strategies
     * @param excludeStrategies
     * @return
     */
    JSONArray submitTask(String accessToken,Long advertiserId, List<Long> materialId, List<String> strategies, List<String> excludeStrategies);


    /***
     * 获取爆款裂变任务详情
     * @param accessToken
     * @param advertiserId
     * @param taskIds
     */
    JSONArray getTaskDetail(String accessToken, Long advertiserId, List<Long> taskIds,int retryCount);










    JSONObject uploadVideo(String accessToken, Long advertiserId, List<String> videoIds);


    /***
     * 获取代理商账户广告账户列表
     * @param accessToken
     * @param acctId
     */
    void  advertiserSelect(String accessToken,Long acctId,List<String> advList,int page,int retryCount);
}
