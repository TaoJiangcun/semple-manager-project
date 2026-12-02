package com.semple.manager.data.service.impl;

import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.PlanOptLog;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.AdLogMonitorCountBean;
import com.semple.manager.data.entity.AdLogMonitorLogCountBean;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.entity.OptLogCountBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.service.OceanAdToolService;
import com.semple.manager.data.service.OceanBendituiToolService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.vo.req.DeleteAccountReqVo;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanAdToolServiceImpl
 * @Description 巨量广告工具操作service
 * @Author aofaming
 * @Date 2024/3/18 10:42
 * @Version 1.0
 */
@Service
@Slf4j
public class OceanBendituiToolServiceImpl implements OceanBendituiToolService {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private DataConfig baseConfig;

    @Override
    public void logSearch(Long advertiserid, String userId, Long agentId, String agentType, int page, String startTime, String endTime, OptLogCountBean optLogCountBean, int retry) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, userId);
        if (!redisUtils.exists(accessTokenKey)) {
            throw new DataServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {

            String s = URLEncoder.encode(startTime, "UTF-8");
            String e = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanAdLogQueryUrl + "?advertiser_id=" + advertiserid + "&start_time=" + s + "&end_time=" + e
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
                    String optIp = logJson.getString("opt_ip");
                    String operator = logJson.getString("operator");
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE) && StringUtils.isNotBlank(optIp) && optIp.equals("59.172.94.19*")) {
                        optLogCountBean.setSysOptCount(optLogCountBean.getSysOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE) && (StringUtils.isBlank(optIp) || StringUtils.isNotBlank(optIp) && !optIp.equals("59.172.94.19*") && !operator.equals("系统"))) {
                        optLogCountBean.setCustOptCount(optLogCountBean.getCustOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE) && StringUtils.isNotBlank(optIp) && optIp.equals("59.173.218.12*")) {
                        optLogCountBean.setSysOptCount(optLogCountBean.getSysOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE) && (StringUtils.isBlank(optIp) || StringUtils.isNotBlank(optIp) && !optIp.equals("59.173.218.12*") && !operator.equals("系统"))) {
                        optLogCountBean.setCustOptCount(optLogCountBean.getCustOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN) && StringUtils.isNotBlank(operator) && (operator.equals("用户3855781791943") || operator.equals("用户5572733744557") || operator.equals("用户1850170801663"))) {
                        optLogCountBean.setSysOptCount(optLogCountBean.getSysOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN) && (StringUtils.isBlank(operator) || (StringUtils.isNotBlank(operator) && !operator.equals("用户3855781791943") && !operator.equals("用户5572733744557") && !operator.equals("用户1850170801663") && !operator.equals("系统")))) {
                        optLogCountBean.setCustOptCount(optLogCountBean.getCustOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU) && StringUtils.isNotBlank(optIp) && StringUtils.isNotBlank(optIp) && optIp.equals("59.173.218.12*")) {
                        optLogCountBean.setSysOptCount(optLogCountBean.getSysOptCount() + 1);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU) && (StringUtils.isBlank(optIp) || StringUtils.isNotBlank(optIp) && !optIp.equals("59.173.218.12*") && !operator.equals("系统"))) {
                        optLogCountBean.setCustOptCount(optLogCountBean.getCustOptCount() + 1);
                    }
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    logSearch(advertiserid, userId, agentId, agentType, page, startTime, endTime, optLogCountBean, retry);
                } else {
                    return;
                }
            }else if (code == 40000||code == 40002){
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},advertiserid:{}", code, message, advertiserid);
                return;
            } else {
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},requestId:{}", code, message, requestId);
                retry++;
                if (retry > 30) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调巨量本地推操作日志查询 接口 ，次数：{}", retry);
                logSearch(advertiserid, userId, agentId, agentType, page, startTime, endTime, optLogCountBean, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量本地推操作日志查询接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public void logSearch(Long advertiserid, String userId, Long agentId, String agentType, int page, String startTime, String endTime, List<PlanOptLog> planOptLogs, int retry) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, userId);
        if (!redisUtils.exists(accessTokenKey)) {
            throw new DataServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {

            String s = URLEncoder.encode(startTime, "UTF-8");
            String e = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanAdLogQueryUrl + "?advertiser_id=" + advertiserid + "&start_time=" + s + "&end_time=" + e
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
                    PlanOptLog planOptLog = new PlanOptLog();
                    planOptLog.setOptIp(logJson.getString("opt_ip"));
                    planOptLog.setOperator(logJson.getString("operator"));
                    planOptLog.setObjectId(logJson.getLong("object_id")+"");
                    String objectName = logJson.getString("object_name");
                    objectName = objectName.replaceAll("[^\\u0000-\\uFFFF]", "");
                    planOptLog.setObjectName(objectName);
                    planOptLog.setObjectType(logJson.getString("object_type"));
                    planOptLog.setContentTitle(logJson.getString("content_title"));
                    planOptLog.setOptTime(logJson.getString("create_time"));
                    planOptLog.setAdvId(advertiserid + "");
                    if (!logJson.isNull("content_log")) {
                        JSONArray contentLogArray = logJson.getJSONArray("content_log");
                        List<String> contentLogList = new ArrayList<>();
                        for (int k = 0; k < contentLogArray.length(); k++) {
                            String contentLog = contentLogArray.getString(k);
                            contentLog = contentLog.replaceAll("[^\\u0000-\\uFFFF]", "");
                            contentLogList.add(contentLog);
                        }
                        planOptLog.setContentLog(JsonUtils.toJson(contentLogList));
                    } else {
                        planOptLog.setContentLog(null);
                    }
                    planOptLogs.add(planOptLog);
                }
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    logSearch(advertiserid, userId, agentId, agentType, page, startTime, endTime, planOptLogs, retry);
                } else {
                    return;
                }
            }else if (code == 40000||code == 40002){
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},advertiserid:{}", code, message, advertiserid);
                return;
            } else {
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},requestId:{}", code, message, requestId);
                retry++;
                if (retry > 30) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调巨量本地推操作日志查询 接口 ，次数：{}", retry);
                logSearch(advertiserid, userId, agentId, agentType, page, startTime, endTime, planOptLogs, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量本地推操作日志查询接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public void logSearchCount(Long advertiserid, String userId, Long agentId, String agentType, int page, String startTime, String endTime, AdLogMonitorLogCountBean bean, List<String> agentIp, Map<String, Integer> errorIpCount, String countType, String redisKey, int retry) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, userId);
        if (!redisUtils.exists(accessTokenKey)) {
            throw new DataServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {
            String s = URLEncoder.encode(startTime, "UTF-8");
            String e = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanAdLogQueryUrl + "?advertiser_id=" + advertiserid + "&start_time=" + s + "&end_time=" + e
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
                    String optIp =logJson.getString("opt_ip");
                    String operator = logJson.getString("operator");
                    if(countType.equals("yesterday")) {
                        if (StringUtils.isNotEmpty(optIp) && agentIp.contains(optIp)&&!agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                            bean.setYesterdaySysIpCount(bean.getYesterdaySysIpCount() + 1);
                        }else if(((StringUtils.isNotEmpty(optIp)&&agentIp.contains(optIp))||(operator.equals("595625-丽娟-代理操作")||operator.equals("688531-何晓君-代理操作")||
                                operator.equals("748105-罗文秀-代理操作")||operator.equals("748107-张海宇-代理操作")||operator.equals("748104-孙华清-代理操作")||
                                operator.equals("748106-刘星辰-代理操作")||operator.equals("817033-张家乐-代理操作")||operator.equals("817034-赵志雄-代理操作")||
                                operator.equals("810660-李浩洋-代理操作")||operator.equals("817035-李文杰-代理操作"))) && agentType.equals(DataConstants.AGENT_TYPE_BOXIN)){
                            bean.setYesterdaySysIpCount(bean.getYesterdaySysIpCount() + 1);
                        } else {
                            bean.setYesterdayCustIpCount(bean.getYesterdayCustIpCount() + 1);
                            if(StringUtils.isNotEmpty(optIp)) {
                                if (errorIpCount.containsKey(optIp)) {
                                    errorIpCount.put(optIp, errorIpCount.get(optIp) + 1);
                                } else {
                                    errorIpCount.put(optIp, 1);
                                }
                            }
                        }
                    }else if (countType.equals("month")){
                        if (StringUtils.isNotEmpty(optIp) && agentIp.contains(optIp)&&!agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                            bean.setMonthSysIpCount(bean.getMonthSysIpCount() + 1);
                        }else if (((StringUtils.isNotEmpty(optIp)&&agentIp.contains(optIp))||(operator.equals("595625-丽娟-代理操作")||operator.equals("688531-何晓君-代理操作")||
                                operator.equals("748105-罗文秀-代理操作")||operator.equals("748107-张海宇-代理操作")||operator.equals("748104-孙华清-代理操作")||
                                operator.equals("748106-刘星辰-代理操作")||operator.equals("817033-张家乐-代理操作")||operator.equals("817034-赵志雄-代理操作")||
                                operator.equals("810660-李浩洋-代理操作")||operator.equals("817035-李文杰-代理操作"))) && agentType.equals(DataConstants.AGENT_TYPE_BOXIN)){
                            bean.setMonthSysIpCount(bean.getMonthSysIpCount() + 1);
                        }else {
                            bean.setMonthCustIpCount(bean.getMonthCustIpCount() + 1);
                        }
                    }
                    if (redisKey!=null) {
                        PlanOptLog planOptLog = new PlanOptLog();
                        planOptLog.setOptIp(logJson.getString("opt_ip"));
                        planOptLog.setOperator(logJson.getString("operator"));
                        planOptLog.setObjectId(logJson.getLong("object_id")+"");
                        String objectName = logJson.getString("object_name");
                        objectName = objectName.replaceAll("[^\\u0000-\\uFFFF]", "");
                        planOptLog.setObjectName(objectName);
                        planOptLog.setObjectType(logJson.getString("object_type"));
                        planOptLog.setContentTitle(logJson.getString("content_title"));
                        planOptLog.setOptTime(logJson.getString("create_time"));
                        planOptLog.setAdvId(advertiserid + "");
                        if (!logJson.isNull("content_log")) {
                            JSONArray contentLogArray = logJson.getJSONArray("content_log");
                            List<String> contentLogList = new ArrayList<>();
                            for (int k = 0; k < contentLogArray.length(); k++) {
                                String contentLog = contentLogArray.getString(k);
                                contentLog = contentLog.replaceAll("[^\\u0000-\\uFFFF]", "");
                                contentLogList.add(contentLog);
                            }
                            planOptLog.setContentLog(JsonUtils.toJson(contentLogList));
                        } else {
                            planOptLog.setContentLog(null);
                        }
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
                JSONObject pageJson = dataJson.getJSONObject("page_info");
                int totalPage = pageJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    logSearchCount(advertiserid, userId, agentId, agentType, page, startTime, endTime,bean, agentIp, errorIpCount, countType, redisKey, retry);
                } else {
                    return;
                }
            }else if (code == 40000||code == 40002){
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},advertiserid:{}", code, message, advertiserid);
                return;
            } else {
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},requestId:{}", code, message, requestId);
                retry++;
                if (retry > 30) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调巨量本地推操作日志查询 接口 ，次数：{}", retry);
                logSearchCount(advertiserid, userId, agentId, agentType, page, startTime, endTime,bean, agentIp, errorIpCount, countType, redisKey, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量本地推操作日志查询接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public void logSearch(Long advertiserid, String userId, Long agentId, String agentType, int page, List<Long> objectIds, List<OceanLogBean> logList, String startTime, String endTime, int retry) {
        String accessToken = null;
        String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, userId);
        if (!redisUtils.exists(accessTokenKey)) {
            throw new DataServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
        }
        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {

            String s = URLEncoder.encode(startTime, "UTF-8");
            String e = URLEncoder.encode(endTime, "UTF-8");
            String url = baseConfig.oceanAdLogQueryUrl + "?advertiser_id=" + advertiserid + "&start_time=" + s + "&end_time=" + e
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
                    logSearch(advertiserid, userId, agentId, agentType, page, objectIds, logList, startTime, endTime, retry);
                } else {
                    return;
                }
            }else if (code == 40000||code == 40002){
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},advertiserid:{}", code, message, advertiserid);
                return;
            } else {
                log.error("巨量本地推操作日志查询接口返回失败， code:{},message:{},requestId:{}", code, message, requestId);
                retry++;
                if (retry > 30) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调巨量本地推操作日志查询 接口 ，次数：{}", retry);
                logSearch(advertiserid, userId, agentId, agentType, page, objectIds, logList, startTime, endTime, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量本地推操作日志查询接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResultPage<String> getAdAccountList(GetAccountReqVo reqVo, String agentType) {
        Long pageNum = reqVo.getPageNum();
        Long pageSize = reqVo.getPageSize();


        String redisKey = null;
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisKey = DataConstants.OCEAN_BENDITUI_SEMPLE_AD_LOG_ACCOUNT_LIST;
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisKey = DataConstants.OCEAN_BENDITUI_YOUJIAZE_AD_LOG_ACCOUNT_LIST;
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            redisKey = DataConstants.OCEAN_BENDITUI_BOXIN_AD_LOG_ACCOUNT_LIST;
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
            redisUtils.lpush(DataConstants.OCEAN_BENDITUI_SEMPLE_AD_LOG_ACCOUNT_LIST, acctList);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lpush(DataConstants.OCEAN_BENDITUI_YOUJIAZE_AD_LOG_ACCOUNT_LIST, acctList);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            redisUtils.lpush(DataConstants.OCEAN_BENDITUI_BOXIN_AD_LOG_ACCOUNT_LIST, acctList);
        }

    }

    @Override
    public void deleteAccount(DeleteAccountReqVo reqVo, String agentType) {
        if (CollectionUtils.isEmpty(reqVo.getList())) {
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR);
        }
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisUtils.lrem(DataConstants.OCEAN_BENDITUI_SEMPLE_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.lrem(DataConstants.OCEAN_BENDITUI_YOUJIAZE_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            redisUtils.lrem(DataConstants.OCEAN_BENDITUI_BOXIN_AD_LOG_ACCOUNT_LIST, reqVo.getList());
        }
    }

    @Override
    public void setQueryLogTime(String startTime, String endTime, String type, String agentType) {
        if (StringUtils.isEmpty(type)) {
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR);
        }

        if (type.equals(DataConstants.ADLOG_GEN_TYPE_EVERYDAY)) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            startTime = yesterDay.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");
        }
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            redisUtils.set(DataConstants.OCEAN_AD_SEMPLE_AD_LOG_START_TIME, startTime);
            redisUtils.set(DataConstants.OCEAN_AD_SEMPLE_AD_LOG_END_TIME, endTime);
            redisUtils.set(DataConstants.OCEAN_AD_SEMPLE_AD_LOG_GEN_TYPE, type);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            redisUtils.set(DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_START_TIME, startTime);
            redisUtils.set(DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_END_TIME, endTime);
            redisUtils.set(DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_GEN_TYPE, type);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            redisUtils.set(DataConstants.OCEAN_AD_BOXIN_AD_LOG_START_TIME, startTime);
            redisUtils.set(DataConstants.OCEAN_AD_BOXIN_AD_LOG_END_TIME, endTime);
            redisUtils.set(DataConstants.OCEAN_AD_BOXIN_AD_LOG_GEN_TYPE, type);
        }
    }

    @Override
    public List<String> getQueryLogTime(String agentType) {
        List<String> queryTimeMap = new ArrayList<>();
        String startTime = null;
        String endTime = null;
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            startTime = redisUtils.get(DataConstants.OCEAN_AD_SEMPLE_AD_LOG_START_TIME);
            endTime = redisUtils.get(DataConstants.OCEAN_AD_SEMPLE_AD_LOG_END_TIME);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            startTime = redisUtils.get(DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_START_TIME);
            endTime = redisUtils.get(DataConstants.OCEAN_AD_YOUJIAZE_AD_LOG_END_TIME);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            startTime = redisUtils.get(DataConstants.OCEAN_AD_BOXIN_AD_LOG_START_TIME);
            endTime = redisUtils.get(DataConstants.OCEAN_AD_BOXIN_AD_LOG_END_TIME);
        }
        queryTimeMap.add(startTime);
        queryTimeMap.add(endTime);
        return queryTimeMap;
    }
}
