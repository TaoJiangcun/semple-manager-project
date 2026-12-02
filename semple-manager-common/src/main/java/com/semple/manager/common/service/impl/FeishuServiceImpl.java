//package com.semple.manager.common.service.impl;
//
//
//import com.lark.oapi.Client;
//import com.lark.oapi.core.utils.Jsons;
//import com.lark.oapi.service.contact.v3.model.BatchGetIdUserReq;
//import com.lark.oapi.service.contact.v3.model.BatchGetIdUserReqBody;
//import com.lark.oapi.service.contact.v3.model.BatchGetIdUserResp;
//import com.lark.oapi.service.contact.v3.model.BatchGetIdUserRespBody;
//import com.lark.oapi.service.contact.v3.model.UserContactInfo;
//import com.lark.oapi.service.im.v1.model.CreateImageReq;
//import com.lark.oapi.service.im.v1.model.CreateImageReqBody;
//import com.lark.oapi.service.im.v1.model.CreateImageResp;
//import com.lark.oapi.service.im.v1.model.CreateImageRespBody;
//import com.lark.oapi.service.im.v1.model.CreateMessageReq;
//import com.lark.oapi.service.im.v1.model.CreateMessageReqBody;
//import com.lark.oapi.service.im.v1.model.CreateMessageResp;
//import com.semple.manager.base.vo.req.AddTransferTotalReqVo;
//import com.semple.manager.base.vo.req.AddTransferTransaReqVo;
//import com.semple.manager.common.config.BaseConfig;
//import com.semple.manager.common.constants.BaseConstant;
//import com.semple.manager.common.entity.AccountInfoBean;
//import com.semple.manager.common.entity.QueryCanTransferResultBean;
//import com.semple.manager.common.entity.QueryTransferBalance;
//import com.semple.manager.common.enums.ExceptionEnum;
//import com.semple.manager.common.service.FeishuService;
//import com.semple.manager.common.service.OceanAdApiService;
//import com.semple.manager.common.service.OceanAdTransferService;
//import com.semple.manager.common.service.OceanQianchuanService;
//import com.semple.manager.common.service.OceanQianchuanTransferService;
//import com.semple.manager.common.util.*;
//import com.semple.manager.out.vo.req.MessageCallbackReqVo;
//import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
//import com.semple.manager.utils.enums.ResponseExceptionEnum;
//import com.semple.manager.utils.util.HttpClientUtils;
//import com.semple.manager.utils.util.JsonUtils;
//import com.semple.manager.utils.util.Result;
//import com.semple.manager.utils.util.ThreadPoolUtil;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.exception.ExceptionUtils;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.redisson.api.RLock;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.util.CollectionUtils;
//
//import java.io.File;
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//import java.util.concurrent.ThreadPoolExecutor;
//import java.util.concurrent.TimeUnit;
//
///**
// * @ClassName: FeishuServiceImpl
// * @Description:
// * @Author: qinjing
// * @Date:2024/5/22 9:44
// * @Version: 1.0
// */
//
//@Service
//@Slf4j
//public class FeishuServiceImpl implements FeishuService {
//
//        @Autowired
//        private RedisUtils redisUtils;
//
//        @Autowired
//        GetToken getToken;
//
//        @Autowired
//        private BaseConfig baseConfig;
//
//        @Autowired
//        private ApacheHttpClientUtil httClientUtil;
//
//        @Autowired
//        private RedissonClientTemplate redissonClientTemplate;
//
//
//        @Autowired
//        private OceanQianchuanService oceanQianchuanAbstractServiceImpl;
//
//        @Autowired
//        private OceanAdApiService oceanAdApiAbstractServiceImpl;
//
//        @Autowired
//        private OceanAdTransferService oceanAdTransferService;
//
//        @Autowired
//        private OceanQianchuanTransferService oceanQianchuanTransferService;
//
//
//
//
//        public void msgCallback(MessageCallbackReqVo reqVo) {
//            Map<String, Object> json = reqVo.getData();
//            String clientId = reqVo.getClient_id();//本地的第几个微信群
//            String clientName = getClientName(clientId);
//            switch (reqVo.getType()) {
//                case "WW_RECV_TEXT_MSG":  //收到文本消息
//                    //去掉空格或者换行符
//                    String content = String.valueOf(json.get("content")).replaceAll("\\s|\\r|\\n", "");
//                    String roomConversationId = String.valueOf(json.get("conversation_id"));
//                    String senderName = String.valueOf(json.get("sender_name"));
//                    String sender = String.valueOf(json.get("sender"));
//                    if (MsgMatcherUtil.wxRechargeMsgMatch(content, clientName)) {
//                        //充值
//                        rechargeMsgDeal(content, roomConversationId, sender, reqVo.getClient_id());
//                    } else if (MsgMatcherUtil.wxRefundMsgMatch(content, clientName)) {
//                        //退款
//                        refundMsgDeal(content, roomConversationId, sender, clientId);
//                    } else if (MsgMatcherUtil.wxCashMsgMatch(content, clientName)) {
//                        cashMsgDeal(content, roomConversationId, sender, clientId);
//                    } else if (MsgMatcherUtil.wxRefundAndReturnPMsgMatch(content, clientName)) {
//                        //退款 +返点
//                        refundAndReturnPMsgDeal(content, roomConversationId, sender, clientId);
//                    } else if (MsgMatcherUtil.userBindingMsgMatch(content, clientName)) {
//                        //绑定广告账户
//                        userBindingMsgDeal(content, roomConversationId, sender, clientId);
//                    } else if (MsgMatcherUtil.queryAccountBalanceMsgMatch(content, clientName)) {
//                        //查询广告账户余额
//                        queryAccountBalanceMsgDeal(content, roomConversationId, sender, clientId);
//                    } else if (MsgMatcherUtil.transferTransationMsgMatch(content, clientName)) {
//                        //转账
//                        transferTransationMsgDeal(content, roomConversationId, senderName, clientId);
//                    } else {
//                        log.info("未匹配到的消息 content:{}", content);
//                        if (content.contains("【账户退款】") || content.contains("【账户充值】") || content.contains("【绑定客户】") || content.contains("【查询账户余额】")) {
//                            List<String> atList = new ArrayList<>();
//                            atList.add(sender);
//                            //发送消息提示
//                            sendWxMessage("消息格式不符合！", roomConversationId, clientId, "at", atList);
//                        }
//                    }
//                    break;
//                case "WW_NOTIFY_ADD_ROOM_MEMBER_MSG": //收到群聊添加群成员消息
//                    break;
//                case "WW_NOTIFY_CHANGE_ROOM_NAME_MSG": //收到群名称更改消息
//                    //添加微信群
////                addWechatRoom("",String.valueOf(json.get("room_name")), String.valueOf(json.get("room_conversation_id")), reqVo.getClient_id());
//                    break;
//                case "WW_NOTIFY_ADD_ROOM_MSG":  //收到创建群消息
//                    break;
//                default:
//                    break;
//            }
//        }
//
//
//        /***
//         * 转账申请消息处理
//         * @author aofaming
//         * @date 2024/5/13 17:09
//         * @param content
//         * @param roomConversationId
//         * @param senderName
//         * @param clientId
//
//         */
//        private void transferTransationMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//            String payAccoutIdStrRegx = "转账账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String payAccoutIdRegx1 = "[a-zA-Z0-9]+";
//            String payAccoutIdRegx2 = "\\d+";
//            String payAccountIdStr = MsgMatcherUtil.getMatcher(payAccoutIdStrRegx, content);
//
//            String payAccountId = MsgMatcherUtil.getMatcher(payAccoutIdRegx1, payAccountIdStr);
//            if (StringUtils.isBlank(payAccountId)) {
//                payAccountId = MsgMatcherUtil.getMatcher(payAccoutIdRegx2, payAccountIdStr);
//            }
//            String collectAccoutIdStrRegx = "收款账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String collectAccoutIdRegx1 = "[a-zA-Z0-9]+";
//            String collectAccoutIdRegx2 = "\\d+";
//
//            List<String> collectAccountIdStrList = MsgMatcherUtil.getMatchers(collectAccoutIdStrRegx, content);
//            List<String> collectAccountIdList = new ArrayList<>();
//            List<Long> targetAccountIdList = new ArrayList<>();
//            for (String str : collectAccountIdStrList) {
//                String collectAccountId = MsgMatcherUtil.getMatcher(collectAccoutIdRegx1, str);
//                if (StringUtils.isBlank(collectAccountId)) {
//                    collectAccountId = MsgMatcherUtil.getMatcher(collectAccoutIdRegx2, str);
//                }
//                if (!StringUtils.isEmpty(collectAccountId)) {
//                    collectAccountIdList.add(collectAccountId);
//                    targetAccountIdList.add(Long.parseLong(collectAccountId));
//                }
//            }
//
//            String collectAmountStrRegx = "收款金额(\\：|\\:){1}(\\d|\\.)*";
//            List<String> collectAmountStrList = MsgMatcherUtil.getMatchers(collectAmountStrRegx, content);
//            List<String> collectAccountAmountList = new ArrayList<>();
//            //转账总金额
//            BigDecimal totalAmount = new BigDecimal("0");
//            for (String collectAmountStr : collectAmountStrList) {
//                String amount = MsgMatcherUtil.getMatcher("(\\d|\\.)+", collectAmountStr);
//                if (!StringUtils.isEmpty(amount)) {
//                    collectAccountAmountList.add(amount);
//                    totalAmount = totalAmount.add(new BigDecimal(amount));
//                }
//
//            }
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            if (StringUtils.isEmpty(payAccountId) || CollectionUtils.isEmpty(collectAccountIdList) || CollectionUtils.isEmpty(collectAccountAmountList)) {
//                log.error("消息格式不对，解析出错，消息内容：{}", content);
//                sendWxMessage("消息格式不符合！", roomConversationId, clientId, "at", atList);
//                return;
//            }
//
//            StringBuilder redisKey = new StringBuilder(BaseConstant.WORK_WECHAT_CUST_TRANSFER_KEY + "" + payAccountId + ":");
//
//            StringBuilder urlKey = new StringBuilder(payAccountId + "_");
//            Map<String, String> transferDetailMap = new HashMap<>();
//            if (targetAccountIdList.size() == collectAccountAmountList.size()) {
//                for (int l = 0; l < collectAccountIdStrList.size(); l++) {
//                    transferDetailMap.put(collectAccountIdStrList.get(l), collectAccountAmountList.get(l));
//                    redisKey.append(collectAccountIdStrList.get(l)).append(":");
//                    urlKey.append(collectAccountIdStrList.get(l)).append("_");
//                }
//            }
//            Long timestamp = System.currentTimeMillis();
//            redisKey.append(timestamp);
//            urlKey.append(timestamp);
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("transferOutAccountId", payAccountId);
//            paramJson.put("transferOutWeCHatId", roomConversationId);
//            paramJson.put("transferInAccountId", collectAccountAmountList);
//            paramJson.put("amount", totalAmount.toString());
//            String data = JsonUtils.toJson(paramJson);
//            try {
//                //调用飞书 apass 获取账户信息 todo
//                String result = HttpClientUtils.doPost(baseConfig.feishuGetTransferAccountInfoUrl, data, headers);
//                JSONObject jsonObject = new JSONObject(result);
//                String code = jsonObject.getString("code");
//                if (code.equals("0")) {
//                    JSONObject dataJson = jsonObject.getJSONObject("data");
//                    Map<String, Object> transferMap = new HashMap<>();
//                    Map<String, Object> transferOutMap = new HashMap<>();
//                    //转入
//                    JSONArray transferInJsonArray = dataJson.getJSONArray("varList_8664ac18451");
//
//                    //转出
//                    JSONArray transferOutJsonArray = dataJson.getJSONArray("varList_806a84de67b");
//                    //转出账户分类
//                    String transferOutAccountClass = transferOutJsonArray.getJSONObject(0).getString("accountClassification");
//                    //转账方代理商
//                    String transferOutAgent = transferOutJsonArray.getJSONObject(0).getString("agent");
//                    //转账方营销平台
//                    String transferOutMarketingPlatform = transferOutJsonArray.getJSONObject(0).getString("marketingPlatform");
//                    //转账方行业分类
//                    String transferOutIndustryClass = transferOutJsonArray.getJSONObject(0).getString("industryClassification");
//                    //转账方备款账户id
//                    String transferOutReserveAccountId = transferOutJsonArray.getJSONObject(0).getString("reserveAccountId");
//                    //转账方系统标签
//                    String transferOutSystemTags = transferOutJsonArray.getJSONObject(0).getString("systemTags");
//                    //转账方所属客户Id
//                    String transferOutCustomerId = transferOutJsonArray.getJSONObject(0).getString("customerId");
//                    //转账方平台
//                    String transferOutPf = transferOutMarketingPlatform.concat("-").concat(transferOutAccountClass);
//
//                    transferOutMap.put("advertiserId", payAccountId);
//                    transferOutMap.put("platform", transferOutMarketingPlatform);
//                    transferOutMap.put("agent", transferOutAgent);
//                    transferOutMap.put("industryClass", transferOutIndustryClass);
//                    transferOutMap.put("systemTag", transferOutSystemTags);
//                    transferOutMap.put("custId", transferOutCustomerId);
//                    transferOutMap.put("reserveFund", transferOutReserveAccountId);
//                    transferOutMap.put("preReturnAmount", totalAmount);
//
//
//                    BigDecimal transferOutReturnAmount = new BigDecimal(0);
//                    for (int k = 0; k < transferOutJsonArray.length(); k++) {
//                        JSONObject transferOutJson = transferOutJsonArray.getJSONObject(k);
//                        BigDecimal rebate = transferOutJson.getBigDecimal("rebate");
//                        BigDecimal amount = transferOutJson.getBigDecimal("amount");
//                        transferOutReturnAmount = transferOutReturnAmount.add(amount.divide(rebate));
//                    }
//
//                    transferOutMap.put("postReturnAmount", transferOutReturnAmount);
//                    transferOutMap.put("tranType", "1");
//                    transferOutMap.put("tranType", "1");
//
//                    BigDecimal transferInReturnAmount = new BigDecimal(0);
//
//                    StringBuilder collectAccountStr = new StringBuilder();
//
//
//                    StringBuilder transferApplyStr = new StringBuilder("\n");
//
//                    transferApplyStr.append("【转账账户申请】\n");
//                    transferApplyStr.append("转账平台: " + transferOutPf + "");
//                    transferApplyStr.append("转账账户ID: " + payAccountId + "");
//                    transferApplyStr.append("账户币: " + totalAmount + "");
//                    transferApplyStr.append("现金金额: " + transferOutReturnAmount + "");
//
//
//                    StringBuilder reserverAccountSelectStr = new StringBuilder();
//                    reserverAccountSelectStr.append("【备款账户选择】\n");
//                    reserverAccountSelectStr.append("系统查询到你的收款方存在多个备款账户,请选择对应备款账户\n");
//
//                    boolean isSendReserverAccountSelect = false;
//
//                    String mediumId = null;
//                    String mediumName = null;
//                    List<Map<String, Object>> transefInList = new ArrayList<>();
//                    for (int i = 0; i < transferInJsonArray.length(); i++) {
//
//                        Map<String, Object> transferInMap = new HashMap<>();
//                        JSONObject transferInJsonObject = transferInJsonArray.getJSONObject(i);
//                        String advertisementId = transferInJsonObject.getString("advertisementId");
//                        JSONArray taransInArray = transferInJsonObject.getJSONArray("taransInArr");
//                        String transferInAccountClass = taransInArray.getJSONObject(0).getString("accountClassification");
//                        String transferInMarketingPlatform = taransInArray.getJSONObject(0).getString("marketingPlatform");
//                        String pointType = taransInArray.getJSONObject(0).getString("pointType");
//                        String adAccountId = taransInArray.getJSONObject(0).getString("adAccountId");
//                        String customerId = taransInArray.getJSONObject(0).getString("customerId");
//                        String systemTags = taransInArray.getJSONObject(0).getString("systemTags");
//                        String transferInAgent = taransInArray.getJSONObject(0).getString("agent");
//                        String transferInIndustryClass = taransInArray.getJSONObject(0).getString("industryClassification");
//                        mediumId = taransInArray.getJSONObject(0).getString("mediumId");
//                        mediumName = taransInArray.getJSONObject(0).getString("mediumName");
//                        String transferInReserveAccountId = taransInArray.getJSONObject(0).getString("reserveAccountId");
//
//
//                        transferInMap.put("advertiserId", advertisementId);
//                        transferInMap.put("platform", transferInMarketingPlatform);
//                        transferInMap.put("agent", transferInAgent);
//                        transferInMap.put("industryClass", transferInIndustryClass);
//                        transferInMap.put("systemTag", systemTags);
//                        transferInMap.put("custId", customerId);
//                        transferInMap.put("reserveFund", transferOutReserveAccountId);
//                        transferInMap.put("preReturnAmount", totalAmount);
//                        if (taransInArray.length() > 1) {
//                            reserverAccountSelectStr.append("收款账户ID：" + advertisementId + " \n");
//                            isSendReserverAccountSelect = true;
//                            for (int n = 0; n < taransInArray.length(); n++) {
//                                String reserveAccountName = taransInArray.getJSONObject(i).getString("reserveAccountName");
//                                String reserveAccountMoney = taransInArray.getJSONObject(i).getString("reserveAccountMoney");
//                                String reserveAccountType = taransInArray.getJSONObject(i).getString("reserveAccountType");
//                                if (reserveAccountType.equals("公户账户")) {
//                                    reserverAccountSelectStr.append("备款（对公）：" + reserveAccountName + " , " + reserveAccountMoney + " \n");
//                                } else if (reserveAccountType.equals("私人账户")) {
//                                    reserverAccountSelectStr.append("备款（对私）：" + reserveAccountName + " , " + reserveAccountMoney + " \n");
//                                } else {
//                                    reserverAccountSelectStr.append("备款 ：" + reserveAccountName + " , " + reserveAccountMoney + " \n");
//                                }
//                            }
//                        } else {
//
//                            transferInMap.put("reserveFund", transferInReserveAccountId);
//                        }
//                        String pf = transferInMarketingPlatform.concat("-").concat(transferInAccountClass);
//                        collectAccountStr.append("收款平台：" + pf + " \n");
//
//                        //判断转账方和收款方 转账账户类型是否一致
//                        if (transferOutAccountClass.equals(transferInAccountClass)) {
//                            String msg = "【转账失败提醒】\n 失败原因：转账账户与收款账户类型不一致 \n 转账账户类型：" + transferOutAccountClass + "\n  收款账户类型：" + transferInAccountClass;
//                            sendWxMessage(msg, roomConversationId, clientId, "at", atList);
//                            return;
//                        }
//
//
//                        BigDecimal returnPoint = BigDecimal.ZERO;
//                        //如果对私返点不为空，对公返点为空，则返点为对私返点
//                        if (!taransInArray.getJSONObject(0).isNull("privateRebate") && taransInArray.getJSONObject(0).isNull("corporateRebate")) {
//                            returnPoint = taransInArray.getJSONObject(0).getBigDecimal("privateRebate");
//                        } else if (taransInArray.getJSONObject(0).isNull("privateRebate") && !taransInArray.getJSONObject(0).isNull("corporateRebate")) {
//                            //如果私返点为空，对公返点不为空，则返点为对公返点
//                            returnPoint = taransInArray.getJSONObject(0).getBigDecimal("privateRebate");
//                        } else {
//                            log.error("获取账户信息时，对公，对私返点都为空，无法获取到返点！");
//                            return;
//                        }
//
//                        transferInMap.put("returnPoint", returnPoint);
//                        BigDecimal acctCoinbd = new BigDecimal(transferDetailMap.get(advertisementId));
//                        collectAccountStr.append("收款账户ID：" + advertisementId + " \n");
//                        collectAccountStr.append("收款金额：" + acctCoinbd + " \n");
//                        BigDecimal pointAmount = BigDecimal.ZERO;
//                        if (pointType.equals("返点-现金点")) {
//                            //现金点 充值账户币*(1-返点/100)
//                            pointAmount = acctCoinbd.multiply(BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100))));
//                        } else if (pointType.equals("返点-货点")) {
//                            //货点 充值账户币/(1+货点/100)
//                            pointAmount = acctCoinbd.divide(BigDecimal.ONE.add(returnPoint.divide(new BigDecimal(100))), 2, BigDecimal.ROUND_HALF_UP);
//                        } else if (pointType.equals("服务费-总金额")) {
//                            //现金金额 = 充值账户币(1-返点/100)
//                            pointAmount = acctCoinbd.subtract(acctCoinbd.multiply(returnPoint).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP));
//                        } else if (pointType.equals("服务费-充值金额")) {
//                            //现金金额 = 充值账户币(1+返点/100)
//                            pointAmount = acctCoinbd.add(acctCoinbd.multiply(returnPoint).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP));
//                        } else {
//                            log.error("获取账户信息时，返点类型异常，无法获取到返点类型！");
//                            return;
//                        }
//
//                        collectAccountStr.append("返点后收款金额：" + pointAmount + " \n");
//                        collectAccountStr.append("返点：" + returnPoint + "\n");
//                        transferInReturnAmount = transferInReturnAmount.add(pointAmount);
//                    }
//
//                    transferOutMap.put("mediumId", mediumId);
//                    transferOutMap.put("mediumName", mediumName);
//
//                    if (transferOutReturnAmount.compareTo(transferInReturnAmount) < 0) {
//                        String msg = "【转账失败提醒】\n 失败原因：转账账户余额不足 \n 转账平台：" + transferOutPf + "\n  转账账户ID：" + payAccountId + "\n 账户币：" + totalAmount + " \n 现金金额：" + transferOutReturnAmount + "\n" + collectAccountStr.toString();
//                        sendWxMessage(msg, roomConversationId, clientId, "at", atList);
//                        return;
//                    }
//
//
//                    //如果收款方存在多个备款账户，需要发送消息用确认备款账户
//                    if (isSendReserverAccountSelect) {
//                        sendWxMessage(reserverAccountSelectStr.toString(), roomConversationId, clientId, "at", atList);
//                        return;
//                    }
//
//                    Long accountId = Long.parseLong(payAccountId);
//
//
//                    List<AccountInfoBean> acctInfoList = null;
//                    String transferUrl = null;
//
//
//                    AddTransferTotalReqVo addTransferTotalReqVo = new AddTransferTotalReqVo();
//                    addTransferTotalReqVo.setAmount(totalAmount);
//                    if (transferOutAccountClass.equals("巨量千川") && transferOutAgent.equals("武汉星裴科技有限公司")) {
//                        //获取最大可转金额
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, accountId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        //checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, transferApplyStr, addTransferTotalReqVo, accountId);
//
//                        GetAdvAcctInfoRespVo  advAcctInfo = oceanQianchuanAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, accountId);
//
//                        transferUrl = baseConfig.oceanSempleDomainName + "out/feishu/sendTransferMsg.do";
//
//                    } else if (transferOutAccountClass.equals("巨量广告") && transferOutAgent.equals("武汉星裴科技有限公司")) {
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, accountId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        //checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, transferApplyStr, addTransferTotalReqVo, accountId);
//
//
//                        GetAdvAcctInfoRespVo advAcctInfo = oceanAdApiAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_SEMPLE, mediumId, accountId);
//                        transferUrl = baseConfig.oceanSempleDomainName + "out/feishu/sendTransferMsg.do";
//
//                    } else if (transferOutAccountClass.equals("巨量千川") && transferOutAgent.equals("武汉优嘉泽网络科技有限公司")) {
//
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanQianchuanTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, accountId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        //oceanQianchuanTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, transferApplyStr, addTransferTotalReqVo, accountId);
//
//
//                        GetAdvAcctInfoRespVo  advAcctInfo = oceanQianchuanAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, accountId);
//                        transferUrl = baseConfig.oceanYoujiazeDomainName + "out/feishu/sendTransferMsg.do";
//
//                    } else if (transferOutAccountClass.equals("巨量广告") && transferOutAgent.equals("武汉优嘉泽网络科技有限公司")) {
//
//                        List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, accountId, targetAccountIdList, BaseConstant.TRANSFER_DIRECTION_IN,1);
//
//                        //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
//                        //oceanAdTransferService.checkTransferAmount(queryCanTransferResult, totalAmount, roomConversationId, clientId, atList, transferDetailMap, transferApplyStr, addTransferTotalReqVo, accountId);
//
//                        GetAdvAcctInfoRespVo  advAcctInfo = oceanAdApiAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_YOUJIAZE, mediumId, accountId);
//
//                        transferUrl = baseConfig.oceanYoujiazeDomainName + "out/feishu/sendTransferMsg.do";
//
//                    } else if (transferOutAccountClass.equals("小红书")) {
//
//
//                    }
//                    //如果转账账户被封停
//                    if (!CollectionUtils.isEmpty(acctInfoList)) {
//                        if (acctInfoList.get(0).getStatus().equals("STATUS_LIMIT")) {
//                            String msg = "【转账失败提醒】\n 失败原因：转账账户已被封停 \n 转账平台：" + transferOutPf + "\n  转账账户ID：" + accountId;
//                            sendWxMessage(msg, roomConversationId, clientId, "at", atList);
//                            return;
//                        }
//                    }
//
//                    transferMap.put("addTransferTotalReqVo", addTransferTotalReqVo);
//                    transferApplyStr.append(collectAccountStr.toString());
//                    transferUrl = transferUrl + "?key=" + urlKey;
//                    transferApplyStr.append("确认转账请点击链接：" + transferUrl + "\n");
//                    transferApplyStr.append("若信息有误请重新发送指令\n");
//                    redisUtils.setObjex(redisKey.toString(), transferMap, 7200);
//                } else if (code.equals("40002")) {
//                    String textContent = "获取客户失败";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40004")) {
//                    String textContent = "数据错误，联系管理员";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else {
//                    log.error("调用星裴管理系统，获取客户信息失败!");
//                }
//            } catch (Exception e) {
//                log.error("获取转账客户信息异常！{}", ExceptionUtils.getThrowables(e));
//            }
//        }
//
//
////        private void checkTransferAmount(List<QueryCanTransferResultBean> queryCanTransferResult, BigDecimal totalAmount, String roomConversationId, String clientId, List<String> atList, Map<String, String> transferDetailMap, StringBuilder sb, AddTransferTotalReqVo addTransferTotalReqVo, Long accountId) {
////            QueryCanTransferResultBean queryCanTransferResultBean = queryCanTransferResult.get(0);
////            List<CollectTransferDetailBean> collectList = queryCanTransferResultBean.getCollectList();
////            List<AddTransferTransaReqVo> capitalList = new ArrayList<>();
////            //如果减款方支持授信通用和预付通用
////            if (queryCanTransferResultBean.getPaySupportCredit() && queryCanTransferResultBean.getPaySupportPrepay()) {
////                //如果转账总金额大于减款方可转出总金额（授信通用+预付通用）
////                if (totalAmount.compareTo(queryCanTransferResultBean.getPayTotalAmountLimit()) > 0) {
////                    sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + queryCanTransferResultBean.getPayTotalAmountLimit(), roomConversationId, clientId, "at", atList);
////                    return;
////                }
////                sb.append("最大可转账金额：" + queryCanTransferResultBean.getPayTotalAmountLimit() + "\n");
////                for (CollectTransferDetailBean collect : collectList) {
////                    String collectAmount = transferDetailMap.get(collect.getCollectAccountId() + "");
////                    BigDecimal collectAmountBd = new BigDecimal(collectAmount);
////
////                    AddTransferTransaReqVo addTransferTransaReqVo = new AddTransferTransaReqVo();
////                    addTransferTransaReqVo.setTranOutAccountId(accountId);
////                    addTransferTransaReqVo.setTranInAccountId(collect.getCollectAccountId());
////                    addTransferTransaReqVo.setAmount(collectAmountBd);
////                    //如果收款方 支持授信通用和预付通用
////                    if (collect.getCollectSupportCredit() && collect.getCollectSupportPrepay()) {
////                        // 收款金额 大于 最大可转入金额 （授信通用+预付通用）
////                        if (collectAmountBd.compareTo(collect.getCollectTotalAmountLimit()) > 0) {
////                            log.error("转账失败：转账方和收款方 都支持授信通用和预付通用，收款金额大于收款方最大可以转入金额！  收款金额 {} ，预付通用：{}，授信通用：{}", collectAmountBd, collect.getCollectSupportPrepay(), collect.getCollectSupportCredit());
////                            sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + collect.getCollectTotalAmountLimit(), roomConversationId, clientId, "at", atList);
////                            return;
////                        }
////
////                        //如果收款金额大于 收款方授信通用金额
////                        if (collectAmountBd.compareTo(collect.getCreditGeneral()) > 0) {
////                            addTransferTransaReqVo.setCreditGeneral(collect.getCreditGeneral());
////                            addTransferTransaReqVo.setPrepayGeneral(collectAmountBd.subtract(collect.getCreditGeneral()));
////                        } else if (collectAmountBd.compareTo(collect.getCreditGeneral()) < 0 || collectAmountBd.compareTo(collect.getCreditGeneral()) == 0) {
////                            addTransferTransaReqVo.setCreditGeneral(collectAmountBd);
////                        }
////                    } else if (collect.getCollectSupportCredit() && !collect.getCollectSupportPrepay()) {
////                        //如果收款方 支持授信通用 不支持预付通用
////                        //收款金额大于 授信通用余额
////                        if (collectAmountBd.compareTo(collect.getCreditGeneral()) > 0) {
////                            log.error("转账失败：转账方（授信通用和预付通用），收款方（授信通用），收款金额大于收款方最大可以转入授信通用金额！  收款金额 {} ，授信通用：{}", collectAmountBd, collect.getCollectSupportCredit());
////                            sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + collect.getCreditGeneral(), roomConversationId, clientId, "at", atList);
////                            return;
////                        }
////                        addTransferTransaReqVo.setCreditGeneral(collectAmountBd);
////                    } else if (!collect.getCollectSupportCredit() && collect.getCollectSupportPrepay()) {
////                        //如果收款方 不支持授信通用 支持预付通用
////                        //收款金额大于 预付通用余额
////                        if (collectAmountBd.compareTo(collect.getPrepayGeneral()) > 0) {
////                            log.error("转账失败：转账方（授信通用和预付通用），收款方（预付通用），收款金额大于收款方最大可以转入预付通用金额！  收款金额 {} ，授信通用：{}", collectAmountBd, collect.getCollectSupportCredit());
////                            sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + collect.getPrepayGeneral(), roomConversationId, clientId, "at", atList);
////                            return;
////                        }
////
////                        if (collectAmountBd.compareTo(collect.getPrepayGeneral()) < 0 || collectAmountBd.compareTo(collect.getPrepayGeneral()) == 0) {
////                            addTransferTransaReqVo.setPrepayGeneral(collectAmountBd);
////                        }
////                    } else if (!collect.getCollectSupportCredit() && !collect.getCollectSupportPrepay()) {
////                        //如果收款方 不支持授信通用 不支持预付通用
////                        //收款金额大于 预付通用余额
////                        log.error("转账失败：转账方（授信通用和预付通用），收款方（不支持授信通用和不支持预付通用）");
////                        sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：0 ", roomConversationId, clientId, "at", atList);
////                        return;
////                    }
////                    capitalList.add(addTransferTransaReqVo);
////                }
////            } else if (queryCanTransferResultBean.getPaySupportCredit() && !queryCanTransferResultBean.getPaySupportPrepay()) {
////                //如果减款方支持授信通用,不支持预付通用
////                //如果转账总金额大于减款方可转出预付通用余额
////                if (totalAmount.compareTo(queryCanTransferResultBean.getCreditGeneral()) > 0) {
////                    log.error("转账失败：转账方（授信通用），转账金额大于转账方最大可以转出授信通用金额！  转账金额 {} ，授信通用：{}", totalAmount, queryCanTransferResultBean.getCreditGeneral());
////                    sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + queryCanTransferResultBean.getCreditGeneral(), roomConversationId, clientId, "at", atList);
////                    return;
////                }
////                sb.append("最大可转账金额：" + queryCanTransferResultBean.getCreditGeneral() + "\n");
////                for (CollectTransferDetailBean collect : collectList) {
////                    String collectAmount = transferDetailMap.get(collect.getCollectAccountId() + "");
////                    BigDecimal collectAmountBd = new BigDecimal(collectAmount);
////
////                    AddTransferTransaReqVo addTransferTransaReqVo = new AddTransferTransaReqVo();
////                    addTransferTransaReqVo.setTranOutAccountId(accountId);
////                    addTransferTransaReqVo.setTranInAccountId(collect.getCollectAccountId());
////                    addTransferTransaReqVo.setAmount(collectAmountBd);
////                    //如果收款方支持 授信通用余额 和预付通用余额 ，此时只支持授信通用余额资金类型
////                    if ((collect.getCollectSupportCredit() && collect.getCollectSupportPrepay()) || (collect.getCollectSupportCredit() && !collect.getCollectSupportPrepay())) {
////                        if (collectAmountBd.compareTo(collect.getCreditGeneral()) > 0) {
////                            log.error("转账失败：转账方（授信通用），收款方（授信通用+预付通用）收款方金额大于收款方最大可以转入授信通用金额！  收款金额 {} ，授信通用：{}", collectAmountBd, collect.getCreditGeneral());
////                            sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + collect.getCreditGeneral(), roomConversationId, clientId, "at", atList);
////                            return;
////                        }
////                        addTransferTransaReqVo.setCreditGeneral(collectAmountBd);
////                    } else if ((!collect.getCollectSupportCredit() && collect.getCollectSupportPrepay()) || (!collect.getCollectSupportCredit() && !collect.getCollectSupportPrepay())) {
////                        //如果收款方支持 不支持授信通用余额 和支持预付通用余额 ，此时不支持转账
////                        sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：0", roomConversationId, clientId, "at", atList);
////                        return;
////                    }
////                    capitalList.add(addTransferTransaReqVo);
////                }
////            } else if (!queryCanTransferResultBean.getPaySupportCredit() && queryCanTransferResultBean.getPaySupportPrepay()) {
////                //如果减款方不支持授信通用,支持预付通用
////                //如果转账金额大于预付通用余额
////                if (totalAmount.compareTo(queryCanTransferResultBean.getPrepayGeneral()) > 0) {
////                    log.error("转账失败：转账方（预付通用），转账金额大于转账方最大可以转出预付通用金额！  转账金额 {} ，预付通用：{}", totalAmount, queryCanTransferResultBean.getPrepayGeneral());
////                    sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + queryCanTransferResultBean.getPrepayGeneral(), roomConversationId, clientId, "at", atList);
////                    return;
////                }
////                sb.append("最大可转账金额：" + queryCanTransferResultBean.getPrepayGeneral() + "\n");
////                for (CollectTransferDetailBean collect : collectList) {
////                    String collectAmount = transferDetailMap.get(collect.getCollectAccountId() + "");
////                    BigDecimal collectAmountBd = new BigDecimal(collectAmount);
////                    AddTransferTransaReqVo addTransferTransaReqVo = new AddTransferTransaReqVo();
////                    addTransferTransaReqVo.setTranOutAccountId(accountId);
////                    addTransferTransaReqVo.setTranInAccountId(collect.getCollectAccountId());
////                    addTransferTransaReqVo.setAmount(collectAmountBd);
////                    //如果收款方支持 授信通用余额 和预付通用余额 ，此时只支持预付通用余额资金类型
////                    if ((collect.getCollectSupportCredit() && collect.getCollectSupportPrepay()) || (!collect.getCollectSupportCredit() && collect.getCollectSupportPrepay())) {
////                        if (collectAmountBd.compareTo(collect.getPrepayGeneral()) > 0) {
////                            log.error("转账失败：转账方（预付通用）, 收款方 （预付通用余额 或者授信通用余额，预付通用余额），收款金额大于收款方最大可以转入 预付通用金额！收款金额 {} ，预付通用：{}", collectAmountBd, collect.getPrepayGeneral());
////                            sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：" + collect.getPrepayGeneral(), roomConversationId, clientId, "at", atList);
////                            return;
////
////                        }
////                        addTransferTransaReqVo.setPrepayGeneral(collectAmountBd);
////                    } else if ((!collect.getCollectSupportCredit() && !collect.getCollectSupportPrepay()) || (collect.getCollectSupportCredit() && !collect.getCollectSupportPrepay())) {
////                        log.error("转账失败：转账方（预付通用），收款方 不支持预付通用，授信通用或者 不支持预付通用 支持授信通用");
////                        sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：0", roomConversationId, clientId, "at", atList);
////                        return;
////                    }
////
////                    capitalList.add(addTransferTransaReqVo);
////                }
////            } else if (!queryCanTransferResultBean.getPaySupportCredit() && !queryCanTransferResultBean.getPaySupportPrepay()) {
////                //如果减款方不支持授信通用,不支持预付通用
////                log.error("转账失败：转账方 不支持预付通用 和授信通用");
////                sendWxMessage("【转账失败】 \n 失败原因: 转账账户最大可转金额不足 \n 最大可转金额 ：0", roomConversationId, clientId, "at", atList);
////                return;
////            }
////            addTransferTotalReqVo.setCapitalList(capitalList);
////        }
//
//        private void userBindingMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//
//            String accountIdStrRegx = "客户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String accoutIdRegx1 = "[a-zA-Z0-9]+";
//            String accoutIdRegx2 = "\\d+";
//            String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRegx, content);
//
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
//            if (StringUtils.isBlank(accountId)) {
//                accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
//            }
//
//            addWechatRoom(accountId, atList, roomConversationId, clientId);
//        }
//
//
//        private void refundAndReturnPMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//            String accountIdStrRex = "账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String accoutIdRegx1 = "[a-zA-Z0-9]+";
//            String accoutIdRegx2 = "\\d+";
//            String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRex, content);
//
//            String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
//            if (StringUtils.isBlank(accountId)) {
//                accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
//            }
//
//            String amountStrRegx = "退款金额：(\\d|\\.)*";
//
//            String amountStr = MsgMatcherUtil.getMatcher(amountStrRegx, content);
//            String amount = MsgMatcherUtil.getMatcher("(\\d|\\.)+", amountStr);
//
//
//            String refundReturnPointStrRegx = "退款返点(\\：|\\:){1}(\\d|\\.)*";
//            String refundReturnPointStr = MsgMatcherUtil.getMatcher(refundReturnPointStrRegx, content);
//
//            String refundReturnPoint = MsgMatcherUtil.getMatcher("(\\d|\\.)+", refundReturnPointStr);
//
//
//            String returnPointTypeStrRegx = "退款返点类型(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\-)*";
//            String returnPointTypeRegx = "([\\u4e00-\\u9fa5]|\\-)+";
//
//            String returnPointTypeStr = MsgMatcherUtil.getMatcher(returnPointTypeStrRegx, content);
//
//            String returnPointType = MsgMatcherUtil.getMatcher(returnPointTypeRegx, returnPointTypeStr);
//
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            if (StringUtils.isBlank(accountId) || StringUtils.isBlank(amount) || StringUtils.isBlank(refundReturnPoint) || StringUtils.isBlank(returnPointType)) {
//                log.error("消息格式不对，解析出错，消息内容：{}", content);
//                sendWxMessage("消息格式不符合！", roomConversationId, clientId, "at", atList);
//                return;
//            }
//
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("accountId", accountId);
//            paramJson.put("refundAmount", Double.parseDouble(amount));
//            paramJson.put("returnPoint", Double.parseDouble(refundReturnPoint));
//            paramJson.put("returnPointType", returnPointType);
//            paramJson.put("roomConversationId", roomConversationId);
//            String data = JsonUtils.toJson(paramJson);
//            int refoundType = 3;
//
//            try {
//                String result = HttpClientUtils.doPost(baseConfig.wechatCustRefundReturnPointUrl, data, headers);
//                JSONObject jsonObject = new JSONObject(result);
//                String code = jsonObject.getString("code");
//                if (code.equals("40000")) {
//                    JSONObject dataJson = jsonObject.getJSONObject("data");
//                    JSONObject accountInfoJson = dataJson.getJSONObject("varJson_115f0bb0110");
//                    BigDecimal refundAllCash = dataJson.getBigDecimal("varFloat_a8614d8926d");
//                    BigDecimal refundAmount = dataJson.getBigDecimal("varFloat_44b580def2c");
//                    JSONArray refundJson = dataJson.getJSONArray("varJson_a3535ac");
//                    List<Map<String, Object>> refundList = new ArrayList<>();
//                    for (int i = 0; i < refundJson.length(); i++) {
//                        JSONObject refundObject = refundJson.getJSONObject(i);
//                        Map<String, Object> dataMap = new HashMap<String, Object>();
//                        if (refundObject.isNull("rechargeID")) {
//                            dataMap.put("rechargeID", null);
//                        } else {
//                            dataMap.put("rechargeID", refundObject.getLong("rechargeID"));
//                        }
//                        dataMap.put("refundAmount", refundObject.getBigDecimal("refundAmount"));
//                        dataMap.put("refundCash", refundObject.getBigDecimal("refundCash"));
//                        dataMap.put("returnPoint", refundObject.getBigDecimal("returnPoint"));
//                        dataMap.put("returnType", refundObject.getString("returnType"));
//                        refundList.add(dataMap);
//                    }
//
//                    String agentName = accountInfoJson.getString("agentName");
//                    String accuntName = accountInfoJson.getString("accountName");
//                    String categoryName = accountInfoJson.getString("categoryName");
//                    String pf = accountInfoJson.getString("platform");
//                    String companyName = accountInfoJson.getString("companyName");
//
//                    String platform = categoryName.concat("-").concat(agentName).concat("-").concat(pf);
//                    StringBuilder sb = new StringBuilder("\n");
//
//                    String accessToken = null;
//                    BigDecimal accountBalance = BigDecimal.ZERO;
//                    List<AccountInfoBean> acctInfoList = null;
//                    if (categoryName.equals("巨量千川") && agentName.equals("武汉星裴科技有限公司")) {
//
//                        accountBalance = oceanQianchuanAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_SEMPLE, BaseConstant.SEMPLE_USER_ID, Long.parseLong(accountId));
//                        GetAdvAcctInfoRespVo  advAcctInfo = oceanQianchuanAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_SEMPLE, BaseConstant.SEMPLE_USER_ID, Long.parseLong(accountId));
//                    } else if (categoryName.equals("巨量广告") && agentName.equals("武汉星裴科技有限公司")) {
//
//                        GetAdvAcctInfoRespVo  advAcctInfo = oceanAdApiAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_SEMPLE, BaseConstant.SEMPLE_USER_ID, Long.parseLong(accountId));
//                        accountBalance = oceanAdApiAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_SEMPLE, BaseConstant.SEMPLE_USER_ID, Long.parseLong(accountId));
//                    } else if (categoryName.equals("巨量千川") && agentName.equals("武汉优嘉泽网络科技有限公司")) {
//
//                        accountBalance = oceanQianchuanAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                        GetAdvAcctInfoRespVo  advAcctInfo = oceanQianchuanAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                    } else if (categoryName.equals("巨量广告") && agentName.equals("武汉优嘉泽网络科技有限公司")) {
//                        //
//                        accountBalance = oceanAdApiAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                        GetAdvAcctInfoRespVo  advAcctInfo = oceanAdApiAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                    }
//                    if (!CollectionUtils.isEmpty(acctInfoList)) {
//                        if (acctInfoList.get(0).getStatus().equals("STATUS_LIMIT")) {
//                            sendWxMessage("该账户状态异常，请联系媒介同学手动处理！", roomConversationId, clientId, "at", atList);
//                            return;
//                        }
//                    }
//                    sb.append("退款类型：账户退款 \n");
//                    sb.append("平台：" + platform + " \n");
//                    sb.append("账户ID：" + accountId + " \n");
//                    sb.append("账户名称：" + accuntName + " \n");
//                    sb.append("退款账户币：" + refundAmount + " \n");
//                    sb.append("账户币换算现金：" + refundAllCash + " \n");
//                    sb.append("广告账户可用余额：" + accountBalance + " \n");
//                    Map<String, Object> refundMap = new HashMap<>();
//                    refundMap.put("accountID", accountId);
//                    refundMap.put("refundAllCash", refundAllCash);
//                    refundMap.put("refundAmount", refundAmount);
//                    refundMap.put("refoundType", refoundType + "");
//                    refundMap.put("banCardAdress", "");
//                    refundMap.put("bankCardNumber", "");
//                    refundMap.put("bankcardName", "");
//                    refundMap.put("data", refundList);
//                    Long timestamp = System.currentTimeMillis();
//                    String urlKey = accountId + "_" + refoundType + "_" + timestamp;
//                    String refundUrl = null;
//                    if (companyName.equals("星裴")) {
//                        refundUrl = baseConfig.oceanSempleDomainName + "out/feishu/sendRefundMsg.do?key=" + urlKey;
//                    } else {
//                        refundUrl = baseConfig.oceanYoujiazeDomainName + "out/feishu/sendRefundMsg.do?key=" + urlKey;
//                    }
//                    sb.append("确认转账请点击链接：" + refundUrl + "\n");
//                    sb.append("若信息有误请重新发送指令\n");
//                    String key = BaseConstant.WORK_WECHAT_CUST_REFUND_KEY.concat(accountId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "");
//                    redisUtils.setObjex(key, refundMap, 7200);
//                    //发送充值消息
//                    sendWxMessage(sb.toString(), roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40002")) {
//                    String textContent = "获取客户失败";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40004")) {
//                    String textContent = "数据错误，联系管理员";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else {
//                    log.error("调用星裴管理系统，获取客户信息失败!");
//                }
//
//            } catch (Exception e) {
//                log.error("获取客户信息异常！{}", ExceptionUtils.getThrowables(e));
//            }
//        }
//
//
//        private void queryAccountBalanceMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//            String accountIdStrRex = "账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String accoutIdRegx1 = "[a-zA-Z0-9]+";
//            String accoutIdRegx2 = "\\d+";
//            String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRex, content);
//
//            String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
//            if (StringUtils.isBlank(accountId)) {
//                accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
//            }
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            String url = baseConfig.advertisingAccountBalanceUrl;
//            Map<String, Object> paramJson = new HashMap<>();
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            paramJson.put("user_id", accountId);
//            paramJson.put("wx_id", roomConversationId);
//            try {
//                String data = JsonUtils.toJson(paramJson);
//                String result = HttpClientUtils.doPost(url, data, headers);
//                JSONObject jsonObject = new JSONObject(result);
//                String code = jsonObject.getString("code");
//                if (code.equals("0")) {
//                    JSONObject dataJson = jsonObject.getJSONObject("data");
//                    JSONObject varRecordEf49c9d = dataJson.getJSONObject("varRecord_1604ed6");
//
//                    if ("{}".equals(varRecordEf49c9d.toString())) {
//                        String textContent = "\\n广告账户ID：" + accountId + "\\n广告账户ID和当前客户不匹配，请确认后重新发送";
//                        sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                        return;
//                    }
//                    JSONObject lookup0777121cd75 = varRecordEf49c9d.getJSONObject("lookup_0777121cd75");
//                    String agentType = lookup0777121cd75.getString("name");
//
//                    JSONObject lookup77121cd750b = varRecordEf49c9d.getJSONObject("lookup_77121cd750b");
//                    String accountType = lookup77121cd750b.getString("name");
//                    JSONObject lookup_d90777121cd = varRecordEf49c9d.getJSONObject("lookup_d90777121cd");
//                    String platformType = lookup_d90777121cd.getString("name");
//
//                    QueryTransferBalance queryTransferBalance = new QueryTransferBalance();
//                    String accessToken = null;
//                    BigDecimal accountBalance = null;
//                    if (accountType.equals("巨量千川") && agentType.equals("武汉星裴科技有限公司")) {
//                        accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat("1774328304093204"), "accessToken");
//                        queryTransferBalance = oceanQianchuanAbstractServiceImpl.queryTransferBalance(BaseConstant.AGENT_TYPE_SEMPLE, accessToken, Long.parseLong(accountId));
//                    } else if ((accountType.equals("巨量广告") || accountType.equals("信息流")) && agentType.equals("武汉星裴科技有限公司")) {
//                        accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat("1774328304093204"), "accessToken");
//                        queryTransferBalance = oceanAdApiAbstractServiceImpl.queryTransferBalance(BaseConstant.AGENT_TYPE_SEMPLE, accessToken, Long.parseLong(accountId));
//                    } else if (accountType.equals("巨量千川") && agentType.equals("武汉优嘉泽网络科技有限公司")) {
//                        accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat("1779959893422109"), "accessToken");
//                        queryTransferBalance = oceanQianchuanAbstractServiceImpl.queryTransferBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, accessToken, Long.parseLong(accountId));
//                    } else if ((accountType.equals("巨量广告") || accountType.equals("信息流")) && agentType.equals("武汉优嘉泽网络科技有限公司")) {
//                        accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat("1779959893422109"), "accessToken");
//                        queryTransferBalance = oceanAdApiAbstractServiceImpl.queryTransferBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, accessToken, Long.parseLong(accountId));
//                    } else {
//                        if ("巨量引擎".equals(platformType)) {
//                            platformType = accountType;
//                        }
//                        String msg = "\\n广告账户ID：" + accountId + "\\n" + platformType + "广告账户暂不支持查询";
//                        log.info(msg);
//                        //发送充值消息
//                        sendWxMessage(msg, roomConversationId, clientId, "at", atList);
//                        return;
//                    }
//
//                    if (queryTransferBalance.getAccount_balance().compareTo(BigDecimal.ZERO) < 0) {
//                        queryTransferBalance.setAccount_balance(new BigDecimal(0));
//                    }
//                    String msg = "\\n广告账户ID：" + accountId + "\\n广告账户余额：" + queryTransferBalance.getTotal_transfer_amount() + "\\n最大可转金额：" + queryTransferBalance.getAccount_balance() + "\\n保证金金额：" + queryTransferBalance.getDeposit_amount();
//
//                    log.info(msg);
//                    //发送充值消息
//                    sendWxMessage(msg, roomConversationId, clientId, "at", atList);
//
//                } else {
//                    String textContent = "\\n广告账户ID：" + accountId + "\\n广告账户ID和当前客户不匹配，请确认后重新发送";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                }
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//
//        }
//
//
//        private void cashMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//            String amountStrRegx = "退款金额：(\\d|\\.)*";
//
//            String amountStr = MsgMatcherUtil.getMatcher(amountStrRegx, content);
//            String amount = MsgMatcherUtil.getMatcher("(\\d|\\.)+", amountStr);
//
//            String bankNameStrRegx = "退款金额：(\\d|\\.)*退款银行卡名称：([\\u4e00-\\u9fa5]|\\（|\\）){0,}退款银行卡卡号：";
//            String bankNameRegx = "([\\u4e00-\\u9fa5]|\\（|\\）|\\-){0,}退款银行卡卡号：";
//            String bankNameStr = MsgMatcherUtil.getMatcher(bankNameStrRegx, content);
//            String bankName = MsgMatcherUtil.getMatcher(bankNameRegx, bankNameStr).replace("退款银行卡卡号：", "");
//
//            String bankNoStrRegx = "退款银行卡卡号：\\d+";
//            String bankNoRegx = "\\d+";
//            String bankNoStr = MsgMatcherUtil.getMatcher(bankNoStrRegx, content);
//            String bankNo = MsgMatcherUtil.getMatcher(bankNoRegx, bankNoStr);
//
//            String bankAddressStrRegx = "退款银行卡开户行：([\\u4e00-\\u9fa5]|\\（|\\）|\\-){0,}";
//            String bankAddress = MsgMatcherUtil.getMatcher(bankAddressStrRegx, content).replace("退款银行卡开户行：", "");
//
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("Amount", Double.parseDouble(amount));
//            paramJson.put("banCardAdress", bankAddress);
//            paramJson.put("bankCardNumber", bankNo);
//            paramJson.put("bankcardName", bankName);
//            paramJson.put("roomConversationId", roomConversationId);
//            String data = JsonUtils.toJson(paramJson);
//            try {
//                List<String> atList = new ArrayList<>();
//                atList.add(senderName);
//                String result = HttpClientUtils.doPost(baseConfig.wechatGetCashAccountInfoUrl, data, headers);
//                JSONObject jsonObject = new JSONObject(result);
//                String code = jsonObject.getString("code");
//                if (code.equals("40000")) {
//                    JSONObject dataJson = jsonObject.getJSONObject("data");
//                    JSONObject accountJson = dataJson.getJSONObject("varJson_73740f89db2");
//                    BigDecimal balance = accountJson.getBigDecimal("balance");
//                    BigDecimal amountbd = accountJson.getBigDecimal("amount");
//                    String allowanceAccountName = accountJson.getString("AllowanceAccountName");
//                    String companyName = accountJson.getString("companyName");
//                    StringBuilder sb = new StringBuilder("\n");
//
//                    sb.append("退款类型：退现金 \n");
//                    sb.append("退款金额：" + amount + " \n");
//                    sb.append("备款账户名称：" + allowanceAccountName + " \n");
//                    sb.append("备款账户余额：" + balance + " \n");
//
//                    Map<String, Object> refundMap = new HashMap<String, Object>();
//                    refundMap.put("Amount", amountbd);
//                    refundMap.put("banCardAdress", bankAddress);
//                    refundMap.put("bankCardNumber", bankNo);
//                    refundMap.put("bankcardName", bankName);
//                    refundMap.put("roomConversationId", roomConversationId);
//                    Long timestamp = System.currentTimeMillis();
//                    String urlKey = bankNo + "_" + timestamp;
//                    String refundUrl = null;
//                    if (companyName.equals("星裴")) {
//                        refundUrl = baseConfig.oceanSempleDomainName + "out/feishu/sendCashMsg.do?key=" + urlKey;
//                    } else {
//                        refundUrl = baseConfig.oceanYoujiazeDomainName + "out/feishu/sendCashMsg.do?key=" + urlKey;
//                    }
//                    sb.append("确认转账请点击链接：" + refundUrl + "\n");
//                    sb.append("若信息有误请重新发送指令");
//                    String key = BaseConstant.WORK_WECHAT_CUST_CASH_KEY.concat(bankNo).concat(":").concat(timestamp + "");
//                    redisUtils.setObjex(key, refundMap, 7200);
//                    //发送充值消息
//                    sendWxMessage(sb.toString(), roomConversationId, clientId, "at", atList);
//
//                } else if (code.equals("40002")) {
//                    String textContent = "获取客户失败";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40004")) {
//                    String textContent = " 数据错误，请联系销售";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else {
//                    log.error("调用星裴管理系统，获取客户信息失败!");
//                }
//
//            } catch (Exception e) {
//                log.error("获取客户信息异常！{}", ExceptionUtils.getThrowables(e));
//            }
//
//        }
//
//
//        private void refundMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//
//            String accountIdStrRex = "账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String accoutIdRegx1 = "[a-zA-Z0-9]+";
//            String accoutIdRegx2 = "\\d+";
//            String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRex, content);
//
//            String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
//            if (StringUtils.isBlank(accountId)) {
//                accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
//            }
//
//            String amountStrRegx = "退款金额：(\\d|\\.)*";
//            String amountRegx = "(\\d|\\.)+";
//            String amountStr = MsgMatcherUtil.getMatcher(amountStrRegx, content);
//            String amount = MsgMatcherUtil.getMatcher(amountRegx, amountStr);
//            int refoundType = 1;
//
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            if (StringUtils.isBlank(accountId) || StringUtils.isBlank(amount)) {
//                log.error("消息格式不对，解析出错，消息内容：{}", content);
//                sendWxMessage("消息格式不符合！", roomConversationId, clientId, "at", atList);
//                return;
//            }
//
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("accountId", accountId);
//            paramJson.put("banCardAdress", "");
//            paramJson.put("bankCardNumber", "");
//            paramJson.put("bankcardName", "");
//            paramJson.put("refoundType", refoundType);
//            paramJson.put("refundAmount", Double.parseDouble(amount));
//            paramJson.put("roomConversationId", roomConversationId);
//            String data = JsonUtils.toJson(paramJson);
//            try {
//                String result = HttpClientUtils.doPost(baseConfig.wechatGetRefundAccountInfoUrl, data, headers);
//                JSONObject jsonObject = new JSONObject(result);
//                String code = jsonObject.getString("code");
//                if (code.equals("40000")) {
//                    JSONObject dataJson = jsonObject.getJSONObject("data");
//                    JSONObject accountInfoJson = dataJson.getJSONObject("varJson_115f0bb0110");
//                    BigDecimal refundAllCash = dataJson.getBigDecimal("varFloat_a8614d8926d");
//                    BigDecimal refundAmount = dataJson.getBigDecimal("varFloat_44b580def2c");
//                    JSONArray refundJson = dataJson.getJSONArray("varJson_a3535ac");
//                    List<Map<String, Object>> refundList = new ArrayList<>();
//                    for (int i = 0; i < refundJson.length(); i++) {
//                        JSONObject refundObject = refundJson.getJSONObject(i);
//                        Map<String, Object> dataMap = new HashMap<String, Object>();
//                        dataMap.put("rechargeID", refundObject.getLong("rechargeID"));
//                        dataMap.put("refundAmount", refundObject.getBigDecimal("refundAmount"));
//                        dataMap.put("refundCash", refundObject.getBigDecimal("refundCash"));
//                        dataMap.put("returnPoint", refundObject.getBigDecimal("returnPoint"));
//                        dataMap.put("returnType", refundObject.getString("returnType"));
//                        refundList.add(dataMap);
//                    }
//
//                    String agentName = accountInfoJson.getString("agentName");
//                    String acctName = accountInfoJson.getString("accountName");
//                    String categoryName = accountInfoJson.getString("categoryName");
//                    String pf = accountInfoJson.getString("platform");
//                    String companyName = accountInfoJson.getString("companyName");
//
//                    String platform = categoryName.concat("-").concat(agentName).concat("-").concat(pf);
//                    StringBuilder sb = new StringBuilder("\\n");
//
//
//                    String accessToken = null;
//                    BigDecimal accountBalance = BigDecimal.ZERO;
//                    GetAdvAcctInfoRespVo  advAcctInfo = null;
//                    if (categoryName.equals("巨量千川") && agentName.equals("武汉星裴科技有限公司")) {
//                        //
//                        accountBalance = oceanQianchuanAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_SEMPLE, BaseConstant.SEMPLE_USER_ID, Long.parseLong(accountId));
//                          advAcctInfo = oceanQianchuanAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_SEMPLE, BaseConstant.SEMPLE_USER_ID, Long.parseLong(accountId));
//                    } else if (categoryName.equals("巨量广告") && agentName.equals("武汉星裴科技有限公司")) {
//                        //
//                        accountBalance = oceanAdApiAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_SEMPLE, BaseConstant.SEMPLE_USER_ID, Long.parseLong(accountId));
//                    } else if (categoryName.equals("巨量千川") && agentName.equals("武汉优嘉泽网络科技有限公司")) {
//                        //
//                        accountBalance = oceanQianchuanAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                          advAcctInfo = oceanQianchuanAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                    } else if (categoryName.equals("巨量广告") && agentName.equals("武汉优嘉泽网络科技有限公司")) {
//                        //
//                        accountBalance = oceanAdApiAbstractServiceImpl.getAccountBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                          advAcctInfo = oceanAdApiAbstractServiceImpl.getAccountInfo(BaseConstant.AGENT_TYPE_YOUJIAZE, BaseConstant.YOUJIAZE_USER_ID, Long.parseLong(accountId));
//                    }
//                    if (advAcctInfo != null) {
//                        if (advAcctInfo.getStatus().equals("STATUS_LIMIT")) {
//                            sendWxMessage("该账户状态异常，请联系媒介同学手动处理！", roomConversationId, clientId, "at", atList);
//                            return;
//                        }
//                    }
//
//
//                    sb.append("退款类型：账户退款 \\n");
//                    sb.append("平台：" + platform + " \\n");
//                    sb.append("账户ID：" + accountId + " \\n");
//                    sb.append("账户名称：" + acctName + " \\n");
//                    sb.append("退款账户币：" + refundAmount + " \\n");
//                    sb.append("账户币换算现金：" + refundAllCash + " \\n");
//                    sb.append("广告账户可用余额：" + accountBalance + " \\n");
//                    Map<String, Object> refundMap = new HashMap<>();
//                    refundMap.put("accountID", accountId);
//                    refundMap.put("refundAllCash", refundAllCash);
//                    refundMap.put("refundAmount", refundAmount);
//                    refundMap.put("refoundType", refoundType + "");
//                    refundMap.put("banCardAdress", "");
//                    refundMap.put("bankCardNumber", "");
//                    refundMap.put("bankcardName", "");
//                    refundMap.put("data", refundList);
//                    Long timestamp = System.currentTimeMillis();
//                    String urlKey = accountId + "_" + refoundType + "_" + timestamp;
//                    String refundUrl = null;
//                    if (companyName.equals("星裴")) {
//                        refundUrl = baseConfig.oceanSempleDomainName + "out/feishu/sendRefundMsg.do?key=" + urlKey;
//                    } else {
//                        refundUrl = baseConfig.oceanYoujiazeDomainName + "out/feishu/sendRefundMsg.do?key=" + urlKey;
//                    }
//
//                    sb.append("确认转账请点击链接：" + refundUrl + "\\n");
//                    sb.append("若信息有误请重新发送指令\\n");
//                    String key = BaseConstant.WORK_WECHAT_CUST_REFUND_KEY.concat(accountId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "");
//                    redisUtils.setObjex(key, refundMap, 7200);
//                    //发送充值消息
//                    sendWxMessage(sb.toString(), roomConversationId, clientId, "at", atList);
//
//                } else if (code.equals("40004")) {
//                    String textContent = "数据错误，联系销售";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40002")) {
//                    String textContent = "获取客户失败";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40005")) {
//                    String textContent = "获取打款账户信息失败，请联系销售处理";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40006")) {
//                    String textContent = "广告账户充值订单金额小于退款金额";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40007")) {
//                    String textContent = "退备款类型未能识别";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40008")) {
//                    String textContent = "当前客户备款账户为多个，不支持退备款&退现金命令";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else {
//                    log.error("调用星裴管理系统，获取客户信息失败!");
//                }
//            } catch (Exception e) {
//                log.error("获取客户信息异常！{}", ExceptionUtils.getThrowables(e));
//            }
//
//
//        }
//
//
//        private void refundAndCashMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//
//            String accountIdStrRex = "【账户退款&退现金】账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String accoutIdRegx1 = "[a-zA-Z0-9]+";
//            String accoutIdRegx2 = "\\d+";
//            String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRex, content);
//
//            String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
//            if (StringUtils.isBlank(accountId)) {
//                accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
//            }
//
//            String amountStrRegx = "退款金额(\\：|\\:){1}(\\d|\\.)*";
//            String amountRegx = "(\\d|\\.)+";
//            String amountStr = MsgMatcherUtil.getMatcher(amountStrRegx, content);
//            String amount = MsgMatcherUtil.getMatcher(amountRegx, amountStr);
//
//            String bankNameStrRegx = "退款金额(\\：|\\:){1}(\\d|\\.)*退款银行卡名称(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\（|\\）|\\-){0,}退款银行卡卡号(\\：|\\:){1}";
//            String bankNameRegx = "([\\u4e00-\\u9fa5]|\\（|\\）|\\-){0,}退款银行卡卡号：";
//            String bankNameStr = MsgMatcherUtil.getMatcher(bankNameStrRegx, content);
//            String bankName = MsgMatcherUtil.getMatcher(bankNameRegx, bankNameStr).replace("退款银行卡卡号：", "");
//
//            String bankNoStrRegx = "退款银行卡卡号(\\：|\\:){1}\\d+";
//            String bankNoRegx = "\\d+";
//            String bankNoStr = MsgMatcherUtil.getMatcher(bankNoStrRegx, content);
//            String bankNo = MsgMatcherUtil.getMatcher(bankNoRegx, bankNoStr);
//
//            String bankAddressStrRegx = "退款银行卡开户行(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\（|\\）|\\-){0,}";
//            String bankAddress = MsgMatcherUtil.getMatcher(bankAddressStrRegx, content).replaceAll("退款银行卡开户行(\\：|\\:){1}", "");
//            int refoundType = 2;
//
//
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("accountId", accountId);
//            paramJson.put("banCardAdress", bankAddress);
//            paramJson.put("bankCardNumber", bankNo);
//            paramJson.put("bankcardName", bankName);
//            paramJson.put("refoundType", refoundType);
//            paramJson.put("refundAmount", Double.parseDouble(amount));
//            paramJson.put("roomConversationId", roomConversationId);
//            String data = JsonUtils.toJson(paramJson);
//            try {
//                String result = HttpClientUtils.doPost(baseConfig.wechatGetRefundAccountInfoUrl, data, headers);
//                JSONObject jsonObject = new JSONObject(result);
//                String code = jsonObject.getString("code");
//                List<String> atList = new ArrayList<>();
//                atList.add(senderName);
//                if (code.equals("40000")) {
//                    JSONObject dataJson = jsonObject.getJSONObject("data");
//                    JSONObject accountInfoJson = dataJson.getJSONObject("varJson_115f0bb0110");
//                    BigDecimal refundAllCash = dataJson.getBigDecimal("varFloat_a8614d8926d");
//                    BigDecimal refundAmount = dataJson.getBigDecimal("varFloat_44b580def2c");
//                    JSONArray refundJson = dataJson.getJSONArray("varJson_a3535ac");
//
//                    List<Map<String, Object>> refundList = new ArrayList<>();
//                    for (int i = 0; i < refundJson.length(); i++) {
//                        JSONObject refundObject = refundJson.getJSONObject(i);
//                        Map<String, Object> dataMap = new HashMap<String, Object>();
//                        dataMap.put("rechargeID", refundObject.getLong("rechargeID"));
//                        dataMap.put("refundAmount", refundObject.getBigDecimal("refundAmount"));
//                        dataMap.put("refundCash", refundObject.getBigDecimal("refundCash"));
//                        dataMap.put("returnPoint", refundObject.getBigDecimal("returnPoint"));
//                        dataMap.put("returnType", refundObject.getString("returnType"));
//                        refundList.add(dataMap);
//                    }
//
//                    String agentName = accountInfoJson.getString("agentName");
//                    String categoryName = accountInfoJson.getString("categoryName");
//                    String pf = accountInfoJson.getString("platform");
//                    String companyName = accountInfoJson.getString("companyName");
//
//                    String platform = categoryName.concat("-").concat(agentName).concat("-").concat(pf);
//                    StringBuilder sb = new StringBuilder("\\n");
//
//                    sb.append("退款类型：账户退款&退现金 \\n");
//                    sb.append("平台：" + platform + " \\n");
//                    sb.append("账户ID：" + accountId + " \\n");
//                    sb.append("退款账户币：" + refundAmount + " \\n");
//                    sb.append("账户币换算现金：" + refundAllCash + " \\n");
//                    Map<String, Object> refundMap = new HashMap<>();
//                    refundMap.put("accountID", accountId);
//                    refundMap.put("refundAllCash", refundAllCash);
//                    refundMap.put("refundAmount", refundAmount);
//                    refundMap.put("refoundType", refoundType + "");
//                    refundMap.put("banCardAdress", bankAddress);
//                    refundMap.put("bankCardNumber", bankNo);
//                    refundMap.put("bankcardName", bankName);
//                    refundMap.put("data", refundList);
//                    Long timestamp = System.currentTimeMillis();
//                    String urlKey = accountId + "_" + refoundType + "_" + timestamp;
//                    String refundUrl = null;
//                    if (companyName.equals("星裴")) {
//                        refundUrl = baseConfig.oceanSempleDomainName + "out/feishu/sendRefundMsg.do?key=" + urlKey;
//                    } else {
//                        refundUrl = baseConfig.oceanYoujiazeDomainName + "out/feishu/sendRefundMsg.do?key=" + urlKey;
//                    }
//                    sb.append("确认转账请点击链接：" + refundUrl + "\\n");
//                    sb.append("若信息有误请重新发送指令\\n");
//                    String key = BaseConstant.WORK_WECHAT_CUST_REFUND_KEY.concat(accountId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "");
//                    redisUtils.setObjex(key, refundMap, 7200);
//                    //发送充值消息
//                    sendWxMessage(sb.toString(), roomConversationId, clientId, "at", atList);
//
//                } else if (code.equals("40004")) {
//                    String textContent = "数据错误，联系销售";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40002")) {
//                    String textContent = "获取客户失败";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40005")) {
//                    String textContent = "获取打款账户信息失败，请联系销售处理";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40006")) {
//                    String textContent = "获取打款账户信息失败，请联系销售处理";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40007")) {
//                    String textContent = "退备款类型未能识别";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40008")) {
//                    String textContent = "当前客户备款账户为多个，不支持退备款&退现金命令";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else {
//                    log.error("调用星裴管理系统，获取客户信息失败!");
//                }
//            } catch (Exception e) {
//                log.error("获取客户信息异常！{}", ExceptionUtils.getThrowables(e));
//            }
//        }
//
//        private void rechargeMsgDeal(String content, String roomConversationId, String senderName, String clientId) {
//            String accoutIdStrRegx = "账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
//            String accoutIdRegx1 = "[a-zA-Z0-9]+";
//            String accoutIdRegx2 = "\\d+";
//
//            String accountIdStr = MsgMatcherUtil.getMatcher(accoutIdStrRegx, content);
//
//            String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
//            if (StringUtils.isBlank(accountId)) {
//                accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
//            }
//            String acctCoinStrRegx = "充值金额(\\：|\\:){1}(\\d|\\.)*";
//
//            String acctCoinStr = MsgMatcherUtil.getMatcher(acctCoinStrRegx, content);
//            String acctCoin = MsgMatcherUtil.getMatcher("(\\d|\\.)+", acctCoinStr);
//
//            List<String> atList = new ArrayList<>();
//            atList.add(senderName);
//            if (StringUtils.isBlank(accountId) || StringUtils.isBlank(acctCoin)) {
//                log.error("消息格式不对，解析出错，消息内容：{}", content);
//                sendWxMessage("消息格式不符合！", roomConversationId, clientId, "at", atList);
//                return;
//            }
//
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            Map<String, String> paramJson = new HashMap<String, String>();
//            paramJson.put("accountId", accountId);
//            paramJson.put("roomConversationId", roomConversationId);
//            String data = JsonUtils.toJson(paramJson);
//            try {
//                String result = HttpClientUtils.doPost(baseConfig.wechatGetAccountInfoUrl, data, headers);
//                JSONObject jsonObject = new JSONObject(result);
//                String code = jsonObject.getString("code");
//                if (code.equals("40000")) {
//                    log.info("调用星裴管理系统，获取客户信息成功！");
//                    JSONObject accountInfo = jsonObject.getJSONObject("data");
//                    JSONArray accountList = accountInfo.getJSONArray("varJson_a3535ac");
//                    String accountName = null;
//                    String platform = null;
//                    StringBuilder sb = new StringBuilder("\\n");
//
//                    sb.append("款项方式：[现金加款] \\n");
//                    String pf = accountList.getJSONObject(0).getString("platform");
//                    String agentName = accountList.getJSONObject(0).getString("agentName");
//                    String accuntName = accountList.getJSONObject(0).getString("accountName");
//                    String categoryName = accountList.getJSONObject(0).getString("categoryName");
//                    String companyName = accountList.getJSONObject(0).getString("companyName");
//                    platform = categoryName.concat("-").concat(agentName).concat("-").concat(pf);
//                    sb.append("平台：" + platform + " \\n");
//                    sb.append("账户ID：" + accountId + " \\n");
//                    sb.append("账户名称：" + accuntName + " \\n");
//
//                    for (int i = 0; i < accountList.length(); i++) {
//                        JSONObject acctInfo = accountList.getJSONObject(i);
//                        String returnPointType = acctInfo.getString("returnPointType");
//                        String fundAccountName = null;
//                        if (!acctInfo.isNull("fundAccountName")) {
//                            fundAccountName = acctInfo.getString("fundAccountName");
//                        }
//                        Long fundAccountID = acctInfo.getLong("fundAccountID");
//                        BigDecimal returnPoint = acctInfo.getBigDecimal("returnPoint");
//
//                        BigDecimal acctCoinbd = new BigDecimal(acctCoin);
//                        sb.append("备款账户：" + fundAccountName + " \\n");
//                        BigDecimal pointAmount = null;
//                        BigDecimal totalAmount = null;
//
//                        Map<String, String> rechargeMap = new HashMap<>();
//                        rechargeMap.put("advertiserId", accountId);
//                        rechargeMap.put("fundAccountID", String.valueOf(fundAccountID));
//                        if (returnPointType.equals("返点-现金点")) {
//                            //现金点 充值账户币*(1-返点/100)
//                            pointAmount = acctCoinbd.multiply(BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100))));
//                            sb.append("账户币：" + acctCoin + " \\n");
//                            sb.append("现金金额:" + pointAmount + " (元) \\n");
//                            rechargeMap.put("amount", acctCoin);
//                            rechargeMap.put("pointAmount", DecimalFormatUtils.bigDecimalToString(pointAmount));
//                            rechargeMap.put("grossAmount", DecimalFormatUtils.bigDecimalToString(pointAmount));
//                        } else if (returnPointType.equals("返点-货点")) {
//                            //货点 充值账户币/(1+货点/100)
//                            pointAmount = acctCoinbd.divide(BigDecimal.ONE.add(returnPoint.divide(new BigDecimal(100))), 2, BigDecimal.ROUND_HALF_UP);
//                            sb.append("账户币：" + acctCoin + " \\n");
//                            sb.append("现金金额：" + pointAmount + " (元) \\n");
//                            rechargeMap.put("amount", acctCoin);
//                            rechargeMap.put("pointAmount", DecimalFormatUtils.bigDecimalToString(pointAmount));
//                            rechargeMap.put("grossAmount", DecimalFormatUtils.bigDecimalToString(pointAmount));
//                        } else if (returnPointType.equals("服务费-总金额")) {
//                            //现金金额 = 充值账户币(1-返点/100)
//                            pointAmount = acctCoinbd.subtract(acctCoinbd.multiply(returnPoint).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP));
//                            sb.append("账户币：" + pointAmount + " \\n");
//                            sb.append("现金金额：" + acctCoin + " (元) \\n");
//                            rechargeMap.put("amount", DecimalFormatUtils.bigDecimalToString(pointAmount));
//                            rechargeMap.put("pointAmount", acctCoin);
//                            rechargeMap.put("grossAmount", acctCoin);
//                        } else if (returnPointType.equals("服务费-充值金额")) {
//                            //现金金额 = 充值账户币(1+返点/100)
//                            pointAmount = acctCoinbd.add(acctCoinbd.multiply(returnPoint).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP));
//                            sb.append("账户币：" + acctCoin + " \\n");
//                            sb.append("现金金额：" + pointAmount + " (元) \\n");
//                            rechargeMap.put("amount", acctCoin);
//                            rechargeMap.put("pointAmount", DecimalFormatUtils.bigDecimalToString(pointAmount));
//                            rechargeMap.put("grossAmount", DecimalFormatUtils.bigDecimalToString(pointAmount));
//                        }
//                        sb.append("返点：" + returnPoint.doubleValue() + "\\n");
//
//                        rechargeMap.put("returnPoint", DecimalFormatUtils.bigDecimalToString(returnPoint));
//                        rechargeMap.put("roomConversationId", roomConversationId);
//                        rechargeMap.put("clientId", clientId);
//                        rechargeMap.put("senderName", senderName);
//                        Long timestamp = System.currentTimeMillis();
//                        String key = BaseConstant.WORK_WECHAT_CUST_RECHARGE_KEY.concat(accountId).concat(":").concat(fundAccountID + "").concat(":").concat(timestamp + "");
//                        redisUtils.hmset(key, rechargeMap, 7200);
//                        String urlKey = accountId.concat("_").concat(fundAccountID + "").concat("_").concat(timestamp + "");
//                        String rechargeUrl = null;
//                        if (companyName.equals("星裴")) {
//                            rechargeUrl = baseConfig.oceanSempleDomainName + "out/feishu/sendRechargeMsg.do?key=" + urlKey;
//                        } else {
//                            rechargeUrl = baseConfig.oceanYoujiazeDomainName + "out/feishu/sendRechargeMsg.do?key=" + urlKey;
//                        }
//                        sb.append("确认转账请点击链接：" + rechargeUrl + "\\n");
//                        sb.append("若信息有误请重新发送指令 \\n");
//                    }
//                    //发送充值消息
//                    sendWxMessage(sb.toString(), roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40004")) {
//                    String textContent = "数据错误，请联系销售";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40002")) {
//                    String textContent = "获取客户失败";
//                    sendWxMessage(textContent, roomConversationId, clientId, "at", atList);
//                } else {
//                    log.error("调用星裴管理系统，获取客户信息失败!");
//                }
//            } catch (Exception e) {
//                log.error("获取客户信息异常！{}", ExceptionUtils.getThrowables(e));
//            }
//        }
//
//
//        public void addWechatRoom(String accountId, List<String> atList, String roomConversationId, String clientId) {
//            Map<String, String> headers = new HashMap<>();
//            headers.put("Content-Type", "application/json");
//            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("roomName", null);
//            paramJson.put("roomConversationId", roomConversationId);
//            paramJson.put("clientId", clientId);
//            paramJson.put("groupPlatform", 1);
//            paramJson.put("apaasclientId", Long.parseLong(accountId));
//            try {
//                String data = JsonUtils.toJson(paramJson);
//                String result = HttpClientUtils.doPost(baseConfig.wechatAddWechatRoomUrl, data, headers);
//                Map<String, Object> httpResultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
//                String code = String.valueOf(httpResultMap.get("code"));
//                if (code.equals("40000")) {
//                    log.info("更新客户关联群成功！");
//                    String txtContext = "创建客户与企业微信群关联成功！";
//                    sendWxMessage(txtContext, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40001")) {
//                    String txtContext = "客户已绑定微信群，请勿重复绑定";
//                    sendWxMessage(txtContext, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40002")) {
//                    String txtContext = "该微信群已绑定客户，请勿重复绑定";
//                    sendWxMessage(txtContext, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40003")) {
//                    String txtContext = "请联系管理员";
//                    sendWxMessage(txtContext, roomConversationId, clientId, "at", atList);
//                } else if (code.equals("40004")) {
//                    String txtContext = "获取客户失败，请比对客户群ID是否正确";
//                    sendWxMessage(txtContext, roomConversationId, clientId, "at", atList);
//                }
////            }else {
////                log.info("更新客户关联群失败！");
////                String txtContext = "创建客户与企业微信群关联失败 ，请按照此步骤创建关联。\n 1.填写并保存客户微信群名称。\n 2 用自己的企业微信创建一个客户群（用手机打开企业微信->点击工作台->点击客户群->点击创建一个客户群）。\n 3.添加机器人入群.\n 4.添加机器人成功后，在群里随机发送一条消息。\n 5.将新建的微信群名称修改为当前设置的微信群名称。\n";
////                //发送企业微信消息
////                sendWxMessage(txtContext, roomConversationId, clientId, "content", null);
////            }
//            } catch (Exception e) {
//                log.error("http添加企业微信群异常！{}", ExceptionUtils.getThrowables(e));
//            }
//        }
//
//
//        public boolean sendWxMsg(String textContent, String conversationId, String clientId, String type, List<String> atList) {
//            textContent = new String(textContent.replaceAll("\\\\n", "\\\n"));
//            try {
//                String content = "";
//                if ("content".equals(type)) {
//                    type = "text";
//                    content = "{\"text\": \"" + textContent + "\"}";
//                } else if ("url".equals(type)) {
//                    type = "image";
//
//                String[] str = textContent.split("transpic");
//                String url = "transpic" + str[1];
//                File file = new File(baseConfig.oceanTransPicPath + url);
//
//                    // 构建client
//                    Client client = Client.newBuilder(baseConfig.feishuAppId, baseConfig.feishuAppSecret).build();
//
//                    // 创建请求对象
//                    CreateImageReq req = CreateImageReq.newBuilder().createImageReqBody(CreateImageReqBody.newBuilder().imageType("message").image(file).build()).build();
//
//                    // 发起请求
//                    CreateImageResp resp = client.im().image().create(req);
//                    CreateImageRespBody data1 = resp.getData();
//                    String imageKey = data1.getImageKey();
//                    // 处理服务端错误
//                    if (!resp.success()) {
//                        System.out.println(String.format("code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
//                        return false;
//                    }
//
//                    content = "{\"image_key\":\"" + imageKey + "\"}";
//                } else if ("at".equals(type)) {
//                    type = "text";
//                    content = "{\"text\":\"<at user_id=\\\"" + atList.get(0) + "\\\"></at> " + textContent + "\"}";
//                }
//                createMessageSample(conversationId, content, type);
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//            return false;
//
//        }
//
//
//        public void clientOpen() {
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("type", "PING");
//            paramJson.put("client_id", 1);
//            Map<String, String> header = new HashMap<>();
//            header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
//            header.put("Content-Type", "application/json");
//            try {
//                String sendResult = HttpClientUtils.doPost(baseConfig.wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
//                JSONObject resultJson = new JSONObject(sendResult);
//                int errCode = resultJson.getInt("err_code");
//                if (errCode != 0 || (resultJson.getString("data") != null && !resultJson.getString("data").equals("PONG"))) {
//                    Map<String, Object> connParamJson = new HashMap<String, Object>();
//                    connParamJson.put("type", "MT_INJECT_WECHAT");
//                    connParamJson.put("client_id", 1);
//                    connParamJson.put("data_location_path", "C:\\Program Files (x86)\\WXWork");
//                    String connResult = HttpClientUtils.doPost(baseConfig.wechatSendMsgUrl, JsonUtils.toJson(connParamJson), header);
//                    log.info("飞书关闭重新开启！");
//                }
//            } catch (Exception e) {
//                log.error("飞书 xbot重新开启监听出错！{}", ExceptionUtils.getThrowables(e));
//            }
//        }
//
//        public Result sendRechargeMsg(String key) {
//            Result r = new Result();
//            if (StringUtils.isBlank(key)) {
//                r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
//                r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
//                return r;
//            }
//            String accountId = key.split("_")[0];
//            String fundAccountID = key.split("_")[1];
//            String timestamp = key.split("_")[2];
//            String lockKey = accountId.concat(":").concat(fundAccountID).concat(":").concat(timestamp);
//
//            try {
//                if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
//                    String rediskey = BaseConstant.WORK_WECHAT_CUST_RECHARGE_KEY.concat(accountId).concat(":").concat(fundAccountID).concat(":").concat(timestamp);
//                    if (redisUtils.exists(rediskey)) {
//                        String advertiserId = redisUtils.hget(rediskey, "advertiserId");
//                        Long fundAccount = Long.parseLong(redisUtils.hget(rediskey, "fundAccountID"));
//                        double amount = Double.parseDouble(redisUtils.hget(rediskey, "amount"));
//                        double grossAmount = Double.parseDouble(redisUtils.hget(rediskey, "grossAmount"));
//                        double pointAmount = Double.parseDouble(redisUtils.hget(rediskey, "pointAmount"));
//                        double returnPoint = Double.parseDouble(redisUtils.hget(rediskey, "returnPoint"));
//                        String roomConversationId = redisUtils.hget(rediskey, "roomConversationId");
//                        String clientId = redisUtils.hget(rediskey, "clientId");
//                        String senderName = redisUtils.hget(rediskey, "senderName");
//                        Map<String, String> headers = new HashMap<>();
//                        headers.put("Content-Type", "application/json");
//                        headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//                        String rechargeUrl = baseConfig.feishuRechargeUrl + "?advertiserId=" + advertiserId + "&amount=" + amount + "&fundAccountID=" + fundAccount + "&grossAmount=" + grossAmount + "&pointAmount=" + pointAmount + "&returnPoint=" + returnPoint + "&urlId=" + lockKey;
//                        try {
//                            ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
//                            executor.execute(() -> {
//                                RLock lock = redissonClientTemplate.lock(fundAccountID, 30);
//                                try {
//                                    String result = httClientUtil.doGet(rechargeUrl, headers);
//                                    List<String> atList = new ArrayList<>();
//                                    atList.add(senderName);
//                                    if (StringUtils.isEmpty(result)) {
//                                        sendWxMessage("充值失败，请重新发送充值消息！", roomConversationId, clientId, "at", atList);
//                                    }
//                                } catch (Exception e) {
//                                    log.error("http调用 充值链接发送充值消息异常！{}", ExceptionUtils.getThrowables(e));
//                                } finally {
//                                    redissonClientTemplate.unlock(fundAccountID);
//                                }
//                            });
//                            redisUtils.delete(rediskey);
//                            r.setMsg("充值中");
//                            r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
//                            return r;
//                        } catch (Exception e) {
//                            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
//                            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
//                            return r;
//                        }
//                    } else {
//                        r.setMsg(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getMsg());
//                        r.setCode(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getCode());
//                        return r;
//                    }
//                } else {
//                    r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
//                    r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
//                    return r;
//                }
//            } catch (Exception e) {
//                log.error("点击链接发送充值消息异常！{}", ExceptionUtils.getThrowables(e));
//                r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
//                r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
//                return r;
//            } finally {
//                //解锁
//                redissonClientTemplate.unlock(lockKey);
//            }
//        }
//
//        public Result sendRefundMsg(String key) {
//            Result r = new Result();
//            if (StringUtils.isBlank(key)) {
//                r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
//                r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
//                return r;
//            }
//            String accountId = key.split("_")[0];
//            String rfType = key.split("_")[1];
//            String timestamp = key.split("_")[2];
//            String lockKey = accountId.concat(":").concat(rfType).concat(":").concat(timestamp);
//            try {
//                if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 7)) {
//                    String rediskey = BaseConstant.WORK_WECHAT_CUST_REFUND_KEY.concat(accountId).concat(":").concat(rfType).concat(":").concat(timestamp);
//                    if (redisUtils.exists(rediskey)) {
//                        Map<String, Object> paramMap = (Map<String, Object>) redisUtils.getObj(rediskey);
//                        Map<String, String> headers = new HashMap<>();
//                        headers.put("Content-Type", "application/json");
//                        headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//                        paramMap.put("urlId", lockKey);
//                        try {
//                            String result = HttpClientUtils.doPost(baseConfig.wechatCustRefundUrl, JsonUtils.toJson(paramMap), headers);
//                            redisUtils.delete(rediskey);
//                            r.setMsg(ResponseExceptionEnum.SUCCESS.getMsg());
//                            r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
//                            return r;
//                        } catch (Exception e) {
//                            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
//                            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
//                            return r;
//                        }
//                    } else {
//                        r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
//                        r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
//                        return r;
//                    }
//                } else {
//                    r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
//                    r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
//                    return r;
//                }
//            } catch (Exception e) {
//                log.error("点击链接发送退款消息异常！{}", ExceptionUtils.getThrowables(e));
//                r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
//                r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
//                return r;
//            } finally {
//                //解锁
//                redissonClientTemplate.unlock(lockKey);
//            }
//        }
//
//        public Result sendCashMsg(String key) {
//            Result r = new Result();
//            if (StringUtils.isBlank(key)) {
//                r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
//                r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
//                return r;
//            }
//            String bankNo = key.split("_")[0];
//            String timestamp = key.split("_")[1];
//            String lockKey = bankNo.concat(":").concat(timestamp);
//            try {
//                if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
//                    String rediskey = BaseConstant.WORK_WECHAT_CUST_CASH_KEY.concat(bankNo).concat(":").concat(timestamp);
//                    if (redisUtils.exists(rediskey)) {
//                        Map<String, Object> paramMap = (Map<String, Object>) redisUtils.getObj(rediskey);
//                        Map<String, String> headers = new HashMap<>();
//                        headers.put("Content-Type", "application/json");
//                        headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
//                        try {
//                            String result = HttpClientUtils.doPost(baseConfig.wechatCustCashUrl, JsonUtils.toJson(paramMap), headers);
//                            redisUtils.delete(rediskey);
//                            r.setMsg(ResponseExceptionEnum.SUCCESS.getMsg());
//                            r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
//                            return r;
//                        } catch (Exception e) {
//                            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
//                            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
//                            return r;
//                        }
//                    } else {
//                        r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
//                        r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
//                        return r;
//                    }
//                } else {
//                    r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
//                    r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
//                    return r;
//                }
//            } catch (Exception e) {
//                log.error("点击链接发送退现金消息异常！{}", ExceptionUtils.getThrowables(e));
//                r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
//                r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
//                return r;
//            } finally {
//                //解锁
//                redissonClientTemplate.unlock(lockKey);
//            }
//        }
//
//        public boolean openWorkWechat() {
//            Map<String, Object> paramJson = new HashMap<String, Object>();
//            paramJson.put("type", "MT_INJECT_WECHAT");
//            paramJson.put("data_location_path", "C:\\wx2");
//            if (baseConfig.wechatSendEnv.equals("pro")) {
//                Map<String, String> header = new HashMap<>();
//                header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
//                header.put("Content-Type", "application/json");
//                try {
//                    String sendResult = HttpClientUtils.doPost(baseConfig.wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
//                    JSONObject reultJson = new JSONObject(sendResult);
//                    int errCode = reultJson.getInt("err_code");
//                    if (errCode == 0) {
//                        return true;
//                    } else {
//                        return false;
//                    }
//                } catch (Exception e) {
//                    log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
//                }
//            } else {
//                return true;
//            }
//            return false;
//        }
//
//
//        public Result sendTransferMsg(String key) {
//            Result r = new Result();
//            if (StringUtils.isBlank(key)) {
//                r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
//                r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
//                return r;
//            }
//            return null;
//        }
//
//
//        public String getClientName(String clientId) {
//            return "小助手";
//        }
//
//
//        public boolean sendWxMessage(String textContent, String conversationId, String clientId, String type, List<String> atList) {
//            try {
//                String content = "";
//                if ("content".equals(type)) {
//                    type = "text";
//                    content = "{\"text\": \"" + textContent + "\"}";
//                } else if ("url".equals(type)) {
//                    type = "image";
//
//                    String[] str = textContent.split("transpic");
//                    String url = "transpic" + str[1];
//                    File file = new File(baseConfig.oceanTransPicPath + url);
//
//                    // 构建client
//                    Client client = Client.newBuilder(baseConfig.feishuAppId, baseConfig.feishuAppSecret).build();
//
//                    // 创建请求对象
//                    CreateImageReq req = CreateImageReq.newBuilder().createImageReqBody(CreateImageReqBody.newBuilder().imageType("message").image(file).build()).build();
//
//                    // 发起请求
//                    CreateImageResp resp = client.im().image().create(req);
//                    CreateImageRespBody data1 = resp.getData();
//                    String imageKey = data1.getImageKey();
//                    // 处理服务端错误
//                    if (!resp.success()) {
//                        System.out.println(String.format("code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
//                        return false;
//                    }
//
//                    content = "{\"image_key\":\"" + imageKey + "\"}";
//                } else if ("at".equals(type)) {
//                    type = "text";
//                    content = "{\"text\":\"<at user_id=\\\"" + atList.get(0) + "\\\"></at> " + textContent + "\"}";
//                }
//                createMessageSample(conversationId, content, type);
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//            return false;
//        }
//
//
//        public void createMessageSample(String chatId, String content, String msgType) throws Exception {
//            if (!redisUtils.exists("tenant_access_token")) {
//                getToken.getTenantAccessToken();
//            }
//            String s = redisUtils.get("tenant_access_token");
//
//
//            // 构建client
//            com.lark.oapi.Client client = com.lark.oapi.Client.newBuilder(baseConfig.feishuAppId, baseConfig.feishuAppSecret).build();
//
//            UUID uuid = UUID.randomUUID();
//
//
//            // 创建请求对象
//            CreateMessageReq req = CreateMessageReq.newBuilder().receiveIdType("chat_id").createMessageReqBody(CreateMessageReqBody.newBuilder().receiveId(chatId).msgType(msgType).content(content).uuid(uuid.toString()).build()).build();
//
//            // 发起请求
//            CreateMessageResp resp = client.im().message().create(req);
//
//            // 处理服务端错误
//            if (!resp.success()) {
//                System.out.println(String.format("code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
//                return;
//            }
//            // 业务数据处理
//            System.out.println(Jsons.DEFAULT.toJson(resp.getData()));
//        }
//
//
//        public boolean createMessage(String iphone, String headline, String content, String colorText, String buttonName, String buttonLink) {
//            try {
//                if (!redisUtils.exists("tenant_access_token")) {
//                    getToken.getTenantAccessToken();
//                }
//
//                String s = redisUtils.get("tenant_access_token");
//                String msgType = "interactive";
//                List<String> iphones = new ArrayList<>();
//                iphones.add(iphone);
//                String style = "";
//                String txt = "";
//                //标题+普通文本+红色文本+按钮
//                String style1 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+按钮
//                String style2 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+红色文本
//                String style3 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\"}}}";
//
//                //标题+普通文本
//                String style4 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\"}}}";
//                if (!StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style1;
//                    txt = "ctp_AAk5O6xzqdHO";
//                } else if (StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style2;
//                    txt = "ctp_AAk5q0NDtXcF";
//                } else if (!StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style3;
//                    txt = "ctp_AAkoQX3FYI5L";
//                } else if (StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style4;
//                    txt = "ctp_AAk5OHoQjcvL";
//                }
//
//
//                // 构建client
//                com.lark.oapi.Client client = com.lark.oapi.Client.newBuilder(baseConfig.feishuAppId, baseConfig.feishuAppSecret).build();
//
//                UUID uuid = UUID.randomUUID();
//                List<String> userIds = getUserId(iphones);
//                for (int i = 0; i < userIds.size(); i++) {
//
//                    // 创建请求对象
//                    CreateMessageReq req = CreateMessageReq.newBuilder().receiveIdType("user_id").createMessageReqBody(CreateMessageReqBody.newBuilder().receiveId(userIds.get(i)).msgType(msgType).content("{\"type\": \"template\", \"data\": { \"template_id\":\"" + txt + "\", " + style).uuid(uuid.toString()).build()).build();
//
//                    // 发起请求
//                    CreateMessageResp resp = client.im().message().create(req);
//
//                    // 处理服务端错误
//                    if (!resp.success()) {
//                        log.error(String.format("code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
//                        return false;
//                    }
//                }
//            } catch (
//                    IOException e) {
//                throw new RuntimeException(e);
//            } catch (
//                    Exception e) {
//                throw new RuntimeException(e);
//            }
//            return false;
//        }
//
//
//        public List<String> getUserId(List<String> iphone) throws Exception {
//            // 构建client
//            com.lark.oapi.Client client = com.lark.oapi.Client.newBuilder(baseConfig.feishuAppId, baseConfig.feishuAppSecret).build();
//
//
//            int iphoneSize = 0;
//            if (!CollectionUtils.isEmpty(iphone)) {
//                iphoneSize = iphone.size();
//            }
//            String[] iphoneStr = new String[iphoneSize];
//            for (int i = 0; i < iphoneSize; i++) {
//                iphoneStr[i] = iphone.get(i);
//            }
//
//
//            // 创建请求对象
//            BatchGetIdUserReq req = BatchGetIdUserReq.newBuilder().userIdType("user_id").batchGetIdUserReqBody(BatchGetIdUserReqBody.newBuilder().mobiles(iphoneStr).includeResigned(true).build()).build();
//            List<String> userList = new ArrayList<>();
//
//            // 发起请求
//            BatchGetIdUserResp resp = client.contact().user().batchGetId(req);
//            BatchGetIdUserRespBody data = resp.getData();
//            for (UserContactInfo userContactInfo : data.getUserList()) {
//                String userId = userContactInfo.getUserId();
//                userList.add(userId);
//            }
//
//            // 处理服务端错误
//            if (!resp.success()) {
//                log.error(String.format("发送飞书卡片消息失败 code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
//                return null;
//            }
//            return userList;
//        }
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//}
