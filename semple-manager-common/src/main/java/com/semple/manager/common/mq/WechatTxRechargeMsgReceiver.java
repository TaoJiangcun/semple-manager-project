package com.semple.manager.common.mq;

import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.core.constants.enums.TencentFundType;
import com.semple.common.core.constants.enums.TencentTransferType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddTransRecordCapitalReqVo;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusSuccessReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.base.vo.resp.tx.GetTxRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.entity.QueryCanTransferResultBean;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.TencentApiService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.FreemarkeTools;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.TransRecordFeginService;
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
import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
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

import java.io.File;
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
public class WechatTxRechargeMsgReceiver {


    @Autowired
    private TxTransRecordFeginService transRecordFeginService;


    @Autowired
    private TxTransRecordNewSecondaryFeignService transRecordNewSecondaryFeignService;

    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;


    @Autowired
    private TencentApiService tencentApiService;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private WxSaasService wxSaasService;


    @Autowired
    private BaseConfig baseConfig;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_TX_RECHAGRE_QUEUE), key = RabbitMqConstant.WECHAT_TX_RECHAGRE_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_TX_RECHAGRE_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            log.info("收到充值消息，{}", msg);
            JSONObject transferJson = new JSONObject(msg);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");
            String groupName = transferJson.optString("groupName");
            String custName = transferJson.optString("custName");

            String customerReserveId = transferJson.getString("customerReserveId");
            String customerReserveName = transferJson.optString("customerReserveName");
            String businessType =transferJson.optString("businessType");
            String agentGroupId =transferJson.optString("agentGroupId");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            Long corporateId = transferJson.getLong("corporateId");
            String responsOpenUserId = transferJson.getString("responsOpenUserId");
            Long agentId = transferJson.getLong("agentId");
            int agentType = transferJson.optInt("agentType");
            String agentName = transferJson.optString("agentName");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            String acctId = transferJson.getString("acctId");
            String agentDomain = transferJson.getString("agentDomain");
            List<Long> accountIds = new ArrayList<>();
            JSONArray accountIdsJson = transferJson.getJSONArray("accountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                accountIds.add(accountIdsJson.getLong(i));
            }
            List<AddXhsTransRecordReqVo> transRecordList = new ArrayList<>();

            String[] ids = new String[transferRecordArray.length()];
            Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                AddXhsTransRecordReqVo addTransRecordReqVo = new AddXhsTransRecordReqVo();
                addTransRecordReqVo.setId(transferRecord.getString("id"));
                ids[i] = transferRecord.getString("id");
                addTransRecordReqVo.setAgentId(transferRecord.getLong("agentId"));
                addTransRecordReqVo.setAcctId(transferRecord.getString("acctId"));
                addTransRecordReqVo.setTranType(transferRecord.getInt("tranType"));
                addTransRecordReqVo.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transferRecord.getString("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transferRecord.getString("tranOutAdvId"));
                addTransRecordReqVo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                addTransRecordReqVo.setCustId(transferRecord.getString("custId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setAmount(transferRecord.getBigDecimal("amount"));
                payeeDetailMap.put(String.valueOf(transferRecord.getLong("tranInAdvId")), transferRecord.getBigDecimal("amount"));
                addTransRecordReqVo.setRebatePolicy(transferRecord.getBigDecimal("rebatePolicy"));
                addTransRecordReqVo.setRebateTypeName(transferRecord.getString("rebateTypeName"));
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
                Result addTransRecordResult = transRecordNewSecondaryFeignService.add(transRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
            }else{
                Result addTransRecordResult = transRecordFeginService.add(transRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
            }
            //获取资金账户余额
            Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
            if (!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取资金账户余额失败,code:{},msg:{}", getReserveAmountResult.getCode(), getReserveAmountResult.getMsg());
                return;
            }
            //垫款
            BigDecimal availAmount = getReserveAmountResult.getData().getAvailableAmout();
            if (BigDecimal.ZERO.compareTo(availAmount.subtract(totalRebateAmount)) > 0) {
                //备款余额不足
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    Result<Integer> updateStatusResult = transRecordNewSecondaryFeignService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "资金账户余额不足");
                }else {
                    Result<Integer> updateStatusResult = transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "资金账户余额不足");
                }
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,"资金账户余额为：" + availAmount + " 资金账户余额不足!"), roomConversationId, atList, clientIp);
                return;
            }
            // 判断是否使用垫款，且垫款当前时间时否能使用
            if (totalRebateAmount.compareTo(availAmount.subtract(getReserveAmountResult.getData().getAvailableAdvances())) > 0 && !getReserveAmountResult.getData().getIsAvailableAdvances()) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                String tranInAdvIds = String.join(",", payeeDetailMap.keySet());
                // 发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseAdvancesFailMsg(groupName, custName, corporateId,
                        responsOpenUserId, 1, TransferTypeEnum.RECHARGE, tranInAdvIds);
                Result<Integer> updateResult = transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "今日非垫款时间");
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }
            //更新备款冻结金额为冻结金额+充值金额
            Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId, totalRebateAmount);
            if (!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("更新备款冻结金额失败,code:{},msg:{}", updateFrozenAmountResult.getCode(), updateFrozenAmountResult.getMsg());
                return;
            }
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                StringBuilder wxMsg = new StringBuilder("\n");
                wxMsg.append("【你有一个待处理订单】").append("\n");
                wxMsg.append("交易类型：").append("【充值】").append("\n");
                for (int i = 0; i < transferRecordArray.length(); i++) {
                    JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                    String advertiseName =  transferRecord.getString("tranInAdvName");
                    String advertiseId = String.valueOf(transferRecord.getLong("tranInAdvId"));
                    BigDecimal amount = transferRecord.getBigDecimal("amount");
                    String rebateTypeName = transferRecord.getString("rebateTypeName");
                    BigDecimal rebatePolicy =  transferRecord.getBigDecimal("rebatePolicy");
                    BigDecimal rebateAmount =  transferRecord.getBigDecimal("rebateAmount");
                    String id = transferRecord.getString("id");


                    JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
                    AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                    addTransDetail.setCustId(transferDetailJson.getString("custId"));
                    addTransDetail.setAdvertiserId(transferDetailJson.getLong("advertiserId"));
                    addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
                    addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
                    addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
                    addTransDetail.setAdvertiserName(transferDetailJson.getString("advertiserName"));
                    addTransDetail.setIndustryClassName(transferDetailJson.getString("industryClassName"));
                    addTransDetail.setIndustryClassId(transferDetailJson.getLong("industryClassId"));
                    addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
                    addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
                    addTransDetail.setTranId(transferRecord.getString("id"));
                    addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
                    addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                    addTransDetail.setAfterPolicy(transferDetailJson.optBigDecimal("afterPolicy",BigDecimal.ZERO));

                    //获取代理商返点
                    Result<GetTxRebateSecondInfoRespVo>   rebateSecondInfoResult = transRecordNewSecondaryFeignService.getRebateInfoByAgent(transferRecord.getLong("agentId"),
                            null,transferDetailJson.getLong("industryClassId"));
                    GetTxRebateSecondInfoRespVo rebateSecondInfo = null;
                    if(rebateSecondInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        rebateSecondInfo =rebateSecondInfoResult.getData();
                    }
                    if (rebateSecondInfo != null&& rebateSecondInfo.getRebateTypeId()!=null) {
                        BigDecimal policy = rebateSecondInfo.getPublicPolicy();
                        addTransDetail.setAgentRebatePolicy(policy);
                        String  agentRebateTypeName = CommonConstants.REBATE_TYPE_MAP.get(rebateSecondInfo.getRebateTypeId());
                        addTransDetail.setAgentRebateTypeName(agentRebateTypeName);
                        BigDecimal aRebateAmount = ReturnPointUtil.getPostReturnAmount(agentRebateTypeName,
                                policy, addTransDetail.getAmount());
                        addTransDetail.setAgentRebateAmount(aRebateAmount);
                    }else{
                        addTransDetail.setAgentRebatePolicy(BigDecimal.ZERO);
                        addTransDetail.setAgentRebateAmount(addTransDetail.getAmount());
                    }
                    List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                    detailList.add(addTransDetail);
                    wxMsg.append("账户ID：").append(advertiseId).append("\n");
                    wxMsg.append("充值金额：").append(amount).append("\n");
//                    wxMsg.append("返点比例：").append(addTransDetail.getAgentRebatePolicy()==null?"":addTransDetail.getAgentRebatePolicy()).append("\n");
                    wxMsg.append("应付金额：").append(addTransDetail.getAgentRebateAmount()==null?"":addTransDetail.getAgentRebateAmount()).append("\n");
                    wxMsg.append("\n");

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
                    redisUtils.setObj(String.format(RedisKeyConstant.TX_SECONDARY_RECHARGE_TRANS_DETAIL_KEY,transferRecord.getString("id")),transDetailMap);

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

                    Map<String,Object> transConfirmMap = new HashMap<>();
                    transConfirmMap.put("corporateId",corporateId);
                    transConfirmMap.put("transType",TransferTypeEnum.RECHARGE.getName());
                    transConfirmMap.put("platform","tx");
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
                    boolean amountWarning = transferAmt.compareTo(agentRebateAmount) <= 0;
                    transConfirmMap.put("policyNotSetConfirmation", agentRebatePolicy.compareTo(BigDecimal.ZERO) == 0 && !amountWarning);
                    if ((amountWarning || agentRebatePolicy.compareTo(BigDecimal.ZERO) == 0)
                            && !"OK".equals(redisUtils.setObj(String.format(RedisKeyConstant.TX_SECONDARY_CONFIRM_MSG_KEY, id), transConfirmMap))) {
                        throw new IllegalStateException("腾讯二代充值确认上下文保存失败");
                    }
                    // 金额预警优先决定状态，即使同时命中政策未设置分支。
                    if (amountWarning) {
                        Result<Integer> warning = transRecordNewSecondaryFeignService.updateStatus(
                                new String[]{id}, TransferStatusEnum.WARN_WAIT.getStatus(), null);
                        if (warning == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(warning.getCode())
                                || !Integer.valueOf(1).equals(warning.getData())) {
                            throw new IllegalStateException("腾讯二代充值预警状态更新失败，订单：" + id);
                        }
                    }
                    //代理商未设置政策 即代理商政策为0
                    if (agentRebatePolicy==null){
                        //如果客户政策大于代理商政策  发送飞书预警消息
                        String title = "政策未设置提醒";
                        String tip = "有一笔交易检测到代理商政策还未设置，请确认是否继续交易";
                        transConfirmMap.put("title",title);
                        //交易确认消息 存储 redis
                        redisUtils.setObj(String.format(RedisKeyConstant.TX_SECONDARY_CONFIRM_MSG_KEY,id),transConfirmMap);
                        //如果代理商政策为0 发送代理商返点政策未设置消息
                        feishuMessageTemplateUtil.sendRebateNotSetPolicyWarnMsg(corporateId, TransferTypeEnum.RECHARGE,"tx",
                                custName,agentName,advertiseName,advertiseId,customerReserveName,bussinessTypeName,amount,rebateTypeName,rebatePolicy,
                                rebateAmount,agentDomain,id,agentRebatePolicy,agentRebateTypeName,agentRebateAmount,title,tip,Boolean.TRUE);

                        return;
                    }
                    if(transferAmt.compareTo(agentRebateAmount)<=0){
                        //如果客户政策大于代理商政策  发送飞书预警消息
                        String tilte = "政策预警提醒";
                        String tip=null;
                        if(transferAmt.compareTo(agentRebateAmount)<0){
                            tip = "有一笔交易单客户应付金额小于端口应付金额，请核查后确认是否继续交易";
                        }else{
                            tip = "有一笔交易单客户应付金额等于端口应付金额，请核查后确认是否继续交易";
                        }
                        transConfirmMap.put("title",tilte);
                        //交易确认消息存储 redis
                        redisUtils.setObj(String.format(RedisKeyConstant.TX_SECONDARY_CONFIRM_MSG_KEY,id),transConfirmMap);
                        //如果客户政策大于代理商政策  发送飞书预警消息
                        feishuMessageTemplateUtil.sendRebatePolicyWarnMsg(corporateId, TransferTypeEnum.RECHARGE,"tx",custName,agentName
                                ,advertiseName,advertiseId,customerReserveName,bussinessTypeName,amount,rebateTypeName,rebatePolicy,rebateAmount,agentDomain,id
                                ,agentRebatePolicy,agentRebateTypeName,agentRebateAmount,tilte,tip,privateProfit,transferAmt,Boolean.TRUE);
                    }else {
                        //发送客户负责人飞书消息
                        feishuMessageTemplateUtil.sendSecondaryRechargeConfirmMsg(corporateId, TransferTypeEnum.RECHARGE, "tx", custName, agentName,
                                advertiseName, advertiseId, customerReserveName, bussinessTypeName, amount, rebateTypeName, rebatePolicy, rebateAmount, agentDomain, id,Boolean.FALSE);
                        //发送代理商消息
                        if(!StringUtils.isBlank(agentGroupId)) {
                            wxSaasService.sendTextMessage(guid, wxMsg.toString(), agentGroupId, clientIp);
                        }
                    }
                }

            }else{
                String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentId);
                if (!redisUtils.exists(accessTokenKey)) {
                    //发送企业微信消息
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                    // token失效发送飞书消息
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName, custName, corporateId,
                            responsOpenUserId, "", TransferTypeEnum.RECHARGE);
                    XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("Token失效");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    return;
                }
                //获取accessToken
                String accessToken = redisUtils.hget(accessTokenKey,"access_token");
                Map<String, BigDecimal> balanceMap = new HashMap<>();
                //查询代理商账户余额
                JSONObject getAgentBalanceResult = tencentApiService.getfunds(accessToken, Long.parseLong(acctId), 1);
                if (getAgentBalanceResult == null || (getAgentBalanceResult != null && getAgentBalanceResult.getInt("code") != 0)) {
                    //查询最大可转余额失败
                    XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("查询腾讯广告最大可转余额返回失败");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                    Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    //  发送飞书消息  查询代理商余额返回失败
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                    if (getAgentBalanceResult != null && getAgentBalanceResult.getInt("code") != 0) {
                        //  发送飞书消息
                        String messageCn = getAgentBalanceResult.getString("message_cn");
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败，失败原因：" + messageCn, TransferTypeEnum.RECHARGE);
                    } else {
                        //  发送飞书消息
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败,失败原因：", TransferTypeEnum.RECHARGE);
                    }
                    return;
                } else if (getAgentBalanceResult.getInt("code") == 0) {
                    JSONObject dataJson = getAgentBalanceResult.getJSONObject("data");
                    JSONArray listArray = dataJson.getJSONArray("list");
                    for (int i = 0; i < listArray.length(); i++) {
                        JSONObject listJson = listArray.getJSONObject(i);
                        balanceMap.put(listJson.getString("fund_type"), listJson.getBigDecimal("balance").divide(new BigDecimal(100)));
                    }
                    BigDecimal cashBalance = balanceMap.get(TencentFundType.FUND_TYPE_CASH.getValue());
                    BigDecimal giftBalance = balanceMap.get(TencentFundType.FUND_TYPE_GIFT.getValue());
                    BigDecimal cashCostBalance = balanceMap.get(TencentFundType.FUND_TYPE_CASH_COST.getValue());
                    //如果总转账金额 大于 代理商现金账户余额 且大于 代理商赠送账户余额
                    if (totalTranAmount.compareTo(cashBalance) > 0 && totalTranAmount.compareTo(cashCostBalance) > 0 && totalTranAmount.compareTo(giftBalance) > 0) {
                        //  发送飞书消息 代理商余额不足
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                        feishuMessageTemplateUtil.sendAgentAmountNotEnoughMsg(corporateId, responsOpenUserId, custName, groupName, TransferTypeEnum.RECHARGE, "代理商余额不足，现金账户余额：" + cashBalance + ",赠送账户余额：" + giftBalance);
                        XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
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
                }
                for (int i = 0; i < transferRecordArray.length(); i++) {
                    JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                    Long accountId = Long.parseLong(transferRecord.getString("tranInAdvId"));
                    BigDecimal amt = transferRecord.getBigDecimal("amount");
                    String tranId = transferRecord.getString("id");

                    BigDecimal cashBalance = balanceMap.get(TencentFundType.FUND_TYPE_CASH.getValue());
                    BigDecimal giftBalance = balanceMap.get(TencentFundType.FUND_TYPE_GIFT.getValue());
                    BigDecimal cashCostBalance = balanceMap.get(TencentFundType.FUND_TYPE_CASH_COST.getValue());

                    String fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                    if (amt.compareTo(cashBalance) <= 0) {
                        fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                    } else if (amt.compareTo(cashBalance) > 0 && amt.compareTo(cashCostBalance) <= 0) {
                        fundType = TencentFundType.FUND_TYPE_CASH_COST.getValue();
                    }else if (amt.compareTo(cashBalance) > 0 && amt.compareTo(cashCostBalance) > 0 && amt.compareTo(giftBalance) <= 0){
                        fundType = TencentFundType.FUND_TYPE_GIFT.getValue();
                    }
                    //发起转账
                    String transferBizRequestNo = UUidUtil.getUUid();
                    JSONObject createTransferResultJson = tencentApiService.fundsTransfer(accessToken, accountId, fundType, amt.multiply(new BigDecimal(100)), TencentTransferType.AGENCY_TO_ADVERTISER.getValue(), transferBizRequestNo, "代理商转广告主充值", 0, 1);
                    if (createTransferResultJson == null || (createTransferResultJson != null && createTransferResultJson.getInt("code") != 0)) {
                        //查询最大可转余额失败
                        XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
                        updateRecordStatus.setIds(ids);
                        updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateRecordStatus.setRebateAmount(totalRebateAmount);
                        updateRecordStatus.setReason("腾讯广告发起转账返回失败");
                        updateRecordStatus.setCustomerReserveId(customerReserveId);
                        updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                        Result<Integer> updateResult = transRecordFeginService.updateFailStatus(updateRecordStatus);
                        if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                            log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                        }
                        //  发送飞书消息 代理商余额不足
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId, atList, clientIp);
                        if (createTransferResultJson != null && createTransferResultJson.getInt("code") != 0) {
                            //  发送飞书消息
                            String messageCn = createTransferResultJson.getString("message_cn");
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "腾讯广告发起转账返回失败，失败原因：" + messageCn, TransferTypeEnum.RECHARGE);
                        } else {
                            //  发送飞书消息
                            String messageCn = createTransferResultJson.getString("message_cn");
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "腾讯广告发起转账返回失败,失败原因：" + messageCn, TransferTypeEnum.RECHARGE);
                        }
                        return;
                    } else if (createTransferResultJson.getInt("code") == 0) {
                        JSONObject createTransferResultData = createTransferResultJson.getJSONObject("data");
                        Long time = createTransferResultData.getLong("time");
                        String externalBillNo = createTransferResultData.getString("external_bill_no");
                        String tranTime = DateUtils.timestampToDateString(time, DateUtils.DATETIME_FORMAT);
                        transferSuccess(transferJson,transferRecord,externalBillNo, tranTime, transferBizRequestNo);
                    }
                }
            }
        } catch (Exception e) {
            log.error("充值消息 mq 消费异常：{}", ExceptionUtils.getThrowables(e));
//            channel.basicReject(deliveryTag, false);
        } finally {
//            channel.basicAck(deliveryTag, false);
        }
    }


    public void transferSuccess(JSONObject transferJson,JSONObject transferRecord, String transferSerial, String tranTime, String transferBizRequestNo) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String agentDomain = transferJson.optString("agentDomain");
        String customerReserveId = transferJson.getString("customerReserveId");
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            List<CustBillReqVo> billList = new ArrayList<>();
            UpdateTransStatusSuccessReqVo updateTransStatus = new UpdateTransStatusSuccessReqVo();
            updateTransStatus.setId(transferRecord.getString("id"));
            updateTransStatus.setCustomerReserveId(transferRecord.getString("customerReserveId"));
            updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("rebateAmount").negate());
            updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("amount"));
            updateTransStatus.setTransNo(transferSerial);
            updateTransStatus.setBizRequestNo(transferBizRequestNo);
            updateTransStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
            updateTransStatus.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
            updateTransStatus.setTranTime(tranTime);
            JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");

            PayResultScreenshotVo vo = new PayResultScreenshotVo();
            vo.setTranTime(new Date());
            vo.setTranType(1);
            vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInAdvId")));
            vo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
            vo.setAmount(transferRecord.getBigDecimal("amount"));
            payResultScreenshotVoList.add(vo);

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
            bill.setTranNo(transferSerial);
            bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
            bill.setCustId(transferRecord.getString("custId"));
            bill.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            billList.add(bill);

            AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
            addTransDetail.setCustId(transferDetailJson.getString("custId"));
            addTransDetail.setAdvertiserId(transferDetailJson.getLong("advertiserId"));
            addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
            addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
            addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
            addTransDetail.setAdvertiserName(transferDetailJson.getString("advertiserName"));
            addTransDetail.setIndustryClassName(transferDetailJson.getString("industryClassName"));
            addTransDetail.setIndustryClassId(transferDetailJson.getLong("industryClassId"));
            addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
            addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
            addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
            addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
            addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
            addTransDetail.setTranId(transferRecord.getString("id"));
            addTransDetail.setTransNo(transferSerial);
            addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
            addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
            addTransDetail.setTranTime(tranTime);
            List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
            detailList.add(addTransDetail);
            updateTransStatus.setDetailList(detailList);

            updateList.add(updateTransStatus);

            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateList.forEach(upate -> {
                upate.setTranVoucher(tranVoucher);
            });
            //成功更新交易记录，并更新备款
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateList);
            updateReqVo.setBillList(billList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);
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
    }
}
