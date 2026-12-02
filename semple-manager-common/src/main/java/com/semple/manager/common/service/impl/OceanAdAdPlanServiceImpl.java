package com.semple.manager.common.service.impl;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanAdAdPlanService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.out.vo.req.ScheduleTimeListReqVo;
import com.semple.manager.out.vo.req.SetPlanScheduleTimeReqVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.ResultPage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanAdPlanServiceImpl
 * @Description 千川ad
 * @Author aofaming
 * @Date 2024/3/18 10:12
 * @Version 1.0
 */
@Service
@Slf4j
public class OceanAdAdPlanServiceImpl implements OceanAdAdPlanService {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;

    @Override
    public void getAdPlanList(Long advertiserId, String userId, String agentType, int page, List<Long> reportList) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> filteringMap = new HashMap<>();
        filteringMap.put("status", "ALL");
        try {
            String url = baseConfig.oceanAdAdPlanUrl + "?advertiser_id="
                    + advertiserId + "&page=" + page + "&page_size=20"+"&filtering=" + JsonUtils.toJson(filteringMap)+"&fields=[\"promotion_id\"]";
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
                    Long adId = adJson.getLong("promotion_id");
                    reportList.add(adId);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getAdPlanList(advertiserId, userId, agentType, page, reportList);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量广告获取广告计划接口失败， code:{},message:{},requestId:{}", code, message, requestId);
            }
        } catch (Exception e) {
            log.error("调用巨量广告获取广告计划接口异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public void getPromotionList(Long advertiserId, String userId, String agentType, int page, List<Long> reportList) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }else if (agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> filteringMap = new HashMap<>();
        filteringMap.put("status", "ALL");
        try {
            String url = baseConfig.oceanAdPromotionListUrl + "?advertiser_id="
                    + advertiserId + "&page=" + page + "&page_size=20"+"&filtering=" + JsonUtils.toJson(filteringMap)+"&fields=[\"promotion_id\"]";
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
                    Long adId = adJson.getLong("promotion_id");
                    reportList.add(adId);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getAdPlanList(advertiserId, userId, agentType, page, reportList);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量广告获取广告列表接口失败， code:{},message:{},requestId:{}", code, message, requestId);
            }
        } catch (Exception e) {
            log.error("调用巨量广告获取广告列表接口异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public void getProjectList(Long advertiserId, String userId, String agentType, int page, List<Long> reportList) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }else if (agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> filteringMap = new HashMap<>();
        filteringMap.put("status", "PROJECT_STATUS_ALL");
        try {
            String url = baseConfig.oceanAdProjectListUrl + "?advertiser_id="
                    + advertiserId + "&page=" + page + "&page_size=20"+"&filtering=" + JsonUtils.toJson(filteringMap)+"&fields=[\"project_id\"]";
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
                    Long adId = adJson.getLong("project_id");
                    reportList.add(adId);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getAdPlanList(advertiserId, userId, agentType, page, reportList);
                } else {
                    return;
                }
            } else {
                log.error("调用巨量广告获取项目列表接口失败， code:{},message:{},requestId:{}", code, message, requestId);
            }
        } catch (Exception e) {
            log.error("调用巨量广告获取项目列表接口异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public void batchUpdateScheduleTime(Long advertiserId,String userId, String agentType, List<Map<String,Object>> promotionList) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String,Object> data = new HashMap<>();
        data.put("advertiser_id",advertiserId);
        data.put("data",promotionList);
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanAdBatchUpdateScheduleTimeUrl,d,header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.getString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray promotionIds =dataJson.getJSONArray("promotion_ids");
                JSONArray errors =dataJson.getJSONArray("errors");
                log.info("执行错误的计划列表：{}",JsonUtils.toJson(errors));
            }else{
                log.error("批量更新巨量广告 广告投放时间段失败，code:{},message:{},requestId:{}",code,message,requestId);
            }
        } catch (Exception e) {
            log.error("调用批量更新巨量广告 广告投放时间段接口异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResultPage<String> getAdAccountList(GetAccountReqVo reqVo,String agentType) {
        Long pageNum = reqVo.getPageNum();
        Long pageSize = reqVo.getPageSize();


        String redisKey =null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisKey = BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_ACCOUNT_LIST;
        }  else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisKey = BaseConstant.OCEAN_AD_YOUJIAZE_ADPLAN_ACCOUNT_LIST;
        }

        if(!StringUtils.isEmpty(reqVo.getAdvertiserId())){
            List<String> acctList = redisUtils.lrange(redisKey,0,-1);
            List<String> l = new ArrayList<String>();
            for(String acct:acctList){
                if(acct.equals(reqVo.getAdvertiserId())){
                    l.add(acct);
                    break;
                }
            }
            ResultPage resultPage = new ResultPage(l,pageNum,pageSize,1L);
            return resultPage;
        }else {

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
            ResultPage resultPage = new ResultPage(acctList,pageNum,pageSize,rows);
            return resultPage;
        }
    }

    @Override
    public void addAdAccount(List<String> acctList,String  agentType) {
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisUtils.lpush(BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_ACCOUNT_LIST,acctList);
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lpush(BaseConstant.OCEAN_AD_YOUJIAZE_ADPLAN_ACCOUNT_LIST,acctList);
        }

    }

    @Override
    public void deleteAccount(String ad, String agentType) {
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisUtils.lrem(BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_ACCOUNT_LIST,ad);
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lrem(BaseConstant.OCEAN_AD_YOUJIAZE_ADPLAN_ACCOUNT_LIST,ad);
        }
    }

    @Override
    public void setScheduleTime(SetPlanScheduleTimeReqVo reqVo, String agentType) {
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisUtils.setObj(BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_SCHEDULE_TIME,reqVo);
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.setObj(BaseConstant.OCEAN_AD_YOUJIAZE_ADPLAN_SCHEDULE_TIME,reqVo);
        }
    }

    @Override
    public SetPlanScheduleTimeReqVo queryScheduleTime(String agentType) {
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            SetPlanScheduleTimeReqVo reqVo = (SetPlanScheduleTimeReqVo) redisUtils.getObj(BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_SCHEDULE_TIME);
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
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            SetPlanScheduleTimeReqVo reqVo = (SetPlanScheduleTimeReqVo) redisUtils.getObj(BaseConstant.OCEAN_AD_YOUJIAZE_ADPLAN_SCHEDULE_TIME);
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
}
