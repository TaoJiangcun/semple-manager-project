package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.BillType;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.QueryCanTransferResultBean;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.CustomerReserveFeignService;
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
import com.semple.manager.utils.util.JsonUtils;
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
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import java.util.stream.Collectors;

/**
 * @ClassName WechatTransferMsgReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/22 15:33
 * @Version 1.0
 */
@Component
@Slf4j
public class WechatTransferMsgReceiver {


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
    private CustomerReserveFeignService customerReserveFeignService;

    @Autowired
    private RabbitTemplate rabbitTemplate;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_TRANSFER_QUEUE), key = RabbitMqConstant.WECHAT_TRANSFER_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_TRANSFER_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        try {
            log.info("转账收到mq消息:{}",msg);
            JSONObject transferJson = new JSONObject(msg);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");
            Long agentId = transferJson.getLong("agentId");
            String acctId = transferJson.getString("acctId");
            String acctTypeClassName = transferJson.getString("acctTypeClassName");
            String customerReserveId = transferJson.optString("customerReserveId");
            String customerReserveName = transferJson.optString("customerReserveName");
            String businessType = transferJson.optString("businessType");
            String agentGroupId =transferJson.optString("agentGroupId");
            int agentType = transferJson.optInt("agentType");
            String agentName =transferJson.optString("agentName");
            String responsOpenUserId = transferJson.optString("responsOpenUserId");
            String groupName = transferJson.optString("groupName");
            String authOwner = transferJson.optString("authOwner");
            String agentDomain = transferJson.optString("agentDomain");
            String custName = transferJson.optString("custName");
            Long corporateId = transferJson.getLong("corporateId");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            BigDecimal brandAmount = transferJson.optBigDecimal("brandAmount",BigDecimal.ZERO);
            BigDecimal noBrandAmount = transferJson.optBigDecimal("noBrandAmount",totalTranAmount);
            BigDecimal totalTransferOutRebateAmount = transferJson.getBigDecimal("totalTransferOutRebateAmount");
            BigDecimal totalTransferInRebateAmount = transferJson.getBigDecimal("totalTransferInRebateAmount");
            Long remitterAccountId = transferJson.getLong("remitterAccountId");
            List<Long> payeeAccountIds = new ArrayList<>();
            JSONArray accountIdsJson =transferJson.getJSONArray("payeeAccountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                payeeAccountIds.add(accountIdsJson.getLong(i));
            }
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            List<AddTransRecordReqVo>  transRecordList = new ArrayList<>();

            Map<String,BigDecimal> payeeDetailMap = new HashMap<>();
            Map<String,String> payeeIsBrandMap = new HashMap<>();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                AddTransRecordReqVo addTransRecordReqVo = new AddTransRecordReqVo();
                addTransRecordReqVo.setId(transferRecord.getString("id"));
                ids[i] = transferRecord.getString("id");
                payeeDetailMap.put(String.valueOf(transferRecord.getLong("tranInAdvId")),transferRecord.getBigDecimal("amount"));
                payeeIsBrandMap.put(String.valueOf(transferRecord.getLong("tranInAdvId")),transferRecord.getString("isBrand"));
                addTransRecordReqVo.setAgentId(transferRecord.getLong("agentId"));
                addTransRecordReqVo.setAcctTypeName(transferRecord.getString("acctTypeName"));
                addTransRecordReqVo.setAcctTypeId(transferRecord.getLong("acctTypeId"));
                addTransRecordReqVo.setTranType(transferRecord.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transferRecord.getString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                addTransRecordReqVo.setCustId(transferRecord.getString("custId"));
                addTransRecordReqVo.setAmount(transferRecord.getBigDecimal("amount"));
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.WAIT.getStatus());
                }else {
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                }
                transRecordList.add(addTransRecordReqVo);
            }

            List<String> atList = new ArrayList<>();
            atList.add(senderName);

            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result addTransRecordResult  =transRecordOceanNewSecondaryFeginService.add(transRecordList);
                if(!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("添加交易记录失败,code:{},msg:{}",addTransRecordResult.getCode(),addTransRecordResult.getMsg());
                    return;
                }
            }else{
                Result<Integer> addTransRecordResult = transRecordFeginService.add(transRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
            }
            //如果转出账户返点后金额小于转入账户返点后金额，则需要扣减资金账户，需要判断资金账户余额是否足够，如果足够则需要冻结 多出的金额
            if(totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount)< 0){
                //获取资金账户余额
                Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
                if(!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("获取资金账户余额失败,code:{},msg:{}",getReserveAmountResult.getCode(),getReserveAmountResult.getMsg());
                    return;
                }
                //垫款
                BigDecimal availAmount =getReserveAmountResult.getData().getAvailableAmout();
                if(BigDecimal.ZERO.compareTo(availAmount.subtract(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount))) > 0){
                    //备款余额不足
                    if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                        Result<Integer>  updateStatusResult = transRecordOceanNewSecondaryFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"资金账户余额不足");
                        if(!updateStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                            log.error("更新交易记录状态失败,code:{},msg:{}",updateStatusResult.getCode(),updateStatusResult.getMsg());
                            return;
                        }
                    }else{
                        Result<Integer>  updateStatusResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"资金账户余额不足");
                        if (!updateStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                            log.error("更新交易记录状态失败,code:{},msg:{}", updateStatusResult.getCode(), updateStatusResult.getMsg());
                            return;
                        }
                    }
                    //发送企业微信消息
                    String wxMsg = "\n总转出："+totalTransferOutRebateAmount+"\n"+"总转入："+totalTransferInRebateAmount+"\n"
                            +"需补金额："+totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount)+"\n"+"资金账户余额："+availAmount+"\n"+"资金账户余额不足！";
                    wxSaasService.sendRoomAtMessage(guid,wxMsg, roomConversationId, atList,clientIp);
                    return;
                }
                // 判断是否使用垫款，且垫款当前时间时否能使用
                if(totalTransferOutRebateAmount.compareTo(availAmount.subtract(getReserveAmountResult.getData().getAvailableAdvances())) > 0 && !getReserveAmountResult.getData().getIsAvailableAdvances()){
                    //发送企业微信消息
                    wxSaasService.sendRoomAtMessage(guid,TransferTypeEnum.TRANS.getName()+"失败，请联系销售人员处理", roomConversationId, atList,clientIp);
                    String tranOutAdvIds = String.join(",", transRecordList.stream().map(AddTransRecordReqVo::getTranOutAdvId).distinct().toArray(String[]::new));
                    // 发送飞书消息
                    feishuMessageTemplateUtil.sendCustResponseAdvancesFailMsg(groupName,custName,corporateId,
                            responsOpenUserId,1,TransferTypeEnum.TRANS, tranOutAdvIds);
                    if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                        Result<Integer>  updateResult =transRecordOceanNewSecondaryFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"今日非垫款时间");
                        if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                            log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                        }
                    }else{
                        Result<Integer>  updateResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"今日非垫款时间");
                        if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                            log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                        }
                    }
                    return;
                }
                //更新备款冻结金额为冻结金额+充值金额
                Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId,totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
                if(!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("更新备款冻结金额失败,code:{},msg:{}",updateFrozenAmountResult.getCode(),updateFrozenAmountResult.getMsg());
                    return;
                }
            }
            //二代交易订单处理
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                StringBuilder wxMsg = new StringBuilder("\n");
                wxMsg.append("【你有一个待处理订单】").append("\n");
                wxMsg.append("交易类型：").append("【转账】").append("\n");
                List<UpdateTranDetailFrozenAmountReqVo> updateDetailList = new ArrayList<>();
                for (int i = 0; i < transferRecordArray.length(); i++) {
                    JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                    String tranInAdvId = String.valueOf(transferRecord.getLong("tranInAdvId"));
                    String tranInAdvName = transferRecord.getString("tranInAdvName");
                    String tranOutAdvId = String.valueOf(transferRecord.getLong("tranOutAdvId"));
                    String tranOutAdvName = transferRecord.getString("tranOutAdvName");
                    BigDecimal amount = transferRecord.getBigDecimal("amount");
                    String id= transferRecord.getString("id");

                    BigDecimal payRebateAmount = transferRecord.getBigDecimal("payRebateAmount");
                    BigDecimal collectRebateAmount = transferRecord.getBigDecimal("collectRebateAmount");
                    String bussinessTypeName =null;
                    if(!StringUtils.isBlank(businessType)){
                        bussinessTypeName =  businessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                    }
                    //发送飞书给客服负责人转账消息
                    feishuMessageTemplateUtil.sendSecondaryTransferConfirmMsg(corporateId,TransferTypeEnum.TRANS,"jl",
                            custName,agentName,tranInAdvId,tranInAdvName,tranOutAdvId,tranOutAdvName,customerReserveName,bussinessTypeName,amount,agentDomain,id);
                    wxMsg.append("转出账户ID：").append(tranOutAdvId).append("\n");
                    wxMsg.append("转入账户ID：").append(tranInAdvId).append("\n");
                    wxMsg.append("转账金额：").append(amount).append("\n");
                    wxMsg.append("\n");

                    JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                    List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                    for (int j = 0; j < transferDetailArray.length(); j++) {
                        JSONObject detailJson = transferDetailArray.getJSONObject(j);
                        AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                        addTransDetail.setCustId(detailJson.optString("custId"));
                        addTransDetail.setAcctTypeName(detailJson.optString("acctTypeName"));
                        addTransDetail.setAcctTypeId(detailJson.optLong("acctTypeId"));
                        addTransDetail.setAdvertiserId(detailJson.optLong("advertiserId"));
                        addTransDetail.setAgentName(detailJson.optString("agentName"));
                        addTransDetail.setAgentId(detailJson.optLong("agentId", 0L));
                        addTransDetail.setCustomerReserveId(detailJson.optString("customerReserveId"));
                        addTransDetail.setAdvertiserName(detailJson.getString("advertiserName"));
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
                        addTransDetail.setAfterPolicy(detailJson.optBigDecimal("afterPolicy", BigDecimal.ZERO));
                        if(detailJson.getInt("tranType") == TransferTypeEnum.REFUND.getType()){
                            UpdateTranDetailFrozenAmountReqVo updateDetail = new UpdateTranDetailFrozenAmountReqVo();
                            updateDetail.setId(Long.parseLong(detailJson.optString("tranOutId")));
                            updateDetail.setFrozenAmount(detailJson.getBigDecimal("amount"));
                            updateDetailList.add(updateDetail);
                        }
                        detailList.add(addTransDetail);
                    }
                    List<CustBillReqVo> billList = new ArrayList<>();
                    CustBillReqVo bill = new CustBillReqVo();
                    if (transferRecord.getBigDecimal("payRebateAmount").compareTo(transferRecord.getBigDecimal("collectRebateAmount")) >= 0) {
                        bill.setTranContent(BillType.TRANS_RESERVE.getDesc());
                        bill.setTranCode(BillType.TRANS_RESERVE.getCode());
                        bill.setTruthAmount(transferRecord.getBigDecimal("payRebateAmount").subtract(transferRecord.getBigDecimal("collectRebateAmount")));
                    } else {
                        bill.setTranContent(BillType.TRANS_SUPPLY.getDesc());
                        bill.setTranCode(BillType.TRANS_SUPPLY.getCode());
                        bill.setTruthAmount(transferRecord.getBigDecimal("collectRebateAmount").subtract(transferRecord.getBigDecimal("payRebateAmount")).negate());
                    }
                    bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                    bill.setTranOutName(transferRecord.getString("tranOutAdvName"));
                    bill.setReserveFundId(transferRecord.optString("customerReserveId"));
                    bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                    bill.setTranInId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                    bill.setTranInName(transferRecord.getString("tranInAdvName"));
                    bill.setTranId(transferRecord.getString("id"));
                    bill.setCustId(transferRecord.getString("custId"));
                    bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                    billList.add(bill);

                    Map<String,Object>  transferRecordMap = new HashMap<>();
                    transferRecordMap.put("transDetail",detailList);
                    transferRecordMap.put("transBill",billList);
                    transferRecordMap.put("payRebateAmount",payRebateAmount);
                    transferRecordMap.put("collectRebateAmount",collectRebateAmount);
                    transferRecordMap.put("guid",guid);
                    transferRecordMap.put("senderName",senderName);
                    transferRecordMap.put("ip",clientIp);
                    transferRecordMap.put("roomConversationId",roomConversationId);
                    transferRecordMap.put("groupName",groupName);
                    transferRecordMap.put("custName",custName);
                    transferRecordMap.put("responsOpenUserId",responsOpenUserId);
                    transferRecordMap.put("businessType",businessType);
                    //交易详情存储redis
                    redisUtils.setObj(String.format(RedisKeyConstant.OCEAN_SECONDARY_TRAN_TRANS_DETAIL_KEY,transferRecord.getString("id")),transferRecordMap);
                }

                //更新对应充值单冻结金额
                if (!CollectionUtils.isEmpty(updateDetailList)){
                    transRecordOceanDetailNewSecondaryFeginService.updateFrozenAmount(updateDetailList);
                }
                //发送代理商消息
                if(!StringUtils.isBlank(agentGroupId)) {
                    wxSaasService.sendTextMessage(guid, wxMsg.toString(), agentGroupId, clientIp);
                }
            }else{
                String accessTokenKey = null;
                switch (acctTypeClassName) {
                    case "巨量广告":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                        break;
                    case "信息流":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                        break;
                    case "本地推":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                        break;
                    case "巨量千川":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, authOwner);
                        break;
                    case "巨量星图":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                        break;
                    default:
                        log.info("账户分类：{} 不支持充值", acctTypeClassName);
                        break;
                }
                if (!redisUtils.exists(accessTokenKey)) {
                    //发送企业微信消息
                    wxSaasService.sendRoomAtMessage(guid,"转账失败，请联系销售处理！", roomConversationId, atList,clientIp);
                    // token失效发送飞书消息
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName, custName, corporateId,
                            responsOpenUserId, acctTypeClassName, TransferTypeEnum.TRANS);
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("ADToken失效");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    if(totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount)< 0){
                        updateRecordStatus.setRebateAmount(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
                    }else{
                        updateRecordStatus.setRebateAmount(BigDecimal.ZERO);
                    }
                    updateRecordStatus.setTransType(TransferTypeEnum.TRANS.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }

                //获取accessToken
                String accessToken = redisUtils.hget(accessTokenKey, "accessToken");

                //查询最大可转余额
                List<QueryCanTransferResultBean> queryCanTransferResult = oceanTransferService.queryCanTransferBlance(accessToken, Long.parseLong(acctId), remitterAccountId,  payeeAccountIds, BaseConstant.TRANSFER_DIRECTION_IN,
                        1, groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.TRANS, roomConversationId, guid, atList, clientIp);
                if (queryCanTransferResult == null) {
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("字节返回失败，查询最大可转余额失败");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    if(totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount)< 0){
                        updateRecordStatus.setRebateAmount(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
                    }else{
                        updateRecordStatus.setRebateAmount(BigDecimal.ZERO);
                    }
                    updateRecordStatus.setTransType(TransferTypeEnum.TRANS.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }
                Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
                remitterDetailMap.put(remitterAccountId + "", totalTranAmount);
                remitterDetailMap.put(remitterAccountId+"_brand",brandAmount);
                remitterDetailMap.put(remitterAccountId+"_noBrand",brandAmount);
                Map<String, String> remitterIsBrandMap = new HashMap<>();
                log.info("查询最大可转余额结果：{}", JsonUtils.toJson(queryCanTransferResult));
                //检查最大可转余额
                List<Map<String, Object>> targetAccountList = new ArrayList<>();
                boolean flag = oceanTransferService.checkTransferAmount(queryCanTransferResult, remitterIsBrandMap,remitterDetailMap,payeeIsBrandMap,payeeDetailMap, roomConversationId, guid, atList, corporateId, groupName, custName, targetAccountList, TransferTypeEnum.TRANS, responsOpenUserId, clientIp,null);
                if (!flag) {
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("转出账户余额不足");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    if(totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount)< 0){
                        updateRecordStatus.setRebateAmount(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
                    }else{
                        updateRecordStatus.setRebateAmount(BigDecimal.ZERO);
                    }
                    updateRecordStatus.setTransType(TransferTypeEnum.TRANS.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }
                //发起转账申请
                String bizRequestNo = UUidUtil.getUUid();
                String transferSerial = oceanTransferService.createTransfer(accessToken, bizRequestNo, Long.parseLong(acctId), remitterAccountId, targetAccountList,
                        BaseConstant.TRANSFER_DIRECTION_IN, groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.TRANS, roomConversationId, guid, atList, clientIp,null);
                if (StringUtils.isEmpty(transferSerial)) {
                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账返回失败", TransferTypeEnum.TRANS);
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("字节返回失败，发起转账失败！");
                    if(totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount)< 0){
                        updateRecordStatus.setRebateAmount(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
                    }else{
                        updateRecordStatus.setRebateAmount(BigDecimal.ZERO);
                    }
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.TRANS.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("更新交易记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                    }
                    return;
                }
                //转账结果查询
                oceanTransferService.queryTransferDetail(accessToken, Long.parseLong(acctId), bizRequestNo, transferSerial, transferJson, agentDomain, 1, TransferTypeEnum.TRANS,null,payeeAccountIds);
            }
        } catch (Exception e) {
            log.error("转账mq消息消费 失败，{}", ExceptionUtils.getThrowables(e));
        }
    }
}
