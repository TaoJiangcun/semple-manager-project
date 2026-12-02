package com.semple.manager.data.service.impl;


import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.service.OceanQianchuanAdPlanService;
import com.semple.manager.data.util.HttpClientUtils;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.out.vo.req.ScheduleTimeListReqVo;
import com.semple.manager.out.vo.req.SetPlanScheduleTimeReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.ResultPage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanQianchuanAdServiceImpl
 * @Description 巨量千川投放管理service
 * @Author aofaming
 * @Date 2024/3/15 10:34
 * @Version 1.0
 */
@Service
@Slf4j
public class OceanQianchuanAdPlanServiceImpl implements OceanQianchuanAdPlanService {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private DataConfig dataConfig;


    @Override
    public void getAdPlanList(Long advertiserId, String userId, Long agentId, int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap,int retry) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, userId);
        log.info("accessToken :{}",accessTokenKey);
        if(!redisUtils.exists(accessTokenKey)){
            throw new DataServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {
            //String d = JsonUtils.toJson(data);
            String url = dataConfig.oceanQianchuanAcctAdListUrl + "?advertiser_id="
                    + advertiserId + "&request_aweme_info=0" + "&page=" + page + "&page_size=200" + "&filtering=" + JsonUtils.toJson(filteringMap);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray = dataJson.getJSONArray("list");
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                for (int i = 0; i < listArray.length(); i++) {
                    JSONObject adJson = listArray.getJSONObject(i);
                    Long adId = adJson.getLong("ad_id");
                    Map<String,String> reportMap = new HashMap<>();
                    reportMap.put(adId+"","标准");
                    reportList.add(reportMap);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getAdPlanList(advertiserId, userId, agentId, page, reportList, filteringMap, retry);
                } else {
                    return;
                }
            }else if (code == 40000|| code == 40002){
                log.error("巨量千川获取账户下计划列表（不含创意）返回失败， code:{},message:{},advertiserId:{}", code, message,advertiserId);
                return;
            }else {
                log.error("巨量千川获取账户下计划列表（不含创意）返回失败， code:{},message:{}", code, message);
                retry++;
                if(retry >30){
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调用巨量千川获取账户下计划列表（不含创意）接口，次数：{}", retry);
                getAdPlanList(advertiserId, userId, agentId, page, reportList, filteringMap, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量千川获取账户下计划列表（不含创意）接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void updateScheduleTime(Long advertiserId, String userId, Long agentId, List<Long> adIds, String scheduleTime) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, userId);
        if(!redisUtils.exists(accessTokenKey)){
            throw new DataServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", advertiserId);
        data.put("ad_ids", adIds);
        data.put("schedule_time", scheduleTime);
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(dataConfig.oceanQianchuanUpdateScheduleTimeUrl, d, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.getString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray adIdsArray = dataJson.getJSONArray("ad_ids");
                JSONArray errorsArray = dataJson.getJSONArray("errors");
                log.info("更新巨量千川 广告投放时间段 失败的计划id 列表：{}", JsonUtils.toJson(errorsArray));
            } else {
                log.error("调用更新巨量千川 广告投放时间段接口返回失败 code:{},message:{},request_id:{}", code, message, requestId);
            }
        } catch (Exception e) {
            log.error("调用更新巨量千川 广告投放时间段接口异常：{}", ExceptionUtils.getThrowables(e));
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResultPage<String> getAdAccountList(GetAccountReqVo reqVo, String agentType) {
        Long pageNum = reqVo.getPageNum();
        Long pageSize = reqVo.getPageSize();


        String redisKey = null;
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisKey = DataConstants.OCEAN_QIANCHUAN_SEMPLE_ADPLAN_ACCOUNT_LIST;
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisKey = DataConstants.OCEAN_QIANCHUAN_YOUJIAZE_ADPLAN_ACCOUNT_LIST;
        }

        if (!StringUtils.isEmpty(reqVo.getAdvertiserId())) {
            List<String> acctList = redisUtils.lrange(redisKey, 0, -1);
            List<String> l = new ArrayList<String>();
            for (String acct : acctList) {
                if (acct.equals(reqVo.getAdvertiserId())) {
                    l.add(acct);
                    break;
                }
            }
            ResultPage resultPage = new ResultPage(l, pageNum, pageSize, 1L);
            return resultPage;
        } else {

            Long rows = redisUtils.llen(redisKey);
            Long tatalPage = rows % pageSize == 0 ? rows / pageSize : (rows / pageSize + 1);

            if (pageNum < 0) {
                pageNum = 1L;
            } else if (pageNum > tatalPage && tatalPage > 0) {
                pageNum = tatalPage;
            }
            Long first = (pageNum - 1) * pageSize;
            Long end = pageNum * pageSize - 1;
            if (pageNum == tatalPage) {
                end = -1L;
            }
            List<String> acctList = redisUtils.lrange(redisKey, first, end);
            ResultPage resultPage = new ResultPage(acctList, pageNum, pageSize, rows);
            return resultPage;
        }
    }

    @Override
    public void addAdAccount(List<String> acctList, String agentType) {
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisUtils.lpush(DataConstants.OCEAN_QIANCHUAN_SEMPLE_ADPLAN_ACCOUNT_LIST, acctList);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lpush(DataConstants.OCEAN_QIANCHUAN_YOUJIAZE_ADPLAN_ACCOUNT_LIST, acctList);
        }
    }

    @Override
    public void deleteAccount(String ad, String agentType) {
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisUtils.lrem(DataConstants.OCEAN_QIANCHUAN_SEMPLE_ADPLAN_ACCOUNT_LIST, ad);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lrem(DataConstants.OCEAN_QIANCHUAN_YOUJIAZE_ADPLAN_ACCOUNT_LIST, ad);
        }
    }

    @Override
    public void setScheduleTime(SetPlanScheduleTimeReqVo reqVo, String agentType) {
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisUtils.setObj(DataConstants.OCEAN_QIANCHUAN_SEMPLE_ADPLAN_SCHEDULE_TIME, reqVo);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.setObj(DataConstants.OCEAN_QIANCHUAN_YOUJIAZE_ADPLAN_SCHEDULE_TIME, reqVo);
        }
    }

    @Override
    public SetPlanScheduleTimeReqVo queryScheduleTime(String agentType) {
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            SetPlanScheduleTimeReqVo reqVo = (SetPlanScheduleTimeReqVo) redisUtils.getObj(DataConstants.OCEAN_QIANCHUAN_SEMPLE_ADPLAN_SCHEDULE_TIME);
            if (reqVo == null) {
                reqVo = new SetPlanScheduleTimeReqVo();
                List<ScheduleTimeListReqVo> list = new ArrayList<>(6);
                for (int i = 0; i < 7; i++) {
                    ScheduleTimeListReqVo timeListReqVo = new ScheduleTimeListReqVo();
                    timeListReqVo.setAfternoon(0L);
                    timeListReqVo.setForenoon(0L);
                    list.add(timeListReqVo);
                }
                reqVo.setList(list);
            }
            return reqVo;
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            SetPlanScheduleTimeReqVo reqVo = (SetPlanScheduleTimeReqVo) redisUtils.getObj(DataConstants.OCEAN_QIANCHUAN_YOUJIAZE_ADPLAN_SCHEDULE_TIME);
            if (reqVo == null) {
                reqVo = new SetPlanScheduleTimeReqVo();
                List<ScheduleTimeListReqVo> list = new ArrayList<>(7);
                for (int i = 0; i < 7; i++) {
                    ScheduleTimeListReqVo timeListReqVo = new ScheduleTimeListReqVo();
                    timeListReqVo.setAfternoon(0L);
                    timeListReqVo.setForenoon(0L);
                    list.add(timeListReqVo);
                }
                reqVo.setList(list);
            }
            return reqVo;
        }
        return null;
    }

    @Override
    public void getCampaignList(Long advertiserId, String userId, Long agentId, int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, userId);
        if(!redisUtils.exists(accessTokenKey)){
            throw new DataServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {
            String url = dataConfig.oceanQianchuanGetCampaignListUrl + "?advertiser_id="
                    + advertiserId +  "&page=" + page + "&page_size=1000" + "&filter=" + JsonUtils.toJson(filteringMap);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.getString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray = dataJson.getJSONArray("list");
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                for (int i = 0; i < listArray.length(); i++) {
                    JSONObject adJson = listArray.getJSONObject(i);
                    Long adId = adJson.getLong("id");
                    Map<String,String> reportMap = new HashMap<>();
                    reportMap.put(adId+"","标准");
                    reportList.add(reportMap);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getCampaignList(advertiserId, userId, agentId, page, reportList, filteringMap);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取账户下广告组列表接口 失败， code:{},message:{},requestId:{}", code, message, requestId);
            }
        } catch (Exception e) {
            log.error("调用巨量千川获取账户下 账户下广告组列表接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public void getCreativeList(Long advertiserId, String userId, Long agentId, String startDate,String endDate,int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, userId);
        if(!redisUtils.exists(accessTokenKey)){
            throw new DataServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);

        String[] fields = new String[]{"stat_cost"};
        try {
            String url = dataConfig.oceanQianchuanGetCreativeListUrl + "?advertiser_id="
                    + advertiserId + "&page=" + page + "&start_date="+startDate+"&end_date="+endDate+"&fields="+JsonUtils.toJson(fields)+"&page_size=20" + "&filtering=" + JsonUtils.toJson(filteringMap);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray = dataJson.getJSONArray("list");
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                for (int i = 0; i < listArray.length(); i++) {
                    JSONObject adJson = listArray.getJSONObject(i);
                    Long adId = adJson.getLong("creative_id");
                    Map<String,String> reportMap = new HashMap<>();
                    reportMap.put(""+adId,"标准");
                    reportList.add(reportMap);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getCreativeList(advertiserId, userId, agentId,startDate,endDate, page, reportList, filteringMap);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量千川获取账户下创意列表 失败， code:{},message:{},requestId:{}", code, message);
            }
        } catch (Exception e) {
            log.error("调用巨量千川获取账户下创意列表 接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }


    @Override
    public void getUniPromotionList(Long advertiserId, String userId, Long agentId,String startTime,String endTime,String marketingGoal, int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap,int retry) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, userId);
        if(!redisUtils.exists(accessTokenKey)){
            throw new DataServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        String[] fields = new String[]{"stat_cost"};
        try {
            String s = URLEncoder.encode(startTime, "UTF-8");
            String e = URLEncoder.encode(endTime, "UTF-8");
            String url = dataConfig.oceanQianchuanGetUniPromotionListUrl + "?advertiser_id="
                    + advertiserId + "&page=" + page + "&start_time="+s+"&end_time="+e+"&marketing_goal="+marketingGoal+"&fields="+JsonUtils.toJson(fields)+"&page_size=100" + "&filtering=" + JsonUtils.toJson(filteringMap);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray adlistArray = dataJson.getJSONArray("ad_list");
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                for (int i = 0; i < adlistArray.length(); i++){
                    JSONObject adJson = adlistArray.getJSONObject(i);
                    JSONObject adInfoJson = adJson.getJSONObject("ad_info");
                    Long id = adInfoJson.getLong("id");
                    Map<String,String> reportMap = new HashMap<>();
                    reportMap.put(""+id,"全域");
                    reportList.add(reportMap);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getUniPromotionList(advertiserId, userId, agentId,startTime,endTime,marketingGoal, page, reportList, filteringMap, retry);
                } else {
                    return;
                }
            }else if (code == 40000|| code == 40002){
                log.error("巨量千川获取全域推广列表 接口 返回失败， code:{},message:{}", code, message);
                return;
            }else{
                log.error("巨量千川获取全域推广列表 接口 返回失败， code:{},message:{}", code, message);
                retry++;
                if(retry >50){
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调巨量千川获取全域推广列表 接口 ，次数：{}", retry);
                getUniPromotionList(advertiserId, userId, agentId,startTime,endTime,marketingGoal, page, reportList, filteringMap, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量千川获取全域推广列表 接口 异常：{}", ExceptionUtils.getThrowables(e));
        }

    }
}
