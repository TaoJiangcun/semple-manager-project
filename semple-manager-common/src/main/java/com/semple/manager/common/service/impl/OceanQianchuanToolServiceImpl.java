package com.semple.manager.common.service.impl;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.OceanLogBean;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanQianchuanToolService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.vo.req.DeleteAccountReqVo;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.utils.util.DateUtils;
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
import org.springframework.util.CollectionUtils;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanQianchuanToolServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/3/14 10:15
 * @Version 1.0
 */
@Service
@Slf4j
public class OceanQianchuanToolServiceImpl implements OceanQianchuanToolService {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;

    @Override
    public void logSearch(Long advertiserid, String userId, String agentType, int page, List<Long> objectIds, List<OceanLogBean> logList) {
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
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }

        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);

        String startTime = null;
        String endTime = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            String genType = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_GEN_TYPE);
            if (genType.equals(BaseConstant.ADLOG_GEN_TYPE_EVERYDAY)) {
                String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
                startTime = yesterDay.concat(" 00:00:00");
                endTime = yesterDay.concat(" 23:59:59");
                redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_START_TIME, startTime);
                redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_END_TIME, endTime);
            } else if (genType.equals(BaseConstant.ADLOG_GEN_TYPE_TIMEFRAME)) {
                startTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_START_TIME);
                endTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_END_TIME);
            }
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            String genType = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_GEN_TYPE);
            if (genType.equals(BaseConstant.ADLOG_GEN_TYPE_EVERYDAY)) {
                String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
                startTime = yesterDay.concat(" 00:00:00");
                endTime = yesterDay.concat(" 23:59:59");
                redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_START_TIME, startTime);
                redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_END_TIME, endTime);
            } else if (genType.equals(BaseConstant.ADLOG_GEN_TYPE_TIMEFRAME)) {
                startTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_START_TIME);
                endTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_END_TIME);
            }
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            String genType = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_GEN_TYPE);
            if (genType.equals(BaseConstant.ADLOG_GEN_TYPE_EVERYDAY)) {
                String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
                startTime = yesterDay.concat(" 00:00:00");
                endTime = yesterDay.concat(" 23:59:59");
                redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_START_TIME, startTime);
                redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_END_TIME, endTime);
            } else if (genType.equals(BaseConstant.ADLOG_GEN_TYPE_TIMEFRAME)) {
                startTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_START_TIME);
                endTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_END_TIME);
            }
        }
        try {
            String s = URLEncoder.encode(startTime, "UTF-8");
            String e = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanQianchuanLogQueryUrl + "?advertiser_id=" + advertiserid + "&object_id=" + JsonUtils.toJson(objectIds) + "&start_time=" + s + "&end_time=" + e
                    + "&page=" + page + "&page_size=20";
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.getString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray logJsonArray = dataJson.getJSONArray("logs");
                for (int i = 0; i < logJsonArray.length(); i++) {
                    JSONObject logJson = logJsonArray.getJSONObject(i);
                    OceanLogBean qianchuanLogBean = new OceanLogBean();
                    qianchuanLogBean.setObjectId(logJson.getLong("object_id")+"");
                    qianchuanLogBean.setObjectType(logJson.getString("object_type"));
                    if (!logJson.isNull("content_log")) {
                        JSONArray contentLogArray = logJson.getJSONArray("content_log");
                        List<String> contentLogList = new ArrayList<>();
                        for (int k = 0; k < contentLogArray.length(); k++) {
                            contentLogList.add(contentLogArray.getString(k));
                        }
                        qianchuanLogBean.setContentLog(contentLogList);
                    } else {
                        qianchuanLogBean.setContentLog(null);
                    }
                    qianchuanLogBean.setOperator(logJson.getString("operator"));
                    qianchuanLogBean.setOptIp(logJson.getString("opt_ip"));
                    qianchuanLogBean.setObjectName(logJson.getString("object_name"));
                    qianchuanLogBean.setCreateTime(logJson.getString("create_time"));
                    qianchuanLogBean.setContentTitle(logJson.getString("content_title"));
                    logList.add(qianchuanLogBean);
                }

                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");

                if (totalPage > page) {
                    page++;
                    logSearch(advertiserid, userId, agentType, page, objectIds, logList);
                } else {
                    return;
                }
            } else {
                log.error("巨量千川操作日志查询接口返回失败， code:{},message:{},requestId:{}", code, message, requestId);
            }
        } catch (Exception e) {
            log.error("调用巨量千川操作日志查询接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResultPage<String> getAdAccountList(GetAccountReqVo reqVo, String agentType) {
        Long pageNum = reqVo.getPageNum();
        Long pageSize = reqVo.getPageSize();


        String redisKey = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisKey = BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_ACCOUNT_LIST;
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisKey = BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_ACCOUNT_LIST;
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            redisKey = BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_ACCOUNT_LIST;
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
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisUtils.lpush(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_ACCOUNT_LIST, acctList);
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lpush(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_ACCOUNT_LIST, acctList);
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            redisUtils.lpush(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_ACCOUNT_LIST, acctList);
        }
    }

    @Override
    public void deleteAccount(DeleteAccountReqVo reqVo, String agentType) {
        if(CollectionUtils.isEmpty(reqVo.getList())){
            throw new OutServiceException(ExceptionEnum.PARAM_ERROR);
        }
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisUtils.lrem(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lrem(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            redisUtils.lrem(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        }
    }

    @Override
    public void setQueryLogTime(String startTime, String endTime, String type, String agentType) {
        if (StringUtils.isEmpty(type)) {
            throw new OutServiceException(ExceptionEnum.PARAM_ERROR);
        }
        if(type.equals(BaseConstant.ADLOG_GEN_TYPE_EVERYDAY)){
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            startTime = yesterDay.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");
        }
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_START_TIME, startTime);
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_END_TIME, endTime);
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_GEN_TYPE, type);
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_START_TIME, startTime);
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_END_TIME, endTime);
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_GEN_TYPE, type);
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_START_TIME, startTime);
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_END_TIME, endTime);
            redisUtils.set(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_GEN_TYPE, type);
        }
    }

    @Override
    public List<String> getQueryLogTime(String agentType) {
        List<String> queryTimeMap = new ArrayList<>();
        String startTime = null;
        String endTime = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            startTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_START_TIME);
            endTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_END_TIME);
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            startTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_START_TIME);
            endTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_END_TIME);
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            startTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_START_TIME);
            endTime = redisUtils.get(BaseConstant.OCEAN_QIANCHUAN_BOXIN_AD_LOG_END_TIME);
        }
        queryTimeMap.add(startTime);
        queryTimeMap.add(endTime);
        return queryTimeMap;
    }
}
