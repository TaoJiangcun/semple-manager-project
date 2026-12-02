package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.GetAdvertiserAcctRebateInfoRespVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAdvAcctRespVo;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.QueryCanTransferResultBean;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.WechatService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.feign.base.TransRecordFeginService;
import com.semple.manager.feign.base.TransRecordOceanDetailNewSecondaryFeignService;
import com.semple.manager.feign.base.TransRecordOceanNewSecondaryFeignService;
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
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName WechatRefundMgsReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/30 13:03
 * @Version 1.0
 */
@Component
@Slf4j
public class WechatRefundMgsReceiver {

    @Autowired
    private TransRecordFeginService transRecordFeginService;

    @Autowired
    private TransRecordOceanNewSecondaryFeignService transRecordOceanNewSecondaryFeginService;

    @Autowired
    private TransRecordOceanDetailNewSecondaryFeignService transRecordOceanDetailNewSecondaryFeginService;

    @Autowired
    private WxSaasService wxSaasService;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    @Autowired
    private OceanTransferService oceanTransferService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private RedissonClientTemplate redissonClientTemplate;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_REFUND_QUEUE),key = RabbitMqConstant.WECHAT_REFUND_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_REFUND_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        List<String> acquiredRefundLockKeys = new ArrayList<>();
        try{
            log.info("收到退款消息，{}",msg);
            JSONObject transferJson = new JSONObject(msg);
            String guid =transferJson.optString("guid");
            String clientIp =transferJson.optString("ip");
            String roomConversationId =transferJson.optString("roomConversationId");
            String senderName =transferJson.optString("senderName");
            Long agentId =transferJson.getLong("agentId");
            Long acctId =transferJson.optLong("acctId");
            String acctTypeClassName =transferJson.getString("acctTypeClassName");
            String customerReserveId =transferJson.getString("customerReserveId");
            int agentType = transferJson.optInt("agentType");
            String agentName =transferJson.optString("agentName");
            String customerReserveName = transferJson.optString("customerReserveName");
            String businessType =transferJson.optString("businessType");
            String agentGroupId =transferJson.optString("agentGroupId");
            String responsOpenUserId =transferJson.optString("responsOpenUserId");
            String optType = transferJson.optString("optType");
            String groupName =transferJson.optString("groupName");
            String custName =transferJson.optString("custName");
            Long corporateId =transferJson.getLong("corporateId");
            String authOwner =transferJson.optString("authOwner");
            String agentDomain =transferJson.optString("agentDomain");
            BigDecimal totalRebateAmount =transferJson.getBigDecimal("totalRebateAmount");
            BigDecimal totalTranAmount =transferJson.getBigDecimal("totalTranAmount");
            List<Long> accountIds = new ArrayList<>();
            JSONArray accountIdsJson =transferJson.getJSONArray("accountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                accountIds.add(accountIdsJson.getLong(i));
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            JSONArray transRecordArray = transferJson.getJSONArray("transferRecordList");
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                if (!tryLockSecondaryRefundAccounts(transRecordArray, agentId, acquiredRefundLockKeys)) {
                    wxSaasService.sendRoomAtMessage(guid, "退款处理中，请稍后重新发送退款！", roomConversationId, atList, clientIp);
                    return;
                }
                JSONArray refreshedRecords = rebuildSecondaryRefundRecords(transRecordArray, agentId);
                if (refreshedRecords == null) {
                    log.warn("巨量二代退款-消费时重新计算退款明细失败，原请求：{}", transRecordArray);
                    notifySecondaryRefundRebuildFailure(transRecordArray, guid, clientIp, roomConversationId, atList,
                            corporateId, responsOpenUserId, groupName);
                    return;
                }
                transRecordArray = refreshedRecords;
                transferJson.put("transferRecordList", refreshedRecords);
                totalRebateAmount = calculateTotalRebateAmount(refreshedRecords);
                transferJson.put("totalRebateAmount", totalRebateAmount);
                JSONObject firstDetail = refreshedRecords.getJSONObject(0).getJSONArray("transferDetail").getJSONObject(0);
                customerReserveId = firstDetail.optString("customerReserveId", customerReserveId);
                customerReserveName = firstDetail.optString("customerReserveName", customerReserveName);
                businessType = firstDetail.optString("businessType", businessType);
                // 下游查询结果、审批及通知均可能继续读取 transferJson，不能保留链接快照中的资金账户信息。
                transferJson.put("customerReserveId", customerReserveId);
                transferJson.put("customerReserveName", customerReserveName);
                transferJson.put("businessType", businessType);
                log.info("巨量二代退款-消费时重新计算后的退款明细：{}", refreshedRecords);
            }
            List<AddTransRecordReqVo> addTransRecordList = new ArrayList<>();
            String[] ids = new String[transRecordArray.length()];
            Map<String,BigDecimal> remitterDetailMap = new HashMap<>();
            Map<String,String> remitterIsBrandMap = new HashMap<>();
            for (int i = 0; i < transRecordArray.length(); i++){
                JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                AddTransRecordReqVo addTransRecordReqVo = new AddTransRecordReqVo();
                addTransRecordReqVo.setId(transRecordJson.getString("id"));
                ids[i] = transRecordJson.getString("id");
                addTransRecordReqVo.setAgentId(transRecordJson.getLong("agentId"));
                addTransRecordReqVo.setAcctTypeName(transRecordJson.optString("acctTypeName"));
                remitterDetailMap.put(String.valueOf(transRecordJson.getLong("tranOutAdvId")),transRecordJson.getBigDecimal("amount"));
                if(transRecordJson.getString("isBrand").equals(BaseConstant.CASH_TYPE_NOBRAND)){
                    remitterDetailMap.put(transRecordJson.getLong("tranOutAdvId")+"_noBrand",transRecordJson.getBigDecimal("amount"));
                    remitterDetailMap.put(transRecordJson.getLong("tranOutAdvId")+"_brand",BigDecimal.ZERO);
                }else {
                    remitterDetailMap.put(transRecordJson.getLong("tranOutAdvId")+"_brand",transRecordJson.getBigDecimal("amount"));
                    remitterDetailMap.put(transRecordJson.getLong("tranOutAdvId")+"_noBrand",BigDecimal.ZERO);
                }
                remitterIsBrandMap.put(String.valueOf(transRecordJson.getLong("tranOutAdvId")),transRecordJson.getString("isBrand"));
                addTransRecordReqVo.setAcctTypeId(transRecordJson.optLong("acctTypeId"));
                addTransRecordReqVo.setTranType(transRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transRecordJson.optString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transRecordJson.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transRecordJson.getLong("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transRecordJson.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transRecordJson.getLong("tranOutAdvId"));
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
                Result addTransRecordResult  =transRecordOceanNewSecondaryFeginService.add(addTransRecordList);
                if(!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("添加交易记录失败,code:{},msg:{}",addTransRecordResult.getCode(),addTransRecordResult.getMsg());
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
                    String id = transferRecord.getString("id");
                    String bussinessTypeName =null;
                    if(!StringUtils.isBlank(businessType)){
                        bussinessTypeName =  businessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                    }
                    feishuMessageTemplateUtil.sendSecondaryRefundConfirmMsg(corporateId,TransferTypeEnum.REFUND,"jl",
                            custName,agentName,advertiseName,advertiseId,customerReserveName,bussinessTypeName,amount,rebateAmount,agentDomain,id);

                    JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                    List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                    BigDecimal agentRebateAmount = BigDecimal.ZERO;
                    for (int j = 0; j < transferDetailArray.length(); j++) {
                        JSONObject detailJson = transferDetailArray.getJSONObject(j);
                        AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                        addTransDetail.setCustId(detailJson.optString("custId"));
                        addTransDetail.setAcctTypeName(detailJson.optString("acctTypeName",""));
                        addTransDetail.setAcctTypeId(detailJson.optLong("acctTypeId"));
                        addTransDetail.setAdvertiserId(detailJson.optLong("advertiserId"));
                        addTransDetail.setAgentName(detailJson.optString("agentName"));
                        addTransDetail.setAgentId(detailJson.optLong("agentId"));
                        addTransDetail.setCustomerReserveId(detailJson.optString("customerReserveId"));
                        addTransDetail.setAdvertiserName(detailJson.optString("advertiserName"));
                        addTransDetail.setIndustryClassName(detailJson.optString("industryClassName"));
                        addTransDetail.setIndustryClassId(detailJson.optLong("industryClassId"));
                        addTransDetail.setCustomerReserveName(detailJson.optString("customerReserveName"));
                        addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                        addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                        addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                        addTransDetail.setRebateTypeName(detailJson.optString("rebateTypeName"));
                        addTransDetail.setTranId(detailJson.optString("tranId"));
                        addTransDetail.setTranOutId(detailJson.optString("tranOutId"));
                        addTransDetail.setSystemTagName(detailJson.optString("systemTagName"));
                        addTransDetail.setSystemTagId(detailJson.optLong("systemTagId"));
                        addTransDetail.setPlatformName(detailJson.optString("platformName"));
                        addTransDetail.setTranType(detailJson.getInt("tranType"));
                        addTransDetail.setTranTime(detailJson.optString("tranTime"));
                        String agentRebateTypeName =detailJson.optString("agentRebateTypeName");
                        BigDecimal agentRebatePolicy = detailJson.optBigDecimal("agentRebatePolicy",BigDecimal.ZERO);
                        //查询代理商返点
                        if(!StringUtils.isEmpty(agentRebateTypeName)) {
                            addTransDetail.setAgentRebateTypeName(agentRebateTypeName);
                            BigDecimal aRebateAmount = ReturnPointUtil.getPostReturnAmount(agentRebateTypeName,
                                    agentRebatePolicy, addTransDetail.getAmount());
                            agentRebateAmount = agentRebateAmount.add(aRebateAmount);
                            addTransDetail.setAgentRebateAmount(aRebateAmount);
                        }else{
                            addTransDetail.setAgentRebatePolicy(BigDecimal.ZERO);
                            addTransDetail.setAgentRebateAmount(addTransDetail.getAmount());
                            agentRebateAmount = agentRebateAmount.add(addTransDetail.getAmount());
                        }
                        detailList.add(addTransDetail);
                        UpdateTranDetailFrozenAmountReqVo updateDetail = new UpdateTranDetailFrozenAmountReqVo();
                        updateDetail.setId(Long.parseLong(detailJson.optString("tranOutId")));
                        updateDetail.setFrozenAmount(detailJson.getBigDecimal("frozenAmount"));
                        updateDetailList.add(updateDetail);
                    }
                    wxMsg.append("账户ID：").append(advertiseId).append("\n");
                    wxMsg.append("退款金额：").append(amount).append("\n");
                    wxMsg.append("实退金额：").append(agentRebateAmount==null?"":agentRebateAmount).append("\n");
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
                    bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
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
                    redisUtils.setObj(String.format(RedisKeyConstant.OCEAN_SECONDARY_REFUND_TRANS_DETAIL_KEY,transferRecord.getString("id")),transDetailMap);
                }
                //更新对应充值单冻结金额
                if (!CollectionUtils.isEmpty(updateDetailList)){
                    transRecordOceanDetailNewSecondaryFeginService.updateFrozenAmount(updateDetailList);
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

                String accessTokenKey = null;
                switch (acctTypeClassName) {
                    case "巨量广告":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                        break;
                    case "信息流":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                        break;
                    case "本地推":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                        break;
                    case "巨量千川":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY,agentId,authOwner);
                        break;
                    case "巨量星图":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                        break;
                    default:
                        log.info("账户分类：{} 不支持充值", acctTypeClassName);
                        break;
                }
                if(!redisUtils.exists(accessTokenKey)){
                    //发送企业微信消息
                    if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                    }
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("ADToken失效");
                    updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                    Result<Integer> updateResult =transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }
                String accessToken = redisUtils.hget(accessTokenKey,"accessToken");
                //获取最大可转金额
                List<QueryCanTransferResultBean> queryCanTransferResult = oceanTransferService.queryCanTransferBlance(accessToken, acctId, acctId, accountIds, BaseConstant.TRANSFER_DIRECTION_OUT, 1,groupName,custName,corporateId,responsOpenUserId,TransferTypeEnum.REFUND,roomConversationId,guid,atList,clientIp);
                if(queryCanTransferResult == null){
                    //发送企业微信消息
                    if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                    }
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("字节返回失败，查询最大可转余额失败");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                    Result<Integer> updateResult =transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }
                //检查最大可转余额
                List<Map<String, Object>> targetAccountList = new ArrayList<>();
                Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
                payeeDetailMap.put(acctId+"", totalTranAmount);
                Map<String, String> payeeIsBrandMap = new HashMap<>();
                boolean flag = oceanTransferService.checkTransferAmount(queryCanTransferResult,remitterIsBrandMap, remitterDetailMap,payeeIsBrandMap,payeeDetailMap, roomConversationId, guid, atList, corporateId,groupName,custName, targetAccountList, TransferTypeEnum.REFUND, responsOpenUserId, clientIp,optType);
                if (!flag) {
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("广告账户余额不足");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                    Result<Integer> updateResult =transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }
                //发起转账申请
                String bizRequestNo = UUidUtil.getUUid();
                String transferSerial = oceanTransferService.createTransfer(accessToken, bizRequestNo, acctId, acctId, targetAccountList, BaseConstant.TRANSFER_DIRECTION_OUT
                        ,groupName,custName,corporateId,responsOpenUserId,TransferTypeEnum.REFUND,roomConversationId,guid,atList,clientIp,optType);
                if(StringUtils.isEmpty(transferSerial)){
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("字节返回失败，发起转账失败！");
                    updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                    Result<Integer> updateResult =transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }
                //转账结果查询
                oceanTransferService.queryTransferDetail(accessToken, acctId, bizRequestNo, transferSerial, transferJson, agentDomain, 1,TransferTypeEnum.REFUND,optType,accountIds);
            }

        }catch (Exception e){
            log.error("退款mq消息消费 失败，{}", ExceptionUtils.getThrowables(e));
//            channel.basicReject(deliveryTag, false);
        }finally {
            for (int i = acquiredRefundLockKeys.size() - 1; i >= 0; i--) {
                redissonClientTemplate.unlock(acquiredRefundLockKeys.get(i));
            }
//            channel.basicAck(deliveryTag, false);
        }
    }

    /**
     * 巨量二代按广告账户 ID 重新选择充值单。链接快照只保留退款申请金额，
     * 最终明细始终以消费时的“充值 - 已退 - 冻结”余额为准。
     */
    private JSONArray rebuildSecondaryRefundRecords(JSONArray originalRecords, Long agentId) {
        List<Long> advertiserIds = new ArrayList<>();
        Map<Long, BigDecimal> requestAmountMap = new LinkedHashMap<>();
        for (int i = 0; i < originalRecords.length(); i++) {
            JSONObject record = originalRecords.getJSONObject(i);
            long advertiserId = record.optLong("tranOutAdvId");
            BigDecimal amount = record.optBigDecimal("amount", BigDecimal.ZERO);
            if (advertiserId <= 0 || amount.compareTo(BigDecimal.ZERO) <= 0
                    || requestAmountMap.put(advertiserId, amount) != null) {
                return null;
            }
            advertiserIds.add(advertiserId);
        }
        Result<Map<String, List<GetAdvRechargeRespVo>>> rechargeResult =
                transRecordOceanNewSecondaryFeginService.queryAdvRechagreList(advertiserIds, agentId);
        if (!ResponseExceptionEnum.SUCCESS.getCode().equals(rechargeResult.getCode())
                || CollectionUtils.isEmpty(rechargeResult.getData())) {
            log.error("巨量二代退款-消费时查询充值记录失败，code:{}, msg:{}",
                    rechargeResult.getCode(), rechargeResult.getMsg());
            return null;
        }

        JSONArray refreshedRecords = new JSONArray();
        for (int i = 0; i < originalRecords.length(); i++) {
            JSONObject record = new JSONObject(originalRecords.getJSONObject(i).toString());
            long advertiserId = record.getLong("tranOutAdvId");
            BigDecimal remainingAmount = requestAmountMap.get(advertiserId);
            List<GetAdvRechargeRespVo> rechargeRecords = rechargeResult.getData().get(String.valueOf(advertiserId));
            if (CollectionUtils.isEmpty(rechargeRecords)) {
                return null;
            }
            JSONArray details = new JSONArray();
            BigDecimal rebateAmount = BigDecimal.ZERO;
            for (GetAdvRechargeRespVo recharge : rechargeRecords) {
                BigDecimal availableAmount = recharge.getAmount().subtract(
                        recharge.getRefundAmount() == null ? BigDecimal.ZERO : recharge.getRefundAmount());
                if (availableAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                BigDecimal allocatedAmount = remainingAmount.min(availableAmount);
                details.put(buildSecondaryRefundDetail(record, recharge, allocatedAmount));
                rebateAmount = rebateAmount.add(ReturnPointUtil.getPostReturnAmount(
                        recharge.getRebateTypeName(), recharge.getRebatePolicy(), allocatedAmount));
                remainingAmount = remainingAmount.subtract(allocatedAmount);
                if (remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
            }
            if (remainingAmount.compareTo(BigDecimal.ZERO) > 0 || details.length() == 0) {
                log.warn("巨量二代退款-广告账户{}可退款额度不足，未覆盖:{}", advertiserId, remainingAmount);
                return null;
            }
            JSONObject firstDetail = details.getJSONObject(0);
            record.put("customerReserveId", firstDetail.getString("customerReserveId"));
            record.put("rebateAmount", rebateAmount);
            record.put("transferDetail", details);
            refreshedRecords.put(record);
        }
        return refreshedRecords;
    }

    private JSONObject buildSecondaryRefundDetail(JSONObject record, GetAdvRechargeRespVo recharge, BigDecimal amount) {
        JSONObject detail = new JSONObject();
        detail.put("tranOutId", recharge.getId());
        detail.put("frozenAmount", (recharge.getFrozenAmount() == null ? BigDecimal.ZERO : recharge.getFrozenAmount()).add(amount));
        detail.put("rebatePolicy", recharge.getRebatePolicy());
        detail.put("rebateTypeName", recharge.getRebateTypeName());
        detail.put("amount", amount);
        detail.put("rebateAmount", ReturnPointUtil.getPostReturnAmount(recharge.getRebateTypeName(), recharge.getRebatePolicy(), amount));
        detail.put("customerReserveId", recharge.getCustomerReserveId());
        detail.put("customerReserveName", recharge.getCustomerReserveName());
        detail.put("businessType", recharge.getBusinessType());
        detail.put("custId", recharge.getCustId());
        detail.put("advertiserId", record.getLong("tranOutAdvId"));
        detail.put("advertiserName", record.optString("tranOutAdvName"));
        detail.put("systemTagName", recharge.getSystemTagName());
        detail.put("systemTagId", recharge.getSystemTagId());
        detail.put("acctTypeName", recharge.getAcctTypeName());
        detail.put("acctTypeId", recharge.getAcctTypeId());
        detail.put("industryClassName", recharge.getIndustryClassName());
        detail.put("industryClassId", recharge.getIndustryClassId());
        detail.put("agentName", recharge.getAgentName());
        detail.put("agentId", recharge.getAgentId());
        detail.put("platformName", "巨量引擎");
        detail.put("tranId", record.getString("id"));
        detail.put("tranType", TransferTypeEnum.REFUND.getType());
        detail.put("agentRebatePolicy", recharge.getAgentRebatePolicy());
        detail.put("agentRebateTypeName", recharge.getAgentRebateTypeName());
        detail.put("tranTime", recharge.getTranTime() == null ? "" : DateUtils.dateTimeToStr(recharge.getTranTime(), DateUtils.DATETIME_FORMAT));
        return detail;
    }

    private BigDecimal calculateTotalRebateAmount(JSONArray records) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < records.length(); i++) {
            total = total.add(records.getJSONObject(i).getBigDecimal("rebateAmount"));
        }
        return total;
    }

    private boolean tryLockSecondaryRefundAccounts(JSONArray records, Long agentId, List<String> acquiredLockKeys) {
        Set<Long> advertiserIds = new TreeSet<>();
        for (int i = 0; i < records.length(); i++) {
            long advertiserId = records.getJSONObject(i).optLong("tranOutAdvId");
            if (advertiserId <= 0) {
                return false;
            }
            advertiserIds.add(advertiserId);
        }
        for (Long advertiserId : advertiserIds) {
            String lockKey = "ocean:secondary:refund:" + agentId + ":" + advertiserId;
            if (!redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 15, 120)) {
                return false;
            }
            acquiredLockKeys.add(lockKey);
        }
        return true;
    }

    private void notifySecondaryRefundRebuildFailure(JSONArray records, String guid, String clientIp,
                                                      String roomConversationId, List<String> atList,
                                                      Long corporateId, String responsOpenUserId, String groupName) {
        List<Long> advertiserIds = new ArrayList<>();
        for (int i = 0; i < records.length(); i++) {
            advertiserIds.add(records.getJSONObject(i).getLong("tranOutAdvId"));
        }
        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(advertiserIds, null),
                roomConversationId, atList, clientIp);
        String advertiserIdText = StringUtils.join(advertiserIds, ",");
        feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(corporateId, responsOpenUserId,
                advertiserIdText, groupName, TransferTypeEnum.REFUND);
    }
}
