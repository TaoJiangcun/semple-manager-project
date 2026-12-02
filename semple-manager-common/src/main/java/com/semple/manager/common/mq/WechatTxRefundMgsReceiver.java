package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.core.constants.enums.TencentFundType;
import com.semple.common.core.constants.enums.TencentTransferType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusSuccessReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.base.vo.resp.tx.GetTxRebateSecondInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.service.TencentApiService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.feign.base.TxTransRecordDetailNewSecondaryFeignService;
import com.semple.manager.feign.base.TxTransRecordFeginService;
import com.semple.manager.feign.base.TxTransRecordNewSecondaryFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName WechatRefundMgsReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/30 13:03
 * @Version 1.0
 */
@Component
@Slf4j
public class WechatTxRefundMgsReceiver {

    @Autowired
    private TxTransRecordFeginService transRecordFeginService;


    @Autowired
    private TxTransRecordNewSecondaryFeignService transRecordNewSecondaryFeignService;


    @Autowired
    private TxTransRecordDetailNewSecondaryFeignService txTransRecordDetailNewSecondaryFeignService;


    @Autowired
    private TencentApiService tencentApiService;

    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private BaseConfig baseConfig;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private WxSaasService wxSaasService;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_TX_REFUND_QUEUE), key = RabbitMqConstant.WECHAT_TX_REFUND_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_TX_REFUND_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            log.info("收到退款消息，{}", msg);
            JSONObject transferJson = new JSONObject(msg);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");
            Long agentId = transferJson.getLong("agentId");
            int agentType = transferJson.optInt("agentType");
            String agentName = transferJson.optString("agentName");
            String customerReserveId = transferJson.getString("customerReserveId");
            String customerReserveName = transferJson.optString("customerReserveName");
            String businessType =transferJson.optString("businessType");
            String agentGroupId =transferJson.optString("agentGroupId");
            String responsOpenUserId = transferJson.optString("responsOpenUserId");
            String groupName = transferJson.optString("groupName");
            String custName = transferJson.optString("custName");
            String agentDomain = transferJson.optString("agentDomain");
            Long corporateId = transferJson.getLong("corporateId");
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            Long acctId = transferJson.getLong("acctId");
            List<Long> accountIds = new ArrayList<>();
            JSONArray accountIdsJson = transferJson.getJSONArray("accountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                accountIds.add(accountIdsJson.getLong(i));
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            JSONArray transRecordArray = transferJson.getJSONArray("transferRecordList");
            List<AddXhsTransRecordReqVo> addTransRecordList = new ArrayList<>();
            String[] ids = new String[transRecordArray.length()];
            for (int i = 0; i < transRecordArray.length(); i++) {
                JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                AddXhsTransRecordReqVo addTransRecordReqVo = new AddXhsTransRecordReqVo();
                addTransRecordReqVo.setId(transRecordJson.getString("id"));
                ids[i] = transRecordJson.getString("id");
                addTransRecordReqVo.setAgentId(transRecordJson.getLong("agentId"));
                addTransRecordReqVo.setTranType(transRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transRecordJson.getString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transRecordJson.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transRecordJson.getString("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transRecordJson.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transRecordJson.getString("tranOutAdvId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setTranOutAdvName(transRecordJson.getString("tranOutAdvName"));
                addTransRecordReqVo.setCustId(transRecordJson.getString("custId"));
                addTransRecordReqVo.setAmount(transRecordJson.getBigDecimal("amount"));
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.WAIT.getStatus());
                }else {
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                }
                addTransRecordList.add(addTransRecordReqVo);
            }
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result<Integer> addTransRecordResult = transRecordNewSecondaryFeignService.add(addTransRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
                StringBuilder wxMsg = new StringBuilder("\n");
                wxMsg.append("【你有一个待处理订单】").append("\n");
                wxMsg.append("交易类型：").append("【退款】").append("\n");
                List<UpdateTranDetailFrozenAmountReqVo> updateDetailList = new ArrayList<>();
                for (int i = 0; i < transRecordArray.length(); i++){
                    JSONObject transferRecord = transRecordArray.getJSONObject(i);
                    String advertiseName =  transferRecord.getString("tranOutAdvName");
                    String advertiseId = String.valueOf(transferRecord.getLong("tranOutAdvId"));
                    BigDecimal amount = transferRecord.getBigDecimal("amount");
                    BigDecimal rebateAmount =  transferRecord.getBigDecimal("rebateAmount");
                    String id =transferRecord.getString("id");
                    String bussinessTypeName =null;
                    if(!StringUtils.isBlank(businessType)){
                        bussinessTypeName =  businessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                    }
                    feishuMessageTemplateUtil.sendSecondaryRefundConfirmMsg(corporateId,TransferTypeEnum.REFUND,"tx",
                            custName,agentName,advertiseName,advertiseId,customerReserveName,bussinessTypeName,amount,rebateAmount,agentDomain,id);


                    JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                    List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                    BigDecimal agentRebateAmount =BigDecimal.ZERO;
                    for (int j = 0; j < transferDetailArray.length(); j++) {
                        JSONObject detailJson = transferDetailArray.getJSONObject(j);
                        AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                        addTransDetail.setCustId(detailJson.getString("custId"));
                        addTransDetail.setAdvertiserId(detailJson.getLong("advertiserId"));
                        addTransDetail.setAgentName(detailJson.getString("agentName"));
                        addTransDetail.setAgentId(detailJson.getLong("agentId"));
                        addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
                        addTransDetail.setAdvertiserName(detailJson.getString("advertiserName"));
                        addTransDetail.setIndustryClassName(detailJson.getString("industryClassName"));
                        addTransDetail.setIndustryClassId(detailJson.getLong("industryClassId"));
                        addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
                        addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                        addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                        addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                        addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
                        addTransDetail.setTranId(detailJson.getString("tranId"));
                        addTransDetail.setTranOutId(detailJson.getString("tranOutId"));
                        addTransDetail.setPlatformName(detailJson.getString("platformName"));
                        addTransDetail.setTranType(detailJson.getInt("tranType"));
                        detailList.add(addTransDetail);
                        UpdateTranDetailFrozenAmountReqVo updateDetail = new UpdateTranDetailFrozenAmountReqVo();
                        updateDetail.setId(Long.parseLong(detailJson.optString("tranOutId")));
                        updateDetail.setFrozenAmount(detailJson.getBigDecimal("amount"));
                        updateDetailList.add(updateDetail);
                        String agentRebateTypeName =detailJson.optString("agentRebateTypeName");
                        BigDecimal agentRebatePolicy = detailJson.optBigDecimal("agentRebatePolicy",BigDecimal.ZERO);
                        if (!StringUtils.isEmpty(agentRebateTypeName)) {
                            addTransDetail.setAgentRebatePolicy(agentRebatePolicy);
                            addTransDetail.setAgentRebateTypeName(agentRebateTypeName);
                            BigDecimal aRebateAmount = ReturnPointUtil.getPostReturnAmount(agentRebateTypeName,
                                    agentRebatePolicy, addTransDetail.getAmount());
                            addTransDetail.setAgentRebateAmount(aRebateAmount);
                            agentRebateAmount = agentRebateAmount.add(aRebateAmount);
                        }else{
                            addTransDetail.setAgentRebatePolicy(BigDecimal.ZERO);
                            addTransDetail.setAgentRebateAmount(addTransDetail.getAmount());
                            agentRebateAmount = agentRebateAmount.add(addTransDetail.getAmount());
                        }
                    }
                    wxMsg.append("账户ID：").append(advertiseId).append("\n");
                    wxMsg.append("退款金额：").append(amount).append("\n");
                    wxMsg.append("应退金额：").append(agentRebateAmount).append("\n");
                    wxMsg.append("\n");

                    List<CustBillReqVo> billList = new ArrayList<>();
                    CustBillReqVo bill = new CustBillReqVo();
                    bill.setTranContent(BillType.REFUND_RESERVE.getDesc());
                    bill.setTranCode(BillType.REFUND_RESERVE.getCode());
                    bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                    bill.setTranOutName(transferRecord.getString("tranOutAdvName"));
                    bill.setReserveFundId(transferRecord.getString("customerReserveId"));
                    bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                    bill.setTranInId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                    bill.setTranInName(transferRecord.getString("tranInAdvName"));
                    bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
                    bill.setTranId(transferRecord.getString("id"));
                    bill.setTranNo(transferRecord.getString("id"));
                    bill.setCustId(transferRecord.getString("custId"));
                    bill.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
                    billList.add(bill);

                    Map<String,Object> transDetailMap = new HashMap<>();
                    transDetailMap.put("transDetail",detailList);
                    transDetailMap.put("transBill",billList);
                    transDetailMap.put("guid",guid);
                    transDetailMap.put("senderName",senderName);
                    transDetailMap.put("ip",clientIp);
                    transDetailMap.put("roomConversationId",roomConversationId);
                    transDetailMap.put("groupName",groupName);
                    transDetailMap.put("custName",custName);
                    transDetailMap.put("responsOpenUserId",responsOpenUserId);
                    transDetailMap.put("businessType",businessType);
                    transDetailMap.put("agentGroupId",agentGroupId);
                    //交易详情存储redis
                    redisUtils.setObj(String.format(RedisKeyConstant.TX_SECONDARY_REFUND_TRANS_DETAIL_KEY,transferRecord.getString("id")),transDetailMap);
                }
                //更新对应充值单冻结金额
                if (!CollectionUtils.isEmpty(updateDetailList)){
                    txTransRecordDetailNewSecondaryFeignService.updateFrozenAmount(updateDetailList);
                }
                //发送代理商消息
                if(!StringUtils.isBlank(agentGroupId)) {
                    wxSaasService.sendTextMessage(guid, wxMsg.toString(), agentGroupId, clientIp);
                }
            }else {
                Result<Integer> addTransRecordResult = transRecordFeginService.add(addTransRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
                String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentId);
                if (!redisUtils.exists(accessTokenKey)) {
                    //发送企业微信消息
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList,clientIp);
                    // token失效发送飞书消息
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName, custName, corporateId,
                            responsOpenUserId, "", TransferTypeEnum.REFUND);
                    XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("Token失效");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    return;
                }
                String accessToken = redisUtils.hget(accessTokenKey,"access_token");
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("【退款失败】").append("\n");
                sbMsg.append("失败原因：转出账户最大可转金额不足").append("\n");
                for (int i = 0; i < transRecordArray.length(); i++) {
                    JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                    String tranOutAdvId = transRecordJson.getString("tranOutAdvId");
                    BigDecimal amount = transRecordJson.getBigDecimal("amount");
                    String tranId = transRecordJson.getString("id");
                    JSONObject getAdvBalanceResult = tencentApiService.getfunds(accessToken, Long.parseLong(tranOutAdvId), 1);
                    if (getAdvBalanceResult == null || (getAdvBalanceResult != null && getAdvBalanceResult.getInt("code") != 0)) {
                        //查询最大可转余额失败
                        XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
                        updateRecordStatus.setIds(ids);
                        updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateRecordStatus.setRebateAmount(totalRebateAmount);
                        updateRecordStatus.setReason("查询腾讯广告最大可转余额返回失败");
                        updateRecordStatus.setCustomerReserveId(customerReserveId);
                        updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                        Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                        if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                            log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                        }
                        //  发送飞书消息 代理商余额不足
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                        if (getAdvBalanceResult != null && getAdvBalanceResult.getInt("code") != 0) {
                            //  发送飞书消息
                            String messageCn = getAdvBalanceResult.getString("message_cn");
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败，失败原因：" + messageCn, TransferTypeEnum.REFUND);
                        } else {
                            //  发送飞书消息
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败,失败原因：", TransferTypeEnum.REFUND);
                        }
                        return;
                    } else if (getAdvBalanceResult.getInt("code") == 0) {
                        Map<String, BigDecimal> balanceMap = parseTencentFundBalance(getAdvBalanceResult);
                        BigDecimal cashBalance = getFundBalance(balanceMap, TencentFundType.FUND_TYPE_CASH);
                        BigDecimal giftBalance = getFundBalance(balanceMap, TencentFundType.FUND_TYPE_GIFT);
                        BigDecimal cashCostBalance = getFundBalance(balanceMap, TencentFundType.FUND_TYPE_CASH_COST);
                        if (amount.compareTo(cashBalance) > 0 && amount.compareTo(cashCostBalance) > 0 && amount.compareTo(giftBalance) > 0) {
                            //  发送飞书消息 代理商余额不足
                            sbMsg.append("账户ID：").append(tranOutAdvId).append("\n");
                            sbMsg.append("最大可转现金账户余额：").append(cashBalance).append("\n");
                            sbMsg.append("最大可转赠送账户余额：").append(giftBalance).append("\n");
                            sbMsg.append("最大可转预存账户余额：").append(cashCostBalance).append("\n");
                            wxSaasService.sendRoomAtMessage(guid, sbMsg.toString(), roomConversationId, atList, clientIp);
                            XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
                            updateRecordStatus.setIds(ids);
                            updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            updateRecordStatus.setRebateAmount(totalRebateAmount);
                            updateRecordStatus.setReason("退款账户余额不足");
                            updateRecordStatus.setCustomerReserveId(customerReserveId);
                            updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                            Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                            if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                                log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                            }
                            return;
                        } else {
                            String fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                            if (amount.compareTo(cashBalance) <= 0) {
                                fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                            }else if(amount.compareTo(cashBalance) > 0 && amount.compareTo(cashCostBalance) <= 0){
                                fundType = TencentFundType.FUND_TYPE_CASH_COST.getValue();
                            } else if (amount.compareTo(cashBalance) > 0 && amount.compareTo(cashCostBalance) > 0 && amount.compareTo(giftBalance) <= 0) {
                                fundType = TencentFundType.FUND_TYPE_GIFT.getValue();
                            }
                            //发起转账
                            String transferBizRequestNo = UUidUtil.getUUid();
                            JSONObject createTransferResultJson = tencentApiService.fundsTransfer(accessToken, Long.parseLong(tranOutAdvId), fundType, amount.multiply(new BigDecimal(100)), TencentTransferType.ADVERTISER_TO_AGENCY.getValue(), transferBizRequestNo, "广告主转代理商", 0, 1);
                            if (createTransferResultJson == null || (createTransferResultJson != null && createTransferResultJson.getInt("code") != 0)) {
                                //查询最大可转余额失败
                                XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
                                updateRecordStatus.setIds(ids);
                                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                                updateRecordStatus.setRebateAmount(totalRebateAmount);
                                updateRecordStatus.setReason("腾讯广告发起退款返回失败");
                                updateRecordStatus.setCustomerReserveId(customerReserveId);
                                updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                                Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                                    log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                                }
                                //  发送飞书消息 代理商余额不足
                                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                                if (createTransferResultJson != null && createTransferResultJson.getInt("code") != 0) {
                                    //  发送飞书消息
                                    String messageCn = createTransferResultJson.getString("message_cn");
                                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "腾讯广告发起退款返回失败，失败原因：" + messageCn, TransferTypeEnum.REFUND);
                                } else {
                                    //  发送飞书消息
                                    String messageCn = createTransferResultJson.getString("message_cn");
                                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "腾讯广告发起退款返回失败,失败原因: " + messageCn, TransferTypeEnum.REFUND);
                                }
                                return;
                            } else if (createTransferResultJson.getInt("code") == 0) {
                                JSONObject createTransferResultData = createTransferResultJson.getJSONObject("data");
                                Long time = createTransferResultData.getLong("time");
                                String externalBillNo = createTransferResultData.getString("external_bill_no");
                                String tranTime = DateUtils.timestampToDateString(time, DateUtils.DATETIME_FORMAT);
                                transferSuccess(transferJson,transRecordJson, externalBillNo, tranTime, transferBizRequestNo);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("退款mq消息消费 失败，{}", ExceptionUtils.getThrowables(e));
//            channel.basicReject(deliveryTag, false);
        } finally {
//            channel.basicAck(deliveryTag, false);
        }
    }


    private void transferSuccess(JSONObject transferJson,JSONObject transferRecord, String transferSerial, String tranTime, String transferBizRequestNo) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String agentDomain = transferJson.optString("agentDomain");
        String customerReserveId = transferJson.getString("customerReserveId");
        JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
        List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
        List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
        List<CustBillReqVo> billList = new ArrayList<>();
        UpdateTransStatusSuccessReqVo updateTransStatus = new UpdateTransStatusSuccessReqVo();
        updateTransStatus.setId(transferRecord.getString("id"));
        updateTransStatus.setCustomerReserveId(transferRecord.getString("customerReserveId"));
        updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
        updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("amount"));
        updateTransStatus.setTransNo(transferSerial);
        updateTransStatus.setBizRequestNo(transferBizRequestNo);
        updateTransStatus.setTransType(TransferTypeEnum.REFUND.getType());
        updateTransStatus.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        updateTransStatus.setTranTime(tranTime);

        PayResultScreenshotVo vo = new PayResultScreenshotVo();
        vo.setTranTime(new Date());
        vo.setTranType(2);
        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
        vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
        vo.setAmount(transferRecord.getBigDecimal("amount"));
        payResultScreenshotVoList.add(vo);


        CustBillReqVo bill = new CustBillReqVo();
        bill.setTranContent(BillType.REFUND_RESERVE.getDesc());
        bill.setTranCode(BillType.REFUND_RESERVE.getCode());
        bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
        bill.setTranOutName(transferRecord.getString("tranOutAdvName"));
        bill.setReserveFundId(transferRecord.getString("customerReserveId"));
        bill.setTranAmount(transferRecord.getBigDecimal("amount"));
        bill.setTranInId(String.valueOf(transferRecord.getLong("tranInAdvId")));
        bill.setTranInName(transferRecord.getString("tranInAdvName"));
        bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
        bill.setTranId(transferRecord.getString("id"));
        bill.setTranNo(transferSerial);
        bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
        bill.setCustId(transferRecord.getString("custId"));
        bill.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
        billList.add(bill);

        JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
        List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
        for (int j = 0; j < transferDetailArray.length(); j++) {
            JSONObject detailJson = transferDetailArray.getJSONObject(j);
            AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
            addTransDetail.setCustId(detailJson.getString("custId"));
            addTransDetail.setAdvertiserId(detailJson.getLong("advertiserId"));
            addTransDetail.setAgentName(detailJson.getString("agentName"));
            addTransDetail.setAgentId(detailJson.getLong("agentId"));
            addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
            addTransDetail.setAdvertiserName(detailJson.getString("advertiserName"));
            addTransDetail.setIndustryClassName(detailJson.getString("industryClassName"));
            addTransDetail.setIndustryClassId(detailJson.getLong("industryClassId"));
            addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
            addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
            addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
            addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
            addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
            addTransDetail.setTranId(detailJson.getString("tranId"));
            addTransDetail.setTransNo(transferSerial);
            addTransDetail.setTranOutId(detailJson.getString("tranOutId"));
            addTransDetail.setPlatformName(detailJson.getString("platformName"));
            addTransDetail.setTranType(detailJson.getInt("tranType"));
            addTransDetail.setTranTime(tranTime);
            detailList.add(addTransDetail);
        }
        updateTransStatus.setDetailList(detailList);
        updateList.add(updateTransStatus);
        String  transactionSeq = UUidUtil.getUUid();
        String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
        updateList.forEach(updatebean -> {
            updatebean.setTranVoucher(tranVoucher);
        });
        //更新备款+备款交易明细+交易记录 状态+交易明明记录
        UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
        updateReqVo.setList(updateList);
        updateReqVo.setBillList(billList);
        Result<UpdateTransSuccessRespVo> updateStatuResult = transRecordFeginService.updateSuccessStatus(updateReqVo);
        if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
            //发送微信消息 截图
            JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
            if (uploadJson != null) {
                wxSaasService.sendImage(guid, roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"),
                        uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp,tranVoucher);
            } else {
                log.info("微信cdn图片上传失败！");
            }
            //发送备款账户变更通知
            StringBuilder sb = new StringBuilder("\n");
            sb.append("【资金账户余额变更】").append("\n");
            sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
            sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
            wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId,clientIp);
        } else {
            log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
        }
    }

    private Map<String, BigDecimal> parseTencentFundBalance(JSONObject getFundsResult) {
        Map<String, BigDecimal> balanceMap = new HashMap<>();
        if (getFundsResult == null) {
            return balanceMap;
        }
        JSONObject dataJson = getFundsResult.optJSONObject("data");
        if (dataJson == null) {
            return balanceMap;
        }
        JSONArray listArray = dataJson.optJSONArray("list");
        if (listArray == null) {
            return balanceMap;
        }
        for (int j = 0; j < listArray.length(); j++) {
            JSONObject listJson = listArray.optJSONObject(j);
            if (listJson == null) {
                continue;
            }
            String fundType = listJson.optString("fund_type");
            if (StringUtils.isBlank(fundType)) {
                continue;
            }
            BigDecimal balance = listJson.optBigDecimal("balance", BigDecimal.ZERO);
            balanceMap.put(fundType, balance.divide(BigDecimal.valueOf(100)));
        }
        return balanceMap;
    }

    private BigDecimal getFundBalance(Map<String, BigDecimal> balanceMap, TencentFundType fundType) {
        if (CollectionUtils.isEmpty(balanceMap) || fundType == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal balance = balanceMap.get(fundType.getValue());
        return balance == null ? BigDecimal.ZERO : balance;
    }
}
