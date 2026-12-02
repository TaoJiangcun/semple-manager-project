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
//import com.semple.manager.utils.enums.TransferStatusEnum;
//import com.semple.manager.utils.util.DateUtils;
//import com.semple.manager.utils.util.HttpClientUtils;
//import com.semple.manager.utils.util.JsonUtils;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.exception.ExceptionUtils;
//
//import java.math.BigDecimal;
//import java.util.*;
//
///**
// * @ClassName TransferRunnable
// * @Description TODO
// * @Author aofaming
// * @Date 2024/6/5 16:00
// * @Version 1.0
// */
//@Slf4j
//public class TransferRunnable implements Runnable {
//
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
//    private ApassConfig apassConfig;
//
//    public TransferRunnable(Map<String, Object> transferMap, RedisUtils redisUtils, PlatformTransferFeginService platformTransferFeginService
//            , BaseConfig baseConfig, OceanQianchuanTransferService oceanQianchuanTransferService, OceanAdTransferService oceanAdTransferService,
//                            FeishuMessageTemplateUtil feishuMessageTemplateUtil, FeishuApassService feishuApassService
//            , WechatAbstractServiceImpl wechatService,ApassConfig apassConfig) {
//        this.transferMap = transferMap;
//        this.redisUtils = redisUtils;
//        this.platformTransferFeginService = platformTransferFeginService;
//        this.baseConfig = baseConfig;
//        this.oceanQianchuanTransferService = oceanQianchuanTransferService;
//        this.oceanAdTransferService = oceanAdTransferService;
//        this.feishuMessageTemplateUtil = feishuMessageTemplateUtil;
//        this.feishuApassService = feishuApassService;
//        this.wechatService = wechatService;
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
//            String mediumPhone = (String) transferMap.get("mediumPhone");
//            String mediumMail = (String) transferMap.get("mediumMail");
//            Long platform = (Long) transferMap.get("platform");
//            String custResponsePhone = (String) transferMap.get("custResponsePhone");
//            String custResponseMail = (String) transferMap.get("custResponseMail");
//            String custResponseId = String.valueOf((Long) transferMap.get("custResponseId"));
//            String roomConversationId = (String) transferMap.get("roomConversationId");
//            String clientId = (String) transferMap.get("clientId");
//            String clientIp = (String) transferMap.get("clientIp");
//            String senderName = (String) transferMap.get("senderName");
//            Map<String, Object> transferOutMap = (Map<String, Object>) transferMap.get("transferOutMap");
//            List<Map<String, Object>> transferInList = (List<Map<String, Object>>) transferMap.get("transferInList");
//            String today = DateUtils.dateToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
//            String transIdRedisKey = BaseConstant.TRANS_ID_KEY.concat(today);
//            Long incr = redisUtils.incr(transIdRedisKey);
//            String tranId = today.concat("" + incr);
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            Long transferOutId = (Long) transferOutMap.get("advertiserId");
//            List<AddPlatformTransferReqVo> addPlatformTransferList = new ArrayList<>();
//            List<Map<String, Object>> feishuTransationList = new ArrayList<>();
//            AddPlatformTransferReqVo addPlatformTransferReqVo = new AddPlatformTransferReqVo();
//            addPlatformTransferReqVo.setId((String) transferOutMap.get("id"));
//            addPlatformTransferReqVo.setReserveFund(String.valueOf((Long) transferOutMap.get("reserveFund")));
//            addPlatformTransferReqVo.setIndustryClass((String) transferOutMap.get("industryClass"));
//            addPlatformTransferReqVo.setPlatform((String) transferOutMap.get("platform"));
//            addPlatformTransferReqVo.setSystemTag((String) transferOutMap.get("systemTag"));
//            addPlatformTransferReqVo.setAgent((String) transferOutMap.get("agent"));
//            addPlatformTransferReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus()+"");
//            addPlatformTransferReqVo.setPostReturnAmount((BigDecimal) transferOutMap.get("postReturnAmount"));
//            addPlatformTransferReqVo.setPreReturnAmount((BigDecimal) transferOutMap.get("preReturnAmount"));
//            addPlatformTransferReqVo.setAdvertiserId(String.valueOf((Long) transferOutMap.get("advertiserId")));
//            addPlatformTransferReqVo.setCustId(String.valueOf((Long) transferOutMap.get("custId")));
//            addPlatformTransferReqVo.setTranType((String) transferOutMap.get("tranType"));
//            addPlatformTransferReqVo.setTranTime(new Date());
//            addPlatformTransferReqVo.setReturnPoint((BigDecimal) transferOutMap.get("returnPoint"));
//            addPlatformTransferReqVo.setReturnPointType((String) transferOutMap.get("returnPointType"));
//            addPlatformTransferReqVo.setMediumId(String.valueOf((Long) transferOutMap.get("mediumId")));
//            addPlatformTransferReqVo.setMediumName((String) transferOutMap.get("mediumName"));
//            addPlatformTransferReqVo.setPhone(mediumPhone);
//            addPlatformTransferReqVo.setTranId(tranId);
//            addPlatformTransferReqVo.setAdvertiserName((String) transferOutMap.get("advertisingAccount"));
//            addPlatformTransferReqVo.setAccountClass((String) transferOutMap.get("accountClass"));
//            addPlatformTransferReqVo.setAccountClassId(String.valueOf((Long)transferOutMap.get("accountClassId")));
//            addPlatformTransferReqVo.setAgentId(String.valueOf((Long)transferOutMap.get("agentId")));
//            addPlatformTransferReqVo.setPlatformId(String.valueOf((Long)transferOutMap.get("platformId")));
//            addPlatformTransferReqVo.setIndustryClassId(String.valueOf((Long)transferOutMap.get("industryClassId")));
//
//            Map<String, Object> feishuTranOutMap = new HashMap<>();
//            feishuTranOutMap.put("AdAccountId", (Long) transferOutMap.get("advertiserId"));
//            feishuTranOutMap.put("Agent", (String) transferOutMap.get("agent"));
//            feishuTranOutMap.put("AmountAfterRebate", (BigDecimal) transferOutMap.get("postReturnAmount"));
//            feishuTranOutMap.put("AmountBeforeRebate", (BigDecimal) transferOutMap.get("preReturnAmount"));
//            feishuTranOutMap.put("CustomerId", (Long) transferOutMap.get("custId"));
//            feishuTranOutMap.put("Id", (String) transferOutMap.get("id"));
//            feishuTranOutMap.put("IndustryClassification", (String) transferOutMap.get("industryClass"));
//            feishuTranOutMap.put("MarketingPlatform", (String) transferOutMap.get("platform"));
//            feishuTranOutMap.put("MediumId", (Long) transferOutMap.get("mediumId"));
//            feishuTranOutMap.put("MediumName", (String) transferOutMap.get("mediumName"));
//            feishuTranOutMap.put("Rebate", (BigDecimal) transferOutMap.get("returnPoint"));
//            feishuTranOutMap.put("RebateType", (String) transferOutMap.get("returnPointType"));
//            feishuTranOutMap.put("ReserveAccountId", (Long) transferOutMap.get("reserveFund"));
//            feishuTranOutMap.put("SystemTags", (String) transferOutMap.get("systemTag"));
//            feishuTranOutMap.put("TransactionID", tranId);
//            feishuTranOutMap.put("TransactionStatus", TransferStatusEnum.TRANSFER_ING.getStatus());
//            feishuTranOutMap.put("TransactionType", (String) transferOutMap.get("tranType"));
//            feishuTranOutMap.put("TransactionVoucher", "");
//            feishuTranOutMap.put("Phone", mediumPhone);
//            feishuTranOutMap.put("AccountClassification", (String) transferOutMap.get("accountClass"));
//            feishuTransationList.add(feishuTranOutMap);
//            addPlatformTransferList.add(addPlatformTransferReqVo);
//            List<Long> tagetAccountIdList = new ArrayList<>();
//            Map<String, String> transferDetailMap = new HashMap<>();
//            BigDecimal totalAmount = new BigDecimal("0");
//            for (Map<String, Object> transferInMap : transferInList) {
//                AddPlatformTransferReqVo platformTransferReqVo = new AddPlatformTransferReqVo();
//                platformTransferReqVo.setId((String) transferInMap.get("id"));
//                platformTransferReqVo.setReserveFund(String.valueOf((Long) transferInMap.get("reserveFund")));
//                platformTransferReqVo.setIndustryClass((String) transferInMap.get("industryClass"));
//                platformTransferReqVo.setPlatform((String) transferInMap.get("platform"));
//                platformTransferReqVo.setSystemTag((String) transferInMap.get("systemTag"));
//                platformTransferReqVo.setAgent((String) transferInMap.get("agent"));
//                platformTransferReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus()+"");
//                platformTransferReqVo.setPostReturnAmount((BigDecimal) transferInMap.get("postReturnAmount"));
//                platformTransferReqVo.setPreReturnAmount((BigDecimal) transferInMap.get("preReturnAmount"));
//                totalAmount.add((BigDecimal) transferInMap.get("preReturnAmount"));
//                transferDetailMap.put(String.valueOf((Long) transferInMap.get("advertiserId")), (BigDecimal) transferInMap.get("preReturnAmount") + "");
//                platformTransferReqVo.setAdvertiserId(String.valueOf((Long) transferInMap.get("advertiserId")));
//                tagetAccountIdList.add((Long) transferInMap.get("advertiserId"));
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
//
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
//                feishuTranInMap.put("TransactionID", tranId);
//                feishuTranInMap.put("TransactionStatus", TransferStatusEnum.TRANSFER_ING.getStatus());
//                feishuTranInMap.put("TransactionType", (String) transferInMap.get("tranType"));
//                feishuTranInMap.put("TransactionVoucher", "");
//                feishuTranInMap.put("Phone", mediumPhone);
//                feishuTranInMap.put("AccountClassification", (String) transferInMap.get("accountClass"));
//                feishuTransationList.add(feishuTranInMap);
//            }
//            //批量添加平台交易记录
//            platformTransferFeginService.batchInsert(addPlatformTransferList);
//            try {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Content-Type", "application/json");
//                headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//                Map<String, Object> paramMap = new HashMap<>();
//                paramMap.put("Transaction", feishuTransationList);
//                String result = HttpClientUtils.doPost(baseConfig.feishuAddTransactionUrl, JsonUtils.toJson(paramMap), headers);
//            } catch (Exception e) {
//                log.error("调用星裴apass 推送 平台交易 异常：{}", ExceptionUtils.getThrowables(e));
//            }
//            if (platform == Long.parseLong(apassConfig.apassPlatformOcean)) {
//                if (agent == Long.parseLong(apassConfig.apassAgentSempleOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdSempleAgentId);
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, transferOutId, tagetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanAdTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.TRANS,mediumPhone, mediumMail,agent,clientIp);
//                        if (!flag) {
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_SEMPLE, bizRequestNo, agentId, mediumId, transferOutId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,星裴广告toke 已失效。", mediumId);
//                        //更新token失效状态
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_SEMPLE, custResponsePhone, custResponseMail, agent, TransferTypeEnum.TRANS);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentSempleOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanSempleAgentId);
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, transferOutId, tagetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.TRANS,mediumPhone, mediumMail,agent,clientIp);
//                        if (!flag) {
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_SEMPLE, bizRequestNo, agentId, mediumId, transferOutId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,星裴千川toke 已失效。", mediumId);
//                        //更新token失效状态
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_SEMPLE, custResponsePhone, custResponseMail, agent, TransferTypeEnum.TRANS);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentYoujiazeOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdYoujiazeAgentId);
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, transferOutId, tagetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanAdTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.TRANS,mediumPhone, mediumMail,agent,clientIp);
//                        if (!flag) {
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_YOUJIAZE, bizRequestNo, agentId, mediumId, transferOutId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽 ad toke 已失效。", mediumId);
//                        //更新token失效状态
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_YOUJIAZE, custResponsePhone, custResponseMail, agent, TransferTypeEnum.TRANS);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentYoujiazeOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanYoujiazegAgentId);
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, transferOutId, tagetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.TRANS,mediumPhone, mediumMail,agent,clientIp);
//                        if (!flag) {
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_YOUJIAZE, bizRequestNo, agentId, mediumId, transferOutId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽千川 toke 已失效。", mediumId);
//                        //更新token失效状态
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_YOUJIAZE, custResponsePhone, custResponseMail, agent, TransferTypeEnum.TRANS);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentBoxinOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdBoxinAgentId);
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_BOXIN, mediumId, transferOutId, tagetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanAdTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.TRANS,mediumPhone, mediumMail,agent,clientIp);
//                        if (!flag) {
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_BOXIN, bizRequestNo, agentId, mediumId, transferOutId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_BOXIN, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanBoxinDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽 ad toke 已失效。", mediumId);
//                        //更新token失效状态
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_BOXIN, custResponsePhone, custResponseMail, agent, TransferTypeEnum.TRANS);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentBoxinOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanBoxinAgentId);
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_BOXIN, mediumId, transferOutId, tagetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.TRANS,mediumPhone, mediumMail,agent,clientIp);
//                        if (!flag) {
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_BOXIN, bizRequestNo, agentId, mediumId, transferOutId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.TRANS.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_BOXIN, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanBoxinDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽千川 toke 已失效。", mediumId);
//                        //更新token失效状态
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_BOXIN, custResponsePhone, custResponseMail, agent, TransferTypeEnum.TRANS);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效");
//                    }
//                } else {
//                    //发送飞书消息  媒介人工充值
//                    feishuMessageTemplateUtil.sendMediumRechagreTipMsg(agent, mediumPhone, mediumMail, TransferTypeEnum.TRANS);
//                    Thread.sleep(1000);
//                    log.info("平台为巨量引擎，但不为 千川和ad  人工充值！");
//                    updateFailStatus(addPlatformTransferList, "人工处理");
//                }
//            } else {
//                //发送飞书消息  媒介人工充值
//                feishuMessageTemplateUtil.sendMediumRechagreTipMsg(agent, mediumPhone, mediumMail, TransferTypeEnum.TRANS);
//                Thread.sleep(1000);
//                log.info("平台不为巨量引擎， 人工充值！");
//                updateFailStatus(addPlatformTransferList, "人工处理");
//            }
//
//        } catch (Exception e) {
//            log.error("点击转账异常！{}", ExceptionUtils.getThrowables(e));
//        }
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
