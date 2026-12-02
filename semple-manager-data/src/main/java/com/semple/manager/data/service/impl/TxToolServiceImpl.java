package com.semple.manager.data.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.bean.TxOptLog;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.TxLogMonitorLogCountBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.enums.OperatorPlatformEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.service.TxToolService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.UUidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class TxToolServiceImpl implements TxToolService {


    @Autowired
    private DataConfig dataConfig;

    @Autowired
    private RedisUtils redisUtils;
    @Override
    public void getOperationLog(Long accountId, Long agentId, String startDate, String endDate, Integer page, List<TxOptLog> planOptLogs,int retry) {
        String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentId);
        if(!redisUtils.exists(accessTokenKey)){
            throw new DataServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
        }
        String accessToken = redisUtils.hget(accessTokenKey,"access_token");
        try{
            long timestamp = System.currentTimeMillis() / 1000;
            String url = dataConfig.txOperationLogUrl+"?access_token="+accessToken+"&timestamp=" +
                    timestamp + "&nonce=" + UUidUtil.getUUid() + "&account_id=" + accountId+"&operation_object_type=OPERATION_OBJECT_TYPE_ADGROUP"+"&start_date="+
                    startDate+"&end_date="+endDate+"&page="+page+"&page_size=100";
           String result =  HttpClientUtils.doGet(url);
           JSONObject resultJson = new JSONObject(result);
           int code = resultJson.getInt("code");
           String message = resultJson.getString("message");
           String messageCn = resultJson.getString("message_cn");
           if (code == 0) {
               JSONObject dataJson =   resultJson.getJSONObject("data");
               JSONArray listArray =  dataJson.getJSONArray("list");
               for (int i = 0; i < listArray.length(); i++){
                   JSONObject jsonObject = listArray.getJSONObject(i);
                   if(!jsonObject.isNull("created_time")&&!jsonObject.isNull("fronted_operator")
                           &&!jsonObject.isNull("operation_action")&&!jsonObject.isNull("operation_object_id")
                           &&!jsonObject.isNull("operation_object_name")&&!jsonObject.isNull("operator_platform")){
                       planOptLogs.add(buildLogBean(jsonObject, accountId));
                   }
                   if (!jsonObject.isNull("operation_info_list")){
                      JSONArray operationInfoList = jsonObject.getJSONArray("operation_info_list");
                      for (int j = 0; j < operationInfoList.length(); j++){
                          planOptLogs.add(buildLogBean(operationInfoList.getJSONObject(j),accountId));
                      }
                   }
               }
               JSONObject pageInfoJson = dataJson.getJSONObject("page_info");
               int totalPage = pageInfoJson.getInt("total_page");
               if (totalPage > page) {
                   page++;
                   getOperationLog(accountId,agentId,startDate,endDate,page,planOptLogs,retry);
               }else {
                   return;
               }
           }else{
               log.error("获取腾讯操作日志异常,code:{},message:{},messageCn:{}",code,message,messageCn);
               retry++;
               if (retry > 30) {
                   return;
               }
               try {
                   Thread.sleep(2000);
               } catch (InterruptedException execpt) {
                   log.error("睡眠被打断！");
               }
               log.info("重新调腾讯操作日志 查询 接口 ，次数：{}", retry);
               getOperationLog(accountId,agentId,startDate,endDate,page,planOptLogs,retry);
           }
        }catch (Exception e){
            log.error("获取操作日志异常,异常信息：{}", ExceptionUtils.getStackTrace(e));
        }
    }


    @Override
    public void getOperationCount(Long accountId, Long agentId, String startDate, String endDate, Integer page,TxLogMonitorLogCountBean txBean, String countType,List<String> authAccounts, String redisKey, int retry) {
        String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentId);
        if(!redisUtils.exists(accessTokenKey)){
            throw new DataServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
        }
        String accessToken = redisUtils.hget(accessTokenKey,"access_token");
        try{
            long timestamp = System.currentTimeMillis() / 1000;
            String url = dataConfig.txOperationLogUrl+"?access_token="+accessToken+"&timestamp=" +
                    timestamp + "&nonce=" + UUidUtil.getUUid() + "&account_id=" + accountId+"&operation_object_type=OPERATION_OBJECT_TYPE_ADGROUP"+"&start_date="+
                    startDate+"&end_date="+endDate+"&page="+page+"&page_size=100";
            String result =  HttpClientUtils.doGet(url);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String messageCn = resultJson.getString("message_cn");
            if (code == 0) {
                JSONObject dataJson =   resultJson.getJSONObject("data");
                JSONArray listArray =  dataJson.getJSONArray("list");
                for (int i = 0; i < listArray.length(); i++){
                    JSONObject jsonObject = listArray.getJSONObject(i);
                    if(!jsonObject.isNull("created_time")&&!jsonObject.isNull("fronted_operator")
                            &&!jsonObject.isNull("operation_action")&&!jsonObject.isNull("operation_object_id")
                            &&!jsonObject.isNull("operation_object_name")&&!jsonObject.isNull("operator_platform")){
                        log.info("authAccounts:{}. countType:{}", authAccounts, countType);
                        logCount(jsonObject, txBean, authAccounts, countType);
                        log.info("获取腾讯操作日志成功");
                        log.info("腾讯参数：rediskey:{}", redisKey);
                        if (redisKey != null) {
                            saveCache(accountId, redisKey, jsonObject);
                            log.info("保存腾讯操作日志缓存成功");
                        }
                    }
                    if (!jsonObject.isNull("operation_info_list")){
                        JSONArray operationInfoList = jsonObject.getJSONArray("operation_info_list");
                        for (int j = 0; j < operationInfoList.length(); j++){
                            JSONObject operationInfo = operationInfoList.getJSONObject(j);
                            log.info("authAccounts:{}. countType:{}", authAccounts, countType);
                            logCount(operationInfo,txBean,authAccounts,countType);
                            log.info("获取腾讯操作日志成功");
                            log.info("腾讯参数：rediskey:{}", redisKey);
                            if (redisKey != null) {
                                saveCache(accountId,redisKey,operationInfo);
                                log.info("保存腾讯操作日志缓存成功");
                            }
                        }
                    }
                    log.info("jsonObject.isNull(\"operation_info_list\") :{}",jsonObject.isNull("operation_info_list"));
                    log.info("authAccounts:{}. countType:{},rediskey{}", authAccounts, countType,redisKey);
                }
                JSONObject pageInfoJson = dataJson.getJSONObject("page_info");
                int totalPage = pageInfoJson.getInt("total_page");
                if (totalPage > page) {
                    page++;
                    getOperationCount(accountId,agentId,startDate,endDate,page,txBean,countType,authAccounts,redisKey,retry);
                }else {
                    return;
                }
            }else{
                log.error("获取腾讯操作日志异常,code:{},message:{},messageCn:{}",code,message,messageCn);
                retry++;
                if (retry > 30) {
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException execpt) {
                    log.error("睡眠被打断！");
                }
                log.info("重新调腾讯操作日志 查询 接口 ，次数：{}", retry);
                getOperationCount(accountId,agentId,startDate,endDate,page,txBean,countType,authAccounts,redisKey,retry);
            }
        }catch (Exception e){
            log.error("获取操作日志异常,异常信息：{}", ExceptionUtils.getStackTrace(e));
        }
    }

    public TxOptLog  buildLogBean(JSONObject operationInfo,Long accountId){
        TxOptLog txPlanOptLog = new TxOptLog();
        txPlanOptLog.setAdvId(String.valueOf(accountId));
        txPlanOptLog.setFrontedOperator(operationInfo.optString("fronted_operator"));
        String operationAction = operationInfo.optString("operation_action");
        if(operationAction!= null&& operationAction.equals("OPERATION_ACTION_TYPE_CREATE")){
            txPlanOptLog.setOperationAction("新建");
        }else if (operationAction!= null&& operationAction.equals("OPERATION_ACTION_TYPE_UPDATE")){
            txPlanOptLog.setOperationAction("修改");
        }
        txPlanOptLog.setOperationObjectId(String.valueOf(operationInfo.optLong("operation_object_id")));
        txPlanOptLog.setOperationObjectName(operationInfo.optString("operation_object_name"));
        txPlanOptLog.setOperatorPlatform(OperatorPlatformEnum.getDes(operationInfo.optString("operator_platform")));
        txPlanOptLog.setOperatorPlatformCode(operationInfo.optString("operator_platform"));
        if (!operationInfo.isNull("operation_log")) {
            JSONArray contentLogArray = operationInfo.getJSONArray("operation_log");
            List<String> contentLogList = new ArrayList<>();
            for (int k = 0; k < contentLogArray.length(); k++) {
                String contentLog = contentLogArray.getString(k);
                contentLog = contentLog.replaceAll("[^\\u0000-\\uFFFF]", "");
                contentLogList.add(contentLog);
            }
            txPlanOptLog.setOperationLog(JsonUtils.toJson(contentLogList));
        } else {
            txPlanOptLog.setOperationLog(null);
        }
        Long createTime = operationInfo.getLong("created_time");
        Date createDate = new Date(createTime * 1000);
        txPlanOptLog.setCreatedTime(DateUtils.dateTimeToStr(createDate, DateUtils.DATETIME_FORMAT));
        return txPlanOptLog;
    }



    public void  logCount(JSONObject operationInfo, TxLogMonitorLogCountBean txBean, List<String> authAccounts, String countType){
        String frontedOperator = operationInfo.optString("fronted_operator");
        String operationAction = operationInfo.optString("operation_action");
        String operationPlatform = operationInfo.optString("operator_platform");
        if (countType.equals("yesterday")) {
            if(authAccounts.contains(frontedOperator)){
                txBean.setCompanyCount(txBean.getCompanyCount()+1);
            }else if(!authAccounts.contains(frontedOperator)&&(operationPlatform.equals("OPERATOR_PLATFORM_ADQ")||
                    operationPlatform.equals("OPERATOR_PLATFORM_MINISITE")||operationPlatform.equals("OPERATOR_PLATFORM_SEARCH_EDITOR")
                    ||operationPlatform.equals("OPERATOR_PLATFORM_MARKETING_ASSET"))){
                txBean.setCustCount(txBean.getCustCount()+1);
            }else if (operationPlatform.equals("OPERATOR_PLATFORM_MARKETING_API")){
                txBean.setApiCount(txBean.getApiCount()+1);
            }else{
                log.info("authAccounts:{}",authAccounts);
                log.info("frontedOperator：{}",frontedOperator);
                log.info("authAccounts.contains(frontedOperator):{},operationPlatform:{}",authAccounts.contains(frontedOperator),operationPlatform);
            }
        }else if (countType.equals("month")){
            if(authAccounts.contains(frontedOperator)){
                txBean.setMonthCompanyCount(txBean.getMonthCompanyCount()+1);
            }else if(!authAccounts.contains(frontedOperator)&&(operationPlatform.equals("OPERATOR_PLATFORM_ADQ")||
                    operationPlatform.equals("OPERATOR_PLATFORM_MINISITE")||operationPlatform.equals("OPERATOR_PLATFORM_SEARCH_EDITOR")
                    ||operationPlatform.equals("OPERATOR_PLATFORM_MARKETING_ASSET"))){
                txBean.setMonthCustCount(txBean.getMonthCustCount()+1);
            }else if (operationPlatform.equals("OPERATOR_PLATFORM_MARKETING_API")){
                txBean.setMonthApiCount(txBean.getMonthApiCount()+1);
            }else{
                log.info("authAccounts:{}",authAccounts);
                log.info("frontedOperator：{}",frontedOperator);
                log.info("authAccounts.contains(frontedOperator):{},operationPlatform:{}",authAccounts.contains(frontedOperator),operationPlatform);
            }
        }
    }



    public void saveCache(Long accountId, String redisKey, JSONObject jsonObject){
        TxOptLog txOptLog = new TxOptLog();
        txOptLog.setAdvId(String.valueOf(accountId));
        txOptLog.setOperatorPlatform(jsonObject.optString("operation_platform"));
        String operationAction = jsonObject.optString("operation_action");
        if(operationAction!= null&& operationAction.equals("OPERATION_ACTION_TYPE_CREATE")){
            txOptLog.setOperationAction("新建");
        }else if (operationAction!= null&& operationAction.equals("OPERATION_ACTION_TYPE_UPDATE")){
            txOptLog.setOperationAction("修改");
        }
        txOptLog.setOperationObjectId(String.valueOf(jsonObject.optLong("operation_object_id")));
        txOptLog.setOperationObjectName(jsonObject.optString("operation_object_name"));
        txOptLog.setOperatorPlatform(OperatorPlatformEnum.getDes(jsonObject.optString("operator_platform")));
        txOptLog.setFrontedOperator(jsonObject.optString("fronted_operator"));
        if (!jsonObject.isNull("operation_log")) {
            JSONArray contentLogArray = jsonObject.getJSONArray("operation_log");
            List<String> contentLogList = new ArrayList<>();
            for (int k = 0; k < contentLogArray.length(); k++) {
                String contentLog = contentLogArray.getString(k);
                contentLog = contentLog.replaceAll("[^\\u0000-\\uFFFF]", "");
                contentLogList.add(contentLog);
            }
            txOptLog.setOperationLog(JsonUtils.toJson(contentLogList));
        } else {
            txOptLog.setOperationLog(null);
        }
        Long createTime = jsonObject.optLong("created_time");
        Date createDate = new Date(createTime * 1000);
        txOptLog.setCreatedTime(DateUtils.dateTimeToStr(createDate, DateUtils.DATETIME_FORMAT));
        log.info("txOptLog:{}",JsonUtils.toJson(txOptLog));
        log.info("operator_platform:{}",jsonObject.optString("operator_platform"));
        if(redisUtils.exists(redisKey)){
            List<TxOptLog> planOptLogs = (List<TxOptLog>)redisUtils.getObj(redisKey);
            planOptLogs.add(txOptLog);
            redisUtils.setObj(redisKey, planOptLogs);
        }else{
            List<TxOptLog> planOptLogs = new ArrayList<>();
            planOptLogs.add(txOptLog);
            redisUtils.setObj(redisKey, planOptLogs);
        }
    }
}
