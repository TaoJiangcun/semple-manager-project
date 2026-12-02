package com.semple.manager.hotmaterialderive.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserCost;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserMaterial;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTaskVideo;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import com.semple.manager.hotmaterialderive.config.BaseConfig;
import com.semple.manager.hotmaterialderive.service.OceanQianchuanService;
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
public class OceanQianchuanServiceImpl implements OceanQianchuanService {



    @Autowired
    private BaseConfig baseConfig;


    @Autowired
    private RedisUtils redisUtils;

    public Map<String, String> getAccountInfo(Long agentId, List<Long> advertiserIds,int retry) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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
        String url = baseConfig.oceanQianchuanGetAccountInfoUrl + "?advertiser_ids=" + JsonUtils.toJson(advertiserIds);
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
                log.error("调用巨量千川查询账户基本信息 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 5) {
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用巨量千川查询账户基本信息 结果，次数：{}", retry);
                return getAccountInfo(agentId, advertiserIds,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量千川查询账户基本信息 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public void getMaterialReport(Long agentId, String startDate, String endDate, Long advertiserId, List<HotMaterialAdvertiserCost> reportDataList,int page,int retry) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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

        Map<String,Object> filterMap=new HashMap<>();
        filterMap.put("material_type","video");
        List<String> fields = new ArrayList<>();
        fields.add("stat_cost");
        fields.add("ctr");
        fields.add("click_cnt");
        fields.add("ecp_convert_cnt");
        fields.add("ecp_convert_rate");
        fields.add("prepay_and_pay_order_roi");


        try {
            String start = URLEncoder.encode(startDate, "UTF-8");
            String end = URLEncoder.encode(endDate, "UTF-8");
            String url = baseConfig.oceanQianchuanMaterialReportUrl + "?start_date="+start+"&end_date="+end
                    +"&advertiser_id="+advertiserId+"&order_type=DESC&filtering="+JsonUtils.toJson(filterMap)+"&fields="+JsonUtils.toJson(fields)+"&page="+page+"&page_size=100";
            Map<String,String> accountInfoMap = new HashMap<>();
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray =dataJson.getJSONArray("list");
                for (int i = 0; i < listArray.length(); i++){
                    JSONObject listJson = listArray.getJSONObject(i);
                    JSONObject filedJson =listJson.getJSONObject("fields");
                    HotMaterialAdvertiserCost hotMaterialAdvertiserCost = new HotMaterialAdvertiserCost();
                    hotMaterialAdvertiserCost.setMaterialId(String.valueOf(listJson.getLong("material_id")));
                    hotMaterialAdvertiserCost.setMaterialName(String.valueOf(listJson.getLong("material_id")));
                    hotMaterialAdvertiserCost.setAttributionConvertCnt(filedJson.getLong("ecp_convert_cnt"));
                    hotMaterialAdvertiserCost.setStatCost(new BigDecimal(filedJson.getDouble("stat_cost")));
                    hotMaterialAdvertiserCost.setAttributionConversionRate(new BigDecimal(filedJson.getFloat("ecp_convert_rate")));
                    hotMaterialAdvertiserCost.setCtr(new BigDecimal(filedJson.getDouble("ctr")));
                    hotMaterialAdvertiserCost.setClickCnt(filedJson.getLong("click_cnt"));
                    hotMaterialAdvertiserCost.setRoi(new BigDecimal(filedJson.getDouble("prepay_and_pay_order_roi")));
                    hotMaterialAdvertiserCost.setAdvertiserId(String.valueOf(advertiserId));
                    hotMaterialAdvertiserCost.setStartTime(startDate);
                    hotMaterialAdvertiserCost.setEndTime(endDate);
                    reportDataList.add(hotMaterialAdvertiserCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getMaterialReport(agentId, startDate, endDate,advertiserId, reportDataList,page,retry);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取广告素材数据 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用获取广告素材数据 结果，次数：{}", retry);
                getMaterialReport(agentId, startDate, endDate,advertiserId, reportDataList,page,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量千川获取广告素材数据 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }




    @Override
    public void getUploadMaterialReport(Long agentId, String startDate, String endDate, Long advertiserId,List<Long> materialIds, List<HotMaterialUploadVideoCost> reportDataList, int page, int retry) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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

        Map<String,Object> filterMap=new HashMap<>();
        filterMap.put("material_type","video");
        List<String> fields = new ArrayList<>();
        fields.add("stat_cost");
        fields.add("ecp_cpa_platform");
        fields.add("prepay_and_pay_order_roi");
        filterMap.put("material_id",materialIds);
        try {
            String start = URLEncoder.encode(startDate, "UTF-8");
            String end = URLEncoder.encode(endDate, "UTF-8");
            String url = baseConfig.oceanQianchuanMaterialReportUrl + "?start_date="+start+"&end_date="+end
                    +"&advertiser_id="+advertiserId+"&order_type=DESC&filtering="+JsonUtils.toJson(filterMap)+"&fields="+JsonUtils.toJson(fields)+"&page="+page+"&page_size=100";
            Map<String,String> accountInfoMap = new HashMap<>();
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray =dataJson.getJSONArray("list");
                for (int i = 0; i < listArray.length(); i++){
                    JSONObject listJson = listArray.getJSONObject(i);
                    JSONObject filedJson =listJson.getJSONObject("fields");
                    HotMaterialUploadVideoCost hotMaterialUploadVideoCost = new HotMaterialUploadVideoCost();
                    hotMaterialUploadVideoCost.setMaterialId(String.valueOf(listJson.getLong("material_id")));
                    hotMaterialUploadVideoCost.setMaterialName(String.valueOf(listJson.getLong("material_id")));
                    hotMaterialUploadVideoCost.setAdvertiserId(String.valueOf(advertiserId));
                    hotMaterialUploadVideoCost.setStatCost(new BigDecimal(filedJson.getDouble("stat_cost")));
                    hotMaterialUploadVideoCost.setCost(new BigDecimal(filedJson.getDouble("ecp_cpa_platform")));
                    hotMaterialUploadVideoCost.setRoi(new BigDecimal(filedJson.getDouble("prepay_and_pay_order_roi")));
                    reportDataList.add(hotMaterialUploadVideoCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getUploadMaterialReport(agentId, startDate, endDate,advertiserId,materialIds,reportDataList,page,retry);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取广告素材数据 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用获取广告素材数据 结果，次数：{}", retry);
                getUploadMaterialReport(agentId, startDate, endDate,advertiserId,materialIds, reportDataList,page,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量千川获取广告素材数据 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }

    @Override
    public void getUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId,
                                      List<Map<String,Object>> filterMap,List<HotMaterialAdvertiserCost> reportDataList, int page, int retry) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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

        List<Map<String,Object>> orderByList=new ArrayList<>();
        Map<String,Object> orderByMap=new HashMap<>();
        orderByMap.put("field","stat_cost_for_roi2");
        orderByMap.put("type",2);
        orderByList.add(orderByMap);

        List<String> promotions = new ArrayList<>();
        promotions.add("material_id");
        promotions.add("roi2_material_video_name");
        promotions.add("roi2_material_video_type");
        promotions.add("roi2_material_upload_time");

        List<String>  metrics = new ArrayList<>();
        metrics.add("stat_cost_for_roi2");
        metrics.add("live_cvr_rate_for_roi2_v2");
        metrics.add("live_watch_count_for_roi2_v2");
        metrics.add("live_convert_rate_for_roi2_v2");
        metrics.add("total_prepay_and_pay_order_roi2");
        try {
            String start = URLEncoder.encode(startTime, "UTF-8");
            String end = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanQianchuanUniPromotionReportUrl + "?start_time="+start+"&end_time="+end
                    +"&advertiser_id="+advertiserId+"&data_topic=SITE_PROMOTION_POST_DATA_VIDEO&dimensions="+JsonUtils.toJson(promotions)+"&metrics="+JsonUtils.toJson(metrics)
                    +"&filters="+JsonUtils.toJson(filterMap)+"&order_by="+JsonUtils.toJson(orderByList)+"&page="+page+"&page_size=200";
            Map<String,String> accountInfoMap = new HashMap<>();
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray rowsArray =dataJson.getJSONArray("rows");
                for (int i = 0; i < rowsArray.length(); i++){
                    JSONObject rowJson = rowsArray.getJSONObject(i);
                    JSONObject dimensionsJson =rowJson.getJSONObject("dimensions");
                    JSONObject metricsJson =rowJson.getJSONObject("metrics");
                    HotMaterialAdvertiserCost hotMaterialAdvertiserCost = new HotMaterialAdvertiserCost();
                    JSONObject materialIdJson = dimensionsJson.getJSONObject("material_id");
                    hotMaterialAdvertiserCost.setMaterialId(materialIdJson.getString("ValueStr"));
                    if(!dimensionsJson.isNull("roi2_material_video_name")) {
                        JSONObject materialVideoNameJson = dimensionsJson.getJSONObject("roi2_material_video_name");
                        String materialVideoName = materialVideoNameJson.getString("ValueStr").replaceAll("[^\\u0000-\\uFFFF]", "");
                        hotMaterialAdvertiserCost.setMaterialName(materialVideoName);
                    }
                    hotMaterialAdvertiserCost.setAttributionConvertCnt(0L);
                    JSONObject statCostForRoi2Json = metricsJson.getJSONObject("stat_cost_for_roi2");
                    hotMaterialAdvertiserCost.setStatCost(statCostForRoi2Json.getBigDecimal("Value"));
                    JSONObject liveConvertRateForRoi2V2Json = metricsJson.getJSONObject("live_convert_rate_for_roi2_v2");
                    hotMaterialAdvertiserCost.setAttributionConversionRate(new BigDecimal(liveConvertRateForRoi2V2Json.getFloat("Value")));
                    JSONObject liveCvrRateForRoi2V2Json = metricsJson.getJSONObject("live_cvr_rate_for_roi2_v2");
                    hotMaterialAdvertiserCost.setCtr(new BigDecimal(liveCvrRateForRoi2V2Json.getFloat("Value")));
                    JSONObject liveWatchCountForRoi2V2Json = metricsJson.getJSONObject("live_watch_count_for_roi2_v2");
                    hotMaterialAdvertiserCost.setClickCnt(liveWatchCountForRoi2V2Json.getLong("Value"));
                    JSONObject totalPrepayAndPayOrderRoi2Json = metricsJson.getJSONObject("total_prepay_and_pay_order_roi2");
                    hotMaterialAdvertiserCost.setRoi(new BigDecimal(totalPrepayAndPayOrderRoi2Json.getFloat("Value")));
                    hotMaterialAdvertiserCost.setAdvertiserId(String.valueOf(advertiserId));
                    hotMaterialAdvertiserCost.setStartTime(startTime);
                    hotMaterialAdvertiserCost.setEndTime(endTime);
                    reportDataList.add(hotMaterialAdvertiserCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getUniPromotionReport(agentId,startTime,endTime,advertiserId, filterMap,reportDataList,page,retry);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取广告素材数据 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用获取广告素材数据 结果，次数：{}", retry);
                getUniPromotionReport(agentId,startTime,endTime,advertiserId, filterMap,reportDataList,page,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量千川获取广告素材数据 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }


    @Override
    public void getProductUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId,List<HotMaterialAdvertiserCost> reportDataList, int page, int retry) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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

        List<Map<String,Object>> orderByList=new ArrayList<>();
        Map<String,Object> orderByMap=new HashMap<>();
        orderByMap.put("field","stat_cost_for_roi2");
        orderByMap.put("type",2);
        orderByList.add(orderByMap);

        List<String> promotions = new ArrayList<>();
        promotions.add("material_id");
        promotions.add("roi2_material_video_name");
        promotions.add("roi2_material_upload_time");

        List<String>  metrics = new ArrayList<>();
        metrics.add("stat_cost_for_roi2");
        metrics.add("product_click_count_for_roi2");
        metrics.add("product_cvr_rate_for_roi2");
        metrics.add("product_convert_rate_for_roi2");
        metrics.add("total_prepay_and_pay_order_roi2");


        List<Map<String, Object>> filterMap = new ArrayList<>();
        Map<String,Object> ecpfilterMap = new HashMap<>();
        ecpfilterMap.put("field","ecp_app_id");
        ecpfilterMap.put("operator",7);
        List<String> ecpValues =new ArrayList<>();
        ecpValues.add("1");
        ecpfilterMap.put("values",ecpValues);
        filterMap.add(ecpfilterMap);

        try {
            String start = URLEncoder.encode(startTime, "UTF-8");
            String end = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanQianchuanUniPromotionReportUrl + "?start_time="+start+"&end_time="+end
                    +"&advertiser_id="+advertiserId+"&data_topic=SITE_PROMOTION_PRODUCT_POST_DATA_VIDEO&dimensions="+JsonUtils.toJson(promotions)+"&metrics="+JsonUtils.toJson(metrics)
                    +"&filters="+JsonUtils.toJson(filterMap)+"&order_by="+JsonUtils.toJson(orderByList)+"&page="+page+"&page_size=200";
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray rowsArray =dataJson.getJSONArray("rows");
                for (int i = 0; i < rowsArray.length(); i++){
                    JSONObject rowJson = rowsArray.getJSONObject(i);
                    JSONObject dimensionsJson =rowJson.getJSONObject("dimensions");
                    JSONObject metricsJson =rowJson.getJSONObject("metrics");
                    HotMaterialAdvertiserCost hotMaterialAdvertiserCost = new HotMaterialAdvertiserCost();
                    JSONObject materialIdJson = dimensionsJson.getJSONObject("material_id");
                    JSONObject materialVideoNameJson = dimensionsJson.optJSONObject("roi2_material_video_name");
                    if(materialVideoNameJson!=null && !materialVideoNameJson.isNull("ValueStr")) {
                        String marterialName =materialVideoNameJson.getString("ValueStr").replaceAll("[^\\u0000-\\uFFFF]", "");
                        hotMaterialAdvertiserCost.setMaterialName(marterialName);
                    }
                    hotMaterialAdvertiserCost.setMaterialId(materialIdJson.getString("ValueStr"));
                    hotMaterialAdvertiserCost.setAttributionConvertCnt(0L);
                    JSONObject statCostForRoi2Json = metricsJson.getJSONObject("stat_cost_for_roi2");
                    hotMaterialAdvertiserCost.setStatCost(statCostForRoi2Json.getBigDecimal("Value"));
                    JSONObject productConvertRateForRoi2Json = metricsJson.getJSONObject("product_convert_rate_for_roi2");
                    hotMaterialAdvertiserCost.setAttributionConversionRate(new BigDecimal(productConvertRateForRoi2Json.getFloat("Value")));
                    JSONObject productCvrRateForRoi2Json = metricsJson.getJSONObject("product_cvr_rate_for_roi2");
                    hotMaterialAdvertiserCost.setCtr(new BigDecimal(productCvrRateForRoi2Json.getFloat("Value")));
                    JSONObject productClickCountForRoi2Json = metricsJson.getJSONObject("product_click_count_for_roi2");
                    hotMaterialAdvertiserCost.setClickCnt(productClickCountForRoi2Json.getLong("Value"));
                    JSONObject totalPrepayAndPayOrderRoi2Json = metricsJson.getJSONObject("total_prepay_and_pay_order_roi2");
                    hotMaterialAdvertiserCost.setRoi(new BigDecimal(totalPrepayAndPayOrderRoi2Json.getFloat("Value")));
                    hotMaterialAdvertiserCost.setAdvertiserId(String.valueOf(advertiserId));
                    hotMaterialAdvertiserCost.setStartTime(startTime);
                    hotMaterialAdvertiserCost.setEndTime(endTime);
                    reportDataList.add(hotMaterialAdvertiserCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getProductUniPromotionReport(agentId,startTime,endTime,advertiserId,reportDataList,page,retry);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取商品全域推广素材数据 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用巨量千川获取商品全域推广素材数据 结果，次数：{}", retry);
                getProductUniPromotionReport(agentId,startTime,endTime,advertiserId, reportDataList,page,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量千川获取商品全域推广素材数据数据 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }



    @Override
    public void getUploadUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId,
                                      List<Map<String,Object>> filterMap,List<HotMaterialUploadVideoCost> reportDataList, int page, int retry) {

        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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

        List<Map<String,Object>> orderByList=new ArrayList<>();
        Map<String,Object> orderByMap=new HashMap<>();
        orderByMap.put("field","stat_cost_for_roi2");
        orderByMap.put("type",2);
        orderByList.add(orderByMap);

        List<String> promotions = new ArrayList<>();
        promotions.add("material_id");
        promotions.add("roi2_material_video_name");
        promotions.add("roi2_material_video_type");
        promotions.add("roi2_material_upload_time");

        List<String>  metrics = new ArrayList<>();
        metrics.add("stat_cost_for_roi2");
        metrics.add("total_cost_per_pay_order_for_roi2");
        metrics.add("total_prepay_and_pay_order_roi2");
        try {
            String start = URLEncoder.encode(startTime, "UTF-8");
            String end = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanQianchuanUniPromotionReportUrl + "?start_time="+start+"&end_time="+end
                    +"&advertiser_id="+advertiserId+"&data_topic=SITE_PROMOTION_POST_DATA_VIDEO&dimensions="+JsonUtils.toJson(promotions)+"&metrics="+JsonUtils.toJson(metrics)
                    +"&filters="+JsonUtils.toJson(filterMap)+"&order_by="+JsonUtils.toJson(orderByList)+"&page="+page+"&page_size=200";
            Map<String,String> accountInfoMap = new HashMap<>();
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray rowsArray =dataJson.getJSONArray("rows");
                for (int i = 0; i < rowsArray.length(); i++){
                    JSONObject rowJson = rowsArray.getJSONObject(i);
                    JSONObject dimensionsJson =rowJson.getJSONObject("dimensions");
                    JSONObject metricsJson =rowJson.getJSONObject("metrics");
                    HotMaterialUploadVideoCost hotMaterialUploadVideoCost = new HotMaterialUploadVideoCost();
                    JSONObject materialIdJson = dimensionsJson.getJSONObject("material_id");
                    hotMaterialUploadVideoCost.setMaterialId(materialIdJson.getString("ValueStr"));
                    hotMaterialUploadVideoCost.setMaterialName(materialIdJson.getString("ValueStr"));
                    hotMaterialUploadVideoCost.setAdvertiserId(String.valueOf(advertiserId));
                    JSONObject statCostForRoi2Json = metricsJson.getJSONObject("stat_cost_for_roi2");
                    hotMaterialUploadVideoCost.setStatCost(statCostForRoi2Json.getBigDecimal("Value"));
                    JSONObject liveConvertRateForRoi2V2Json = metricsJson.getJSONObject("total_prepay_and_pay_order_roi2");
                    hotMaterialUploadVideoCost.setRoi(new BigDecimal(liveConvertRateForRoi2V2Json.getFloat("Value")));
                    JSONObject liveCvrRateForRoi2V2Json = metricsJson.getJSONObject("total_cost_per_pay_order_for_roi2");
                    hotMaterialUploadVideoCost.setCost(new BigDecimal(liveCvrRateForRoi2V2Json.getFloat("Value")));
                    reportDataList.add(hotMaterialUploadVideoCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getUploadUniPromotionReport(agentId,startTime,endTime,advertiserId, filterMap,reportDataList,page,retry);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取广告素材数据 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用获取广告素材数据 结果，次数：{}", retry);
                getUploadUniPromotionReport(agentId,startTime,endTime,advertiserId, filterMap,reportDataList,page,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量千川获取广告素材数据 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }


    @Override
    public void getUploadProductUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId,List<Map<String, Object>> filterMap,List<HotMaterialUploadVideoCost> reportDataList, int page, int retry) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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

        List<Map<String,Object>> orderByList=new ArrayList<>();
        Map<String,Object> orderByMap=new HashMap<>();
        orderByMap.put("field","stat_cost_for_roi2");
        orderByMap.put("type",2);
        orderByList.add(orderByMap);

        List<String> promotions = new ArrayList<>();
        promotions.add("material_id");
        promotions.add("roi2_material_video_name");
        promotions.add("roi2_material_upload_time");

        List<String>  metrics = new ArrayList<>();
        metrics.add("stat_cost_for_roi2");
        metrics.add("total_prepay_and_pay_order_roi2");
        metrics.add("total_cost_per_pay_order_for_roi2");

        Map<String,Object> ecpfilterMap = new HashMap<>();
        ecpfilterMap.put("field","ecp_app_id");
        ecpfilterMap.put("operator",7);
        List<String> ecpValues =new ArrayList<>();
        ecpValues.add("1");
        ecpfilterMap.put("values",ecpValues);
        filterMap.add(ecpfilterMap);

        try {
            String start = URLEncoder.encode(startTime, "UTF-8");
            String end = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanQianchuanUniPromotionReportUrl + "?start_time="+start+"&end_time="+end
                    +"&advertiser_id="+advertiserId+"&data_topic=SITE_PROMOTION_PRODUCT_POST_DATA_VIDEO&dimensions="+JsonUtils.toJson(promotions)+"&metrics="+JsonUtils.toJson(metrics)
                    +"&filters="+JsonUtils.toJson(filterMap)+"&order_by="+JsonUtils.toJson(orderByList)+"&page="+page+"&page_size=200";
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray rowsArray =dataJson.getJSONArray("rows");
                for (int i = 0; i < rowsArray.length(); i++){
                    JSONObject rowJson = rowsArray.getJSONObject(i);
                    JSONObject dimensionsJson =rowJson.getJSONObject("dimensions");
                    JSONObject metricsJson =rowJson.getJSONObject("metrics");
                    HotMaterialUploadVideoCost hotMaterialUploadVideoCost = new HotMaterialUploadVideoCost();
                    JSONObject materialIdJson = dimensionsJson.getJSONObject("material_id");
                    hotMaterialUploadVideoCost.setMaterialId(materialIdJson.getString("ValueStr"));
                    hotMaterialUploadVideoCost.setAdvertiserId(String.valueOf(advertiserId));
                    JSONObject statCostForRoi2Json = metricsJson.getJSONObject("stat_cost_for_roi2");
                    hotMaterialUploadVideoCost.setStatCost(statCostForRoi2Json.getBigDecimal("Value"));
                    JSONObject productConvertRateForRoi2Json = metricsJson.getJSONObject("total_prepay_and_pay_order_roi2");
                    hotMaterialUploadVideoCost.setRoi(new BigDecimal(productConvertRateForRoi2Json.getFloat("Value")));
                    JSONObject productCvrRateForRoi2Json = metricsJson.getJSONObject("total_cost_per_pay_order_for_roi2");
                    hotMaterialUploadVideoCost.setCost(new BigDecimal(productCvrRateForRoi2Json.getFloat("Value")));
                    reportDataList.add(hotMaterialUploadVideoCost);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getUploadProductUniPromotionReport(agentId,startTime,endTime,advertiserId,filterMap,reportDataList,page,retry);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取商品全域推广素材数据 返回失败！code:{},message:{}", code, message);
                retry++;
                if (retry > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用巨量千川获取商品全域推广素材数据 结果，次数：{}", retry);
                getUploadProductUniPromotionReport(agentId,startTime,endTime,advertiserId,filterMap,reportDataList,page,retry);
            }
        }  catch (Exception e) {
            log.error("调用巨量千川获取商品全域推广素材数据数据 异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }

    @Override
    public void getVideoDetail(String accessToken, Long advertiserId, List<String> videoIds, List<HotMaterialDeriveTaskVideo> list, int page, int retryCount) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");

        Map<String,Object> filterMap = new HashMap<>();

        filterMap.put("video_ids", videoIds);
        String url = baseConfig.oceanQianchuanGetVideoUrl + "?advertiser_id=" + advertiserId + "&filtering=" + JsonUtils.toJson(filterMap)+"&page="+page+"&page_size=20";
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
                    String videoId = videoDetailJson.getString("id");
                    for (HotMaterialDeriveTaskVideo taskVideo : list) {
                        if (videoId.equals(taskVideo.getVideoId())) {
                            taskVideo.setPosterUrl(videoDetailJson.getString("poster_url"));
                            taskVideo.setDuration(new BigDecimal(videoDetailJson.getFloat("duration")));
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
            log.error("巨量千川查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }


    @Override
    public void getVideoDetail(Long advertiserId,String advertiserName, List<Long> materialIds, List<HotMaterialUploadVideoCost> list,
                               Long corporateId,String acctType,String createBy,Long agentId, Long acctTypeId,int page, int retryCount) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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

        Map<String,Object> filterMap = new HashMap<>();
        filterMap.put("material_ids", materialIds);
        String url = baseConfig.oceanQianchuanGetVideoUrl + "?advertiser_id=" + advertiserId + "&filtering=" + JsonUtils.toJson(filterMap)+"&page="+page+"&page_size=20";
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
                    videoCost.setCorporateId(corporateId);
                    videoCost.setAcctType(acctType);
                    videoCost.setCreateBy(createBy);
                    videoCost.setAcctTypeId(acctTypeId);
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
                    getVideoDetail(advertiserId,advertiserName,materialIds,list,corporateId,acctType,createBy,agentId,acctTypeId,page, retryCount);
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
                getVideoDetail(advertiserId,advertiserName, materialIds,list,corporateId,acctType,createBy,agentId,acctTypeId,page, retryCount);
            }
        }catch (Exception e){
            log.error("巨量千川查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void getAdvMaterial(Long agentId, Long advertiserId, List<HotMaterialAdvertiserMaterial> materialAdvertisers, int page, int retryCount) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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
        String url = baseConfig.oceanQianchuanGetVideoUrl + "?advertiser_id=" + advertiserId +"&page="+page+"&page_size=20";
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
                log.error("查询千川视频素材失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取千川视频素材 结果，次数：{}", retryCount);
                getAdvMaterial(agentId, advertiserId, materialAdvertisers,page,retryCount);
            }
        }catch (Exception e){
            log.error("巨量千川查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }


    @Override
    public void getUniAwemeAuthorize(Long agentId, Long advertiserId,Map<String,Object> filterMap,List<Long> awemeIds, int page, int retryCount) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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
        String url = baseConfig.oceanQianchuanGetUniAwemeAuthorizeUrl + "?advertiser_id=" + advertiserId +"&filtering="+JsonUtils.toJson(filterMap)+"&page="+page+"&page_size=20";
        try{
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.optString("request_id");
            if (code == 0) {
                JSONObject dataJson =  resultJson.getJSONObject("data");
                JSONArray awemeArray =  dataJson.getJSONArray("aweme_id_list");
                for (int i = 0; i < awemeArray.length(); i++){
                    JSONObject jsonObject =  awemeArray.getJSONObject(i);
                    awemeIds.add(jsonObject.getLong("aweme_id"));
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getUniAwemeAuthorize(agentId,advertiserId,filterMap,awemeIds,page,retryCount);
                } else {
                    return;
                }
            }else{
                log.error("查询千川视频素材失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取千川视频素材 结果，次数：{}", retryCount);
                getUniAwemeAuthorize(agentId,advertiserId,filterMap,awemeIds,page,retryCount);
            }
        }catch (Exception e){
            log.error("巨量千川查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void getAdvMaterialDetail(Long agentId, Long advertiserId, List<Long> materialIds, List<HotMaterialAdvertiserCost> materialAdvertisers, int page, int retryCount) {
        List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*"), -1);
        String accessToken = null;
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
        String url = baseConfig.oceanQianchuanGetVideoUrl + "?advertiser_id=" + advertiserId +"&filtering="+JsonUtils.toJson(filterMap)+"&page="+page+"&page_size=20";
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
                    material.setDuration(new BigDecimal(jsonObject.getFloat("duration")));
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
                log.error("查询巨量千川视频素材失败,code:" + code + ",message:" + message + ",requestId:" + requestId);
                retryCount++;
                if (retryCount > 20) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取巨量千川视频素材 结果，次数：{}", retryCount);
                getAdvMaterialDetail(agentId, advertiserId, materialIds,materialAdvertisers,page,retryCount);
            }
        }catch (Exception e){
            log.error("巨量千川查询视频素材异常：{}", org.apache.commons.lang3.exception.ExceptionUtils.getThrowables(e));
        }
    }
}
