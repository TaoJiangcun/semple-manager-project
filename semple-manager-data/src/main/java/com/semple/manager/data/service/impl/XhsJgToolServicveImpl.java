package com.semple.manager.data.service.impl;

import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.PlanOptLog;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.AdLogMonitorLogCountBean;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.entity.OptLogCountBean;
import com.semple.manager.data.entity.XhsAdLogMonitorLogCountBean;
import com.semple.manager.data.entity.XhsLogBean;
import com.semple.manager.data.entity.XhsOptLogCountBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.OneStopAuthAcctMapper;
import com.semple.manager.data.service.XhsJgPlanService;
import com.semple.manager.data.service.XhsJgToolService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.vo.req.DeleteAccountReqVo;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class XhsJgToolServicveImpl implements XhsJgToolService {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private DataConfig baseConfig;


    @Autowired
    private XhsJgPlanService xhsJgPlanService;

    @Override
    public void getHistoryList(Long advertiserid, Long appId, String agentType, int page, String startTime, String endTime, XhsOptLogCountBean optCountBean) {
        String accessToken = null;
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            accessToken = redisUtils.get(key);
        } else {
            xhsJgPlanService.refreshToken(appId);
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("advertiser_id", advertiserid);
            params.put("start_time", startTime);
            params.put("end_time", endTime);
            params.put("opt_type", -1);
            params.put("level", -1);
            params.put("page", page);
            params.put("page_size", 30);
            String result = HttpClientUtils.doPost(baseConfig.xhsGetHistoryListUrl, JsonUtils.toJson(params), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("msg");
//            String requestId = resultJson.getString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray logJsonArray = dataJson.getJSONArray("history_list");
                for (int i = 0; i < logJsonArray.length(); i++) {
                    JSONObject logJson = logJsonArray.getJSONObject(i);
                    String optIp = logJson.getString("opt_ip");
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE) && StringUtils.isNotBlank(optIp) && optIp.equals("59.172.94.194")) {
                        optCountBean.setSysOptCount(optCountBean.getSysOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE) && (StringUtils.isBlank(optIp) || (StringUtils.isNotBlank(optIp) && !optIp.equals("59.172.94.194")))) {
                        optCountBean.setCustOptCount(optCountBean.getCustOptCount() + 1);
                    }
                }
                int totalPage = dataJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getHistoryList(advertiserid, appId, agentType, page, startTime, endTime, optCountBean);
                } else {
                    return;
                }
            }else if(code == 410026){
                log.error("小红书历史操作记录接口返回失败， code:{},message:{}", code, message);
                return;
            } else {
                log.error("小红书历史操作记录接口返回失败， code:{},message:{},requestId:{}", code, message);
            }
        } catch (Exception e) {
            log.error("调用小红书历史操作记录接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }


    @Override
    public void getHistoryList(Long advertiserid, Long appId, String agentType, int page, String startTime, String endTime, List<PlanOptLog> planOptLogs,int retry) {
        String accessToken = null;
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            accessToken = redisUtils.get(key);
        } else {
            xhsJgPlanService.refreshToken(appId);
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("advertiser_id", advertiserid);
            params.put("start_time", startTime);
            params.put("end_time", endTime);
            params.put("opt_type", -1);
            params.put("level", -1);
            params.put("page", page);
            params.put("page_size", 30);
            String result = HttpClientUtils.doPost(baseConfig.xhsGetHistoryListUrl, JsonUtils.toJson(params), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("msg");
//            String requestId = resultJson.getString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray logJsonArray = dataJson.getJSONArray("history_list");
                for (int i = 0; i < logJsonArray.length(); i++) {
                    JSONObject logJson = logJsonArray.getJSONObject(i);
                    String optIp = logJson.getString("opt_ip");
                    PlanOptLog planOptLog = new PlanOptLog();
                    planOptLog.setOptIp(logJson.getString("opt_ip"));
                    planOptLog.setOperator(logJson.getString("opt_account_name"));
                    planOptLog.setObjectId(logJson.getString("opt_object_id"));
                    String objectName = logJson.getString("opt_object");
                    objectName = objectName.replaceAll("[^\\u0000-\\uFFFF]", "");
                    planOptLog.setObjectName(objectName);
                    planOptLog.setObjectType(logJson.getString("opt_level_name"));
                    planOptLog.setContentTitle(logJson.getString("opt_type_name"));
                    planOptLog.setOptTime(logJson.getString("opt_time"));
                    planOptLog.setAdvId(advertiserid + "");
                    Map<String, String> contentLogMap = new HashMap<>();

                    String oldValue =logJson.getString("old_value");
                    oldValue = oldValue.replaceAll("[^\\u0000-\\uFFFF]", "");
                    String newValue =logJson.getString("new_value");
                    newValue = newValue.replaceAll("[^\\u0000-\\uFFFF]", "");
                    contentLogMap.put("操作前", oldValue);
                    contentLogMap.put("操作后", newValue);
                    planOptLog.setContentLog(JsonUtils.toJson(contentLogMap));
                    planOptLogs.add(planOptLog);

                }
                int totalPage = dataJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getHistoryList(advertiserid, appId, agentType, page, startTime, endTime,planOptLogs, retry);
                } else {
                    return;
                }
            }else if(code == 410026){
                log.error("小红书历史操作记录接口返回失败， code:{},message:{}", code, message);
                return;
            } else {
                log.error("小红书历史操作记录接口返回失败， code:{},message:{}", code, message);
                retry++;
                if (retry > 10) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新小红书历史操作记录接口 查询接口，次数：{}", retry);
                getHistoryList(advertiserid, appId, agentType, page, startTime, endTime,planOptLogs, retry);
            }
        } catch (Exception e) {
            log.error("调用小红书历史操作记录接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void getHistoryCount(Long advertiserid, Long appId, String agentType, int page, String startTime, String endTime,
                                XhsAdLogMonitorLogCountBean bean, List<String> agentIp, String countType,
                                Map<String, Integer> errorIpCount,Map<String,Integer> accountCount,String redisKey, int retry,List<String> oneStopAuthAccts) {
        String accessToken = null;
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            accessToken = redisUtils.get(key);
        } else {
            xhsJgPlanService.refreshToken(appId);
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("advertiser_id", advertiserid);
            params.put("start_time", startTime);
            params.put("end_time", endTime);
            params.put("opt_type", -1);
            params.put("level", -1);
            params.put("page", page);
            params.put("page_size", 30);
            String result = HttpClientUtils.doPost(baseConfig.xhsGetHistoryListUrl, JsonUtils.toJson(params), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("msg");
//            String requestId = resultJson.getString("request_id");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray logJsonArray = dataJson.getJSONArray("history_list");
                for (int i = 0; i < logJsonArray.length(); i++) {
                    JSONObject logJson = logJsonArray.getJSONObject(i);
                    String optIp = logJson.getString("opt_ip");
                    String operator = logJson.getString("opt_account_name");
                    if(!logJson.getString("opt_type_name").equals("附身登录")&&!logJson.getString("opt_type_name").equals("登录")
                            &&!logJson.getString("opt_type_name").equals("报表下载")) {
                        if (countType.equals("yesterday")) {
                            if (StringUtils.isNotEmpty(optIp) && agentIp.contains(optIp)) {
                                bean.setYesterdaySysIpCount(bean.getYesterdaySysIpCount() + 1);
                            } else {
                                bean.setYesterdayCustIpCount(bean.getYesterdayCustIpCount() + 1);
                                if (StringUtils.isNotEmpty(optIp)) {
                                    if (errorIpCount.containsKey(optIp)) {
                                        errorIpCount.put(optIp, errorIpCount.get(optIp) + 1);
                                    } else {
                                        errorIpCount.put(optIp, 1);
                                    }
                                }
                            }
                            if (StringUtils.isNotEmpty(operator)) {
                                if (accountCount.containsKey(operator)) {
                                    accountCount.put(operator, accountCount.get(operator) + 1);
                                } else {
                                    accountCount.put(operator, 1);
                                }
                            }
                            if (oneStopAuthAccts.contains(operator)) {
                                bean.setYesterdayOurCompanyCount(bean.getYesterdayOurCompanyCount() + 1);
                            } else {
                                bean.setYesterdayNotOurCompanyCount(bean.getYesterdayNotOurCompanyCount() + 1);
                            }
                        } else if (countType.equals("month")) {
                            if (StringUtils.isNotEmpty(optIp) && agentIp.contains(optIp)) {
                                bean.setMonthSysIpCount(bean.getMonthSysIpCount() + 1);
                            } else {
                                bean.setMonthCustIpCount(bean.getMonthCustIpCount() + 1);
                            }
                            if (oneStopAuthAccts.contains(operator)) {
                                bean.setMonthOurCompanyCount(bean.getMonthOurCompanyCount() + 1);
                            } else {
                                bean.setMonthNotOurCompanyCount(bean.getMonthNotOurCompanyCount() + 1);
                            }
                        }
                    }

                    if (redisKey != null) {
                        PlanOptLog planOptLog = new PlanOptLog();
                        planOptLog.setOptIp(logJson.getString("opt_ip"));
                        planOptLog.setOperator(logJson.getString("opt_account_name"));
                        planOptLog.setObjectId(logJson.getString("opt_object_id"));
                        String objectName = logJson.getString("opt_object");
                        objectName = objectName.replaceAll("[^\\u0000-\\uFFFF]", "");
                        planOptLog.setObjectName(objectName);
                        planOptLog.setObjectType(logJson.getString("opt_level_name"));
                        planOptLog.setContentTitle(logJson.getString("opt_type_name"));
                        planOptLog.setOptTime(logJson.getString("opt_time"));
                        planOptLog.setAdvId(advertiserid + "");
                        Map<String, String> contentLogMap = new HashMap<>();
                        String oldValue =logJson.getString("old_value");
                        oldValue = oldValue.replaceAll("[^\\u0000-\\uFFFF]", "");
                        String newValue =logJson.getString("new_value");
                        newValue = newValue.replaceAll("[^\\u0000-\\uFFFF]", "");
                        contentLogMap.put("操作前", oldValue);
                        contentLogMap.put("操作后", newValue);
                        planOptLog.setContentLog(JsonUtils.toJson(contentLogMap));
                        if(redisUtils.exists(redisKey)){
                            List<PlanOptLog> planOptLogs = (List<PlanOptLog>)redisUtils.getObj(redisKey);
                            planOptLogs.add(planOptLog);
                            redisUtils.setObj(redisKey, planOptLogs);
                        }else{
                            List<PlanOptLog> planOptLogs = new ArrayList<>();
                            planOptLogs.add(planOptLog);
                            redisUtils.setObj(redisKey, planOptLogs);
                        }
                    }
                }
                int totalPage = dataJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getHistoryCount(advertiserid, appId, agentType, page, startTime, endTime, bean, agentIp, countType, errorIpCount,accountCount,redisKey, retry,oneStopAuthAccts);
                } else {
                    return;
                }
            }else if(code == 410026){
                log.error("小红书历史操作记录接口返回失败， code:{},message:{}", code, message);
                return;
            } else {
                log.error("小红书历史操作记录接口返回失败， code:{},message:{},requestId:{}", code, message);
                retry++;
                if (retry > 10) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新小红书历史操作记录接口 查询接口，次数：{}", retry);
                getHistoryCount(advertiserid, appId, agentType, page, startTime, endTime, bean, agentIp, countType, errorIpCount,accountCount,redisKey, retry,oneStopAuthAccts);
            }
        } catch (Exception e) {
            log.error("调用小红书历史操作记录接口 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public ResultPage<String> getAdAccountList(GetAccountReqVo reqVo, String agentType) {
        Long pageNum = reqVo.getPageNum();
        Long pageSize = reqVo.getPageSize();
        String redisKey = null;
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisKey = DataConstants.XHS_JG_LOG_ACCOUNT_LIST;
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
//            redisKey = DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_ACCOUNT_LIST;
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
//            redisKey = DataConstants.OCEAN_AD_BOXIN_AD_LOG_ACCOUNT_LIST;
        }
        try {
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
        } catch (Exception e) {
            log.error("获取账户异常，异常信息：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    public void addAdAccount(String acct, String agentType) {
        List<String> acctList = Arrays.asList(acct.split("\n"));
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisUtils.lpush(DataConstants.XHS_JG_LOG_ACCOUNT_LIST, acctList);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
//            redisUtils.lpush(DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_ACCOUNT_LIST, acctList);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
//            redisUtils.lpush(DataConstants.OCEAN_AD_BOXIN_AD_LOG_ACCOUNT_LIST, acctList);
        }
    }

    @Override
    public void deleteAccount(DeleteAccountReqVo reqVo, String agentType) {
        if (CollectionUtils.isEmpty(reqVo.getList())) {
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR);
        }
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisUtils.lrem(DataConstants.XHS_JG_LOG_ACCOUNT_LIST, reqVo.getList());
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
//            redisUtils.lrem(DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
//            redisUtils.lrem(DataConstants.OCEAN_AD_BOXIN_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        }
    }
}
