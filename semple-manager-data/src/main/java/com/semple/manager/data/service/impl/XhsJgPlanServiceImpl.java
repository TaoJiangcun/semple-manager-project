package com.semple.manager.data.service.impl;

import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.service.XhsJgPlanService;
import com.semple.manager.data.util.HttpClientUtils;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class XhsJgPlanServiceImpl implements XhsJgPlanService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private DataConfig dataConfig;

    @Override
    public void getCampaignList(Long advertiserId,  Long appId, String startTime, String endTime, int page, List<Long> reportList) {
        String accessToken = null;
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            accessToken = redisUtils.get(key);
        }else{
            accessToken = refreshToken(appId);
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try{
            Map<String, Object> params = new HashMap<>();
            params.put("advertiser_id", advertiserId);
            params.put("start_time", startTime);
            params.put("expire_time", endTime);
            log.info("调用小红书获取账户下计划列表 参数：{}",JsonUtils.toJson(params));
            String result = HttpClientUtils.doPost(dataConfig.xhsGetCampaignListUrl, JsonUtils.toJson(params), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("msg");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray = dataJson.getJSONArray("base_campaign_dtos");
                JSONObject pageJson = dataJson.getJSONObject("page");
                for (int i = 0; i < listArray.length(); i++) {
                    JSONObject adJson = listArray.getJSONObject(i);
                    Long campaignId = adJson.getLong("campaign_id");
                    reportList.add(campaignId);
                }
                int totalPage = pageJson.getInt("total_count");
                if (totalPage > page) {
                    page++;
                    getCampaignList(advertiserId, appId,startTime,endTime, page, reportList);
                } else {
                    return;
                }
            }else{
                log.error("调用小红书获取账户下计划列表接口 失败， code:{},message:{}", code, message);
            }
        }catch (Exception e){
            log.error("调用小红书获取账户下计划列表接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void getUnitList(Long advertiserId, Long appId, String startTime, String endTime, int page, List<Long> reportList) {
        String accessToken = null;
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            accessToken = redisUtils.get(key);
        }else{
            accessToken = refreshToken(appId);
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try{
            Map<String, Object> params = new HashMap<>();
            params.put("advertiser_id", advertiserId);
            params.put("start_date", startTime);
            params.put("end_date", endTime);
            log.info("调用小红书获取单元列表接口 参数：{}",JsonUtils.toJson(params));
            String result = HttpClientUtils.doPost(dataConfig.xhsGetUnitListUrl, JsonUtils.toJson(params), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("msg");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray = dataJson.getJSONArray("unit_infos");
                for (int i = 0; i < listArray.length(); i++) {
                    JSONObject adJson = listArray.getJSONObject(i);
                    Long campaignId = adJson.getLong("campaign_id");
                    reportList.add(campaignId);
                }
                int totalPage = dataJson.getInt("total_count");
                if (totalPage > page) {
                    page++;
                    getUnitList(advertiserId, appId,startTime,endTime, page, reportList);
                } else {
                    return;
                }
            }else{
                log.error("调用小红书获取单元列表接口 失败， code:{},message:{}", code, message);
            }
        }catch (Exception e){
            log.error("调用小红书获取单元列表接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }


    @Override
    public void getCreativityList(Long advertiserId, Long appId, String startTime, String endTime, int page, List<Long> reportList) {
        String accessToken = null;
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            accessToken = redisUtils.get(key);
        }else{
            accessToken = refreshToken(appId);
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try{
            Map<String, Object> params = new HashMap<>();
            params.put("advertiser_id", advertiserId);
            params.put("start_time", startTime);
            params.put("end_time", endTime);
            log.info("调用小红书创意查询接口 参数：{}",JsonUtils.toJson(params));
            String result = HttpClientUtils.doPost(dataConfig.xhsGetCreativityListUrl, JsonUtils.toJson(params), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("msg");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONObject pageJson = dataJson.getJSONObject("page");
                if(!dataJson.isNull("creativity_dtos")) {
                    JSONArray listArray = dataJson.getJSONArray("creativity_dtos");
                    for (int i = 0; i < listArray.length(); i++) {
                        JSONObject adJson = listArray.getJSONObject(i);
                        Long campaignId = adJson.getLong("campaign_id");
                        reportList.add(campaignId);
                    }
                }
                int totalPage = pageJson.getInt("total_count");
                if (totalPage > page) {
                    page++;
                    getCreativityList(advertiserId, appId,startTime,endTime, page, reportList);
                } else {
                    return;
                }
            }else{
                log.error("调用小红书创意查询接口 失败， code:{},message:{}", code, message);
            }
        }catch (Exception e){
            log.error("调用小红书创意查询接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }


    @Override
    public String refreshToken(Long appId) {
        String refreshTokenKey = String.format(RedisKeyConstant.XHS_AUTH_REFRESH_ACCESS_TOKEN_KEY, appId);
        log.info("刷新小红书token，refreshKey：{}", refreshTokenKey);
        if (!redisUtils.exists(refreshTokenKey)) {
            return null;
        }
        String refreshToken = redisUtils.get(refreshTokenKey);
        String appSecret = System.getenv("XHS_APP_SECRET");
        if (appSecret == null || appSecret.isBlank()) {
            log.error("刷新小红书token失败，未配置 XHS_APP_SECRET");
            return null;
        }
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("app_id", appId);
            body.put("secret", appSecret);
            body.put("refresh_token", refreshToken);
            String json = HttpClientUtils.doPost(dataConfig.xhsRefreshTokenUrl, JsonUtils.toJson(body));
            log.info("刷新小红书token，接口返回：{}", json);
            JSONObject jsonObject = new JSONObject(json);
            if (!jsonObject.getBoolean("success")) {
                log.error("刷新小红书token失败，{}", jsonObject.getString("msg"));
                return null;
            }
            JSONObject data = jsonObject.getJSONObject("data");
            String access_token = data.getString("access_token");
            Integer access_token_expires_in = data.getInt("access_token_expires_in");
            String refresh_token = data.getString("refresh_token");
            Integer refresh_token_expires_in = data.getInt("refresh_token_expires_in");
            //缓存access_token
            redisUtils.set(String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, String.valueOf(appId)), access_token, access_token_expires_in - 60);
            //缓存refresh_token
            redisUtils.set(String.format(RedisKeyConstant.XHS_AUTH_REFRESH_ACCESS_TOKEN_KEY, String.valueOf(appId)), refresh_token, refresh_token_expires_in - 60);

            return access_token;
        }catch (Exception e){
            log.error("刷新小红书token异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }
}
