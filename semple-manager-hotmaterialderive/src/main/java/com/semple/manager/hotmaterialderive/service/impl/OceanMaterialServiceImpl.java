package com.semple.manager.hotmaterialderive.service.impl;

import com.semple.manager.hotmaterialderive.config.BaseConfig;
import com.semple.manager.hotmaterialderive.service.OceanMaterialService;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OceanMaterialServiceImpl implements OceanMaterialService {


    @Autowired
    private BaseConfig baseConfig;


    @Override
    public JSONArray submitTask(String accessToken,Long advertiserId, List<Long> materialId, List<String> strategies, List<String> excludeStrategies) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        String url = baseConfig.hotMaterialDeriveTaskSubmitUrl;
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("material_ids", materialId);
            data.put("advertiser_id", advertiserId);
            if(!CollectionUtils.isEmpty( strategies)) {
                data.put("strategies", strategies);
            }
            if(!CollectionUtils.isEmpty(excludeStrategies)) {
                data.put("exclude_strategies", excludeStrategies);
            }
            String result = HttpClientUtils.doPost(url, JsonUtils.toJson(data), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray taskJson = dataJson.getJSONArray("tasks");
                return taskJson;
            } else {
                log.error("提交任务失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
            }
        } catch (Exception e) {
            log.error("提交任务异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }


    @Override
    public JSONArray getTaskDetail(String accessToken, Long advertiserId, List<Long> taskIds,int retryCount) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        String url = baseConfig.hotMaterialDeriveQueryTaskDetailUrl + "?advertiser_id=" + advertiserId + "&task_ids=" + JsonUtils.toJson(taskIds);
        try{
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
               JSONObject dataJson =  resultJson.getJSONObject("data");
               JSONArray taskDetailArray =  dataJson.getJSONArray("task_details");
               return taskDetailArray;
            }else{
                log.error("查询任务详情失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
            }
        }catch (Exception e){
            log.error("查询任务详情异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    public JSONObject uploadVideo(String accessToken, Long advertiserId, List<String> videoIds) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", advertiserId);
        data.put("video_ids", videoIds);
        String url = baseConfig.oceanAdUploadVideoUrl;
        try{
            String result = HttpClientUtils.doPost(url, JsonUtils.toJson( data), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson =  resultJson.getJSONObject("data");
                return dataJson;
            }else{
                log.error("上传视频素材失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                return null;
            }
        }catch (Exception e){
            log.error("上传视频素材异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    public void advertiserSelect(String accessToken, Long acctId,List<String> advList,int page,int retryCount) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        Map<String, Object> filteringMap = new HashMap<>();
        filteringMap.put("cost_period", "LAST_30_DAYS");
        filteringMap.put("stat_cost_fen_gt", 1000);
        String url = baseConfig.oceanAdvertiserSelectUrl+"?advertiser_id="+acctId+"&filtering="+JsonUtils.toJson(filteringMap)+"&page="+page+"&page_size=100";
        try{
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson =  resultJson.getJSONObject("data");
                JSONArray listArray = dataJson.getJSONArray("list");
                for (int i = 0; i < listArray.length(); i++){
                    advList.add(listArray.getLong(i)+"");
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    advertiserSelect(accessToken, acctId, advList, page,retryCount);
                } else {
                    return;
                }
            }else{
                log.error("获取代理商账户广告账户列表 失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 5) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取代理商账户广告账户列表 结果，次数：{}", retryCount);
                advertiserSelect(accessToken, acctId, advList, page,retryCount);
            }
        }catch (Exception e){
            log.error("获取代理商账户广告账户列表 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }
}
