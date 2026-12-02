//package com.semple.manager.common.util;
//
//import com.semple.manager.base.vo.req.AddPlatformTransferReqVo;
//import com.semple.manager.common.config.ApassConfig;
//import com.semple.manager.common.config.BaseConfig;
//import com.semple.manager.common.constants.BaseConstant;
//import com.semple.manager.common.entity.QueryCanTransferResultBean;
//import com.semple.manager.common.service.FeishuApassService;
//import com.semple.manager.common.service.OceanAdTransferService;
//import com.semple.manager.common.service.OceanQianchuanTransferService;
//import com.semple.manager.common.service.impl.WechatAbstractServiceImpl;
//import com.semple.manager.feign.base.PlatformTransferFeginService;
//import com.semple.manager.utils.enums.ResponseExceptionEnum;
//import com.semple.manager.utils.enums.TransferTypeEnum;
//import com.semple.manager.utils.util.DateUtils;
//import com.semple.manager.utils.util.HttpClientUtils;
//import com.semple.manager.utils.util.JsonUtils;
//import com.semple.manager.utils.util.Result;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.exception.ExceptionUtils;
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.math.BigDecimal;
//import java.util.*;
//import java.util.concurrent.TimeUnit;
//
///**
// * @ClassName RechargeRunnable
// * @Description TODO
// * @Author aofaming
// * @Date 2024/6/5 13:08
// * @Version 1.0
// */
//@Slf4j
//public class RechargeRunnable implements Runnable {
//
//    private Map<String, Object> transferMap = new HashMap<>();
//
//    private RedisUtils redisUtils;
//
//    private PlatformTransferFeginService platformTransferFeginService;
//
//    private OceanQianchuanTransferService oceanQianchuanTransferService;
//
//    private OceanAdTransferService oceanAdTransferService;
//
//    private BaseConfig baseConfig;
//
//    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;
//
//    private FeishuApassService feishuApassService;
//
//    private WechatAbstractServiceImpl wechatService;
//
//    private RedissonClientTemplate redissonClientTemplate;
//
//    private ApassConfig apassConfig;
//
//    public RechargeRunnable(Map<String, Object> transferMap, RedisUtils redisUtils, PlatformTransferFeginService platformTransferFeginService
//            , BaseConfig baseConfig, OceanQianchuanTransferService oceanQianchuanTransferService, OceanAdTransferService oceanAdTransferService,
//                            FeishuMessageTemplateUtil feishuMessageTemplateUtil, FeishuApassService feishuApassService, WechatAbstractServiceImpl wechatService
//            ,RedissonClientTemplate redissonClientTemplate,ApassConfig apassConfig) {
//        this.transferMap = transferMap;
//        this.redisUtils = redisUtils;
//        this.platformTransferFeginService = platformTransferFeginService;
//        this.baseConfig = baseConfig;
//        this.oceanQianchuanTransferService = oceanQianchuanTransferService;
//        this.oceanAdTransferService = oceanAdTransferService;
//        this.feishuMessageTemplateUtil = feishuMessageTemplateUtil;
//        this.feishuApassService = feishuApassService;
//        this.wechatService = wechatService;
//        this.redissonClientTemplate=redissonClientTemplate;
//        this.apassConfig = apassConfig;
//    }
//
//    @Override
//    public void run() {
//        try {
//            //获取媒介用户id
//            String mediumId = String.valueOf((Long) transferMap.get("mediumId"));
//            Long agent = (Long) transferMap.get("agent");
//            Long accountClass = (Long) transferMap.get("accountClass");
//            Long platform = (Long) transferMap.get("platform");
//            String mediumPhone = (String) transferMap.get("mediumPhone");
//            String mediumMail = (String) transferMap.get("mediumMail");
//            String custResponsePhone = (String) transferMap.get("custResponsePhone");
//            String custResponseMail = (String) transferMap.get("custResponseMail");
//            String custResponseId = String.valueOf((Long) transferMap.get("custResponseId"));
//            String roomConversationId = (String) transferMap.get("roomConversationId");
//            String clientId = (String) transferMap.get("clientId");
//            String clientIp = (String) transferMap.get("clientIp");
//            String senderName = (String) transferMap.get("senderName");
//            List<Map<String, Object>> transferInList = (List<Map<String, Object>>) transferMap.get("transferInList");
//            List<AddPlatformTransferReqVo> addPlatformTransferList = new ArrayList<>();
//            List<Map<String, Object>> feishuTransationList = new ArrayList<>();
//
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            String today = DateUtils.dateToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
//            String transIdRedisKey = BaseConstant.TRANS_ID_KEY.concat(today);
//            Long incr = redisUtils.incr(transIdRedisKey);
//            String tranId = today.concat("" + incr);
//
//            BigDecimal postReturnAmount = null;
//            BigDecimal preReturnAmount = null;
//            String reserverFundId = null;
//            String accountId = null;
//            String custId = null;
//            for (Map<String, Object> transferInMap : transferInList) {
//                AddPlatformTransferReqVo platformTransferReqVo = new AddPlatformTransferReqVo();
//                platformTransferReqVo.setId((String) transferInMap.get("id"));
//                //获取备款id
//                reserverFundId = String.valueOf((Long) transferInMap.get("reserveFund"));
//                accountId = String.valueOf((Long) transferInMap.get("advertiserId"));
//                platformTransferReqVo.setReserveFund(reserverFundId);
//                platformTransferReqVo.setIndustryClass((String) transferInMap.get("industryClass"));
//                platformTransferReqVo.setPlatform((String) transferInMap.get("platform"));
//                platformTransferReqVo.setSystemTag((String) transferInMap.get("systemTag"));
//                platformTransferReqVo.setAgent((String) transferInMap.get("agent"));
//                platformTransferReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus()+"");
//                platformTransferReqVo.setPostReturnAmount((BigDecimal) transferInMap.get("postReturnAmount"));
//                platformTransferReqVo.setPreReturnAmount((BigDecimal) transferInMap.get("preReturnAmount"));
//                platformTransferReqVo.setAdvertiserId(accountId);
//                platformTransferReqVo.setCustId(String.valueOf((Long) transferInMap.get("custId")));
//                platformTransferReqVo.setTranType((String) transferInMap.get("tranType"));
//                platformTransferReqVo.setTranTime(new Date());
//                platformTransferReqVo.setReturnPoint((BigDecimal) transferInMap.get("returnPoint"));
//                platformTransferReqVo.setReturnPointType((String) transferInMap.get("returnPointType"));
//                platformTransferReqVo.setMediumId(String.valueOf((Long) transferInMap.get("mediumId")));
//                platformTransferReqVo.setMediumName((String) transferInMap.get("mediumName"));
//                platformTransferReqVo.setPhone(mediumPhone);
//                platformTransferReqVo.setAdvertiserName((String) transferInMap.get("advertisingAccount"));
//                platformTransferReqVo.setTranId(tranId);
//                platformTransferReqVo.setAccountClass((String) transferInMap.get("accountClass"));
//                platformTransferReqVo.setAccountClassId(String.valueOf((Long)transferInMap.get("accountClassId")));
//                platformTransferReqVo.setAgentId(String.valueOf((Long)transferInMap.get("agentId")));
//                platformTransferReqVo.setPlatformId(String.valueOf((Long)transferInMap.get("platformId")));
//                platformTransferReqVo.setIndustryClassId(String.valueOf((Long)transferInMap.get("industryClassId")));
//                postReturnAmount = (BigDecimal) transferInMap.get("postReturnAmount");
//                preReturnAmount = (BigDecimal) transferInMap.get("preReturnAmount");
//                addPlatformTransferList.add(platformTransferReqVo);
//                Map<String, Object> feishuTranInMap = new HashMap<>();
//                feishuTranInMap.put("AdAccountId", (Long) transferInMap.get("advertiserId"));
//                feishuTranInMap.put("Agent", (String) transferInMap.get("agent"));
//                feishuTranInMap.put("AmountAfterRebate", (BigDecimal) transferInMap.get("postReturnAmount"));
//                feishuTranInMap.put("AmountBeforeRebate", (BigDecimal) transferInMap.get("preReturnAmount"));
//                feishuTranInMap.put("CustomerId", (Long) transferInMap.get("custId"));
//                feishuTranInMap.put("Id", (String) transferInMap.get("id"));
//                feishuTranInMap.put("IndustryClassification", (String) transferInMap.get("industryClass"));
//                feishuTranInMap.put("MarketingPlatform", (String) transferInMap.get("platform"));
//                feishuTranInMap.put("MediumId", (Long) transferInMap.get("mediumId"));
//                feishuTranInMap.put("MediumName", (String) transferInMap.get("mediumName"));
//                feishuTranInMap.put("Rebate", (BigDecimal) transferInMap.get("returnPoint"));
//                feishuTranInMap.put("RebateType", (String) transferInMap.get("returnPointType"));
//                feishuTranInMap.put("ReserveAccountId", (Long) transferInMap.get("reserveFund"));
//                feishuTranInMap.put("SystemTags", (String) transferInMap.get("systemTag"));
//                feishuTranInMap.put("TransactionID", (String) transferInMap.get("id"));
//                feishuTranInMap.put("TransactionStatus", TransferStatusEnum.TRANSFER_ING.getStatus());
//                feishuTranInMap.put("TransactionType", (String) transferInMap.get("tranType"));
//                feishuTranInMap.put("TransactionVoucher", "");
//                feishuTranInMap.put("AccountClassification", (String) transferInMap.get("accountClass"));
//                feishuTranInMap.put("Phone", mediumPhone);
//                feishuTransationList.add(feishuTranInMap);
//            }
//            String lockKey = reserverFundId;
//            try {
//                //同一备款
//                if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 5, 6)) {
//                    //批量添加平台交易记录
//                    platformTransferFeginService.batchInsert(addPlatformTransferList);
//
//                    try {
//                        Map<String, String> headers = new HashMap<>();
//                        headers.put("Content-Type", "application/json");
//                        headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//                        Map<String, Object> paramMap = new HashMap<>();
//                        paramMap.put("Transaction", feishuTransationList);
//                        String result = HttpClientUtils.doPost(baseConfig.feishuAddTransactionUrl, JsonUtils.toJson(paramMap), headers);
//                    } catch (Exception e) {
//                        log.error("调用星裴apass 推送 平台交易 异常：{}", ExceptionUtils.getThrowables(e));
//                    }
//                }
//            }finally {
//                redissonClientTemplate.unlock(lockKey);
//            }
//            //查询备款账户余额
//            List<String> reserveFundIdList = new ArrayList<>();
//            reserveFundIdList.add(reserverFundId);
//            JSONObject getReseveResultMap = feishuApassService.getReserveAmount(null, reserveFundIdList);
//            if (getReseveResultMap != null && !getReseveResultMap.isNull(reserverFundId)) {
//                JSONArray reserveAccountList = getReseveResultMap.getJSONArray(reserverFundId);
//                JSONObject reserveAccountMap = reserveAccountList.getJSONObject(0);
//                //备款类型
//                String reserveType = reserveAccountMap.getString("option_97c83cb00d6");
//                //备款姓名
//                String reserveName = reserveAccountMap.getString("text_8a5786eb34c");
//                //垫款金额
//                String dkAmount = reserveAccountMap.getString("dkAmount");
//                //备款金额
//                BigDecimal reserveAmount = reserveAccountMap.getBigDecimal("number_051bc1100cd");
//                // 垫款+备款
//
//                Result<BigDecimal> getRechargeTotalAmountResult = platformTransferFeginService.queryRechargeTotalAmount(reserverFundId);
//
//                BigDecimal rechargeTotalAmount = null;
//                if (getRechargeTotalAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
//                    rechargeTotalAmount = getRechargeTotalAmountResult.getData();
//                } else {
//                    log.error("调用基础服务获取备款账户充值金额失败，code {},message:{} ", getRechargeTotalAmountResult.getCode(), getRechargeTotalAmountResult.getMsg());
//                    return;
//                }
//                BigDecimal totalAmount = reserveAmount.add(new BigDecimal(dkAmount));
//                log.info(",查询到备款余额：{}，垫款余额：{} ,充值总金额：{}", reserveAmount, dkAmount, rechargeTotalAmount);
//                if (BigDecimal.ZERO.compareTo(totalAmount.subtract(rechargeTotalAmount)) > 0) {
//                    List<Map<String, Object>> updateStatusList = new ArrayList<>();
//                    for (AddPlatformTransferReqVo vo : addPlatformTransferList) {
//                        Map<String, Object> upateStatusMap = new HashMap<>();
//                        upateStatusMap.put("id", vo.getId());
//                        upateStatusMap.put("reason", "客户备款余额不足");
//                        upateStatusMap.put("status", TransferStatusEnum.FAIL.getStatus());
//                        updateStatusList.add(upateStatusMap);
//                    }
//                    //更新状态为备款余额不足
//                    feishuApassService.upatePlatformTranserStatus(updateStatusList);
//                    //发送企业微信消息
//                    wechatService.sendWxMessage("备款账户余额为：" + totalAmount + " 备款账户余额不足!", roomConversationId, clientId, "at", atList,clientIp);
//                    return;
//                }
//            } else {
//                log.error("备款账户:{}未获取到备款信息", reserverFundId);
//                return;
//            }
//
//            if (platform == Long.parseLong(apassConfig.apassPlatformOcean)) {
//                if (agent == Long.parseLong(apassConfig.apassAgentSempleOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdSempleAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(Long.parseLong(accountId));
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(accountId, preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, agentId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        //检查最大可转余额
//                        boolean flag = oceanAdTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.RECHARGE, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_SEMPLE, bizRequestNo, agentId, mediumId, agentId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}未获取到token,星裴Ad toke 已失效。", mediumId);
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_SEMPLE, custResponsePhone, custResponseMail, agent,TransferTypeEnum.RECHARGE);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentSempleOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanSempleAgentId);
//
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(Long.parseLong(accountId));
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(accountId, preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, agentId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList,TransferTypeEnum.RECHARGE, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_SEMPLE, bizRequestNo, agentId, mediumId, agentId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,星裴千川toke 已失效。", mediumId);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效");
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_SEMPLE, custResponsePhone, custResponseMail, agent,TransferTypeEnum.RECHARGE);
//                    }
//
//                } else if (agent == Long.parseLong(apassConfig.apassAgentYoujiazeOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdYoujiazeAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(Long.parseLong(accountId));
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(accountId, preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, agentId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanAdTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList,TransferTypeEnum.RECHARGE, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_YOUJIAZE, bizRequestNo, agentId, mediumId, agentId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}未获取到token,优嘉泽Ad toke 已失效。", mediumId);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_YOUJIAZE, custResponsePhone, custResponseMail, agent,TransferTypeEnum.RECHARGE);
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentYoujiazeOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanYoujiazegAgentId);
//
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(Long.parseLong(accountId));
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(accountId, preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, agentId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag =oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList,TransferTypeEnum.RECHARGE, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_YOUJIAZE, bizRequestNo, agentId, mediumId, agentId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}未获取到token,优嘉泽千川 toke 已失效。", mediumId);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效 ");
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_YOUJIAZE, custResponsePhone, custResponseMail, agent,TransferTypeEnum.RECHARGE);
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentBoxinOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdBoxinAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(Long.parseLong(accountId));
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(accountId, preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_BOXIN, mediumId, agentId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult==null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag =oceanAdTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList,TransferTypeEnum.RECHARGE, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_BOXIN, bizRequestNo, agentId, mediumId, agentId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_BOXIN, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanBoxinDomainName, 1);
//                    } else {
//                        log.error("用户:{}未获取到token,Ad toke 已失效。", mediumId);
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_BOXIN, custResponsePhone, custResponseMail, agent,TransferTypeEnum.RECHARGE);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentBoxinOcean)&& accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanBoxinAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(Long.parseLong(accountId));
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(accountId, preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_BOXIN, mediumId, agentId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult==null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList,TransferTypeEnum.RECHARGE, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_BOXIN, bizRequestNo, agentId, mediumId, agentId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.RECHARGE.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_BOXIN, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanBoxinDomainName, 1);
//                    } else {
//                        log.error("用户:{}未获取到token,博芯千川 toke 已失效。", mediumId);
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_BOXIN, custResponsePhone, custResponseMail, agent,TransferTypeEnum.RECHARGE);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效 ");
//                    }
//                } else {
//                    //发送飞书消息  媒介人工充值
//                    feishuMessageTemplateUtil.sendMediumRechagreTipMsg(agent, mediumPhone, mediumMail, TransferTypeEnum.RECHARGE);
//                    Thread.sleep(1000);
//                    log.info("平台为巨量引擎，但不为 千川和ad ,人工充值！");
//                    updateFailStatus(addPlatformTransferList, "人工处理");
//                }
//            } else {
//                //发送飞书消息  媒介人工充值
//                feishuMessageTemplateUtil.sendMediumRechagreTipMsg(agent, mediumPhone, mediumMail, TransferTypeEnum.RECHARGE);
//                Thread.sleep(1000);
//                log.info("平台不为巨量引擎，人工充值！");
//                updateFailStatus(addPlatformTransferList, "人工处理");
//            }
//        } catch (Exception e) {
//            log.error("充值链接异常！{}", ExceptionUtils.getThrowables(e));
//        }
//
//    }
//
//    private void updateFailStatus(List<AddPlatformTransferReqVo> addPlatformTransferList, String reason) {
//        List<Map<String, Object>> updateStatusList = new ArrayList<>();
//        for (AddPlatformTransferReqVo vo : addPlatformTransferList) {
//            Map<String, Object> upateStatusMap = new HashMap<>();
//            upateStatusMap.put("id", vo.getId());
//            upateStatusMap.put("reason", reason);
//            upateStatusMap.put("status", TransferStatusEnum.FAIL.getStatus());
//            updateStatusList.add(upateStatusMap);
//        }
//        feishuApassService.upatePlatformTranserStatus(updateStatusList);
//    }
//}
