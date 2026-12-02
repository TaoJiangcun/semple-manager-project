package com.semple.manager.common.service.impl;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanQianchuanReportService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanQianchuanReportServiceImpl
 * @Description 巨量千川数据报表数据接口service
 * @Author aofaming
 * @Date 2024/3/14 15:11
 * @Version 1.0
 */
@Service
@Slf4j
public class OceanQianchuanReportServiceImpl implements OceanQianchuanReportService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;


    @Override
    public void getAdReport(Long advertiserId, String userId, String agentType, int page, List<Long> reportList) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }

        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        String startTime = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
        String endTime = DateUtils.dateToStr(new Date(),DateUtils.DATE_FORMAT);
        String[] fields = new String[]{"stat_cost","show_cnt"};
        Map<String, Object> filteringMap = new HashMap<>();
        filteringMap.put("marketing_goal","ALL");
        filteringMap.put("marketing_scene","ALL");
        try {
            //String d = JsonUtils.toJson(data);
            String url  = baseConfig.oceanQianchuanAdReportUrl+"?advertiser_id="
                    +advertiserId+"&fields="+ JsonUtils.toJson(fields)+"&start_date="+startTime+"&end_date="+endTime+"&page="+page+"&page_size=20"+"&filtering="+JsonUtils.toJson(filteringMap);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray listArray = dataJson.getJSONArray("list");
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                for(int i=0;i<listArray.length();i++){
                    JSONObject adJson = listArray.getJSONObject(i);
                    Long adId =  adJson.getLong("ad_id");
//                    Double statCost =  adJson.getDouble("stat_cost");
//                    Double showCnt =  adJson.getDouble("show_cnt");
//                    OceanQianchuanAdReportBean  reportBean = new OceanQianchuanAdReportBean();
//                    reportBean.setAdId(adId);
//                    reportBean.setAdvertiserId(advertiserId);
//                    reportBean.setStatCost(statCost);
//                    reportBean.setShowCnt(showCnt);
                    reportList.add(adId);
                }
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getAdReport(advertiserId, userId, agentType, page, reportList);
                } else {
                    return;
                }
            }else{
                log.error("调用巨量千川获取广告计划数据接口 失败， code:{},message:{}", code, message);
            }
        } catch (Exception e) {
            log.error("调用巨量千川获取广告计划数据接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}
