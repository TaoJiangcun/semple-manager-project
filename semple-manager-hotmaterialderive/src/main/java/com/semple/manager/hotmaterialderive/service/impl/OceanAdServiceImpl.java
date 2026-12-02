package com.semple.manager.hotmaterialderive.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserCost;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserMaterial;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTaskVideo;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import com.semple.manager.hotmaterialderive.config.BaseConfig;
import com.semple.manager.hotmaterialderive.service.OceanAdService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OceanAdServiceImpl implements OceanAdService {


    @Autowired
    private BaseConfig baseConfig;


    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Map<String, String> getAccountInfo(Long agentId, List<Long> advertiserIds,int retry) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken =null;
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空");
            return null;
        }else{
            String atKey = accessTokens.stream()
                    .filter(token -> {
                        String[] parts = token.split(":");
                        return parts.length > 4 && parts[4].length() > 6;
                    })
                    .findFirst()
                    .orElse(null);
            accessToken =redisUtils.hget(atKey, "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        String url = baseConfig.oceanAdGetAccountInfoUrl + "?advertiser_ids=" + JsonUtils.toJson(advertiserIds)+"&fields=[\"id\",\"name\"]";
        try {
            Map<String,String> accountInfoMap = new HashMap<>();
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONArray getAccountInfoArray = resultJson.getJSONArray("data");
                for (int i = 0; i < getAccountInfoArray.length(); i++){
                    JSONObject acctInfo = getAccountInfoArray.getJSONObject(i);
                    accountInfoMap.put(String.valueOf(acctInfo.getLong("id")), acctInfo.getString("name"));
                }
                return accountInfoMap;
            } else {
                log.error("调用巨量广告查询账户信息 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用巨量广告查询账户信息 结果，次数：{}", retry);
                return getAccountInfo(agentId, advertiserIds,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量广告查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public void getReport(Long agentId, Long advertiserId,int page, int retry,String startTime,String endTime,List<HotMaterialAdvertiserCost> reportDataList) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken =null;
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", advertiserId);
            return;
        }else{
            String atKey = accessTokens.stream()
                    .filter(token -> {
                        String[] parts = token.split(":");
                        return parts.length > 4 && parts[4].length() > 6;
                    })
                    .findFirst()
                    .orElse(null);
            accessToken =redisUtils.hget(atKey, "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        // 指标
        List<String> metrics = new ArrayList<>();
        metrics.add("attribution_convert_cnt");
        metrics.add("stat_cost");
        metrics.add("click_cnt");
        metrics.add("ctr");
        metrics.add("attribution_conversion_rate");
        metrics.add("pay_amount_roi");

        // 过滤条件
        List<Map<String, Object>> filtersMap = new ArrayList<>();
        Map<String,Object> filterMap = new HashMap<>();
        filterMap.put("field","stat_cost");
        filterMap.put("type",3);
        filterMap.put("operator",5);
        filtersMap.add(filterMap);
        List<String> values = new ArrayList<>();
        values.add("0");
        filterMap.put("values",values);

        // 排序
        List<Map<String,Object>> orderBysMap = new ArrayList<>();
        Map<String,Object> orderByMap = new HashMap<>();
        orderByMap.put("field","stat_cost");
        orderByMap.put("type","DESC");
        orderBysMap.add(orderByMap);
        try {
            String start = URLEncoder.encode(startTime, "UTF-8");
            String end = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanAdCustomReportUrl + "?advertiser_id=" + advertiserId+"&data_topic=MATERIAL_DATA&dimensions=[\"material_id\",\"ad_platform_material_name\"]&metrics="
                    +JsonUtils.toJson(metrics)+"&start_time="+start+"&end_time="+end+"&filters="+JsonUtils.toJson(filtersMap)+"&order_by="+JsonUtils.toJson(orderBysMap)
                    +"&page="+page+"&page_size=100";
            Map<String,String> accountInfoMap = new HashMap<>();
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray rowsArray = dataJson.getJSONArray("rows");
                for (int i = 0; i < rowsArray.length(); i++){
                    JSONObject acctInfo = rowsArray.getJSONObject(i);
                    JSONObject dimensionsJson = acctInfo.getJSONObject("dimensions");
                    JSONObject metricsJson = acctInfo.getJSONObject("metrics");
                    HotMaterialAdvertiserCost hotMaterialAdvertiserCost = new HotMaterialAdvertiserCost();
                    hotMaterialAdvertiserCost.setMaterialId(dimensionsJson.getString("material_id"));
                    String materialName = dimensionsJson.getString("ad_platform_material_name").replaceAll("[^\\u0000-\\uFFFF]", "");
                    hotMaterialAdvertiserCost.setMaterialName(materialName);
                    hotMaterialAdvertiserCost.setAttributionConvertCnt(Long.parseLong(metricsJson.getString("attribution_convert_cnt")));
                    hotMaterialAdvertiserCost.setStatCost(new BigDecimal(metricsJson.getString("stat_cost")));
                    hotMaterialAdvertiserCost.setAttributionConversionRate(new BigDecimal(metricsJson.getString("attribution_conversion_rate")));
                    hotMaterialAdvertiserCost.setCtr(new BigDecimal(metricsJson.getString("ctr")));
                    hotMaterialAdvertiserCost.setRoi(new BigDecimal(metricsJson.getString("pay_amount_roi")));
                    hotMaterialAdvertiserCost.setClickCnt(Long.parseLong(metricsJson.getString("click_cnt")));
                    hotMaterialAdvertiserCost.setAdvertiserId(String.valueOf(advertiserId));
                    hotMaterialAdvertiserCost.setStartTime(startTime);
                    hotMaterialAdvertiserCost.setEndTime(endTime);
                    reportDataList.add(hotMaterialAdvertiserCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getReport(agentId, advertiserId, page, retry,startTime,endTime,reportDataList);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量广告自定义报表 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用巨量广告自定义报表 结果，次数：{}", retry);
                getReport(agentId, advertiserId, page, retry,startTime,endTime,reportDataList);
            }
        }  catch (Exception e) {
            log.error("调用巨量广告自定义报表 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }



    @Override
    public void getUploadReport(Long agentId, Long advertiserId,int page, int retry,String startTime,String endTime,List<HotMaterialUploadVideoCost> reportDataList, List<Map<String, Object>> filtersMap) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken =null;
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", advertiserId);
            return;
        }else{
            String atKey = accessTokens.stream()
                    .filter(token -> {
                        String[] parts = token.split(":");
                        return parts.length > 4 && parts[4].length() > 6;
                    })
                    .findFirst()
                    .orElse(null);
            accessToken =redisUtils.hget(atKey, "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        // 指标
        List<String> metrics = new ArrayList<>();
        metrics.add("stat_cost");
        metrics.add("attribution_conversion_rate");
        metrics.add("attribution_game_in_app_roi_1day");
        metrics.add("conversion_cost");

        // 排序
        List<Map<String,Object>> orderBysMap = new ArrayList<>();
        Map<String,Object> orderByMap = new HashMap<>();
        orderByMap.put("field","stat_cost");
        orderByMap.put("type","DESC");
        orderBysMap.add(orderByMap);
        try {
            String start = URLEncoder.encode(startTime, "UTF-8");
            String end = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanAdCustomReportUrl + "?advertiser_id=" + advertiserId+"&data_topic=MATERIAL_DATA&dimensions=[\"material_id\",\"ad_platform_material_name\"]&metrics="
                    +JsonUtils.toJson(metrics)+"&start_time="+start+"&end_time="+end+"&filters="+JsonUtils.toJson(filtersMap)+"&order_by="+JsonUtils.toJson(orderBysMap)
                    +"&page="+page+"&page_size=100";
            Map<String,String> accountInfoMap = new HashMap<>();
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray rowsArray = dataJson.getJSONArray("rows");
                for (int i = 0; i < rowsArray.length(); i++){
                    JSONObject acctInfo = rowsArray.getJSONObject(i);
                    JSONObject dimensionsJson = acctInfo.getJSONObject("dimensions");
                    JSONObject metricsJson = acctInfo.getJSONObject("metrics");
                    HotMaterialUploadVideoCost hotMaterialUploadVideoCost = new HotMaterialUploadVideoCost();
                    hotMaterialUploadVideoCost.setMaterialId(dimensionsJson.getString("material_id"));
                    hotMaterialUploadVideoCost.setAdvertiserId(String.valueOf(advertiserId));
                    String materialName = dimensionsJson.getString("ad_platform_material_name").replaceAll("[^\\u0000-\\uFFFF]", "");
                    hotMaterialUploadVideoCost.setMaterialName(materialName);
                    hotMaterialUploadVideoCost.setStatCost(new BigDecimal(metricsJson.getString("stat_cost")));
                    hotMaterialUploadVideoCost.setCost(new BigDecimal(metricsJson.getString("conversion_cost")));
                    hotMaterialUploadVideoCost.setRoi(new BigDecimal(metricsJson.getString("attribution_game_in_app_roi_1day")));
                    reportDataList.add(hotMaterialUploadVideoCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getUploadReport(agentId, advertiserId, page, retry,startTime,endTime,reportDataList,filtersMap);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量广告自定义报表 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用巨量广告自定义报表 结果，次数：{}", retry);
                getUploadReport(agentId, advertiserId, page, retry,startTime,endTime,reportDataList,filtersMap);
            }
        }  catch (Exception e) {
            log.error("调用巨量广告自定义报表 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }


    public  boolean containsEmoji(String input) {
        return input != null && input.matches(".*\\p{So}.*");
    }

    public  String removeEmoji(String input) {
        if (input == null) return null;
        return input.replaceAll("\\p{So}", "");
    }

    @Override
    public void getVideoDetail(String accessToken, Long advertiserId,List<String> videoIds,List<HotMaterialDeriveTaskVideo> list,int page,int retryCount) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        Map<String, Object> filterMap = new HashMap<>();
        filterMap.put("video_ids", videoIds);
        String url = baseConfig.oceanAdGetVideoUrl + "?advertiser_id=" + advertiserId +"&filtering="+JsonUtils.toJson(filterMap)+"&page="+page+"&page_size=20";
        try{
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson =  resultJson.getJSONObject("data");
                JSONArray videoList =  dataJson.getJSONArray("list");
                for (int i = 0; i < videoList.length(); i++) {
                    JSONObject videoDetailJson = videoList.getJSONObject(i);
                    String videoId = videoDetailJson.getString("video_id");
                    for (HotMaterialDeriveTaskVideo taskVideo : list) {
                        if (videoId.equals(taskVideo.getVideoId())) {
                            taskVideo.setPosterUrl(videoDetailJson.getString("poster_url"));
                            taskVideo.setDuration(new BigDecimal(videoDetailJson.getDouble("duration")));
                            taskVideo.setVideoSize(String.valueOf(videoDetailJson.getLong("size")));
                        }
                    }
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getVideoDetail(accessToken, advertiserId, videoIds,list,page, retryCount);
                } else {
                    return;
                }
            }else{
                log.error("查询视频详情失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 20) {
                    return ;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取视频素材 结果，次数：{}", retryCount);
                 getVideoDetail(accessToken, advertiserId, videoIds,list,page, retryCount);
            }
        }catch (Exception e){
            log.error("巨量ad查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }



    @Override
    public void getVideoDetail(Long advertiserId,String advertiserName,List<Long> materialIds,List<HotMaterialUploadVideoCost> list,Long corporateId,
                               String acctType,String userId,Long agentId,Long acctTypeId,int page,int retryCount) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken =null;
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", advertiserId);
            return;
        }else{
            String atKey = accessTokens.stream()
                    .filter(token -> {
                        String[] parts = token.split(":");
                        return parts.length > 4 && parts[4].length() > 6;
                    })
                    .findFirst()
                    .orElse(null);
            accessToken =redisUtils.hget(atKey, "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        Map<String, Object> filterMap = new HashMap<>();
        filterMap.put("material_ids", materialIds);
        String url = baseConfig.oceanAdGetVideoUrl + "?advertiser_id=" + advertiserId +"&filtering="+JsonUtils.toJson(filterMap)+"&page="+page+"&page_size=20";
        try{
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson =  resultJson.getJSONObject("data");
                JSONArray videoList =  dataJson.getJSONArray("list");
                for (int i = 0; i < videoList.length(); i++) {
                    JSONObject videoDetailJson = videoList.getJSONObject(i);
                    HotMaterialUploadVideoCost videoCost = new HotMaterialUploadVideoCost();
                    videoCost.setVideoId(videoDetailJson.getString("id"));
                    videoCost.setPosterUrl(videoDetailJson.getString("poster_url"));
                    videoCost.setAdvertiserName(advertiserName);
                    videoCost.setMaterialId(String.valueOf(videoDetailJson.getLong("material_id")));
                    videoCost.setVideoUrl(videoDetailJson.getString("url"));
                    videoCost.setFileName(videoDetailJson.getString("filename"));
                    videoCost.setAdvertiserId(String.valueOf(advertiserId));
                    videoCost.setCreateBy(userId);
                    videoCost.setCorporateId(corporateId);
                    videoCost.setAcctTypeId(acctTypeId);
                    videoCost.setAcctType(acctType);
                    videoCost.setCost(BigDecimal.ZERO);
                    videoCost.setRoi(BigDecimal.ZERO);
                    videoCost.setStatCost(BigDecimal.ZERO);
                    videoCost.setAgentId(agentId);
                    videoCost.setVideoType("2");
                    list.add(videoCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getVideoDetail(advertiserId,advertiserName, materialIds,list,corporateId,acctType,userId,agentId,acctTypeId,page, retryCount);
                } else {
                    return;
                }
            }else{
                log.error("查询视频详情失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 20) {
                    return ;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取视频素材 结果，次数：{}", retryCount);
                getVideoDetail(advertiserId,advertiserName, materialIds,list,corporateId,acctType,userId,agentId,acctTypeId,page, retryCount);
            }
        }catch (Exception e){
            log.error("巨量ad查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void getAdvMaterial(Long agentId, Long advertiserId, List<HotMaterialAdvertiserMaterial> materialAdvertisers, int page, int retryCount) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken =null;
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", advertiserId);
            return;
        }else{
            String atKey = accessTokens.stream()
                    .filter(token -> {
                        String[] parts = token.split(":");
                        return parts.length > 4 && parts[4].length() > 6;
                    })
                    .findFirst()
                    .orElse(null);
            accessToken =redisUtils.hget(atKey, "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        String url = baseConfig.oceanAdGetVideoUrl + "?advertiser_id=" + advertiserId +"&page="+page+"&page_size=20";
        try{
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson =  resultJson.getJSONObject("data");
                JSONArray videoList =  dataJson.getJSONArray("list");
                for (int i = 0; i < videoList.length(); i++){
                   JSONObject jsonObject =  videoList.getJSONObject(i);
                    HotMaterialAdvertiserMaterial material = new HotMaterialAdvertiserMaterial();
                    material.setMaterialId(String.valueOf(jsonObject.getLong("material_id")));
                    material.setAdvertiserId(String.valueOf(advertiserId));
                    materialAdvertisers.add(material);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getAdvMaterial(agentId, advertiserId, materialAdvertisers,page,retryCount);
                } else {
                    return;
                }
            }else{
                log.error("查询视频素材失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取视频素材 结果，次数：{}", retryCount);
                getAdvMaterial(agentId, advertiserId, materialAdvertisers,page,retryCount);
            }
        }catch (Exception e){
            log.error("巨量ad查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }



    @Override
    public void getAdvMaterialDetail(Long agentId, Long advertiserId,List<Long> materialIds, List<HotMaterialAdvertiserCost> materialAdvertisers, int page, int retryCount) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken =null;
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", advertiserId);
            return;
        }else{
            accessToken =redisUtils.hget(accessTokens.get(0), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        Map<String, Object> filterMap = new HashMap<>();
        filterMap.put("material_ids", materialIds);
        String url = baseConfig.oceanAdGetVideoUrl + "?advertiser_id=" + advertiserId +"&filtering="+JsonUtils.toJson(filterMap)+"&page=1&page_size=20";
        try{
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson =  resultJson.getJSONObject("data");
                JSONArray videoList =  dataJson.getJSONArray("list");
                for (int i = 0; i < videoList.length(); i++){
                    JSONObject jsonObject =  videoList.getJSONObject(i);
                    HotMaterialAdvertiserCost material = new HotMaterialAdvertiserCost();
                    material.setVideoId(jsonObject.getString("id"));
                    material.setFormat(jsonObject.getString("format"));
                    material.setVideoUrl(jsonObject.getString("url"));
                    material.setPosterUrl(jsonObject.getString("poster_url"));
                    if(!jsonObject.isNull("filename")) {
                        String fileName =jsonObject.getString("filename").replaceAll("[^\\u0000-\\uFFFF]", "");
                        material.setFileName(fileName);
                    }
                    material.setMaterialId(String.valueOf(jsonObject.getLong("material_id")));
                    material.setDuration(new BigDecimal(jsonObject.getDouble("duration")));
                    material.setAdvertiserId(String.valueOf(advertiserId));
                    materialAdvertisers.add(material);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getAdvMaterialDetail(agentId, advertiserId, materialIds,materialAdvertisers,page,retryCount);
                } else {
                    return;
                }
            }else{
                log.error("查询视频素材失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取视频素材 结果，次数：{}", retryCount);
                getAdvMaterialDetail(agentId, advertiserId, materialIds,materialAdvertisers,page,retryCount);
            }
        }catch (Exception e){
            log.error("巨量ad查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }
}
