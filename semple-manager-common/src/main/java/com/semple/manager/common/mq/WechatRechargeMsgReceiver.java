package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.BillType;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.GetRebateSecondInfoRespVo;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.QueryCanTransferResultBean;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.TransRecordFeginService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @ClassName WechatRechargeMsgReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/26 18:27
 * @Version 1.0
 */
@Component
@Slf4j
public class WechatRechargeMsgReceiver {


    @Autowired
    private TransRecordFeginService  transRecordFeginService;

    @Autowired
    private TransRecordOceanNewSecondaryFeignService transRecordOceanNewSecondaryFeginService;

    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;


    @Autowired
    private WxSaasService wxSaasService;

    @Autowired
    private OceanTransferService oceanAdTransferService;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private RedisUtils redisUtils;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_RECHAGRE_QUEUE),key = RabbitMqConstant.WECHAT_RECHAGRE_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_RECHAGRE_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        try{
            log.info("收到充值消息，{}",msg);
            JSONObject transferJson = new JSONObject(msg);
            String guid =transferJson.getString("guid");
            String clientIp =transferJson.getString("ip");
            String roomConversationId =transferJson.getString("roomConversationId");
            String senderName =transferJson.getString("senderName");
            String groupName =transferJson.optString("groupName");
            String custName =transferJson.optString("custName");
            int agentType = transferJson.optInt("agentType");

            String acctTypeClassName =transferJson.getString("acctTypeClassName");
            String customerReserveId =transferJson.getString("customerReserveId");
            String customerReserveName = transferJson.optString("customerReserveName");
            String businessType =transferJson.optString("businessType");
            String agentGroupId =transferJson.optString("agentGroupId");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            BigDecimal brandAmount = transferJson.optBigDecimal("brandAmount",BigDecimal.ZERO);
            BigDecimal noBrandAmount = transferJson.optBigDecimal("noBrandAmount",totalTranAmount);
            Long corporateId =transferJson.getLong("corporateId");
            String authOwner =transferJson.optString("authOwner");
            String agentDomain =transferJson.optString("agentDomain");
            String acctTypeName =transferJson.getString("acctTypeName");
            String agentName =transferJson.optString("agentName");
            Long acctId =transferJson.getLong("acctId");
            String responsOpenUserId =transferJson.getString("responsOpenUserId");
            Long agentId = transferJson.getLong("agentId");
            List<Long> accountIds = new ArrayList<>();
            JSONArray accountIdsJson =transferJson.getJSONArray("accountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                accountIds.add(accountIdsJson.getLong(i));
            }
            Map<String,BigDecimal> payeeDetailMap = new HashMap<>();
            Map<String,String> payeeIsBrandMap = new HashMap<>();
            String[] ids = new String[transferRecordArray.length()];
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            List<AddTransRecordReqVo>  transRecordList = new ArrayList<>();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                AddTransRecordReqVo addTransRecordReqVo = new AddTransRecordReqVo();
                addTransRecordReqVo.setId(transferRecord.getString("id"));
                ids[i] = transferRecord.getString("id");
                addTransRecordReqVo.setAgentId(transferRecord.getLong("agentId"));
                addTransRecordReqVo.setAcctTypeName(transferRecord.getString("acctTypeName"));
                addTransRecordReqVo.setAcctTypeId(transferRecord.getLong("acctTypeId"));
                addTransRecordReqVo.setTranType(transferRecord.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transferRecord.getString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                addTransRecordReqVo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                addTransRecordReqVo.setCustId(transferRecord.getString("custId"));
                addTransRecordReqVo.setAmount(transferRecord.getBigDecimal("amount"));
                addTransRecordReqVo.setTranTime(new Date());
                payeeDetailMap.put(String.valueOf(transferRecord.getLong("tranInAdvId")),transferRecord.getBigDecimal("amount"));
                payeeIsBrandMap.put(String.valueOf(transferRecord.getLong("tranInAdvId")),transferRecord.getString("isBrand"));
                addTransRecordReqVo.setRebatePolicy(transferRecord.getBigDecimal("rebatePolicy"));
                addTransRecordReqVo.setRebateTypeName(transferRecord.getString("rebateTypeName"));
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.WAIT.getStatus());
                }else{
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                }

                transRecordList.add(addTransRecordReqVo);
            }
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result addTransRecordResult  =transRecordOceanNewSecondaryFeginService.add(transRecordList);
                if(!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("添加交易记录失败,code:{},msg:{}",addTransRecordResult.getCode(),addTransRecordResult.getMsg());
                    return;
                }
            }else{
                Result addTransRecordResult  =transRecordFeginService.add(transRecordList);
                if(!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("添加交易记录失败,code:{},msg:{}",addTransRecordResult.getCode(),addTransRecordResult.getMsg());
                    return;
                }
            }

            //获取资金账户余额
            Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
            if(!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("获取资金账户余额失败,code:{},msg:{}",getReserveAmountResult.getCode(),getReserveAmountResult.getMsg());
                return;
            }
            //垫款
            BigDecimal availAmount =getReserveAmountResult.getData().getAvailableAmout();
            if(BigDecimal.ZERO.compareTo(availAmount.subtract(totalRebateAmount)) > 0){
                //备款余额不足
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    transRecordOceanNewSecondaryFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"资金账户余额不足");
                }else {
                    transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"资金账户余额不足");
                }
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,"资金账户余额为：" + availAmount + " 资金账户余额不足!"), roomConversationId, atList,clientIp);
                return;
            }
            // 判断是否使用垫款，且垫款当前时间时否能使用
            if(totalRebateAmount.compareTo(availAmount.subtract(getReserveAmountResult.getData().getAvailableAdvances())) > 0&& !getReserveAmountResult.getData().getIsAvailableAdvances()){
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList,clientIp);
                String tranInAdvIds = String.join(",", payeeDetailMap.keySet());
                // 发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseAdvancesFailMsg(groupName,custName,corporateId,
                        responsOpenUserId,1,TransferTypeEnum.RECHARGE, tranInAdvIds);

                Result<Integer>  updateStatusResult =null;
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    updateStatusResult= transRecordOceanNewSecondaryFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"今日非垫款时间");
                }else{
                    updateStatusResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"今日非垫款时间");
                }
                if(!updateStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("更新交易记录失败,code:{},msg:{}",updateStatusResult.getCode(),updateStatusResult.getMsg());
                }
                return;
            }
            //更新备款冻结金额为冻结金额+充值金额
            Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId,totalRebateAmount);
            if(!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("更新备款冻结金额失败,code:{},msg:{}",updateFrozenAmountResult.getCode(),updateFrozenAmountResult.getMsg());
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList,clientIp);
                return;
            }
            //如果广告账户为二代理商
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                StringBuilder wxMsg = new StringBuilder("\n");
                wxMsg.append("【你有一个待处理订单】").append("\n");
                wxMsg.append("交易类型：").append("【充值】").append("\n");
                for (int i = 0; i < transferRecordArray.length(); i++) {
                    JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                    JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
                    String id = transferRecord.getString("id");
                    AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                    addTransDetail.setCustId(transferDetailJson.optString("custId"));
                    addTransDetail.setAcctTypeName(transferDetailJson.optString("acctTypeName"));
                    addTransDetail.setAcctTypeId(transferDetailJson.optLong("acctTypeId"));
                    addTransDetail.setAdvertiserId(transferDetailJson.optLong("advertiserId"));
                    addTransDetail.setAgentName(transferDetailJson.optString("agentName"));
                    addTransDetail.setAgentId(transferDetailJson.optLong("agentId"));
                    addTransDetail.setCustomerReserveId(transferDetailJson.optString("customerReserveId"));
                    addTransDetail.setAdvertiserName(transferDetailJson.optString("advertiserName"));
                    addTransDetail.setIndustryClassName(transferDetailJson.optString("industryClassName"));
                    addTransDetail.setIndustryClassId(transferDetailJson.optLong("industryClassId"));
                    addTransDetail.setCustomerReserveName(transferDetailJson.optString("customerReserveName"));
                    addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(transferDetailJson.optString("rebateTypeName"));
                    addTransDetail.setTranId(transferRecord.optString("id"));
                    addTransDetail.setSystemTagName(transferDetailJson.optString("systemTagName"));
                    addTransDetail.setSystemTagId(transferDetailJson.optLong("systemTagId"));
                    addTransDetail.setPlatformName(transferDetailJson.optString("platformName"));
                    addTransDetail.setAfterPolicy(transferDetailJson.getBigDecimal("afterPolicy"));
                    addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                    Result<GetRebateSecondInfoRespVo> rebateSecondInfoResult = transRecordOceanNewSecondaryFeginService.getRebateInfoByAgent(transferDetailJson.optLong("agentId"),
                            null, transferDetailJson.optLong("systemTagId"), transferDetailJson.optLong("acctTypeId"), transferDetailJson.optLong("industryClassId"));
                    GetRebateSecondInfoRespVo  rebateSecondInfo = null;
                    if(rebateSecondInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        rebateSecondInfo =rebateSecondInfoResult.getData();
                    }
                    if (rebateSecondInfo != null&& rebateSecondInfo.getRebateTypeId()!=null) {
                        BigDecimal policy = rebateSecondInfo.getPublicPolicy();
                        String  agentRebateTypeName = CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(rebateSecondInfo.getRebateTypeId()));
                        addTransDetail.setAgentRebateTypeName(agentRebateTypeName);
                        BigDecimal aRebateAmount = ReturnPointUtil.getPostReturnAmount(agentRebateTypeName,
                                policy, addTransDetail.getAmount());
                        addTransDetail.setAgentRebateAmount(aRebateAmount);
                        addTransDetail.setAgentRebatePolicy(policy);
                    }else{
                        addTransDetail.setAgentRebateAmount(addTransDetail.getAmount());
                    }
                    List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                    detailList.add(addTransDetail);

                    List<CustBillReqVo> billList = new ArrayList<>();
                    CustBillReqVo bill = new CustBillReqVo();
                    bill.setTranContent(BillType.ADV_RECHARGE.getDesc());
                    bill.setTranCode(BillType.ADV_RECHARGE.getCode());
                    bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                    bill.setTranOutName(transferRecord.getString("tranOutAdvName"));
                    bill.setReserveFundId(transferRecord.getString("customerReserveId"));
                    bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                    bill.setTranInId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                    bill.setTranInName(transferRecord.getString("tranInAdvName"));
                    bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount").negate());
                    bill.setTranId(transferRecord.getString("id"));
                    bill.setCustId(transferRecord.getString("custId"));
                    bill.setTranNo(transferRecord.getString("id"));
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
                    redisUtils.setObj(String.format(RedisKeyConstant.OCEAN_SECONDARY_RECHARGE_TRANS_DETAIL_KEY,transferRecord.getString("id")),transDetailMap);

                    String advertiseName =  transferRecord.getString("tranInAdvName");
                    String advertiseId = String.valueOf(transferRecord.getLong("tranInAdvId"));
                    BigDecimal amount = transferRecord.getBigDecimal("amount");
                    String rebateTypeName = transferRecord.getString("rebateTypeName");
                    BigDecimal rebatePolicy =  transferRecord.getBigDecimal("rebatePolicy");
                    BigDecimal rebateAmount =  transferRecord.getBigDecimal("rebateAmount");

                    BigDecimal agentRebatePolicy = addTransDetail.getAgentRebatePolicy();
                    String agentRebateTypeName = addTransDetail.getAgentRebateTypeName();
                    BigDecimal agentRebateAmount = addTransDetail.getAgentRebateAmount();
                    String bussinessTypeName =null;

                    BigDecimal privateProfit = null;
                    BigDecimal transferAmt = rebateAmount;
                    if(!StringUtils.isBlank(businessType)){
                        bussinessTypeName =  businessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                        if(businessType.equals("BUSINESS_TO_CONSUMER")){
                            //获取对私的利润系数
                            if (redisUtils.exists(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY)) {
                                privateProfit= new BigDecimal(redisUtils.get(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY));
                            }
                        }
                    }
                    if (privateProfit !=null){
                        transferAmt = rebateAmount.multiply(privateProfit).setScale(2, RoundingMode.HALF_EVEN);;
                    }
                    wxMsg.append("账户ID：").append(advertiseId).append("\n");
                    wxMsg.append("充值金额：").append(amount).append("\n");
//                    wxMsg.append("返点比例：").append(addTransDetail.getAgentRebatePolicy()==null?"":addTransDetail.getAgentRebatePolicy()).append("\n");
                    wxMsg.append("应付金额：").append(addTransDetail.getAgentRebateAmount()==null?"":addTransDetail.getAgentRebateAmount()).append("\n");
                    wxMsg.append("\n");

                    Map<String,Object> transConfirmMap = new HashMap<>();
                    transConfirmMap.put("corporateId",corporateId);
                    transConfirmMap.put("transType",TransferTypeEnum.RECHARGE.getName());
                    transConfirmMap.put("platform","jl");
                    transConfirmMap.put("custName",custName);
                    transConfirmMap.put("agentName",agentName);
                    transConfirmMap.put("advertiserName",advertiseName);
                    transConfirmMap.put("advertiserId",advertiseId);
                    transConfirmMap.put("customerReserveName",customerReserveName);
                    transConfirmMap.put("bussinessTypeName",bussinessTypeName);
                    transConfirmMap.put("amount",amount);
                    transConfirmMap.put("rebateTypeName",rebateTypeName);
                    transConfirmMap.put("rebatePolicy",rebatePolicy);
                    transConfirmMap.put("rebateAmount",rebateAmount);
                    transConfirmMap.put("agentDomain",agentDomain);
                    transConfirmMap.put("agentGroupId",agentGroupId);
                    transConfirmMap.put("agentRebatePolicy",agentRebatePolicy);
                    transConfirmMap.put("agentRebateTypeName",agentRebateTypeName);
                    transConfirmMap.put("agentRebateAmount",agentRebateAmount);
                    transConfirmMap.put("guid",guid);
                    transConfirmMap.put("clientIp",clientIp);
                    transConfirmMap.put("agentWxMsg",wxMsg.toString());
                    transConfirmMap.put("id",id);
                    //代理商未设置政策 即代理商政策为0
                    if (agentRebatePolicy==null){
                        //如果客户政策大于代理商政策  发送飞书预警消息

                        String title = "政策未设置提醒";
                        String tip = "有一笔交易检测到代理商政策还未设置，请确认是否继续交易";
                        transConfirmMap.put("title",title);
                        //交易确认消息 存储 redis
                        redisUtils.setObj(String.format(RedisKeyConstant.OCEAN_SECONDARY_CONFIRM_MSG_KEY,id),transConfirmMap);
                         //如果代理商政策为0 发送代理商返点政策未设置消息
                        feishuMessageTemplateUtil.sendRebateNotSetPolicyWarnMsg(corporateId, TransferTypeEnum.RECHARGE,"jl",
                                custName,agentName,advertiseName,advertiseId,customerReserveName,bussinessTypeName,amount,rebateTypeName,rebatePolicy,
                                rebateAmount,agentDomain,id,agentRebatePolicy,agentRebateTypeName,agentRebateAmount,title,tip,Boolean.TRUE);
                        return;
                    }
                    if(transferAmt.compareTo(agentRebateAmount)<=0){
                        //如果客户应付小于等于端口应付时 发送飞书预警消息
                        String tilte = "政策预警提醒";
                        String tip;
                        if(transferAmt.compareTo(agentRebateAmount)<0){
                            tip = "有一笔交易单客户应付金额小于端口应付金额，请核查后确认是否继续交易";
                        }else{
                            tip = "有一笔交易单客户应付金额等于端口应付金额，请核查后确认是否继续交易";
                        }
                        transConfirmMap.put("title",tilte);
                        //交易确认消息存储 redis
                        redisUtils.setObj(String.format(RedisKeyConstant.OCEAN_SECONDARY_CONFIRM_MSG_KEY,id),transConfirmMap);
                        //如果客户政策大于代理商政策  发送飞书预警消息
                        feishuMessageTemplateUtil.sendRebatePolicyWarnMsg(corporateId, TransferTypeEnum.RECHARGE,"jl",custName,agentName
                                ,advertiseName,advertiseId,customerReserveName,bussinessTypeName,amount,rebateTypeName,rebatePolicy,rebateAmount,agentDomain,id
                                ,agentRebatePolicy,agentRebateTypeName,agentRebateAmount,tilte,tip,privateProfit,transferAmt,Boolean.TRUE);
                    }else{
                        //发送客户负责人飞书消息
                        feishuMessageTemplateUtil.sendSecondaryRechargeConfirmMsg(corporateId,TransferTypeEnum.RECHARGE,"jl",custName,agentName,
                                advertiseName,advertiseId,customerReserveName,bussinessTypeName,amount,rebateTypeName,rebatePolicy,rebateAmount,agentDomain,id,Boolean.FALSE);
                        //发送代理商消息
                        if(!StringUtils.isBlank(agentGroupId)) {
                            wxSaasService.sendTextMessage(guid, wxMsg.toString(), agentGroupId, clientIp);
                        }
                    }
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
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                    // token失效发送飞书消息
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName, custName, corporateId,
                            responsOpenUserId, acctTypeClassName, TransferTypeEnum.RECHARGE);
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("ADToken失效");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    return;
                }
                //获取accessToken
                String accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                //查询最大可转余额
                List<QueryCanTransferResultBean> queryCanTransferResult = oceanAdTransferService.queryCanTransferBlance(accessToken, acctId, acctId, accountIds, BaseConstant.TRANSFER_DIRECTION_IN,
                        1, groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.RECHARGE, roomConversationId, guid, atList, clientIp);
                if (queryCanTransferResult == null) {
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("字节返回失败，查询最大可转余额失败");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    return;
                }
                //检查最大可转余额
                List<Map<String, Object>> targetAccountList = new ArrayList<>();
                Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
                Map<String, String> remitterIsBrandMap = new HashMap<>();
                remitterDetailMap.put(String.valueOf(acctId), totalTranAmount);
                remitterDetailMap.put(acctId + "_brand", brandAmount);
                remitterDetailMap.put(acctId + "_noBrand", noBrandAmount);
                boolean flag = oceanAdTransferService.checkTransferAmount(queryCanTransferResult, remitterIsBrandMap, remitterDetailMap, payeeIsBrandMap, payeeDetailMap, roomConversationId, guid, atList, corporateId, groupName, custName, targetAccountList, TransferTypeEnum.RECHARGE, responsOpenUserId, clientIp, null);
                if (!flag) {
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("代理商备款余额不足");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    return;
                }
                //发起转账申请
                String bizRequestNo = UUidUtil.getUUid();
                String transferSerial = oceanAdTransferService.createTransfer(accessToken, bizRequestNo, acctId, acctId, targetAccountList,
                        BaseConstant.TRANSFER_DIRECTION_IN, groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.RECHARGE, roomConversationId, guid, atList, clientIp, null);
                if (StringUtils.isEmpty(transferSerial)) {
                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账返回失败", TransferTypeEnum.RECHARGE);
                    UpdateTransRecordFailStatusReqVo updateRecordStatus = new UpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("字节返回失败，发起转账失败！");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    return;
                }
                //转账结果查询
                oceanAdTransferService.queryTransferDetail(accessToken, acctId, bizRequestNo, transferSerial, transferJson, agentDomain, 1, TransferTypeEnum.RECHARGE, null,accountIds);
            }
        }catch (Exception e){
            log.error("充值消息 mq 消费异常：{}", ExceptionUtils.getThrowables(e));
//            channel.basicReject(deliveryTag, false);
        }finally {
//            channel.basicAck(deliveryTag, false);
        }
    }
}
