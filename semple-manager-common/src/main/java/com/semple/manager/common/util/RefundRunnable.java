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
// * @ClassName RefundRunnable
// * @Description TODO
// * @Author aofaming
// * @Date 2024/6/5 19:27
// * @Version 1.0
// */
//@Slf4j
//public class RefundRunnable implements Runnable {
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
//    private ApassConfig apassConfig;
//
//    public RefundRunnable(Map<String, Object> transferMap, RedisUtils redisUtils, PlatformTransferFeginService platformTransferFeginService
//            , BaseConfig baseConfig, OceanQianchuanTransferService oceanQianchuanTransferService, OceanAdTransferService oceanAdTransferService,
//                          FeishuMessageTemplateUtil feishuMessageTemplateUtil, FeishuApassService feishuApassService, ApassConfig apassConfig) {
//        this.transferMap = transferMap;
//        this.redisUtils = redisUtils;
//        this.platformTransferFeginService = platformTransferFeginService;
//        this.baseConfig = baseConfig;
//        this.oceanQianchuanTransferService = oceanQianchuanTransferService;
//        this.oceanAdTransferService = oceanAdTransferService;
//        this.feishuMessageTemplateUtil = feishuMessageTemplateUtil;
//        this.feishuApassService = feishuApassService;
//        this.apassConfig = apassConfig;
//    }
//
//    @Override
//    public void run() {
//
//        try {
//            log.info("参数：{}", JsonUtils.toJson(transferMap));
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
//
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//
//            Map<String, Object> transferOutMap = (Map<String, Object>) transferMap.get("transferOutMap");
//
//            String today = DateUtils.dateToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
//            String transIdRedisKey = BaseConstant.TRANS_ID_KEY.concat(today);
//            Long incr = redisUtils.incr(transIdRedisKey);
//            String tranId = today.concat("" + incr);
//
//            String transOutId = String.valueOf((Long) transferOutMap.get("advertiserId"));
//            BigDecimal preReturnAmount = (BigDecimal) transferOutMap.get("preReturnAmount");
//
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
//            addPlatformTransferReqVo.setAdvertiserId(transOutId);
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
//            feishuTranOutMap.put("TransactionID", "");
//            feishuTranOutMap.put("TransactionStatus", TransferStatusEnum.TRANSFER_ING.getStatus());
//            feishuTranOutMap.put("TransactionType", (String) transferOutMap.get("tranType"));
//            feishuTranOutMap.put("TransactionVoucher", "");
//            feishuTranOutMap.put("AccountClassification", (String) transferOutMap.get("accountClass"));
//            feishuTranOutMap.put("Phone", mediumPhone);
//            feishuTransationList.add(feishuTranOutMap);
//            addPlatformTransferList.add(addPlatformTransferReqVo);
//
//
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
//
//
//            if (platform == Long.parseLong(apassConfig.apassPlatformOcean)) {
//                if (agent == Long.parseLong(apassConfig.apassAgentSempleOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdSempleAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(agentId);
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(agentId + "", preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, Long.parseLong(transOutId), targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag =oceanAdTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.REFUND, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_SEMPLE, bizRequestNo, agentId, mediumId, Long.parseLong(transOutId), targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,星裴Ad toke 已失效。", mediumId);
//                        //更新订单状态为 失败 原因为 ad token
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_SEMPLE, custResponsePhone, custResponseMail,agent, TransferTypeEnum.REFUND);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentSempleOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanSempleAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(agentId);
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(agentId + "", preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, Long.parseLong(transOutId), targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag =oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.REFUND, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_SEMPLE, bizRequestNo, agentId, mediumId, Long.parseLong(transOutId), targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,星裴千川toke 已失效。", mediumId);
//                        //更新订单状态为 失败 原因为 ad token
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_SEMPLE, custResponsePhone, custResponseMail, agent, TransferTypeEnum.REFUND);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效");
//                    }
//
//                } else if (agent == Long.parseLong(apassConfig.apassAgentYoujiazeOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdYoujiazeAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(agentId);
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(agentId + "", preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, Long.parseLong(transOutId), targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag =oceanAdTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.REFUND, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_YOUJIAZE, bizRequestNo, agentId, mediumId, Long.parseLong(transOutId), targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽广告 toke 已失效。", mediumId);
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_YOUJIAZE, custResponsePhone, custResponseMail, agent, TransferTypeEnum.REFUND);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentYoujiazeOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanYoujiazegAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(agentId);
//
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(agentId + "", preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, Long.parseLong(transOutId), targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag =oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.REFUND, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_YOUJIAZE, bizRequestNo, agentId, mediumId, Long.parseLong(transOutId), targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanSempleDomainName, 1);
//
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽千川 toke 已失效。", mediumId);
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_YOUJIAZE, custResponsePhone, custResponseMail, agent, TransferTypeEnum.REFUND);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentBoxinOcean)&& accountClass == Long.parseLong(apassConfig.apassAccountClassOceanAd)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanAdBoxinAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(agentId);
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(agentId + "", preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_BOXIN, mediumId, Long.parseLong(transOutId), targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag = oceanAdTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.REFUND, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanAdTransferService.createTransfer(BaseConstant.AGENT_TYPE_BOXIN, bizRequestNo, agentId, mediumId, Long.parseLong(transOutId), targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanAdTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_BOXIN, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanBoxinDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽广告 toke 已失效。", mediumId);
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_AD, BaseConstant.AGENT_TYPE_BOXIN, custResponsePhone, custResponseMail, agent, TransferTypeEnum.REFUND);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "AdToken失效");
//                    }
//                } else if (agent == Long.parseLong(apassConfig.apassAgentBoxinOcean) && accountClass == Long.parseLong(apassConfig.apassAccountClassOceanQianchuan)) {
//                    if (redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY.concat(mediumId))) {
//                        Long agentId = Long.parseLong(baseConfig.oceanQianchuanBoxinAgentId);
//                        List<Long> targetAccountIdList = new ArrayList<>();
//                        targetAccountIdList.add(agentId);
//                        Map<String, String> transferDetailMap = new HashMap<>();
//                        transferDetailMap.put(agentId + "", preReturnAmount + "");
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_BOXIN, mediumId, Long.parseLong(transOutId), targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        if(queryCanTransferResult == null){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        List<Map<String, Object>> targetAccountList = new ArrayList<>();
//                        boolean flag =oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, preReturnAmount, roomConversationId, clientId, atList, transferDetailMap, null, targetAccountList, TransferTypeEnum.REFUND, mediumPhone, mediumMail,agent,clientIp);
//                        if(!flag){
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "代理商备款余额不足");
//                            return;
//                        }
//                        //发起转账申请
//                        String bizRequestNo = UUidUtil.getUUid();
//                        String transferSerial = oceanQianchuanTransferService.createTransfer(BaseConstant.AGENT_TYPE_BOXIN, bizRequestNo, agentId, mediumId, Long.parseLong(transOutId), targetAccountList, BaseConstant.TRANSFER_DIRECTION_IN);
//                        if(StringUtils.isEmpty(transferSerial)){
//                            feishuMessageTemplateUtil.sendTransFailMsg(agent, mediumPhone, mediumMail, "失败原因：巨量接口返回失败", TransferTypeEnum.REFUND.getType());
//                            Thread.sleep(1000);
//                            updateFailStatus(addPlatformTransferList, "巨量接口返回失败");
//                            return;
//                        }
//                        //转账结果查询
//                        oceanQianchuanTransferService.queryTransferDetail(BaseConstant.AGENT_TYPE_BOXIN, mediumId, bizRequestNo, transferSerial, transferMap, baseConfig.oceanBoxinDomainName, 1);
//                    } else {
//                        log.error("用户:{}为获取到token,优嘉泽千川 toke 已失效。", mediumId);
//                        //发送飞书消息
//                        feishuMessageTemplateUtil.sendGetTokenFailFeishuMsg(mediumId, custResponseId, mediumPhone, mediumMail, BaseConstant.ACCOUNT_TYPE_QIANCHUAN, BaseConstant.AGENT_TYPE_BOXIN, custResponsePhone, custResponseMail, agent, TransferTypeEnum.REFUND);
//                        Thread.sleep(1000);
//                        updateFailStatus(addPlatformTransferList, "千川Token失效");
//                    }
//                } else {
//                    //发送飞书消息  媒介人工充值
//                    feishuMessageTemplateUtil.sendMediumRechagreTipMsg(agent, mediumPhone, mediumMail, TransferTypeEnum.REFUND);
//                    Thread.sleep(1000);
//                    log.info("平台为巨量引擎，但不为 千川和ad  人工充值！");
//                    updateFailStatus(addPlatformTransferList, "人工处理");
//                }
//            } else {
//                //发送飞书消息  媒介人工充值
//                feishuMessageTemplateUtil.sendMediumRechagreTipMsg(agent, mediumPhone, mediumMail, TransferTypeEnum.REFUND);
//                Thread.sleep(1000);
//                log.info("平台不为巨量引擎，人工充值！");
//                updateFailStatus(addPlatformTransferList, "人工处理");
//            }
//        } catch (Exception e) {
//            log.error("点击退款异常！{}", ExceptionUtils.getThrowables(e));
//        }
//    }
//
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
