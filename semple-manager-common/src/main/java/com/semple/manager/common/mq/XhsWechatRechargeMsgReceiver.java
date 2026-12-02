package com.semple.manager.common.mq;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsRebateSecondInfoRespVo;
import com.semple.manager.common.entity.QueryXhsTransferBalanceReq;
import com.semple.manager.common.entity.QueryXhsTransferBalanceResp;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.service.XhsTransferService;
import com.semple.manager.common.service.impl.WechatAbstractServiceImpl;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.feign.base.CustomerInfoFeginService;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.XhsTransRecordFeginService;
import com.semple.manager.feign.base.XhsTransRecordNewSecondaryFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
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
import java.util.*;


/**
 * @author zengzhewen
 * @date 2025/5/13 10:40
 * @description: 小红书微信充值
 */
@Component
@Slf4j
public class XhsWechatRechargeMsgReceiver {


    @Autowired
    private XhsTransRecordFeginService xhsTransRecordFeginService;

    @Autowired
    private XhsTransRecordNewSecondaryFeignService xhsTransRecordNewSecondaryFeignService;

    @Resource
    private CustomerReserveFeignService customerReserveFeignService;

    @Autowired
    private WechatAbstractServiceImpl wechatAbstractServiceImpl;


    @Autowired
    private WxSaasService wxSaasService;

    @Autowired
    private XhsTransferService xhsSpotLightTransferServiceImpl;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private CustomerInfoFeginService customerInfoFeginService;

    /**
     * 小红书转账接口参数代理商vsellerId
     */
    //@Value("${xhs.transferParam.vsellerId}")
    //public String xhsVsellerId;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_XHS_RECHAGRE_QUEUE), key = RabbitMqConstant.WECHAT_XHS_RECHAGRE_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_XHS_RECHAGRE_EXCHANGE, type = ExchangeTypes.DIRECT)))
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
            int tranType = transferJson.getInt("tranType");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            Long corporateId = transferJson.getLong("corporateId");
            String authOwner = transferJson.optString("authOwner");
            String agentDomain = transferJson.optString("agentDomain");
            //Long acctId = transferJson.getLong("acctId");
            String responsOpenUserId = transferJson.getString("responsOpenUserId");
            Long agentId = transferJson.getLong("agentId");
            int agentType = transferJson.optInt("agentType");
            String agentName = transferJson.optString("agentName");
            String appId = transferJson.optString("appId");
            String virtualSellerId = transferJson.optString("virtualSellerId");
            String acctId = transferJson.optString("acctId");
            List<String> campaignAccountIds = new ArrayList<>();
            JSONArray accountIdsJson = transferJson.getJSONArray("accountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                campaignAccountIds.add(accountIdsJson.getString(i));
            }
            List<AddXhsTransRecordReqVo> transRecordList = new ArrayList<>();

            String[] ids = new String[transferRecordArray.length()];
            Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
            String batchId = String.valueOf(IdWorker.getId());
            List<Map<String,String>> advList =new ArrayList<>();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                AddXhsTransRecordReqVo addTransRecordReqVo = new AddXhsTransRecordReqVo();
                addTransRecordReqVo.setId(transferRecord.getString("id"));
                ids[i] = transferRecord.getString("id");
                addTransRecordReqVo.setAgentId(transferRecord.getLong("agentId"));
                addTransRecordReqVo.setAcctId(transferRecord.optString("acctId"));
                addTransRecordReqVo.setAcctTypeId(transferRecord.optLong("acctTypeId"));
                addTransRecordReqVo.setAcctTypeName(transferRecord.optString("acctTypeName"));
                addTransRecordReqVo.setAmount(transferRecord.getBigDecimal("amount"));
                addTransRecordReqVo.setRebatePolicy(transferRecord.getBigDecimal("rebatePolicy"));
                addTransRecordReqVo.setRebateTypeName(transferRecord.getString("rebateTypeName"));

                addTransRecordReqVo.setTranType(transferRecord.getInt("tranType"));
                addTransRecordReqVo.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transferRecord.getString("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setTranOutAdvId(transferRecord.getString("tranOutAdvId"));
                addTransRecordReqVo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                addTransRecordReqVo.setCustId(transferRecord.getString("custId"));
                addTransRecordReqVo.setBatchId(batchId);
                Map<String,String> aMap = new HashMap<>();
                aMap.put("subAdvertiserId",transferRecord.getString("tranInAdvId"));
                aMap.put("subAdvertiserName",transferRecord.getString("tranInAdvName"));
                advList.add(aMap);
                payeeDetailMap.put(String.valueOf(transferRecord.getString("tranInAdvId")), transferRecord.getBigDecimal("amount"));

                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.WAIT.getStatus());
                }else{
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                }

                transRecordList.add(addTransRecordReqVo);
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);

            log.info("小红书充值-添加交易记录入参：{}", JSONUtil.toJsonStr(transRecordList));
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result addTransRecordResult = xhsTransRecordNewSecondaryFeignService.add(transRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    //debug
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList,clientIp);
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
            }else {
                Result addTransRecordResult = xhsTransRecordFeginService.add(transRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    //debug
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList,clientIp);
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
            }

            //获取资金账户余额
            Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
            if (!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || getReserveAmountResult.getData() == null) {
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList,clientIp);
                log.error("获取资金账户余额失败,code:{},msg:{}", getReserveAmountResult.getCode(), getReserveAmountResult.getMsg());
                return;
            }
            log.info("小红书充值-获取资金账户余额：{}", JSONUtil.toJsonStr(getReserveAmountResult.getData()));

            //垫款
            BigDecimal availAmount = getReserveAmountResult.getData().getAvailableAmout();
            if (BigDecimal.ZERO.compareTo(availAmount.subtract(totalRebateAmount)) > 0) {
                log.error("小红书充值-备款账户余额不足：{}", JSONUtil.toJsonStr(getReserveAmountResult.getData()));
                //备款余额不足
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    Result<Integer> updateStatusResult = xhsTransRecordNewSecondaryFeignService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "资金账户余额不足");
                }else {
                    Result<Integer> updateStatusResult = xhsTransRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "资金账户余额不足");
                }
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,"资金账户余额为：" + availAmount + " 资金账户余额不足!"), roomConversationId, atList,clientIp);
                return;
            }
            // 判断是否使用垫款，且垫款当前时间时否能使用
            if(totalRebateAmount.compareTo(availAmount.subtract(getReserveAmountResult.getData().getAvailableAdvances())) > 0 && !getReserveAmountResult.getData().getIsAvailableAdvances()){
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList,clientIp);
                String tranInAdvIds = String.join(",", payeeDetailMap.keySet());
                // 发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseAdvancesFailMsg(groupName,custName,corporateId,
                        responsOpenUserId,1,TransferTypeEnum.RECHARGE, tranInAdvIds);
                //备款余额不足
                Result<Integer> updateResult = xhsTransRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "今日非垫款时间");
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    //debug
                    wxSaasService.sendRoomAtMessage(guid,"充值失败，更新交易记录-1失败！", roomConversationId, atList,clientIp);
                    log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }
            log.info("小红书充值-更新备款冻结金额入参：{}", JSONUtil.toJsonStr(customerReserveId));
            //更新备款冻结金额为冻结金额+充值金额
            Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId, totalRebateAmount);
            if (!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList,clientIp);
                log.error("更新备款冻结金额失败,code:{},msg:{}", updateFrozenAmountResult.getCode(), updateFrozenAmountResult.getMsg());
                return;
            }
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                StringBuilder wxMsg = new StringBuilder("\n");
                wxMsg.append("【你有一个待处理订单】").append("\n");
                wxMsg.append("交易类型：").append("【充值】").append("\n");
                Map<String,Object> transRecordMap = new HashMap<>();
                Map<String,Object> batchMap = new HashMap<>();
                Boolean  isSendNotSetWarn = false;
                Boolean  isSendPolicyWarn = false;
                Boolean  isLtAgentRebateAmt =false;
                Map<String,Object> transConfirmMap = new HashMap<>();
                List<Map<String,Object>>  transRecordArray = new ArrayList<>();
                for (int i = 0; i < transferRecordArray.length(); i++) {
                    JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                    String id = transferRecord.getString("id");
                    String campaignAccountId = transferRecord.optString("campaignAccountId");
                    String subAdvertiserId = transferRecord.optString("tranInAdvId");
                    String tranInAdvName = transferRecord.optString("tranInAdvName");
                    String email = transferRecord.optString("email");
                    BigDecimal amount = transferRecord.getBigDecimal("amount");

                    JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
                    AddXhsTransRecordDetailReqVo addTransDetail = new AddXhsTransRecordDetailReqVo();
                    addTransDetail.setCustId(transferDetailJson.getString("custId"));
                    addTransDetail.setAcctTypeName(transferDetailJson.optString("acctTypeName"));
                    addTransDetail.setAcctTypeId(transferDetailJson.optLong("acctTypeId"));
                    addTransDetail.setAdvertiserId(transferDetailJson.getString("advertiserId"));
                    addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
                    addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
                    addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
                    addTransDetail.setAdvertiserName(transferDetailJson.getString("advertiserName"));
                    addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
                    addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
                    addTransDetail.setTranId(transferRecord.getString("id"));
                    addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
                    addTransDetail.setCampaignAccountId(transferDetailJson.optString("campaignAccountId"));
                    addTransDetail.setEmail(email);
                    addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                    addTransDetail.setAfterPolicy(transferDetailJson.optBigDecimal("afterPolicy",BigDecimal.ZERO));

                    //获取代理商返点信息
                    Result<GetXhsRebateSecondInfoRespVo> rebateSecondInfoResult = xhsTransRecordNewSecondaryFeignService.getRebateInfoByAgent(agentId,
                            null, addTransDetail.getAdvertiserId());
                    GetXhsRebateSecondInfoRespVo xhsRebateSecondInfo = null;
                    if (rebateSecondInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        xhsRebateSecondInfo = rebateSecondInfoResult.getData();
                    }
                    if (xhsRebateSecondInfo != null&& xhsRebateSecondInfo.getRebateType()!=null) {
                        BigDecimal policy = xhsRebateSecondInfo.getPublicPolicy();
                        addTransDetail.setAgentRebatePolicy(policy);
                        String  agentRebateTypeName = CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(xhsRebateSecondInfo.getRebateType()));
                        addTransDetail.setAgentRebateTypeName(agentRebateTypeName);
                        BigDecimal aRebateAmount = ReturnPointUtil.getPostReturnAmount(agentRebateTypeName,
                                policy, addTransDetail.getAmount());
                        addTransDetail.setAgentRebateAmount(aRebateAmount);
                    }else{
                        addTransDetail.setAgentRebateAmount(addTransDetail.getAmount());
                    }
                    List<AddXhsTransRecordDetailReqVo> detailList = new ArrayList<>();
                    detailList.add(addTransDetail);

                    BigDecimal agentRebatePolicy = addTransDetail.getAgentRebatePolicy();
                    String agentRebateTypeName = addTransDetail.getAgentRebateTypeName();
                    BigDecimal agentRebateAmount = addTransDetail.getAgentRebateAmount();
                    BigDecimal rebatePolicy = addTransDetail.getRebatePolicy();
                    //是否发送政策预警
                    if (agentRebatePolicy==null){
                        isSendNotSetWarn = Boolean.TRUE;
                    }
                    BigDecimal privateProfit = null;
                    BigDecimal transferAmt = addTransDetail.getRebateAmount();
                    if(!StringUtils.isBlank(businessType)&& businessType.equals("BUSINESS_TO_CONSUMER")){
                        //获取对私的利润系数
                        if (redisUtils.exists(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY)) {
                            privateProfit= new BigDecimal(redisUtils.get(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY));
                        }
                    }
                    if (privateProfit !=null){
                        transferAmt = addTransDetail.getRebateAmount().multiply(privateProfit).setScale(2, RoundingMode.HALF_EVEN);;
                    }
                    if(transferAmt.compareTo(agentRebateAmount)<=0){
                        if(transferAmt.compareTo(agentRebateAmount)<0){
                            isLtAgentRebateAmt =Boolean.TRUE;
                        }
                        isSendPolicyWarn = Boolean.TRUE;
                    }
                    Map<String,Object> recordMap = new HashMap<>();
                    recordMap.put("id", id);
                    recordMap.put("campaignAccountId",transferRecord.optString("campaignAccountId"));
                    recordMap.put("subAdvertiserId",transferRecord.optString("tranInAdvId"));
                    recordMap.put("subAdvertiserName",transferRecord.optString("tranInAdvName"));
                    recordMap.put("email",transferRecord.optString("email"));
                    recordMap.put("rebateTypeName",transferRecord.optString("rebateTypeName"));
                    recordMap.put("amount",transferRecord.getBigDecimal("amount"));
                    recordMap.put("rebateAmount",transferRecord.getBigDecimal("rebateAmount"));
                    recordMap.put("rebatePolicy",transferRecord.getBigDecimal("rebatePolicy"));
                    recordMap.put("agentRebatePolicy",addTransDetail.getAgentRebatePolicy());
                    recordMap.put("agentRebateTypeName",addTransDetail.getAgentRebateTypeName());
                    recordMap.put("agentRebateAmount",addTransDetail.getAgentRebateAmount());
                    if(privateProfit!=null){
                        recordMap.put("privateProfit",privateProfit);
                        recordMap.put("transferAmt",transferAmt);
                    }
                    transRecordArray.add(recordMap);


                    int singleMessageStart = wxMsg.length();
                    wxMsg.append("子账户ID：").append(subAdvertiserId).append("\n");
                    wxMsg.append("投放账户ID：").append(campaignAccountId).append("\n");
                    wxMsg.append("账户名称：").append(tranInAdvName).append("\n");
                    wxMsg.append("邮箱：").append(email).append("\n");
                    wxMsg.append("充值金额：").append(amount).append("\n");
//                    wxMsg.append("返点比例：").append(addTransDetail.getAgentRebatePolicy()==null?"":addTransDetail.getAgentRebatePolicy()).append("\n");
                    wxMsg.append("应付金额：").append(addTransDetail.getAgentRebateAmount()==null?"":addTransDetail.getAgentRebateAmount()).append("\n");
                    wxMsg.append("\n");

                    List<CustBillReqVo> billList = new ArrayList<>();
                    CustBillReqVo bill = new CustBillReqVo();
                    bill.setTranContent(BillType.ADV_RECHARGE.getDesc());
                    bill.setTranCode(BillType.ADV_RECHARGE.getCode());
                    bill.setTranOutId(transferRecord.getString("tranOutAdvId"));
                    bill.setTranOutName(transferRecord.getString("tranOutAdvName"));
                    bill.setReserveFundId(transferRecord.getString("customerReserveId"));
                    bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                    bill.setTranInId(transferRecord.getString("tranInAdvId"));
                    bill.setTranInName(transferRecord.getString("tranInAdvName"));
                    bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount").negate());
                    bill.setTranId(transferRecord.getString("id"));
                    bill.setTranNo(transferRecord.getString("id"));
                    bill.setCustId(transferRecord.getString("custId"));
                    bill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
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


                    log.info("小红书重新消息：{}", JsonUtils.toJson(transDetailMap));

                    //交易详情存储redis
                    cacheTradeContext(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY,transferRecord.getString("id")),transDetailMap);

                    // 单笔继续只使用当前订单的展示数据和代理商指令，不能复用累计的批量消息。
                    Map<String, Object> singleConfirmMap = new HashMap<>();
                    singleConfirmMap.put("id", id);
                    singleConfirmMap.put("batchId", batchId);
                    singleConfirmMap.put("corporateId", corporateId);
                    singleConfirmMap.put("transType", TransferTypeEnum.RECHARGE.getName());
                    singleConfirmMap.put("platform", "xhs");
                    singleConfirmMap.put("custName", custName);
                    singleConfirmMap.put("agentName", agentName);
                    singleConfirmMap.put("customerReserveName", customerReserveName);
                    singleConfirmMap.put("agentDomain", agentDomain);
                    singleConfirmMap.put("businessType", businessType);
                    singleConfirmMap.put("agentGroupId", agentGroupId);
                    singleConfirmMap.put("guid", guid);
                    singleConfirmMap.put("clientIp", clientIp);
                    singleConfirmMap.put("transRecordArray", Collections.singletonList(recordMap));
                    singleConfirmMap.put("agentWxMsg", "\n【你有一个待处理订单】\n交易类型：【充值】\n"
                            + wxMsg.substring(singleMessageStart));
                    cacheTradeContext(String.format(RedisKeyConstant.XHS_SECONDARY_SINGLE_CONFIRM_MSG_KEY, id), singleConfirmMap);

                    Map<String,Object> batchTransDetailMap = new HashMap<>();
                    batchTransDetailMap.put("transDetail",detailList);
                    batchTransDetailMap.put("transBill",billList);
                    batchMap.put(id,batchTransDetailMap);
                }
                transRecordMap.put("batchMap",batchMap);
                transRecordMap.put("allBatchMap", new HashMap<>(batchMap));
                transRecordMap.put("corporateId", corporateId);
                transRecordMap.put("originalBatchId", batchId);
                transRecordMap.put("expectedTranStatus", (isSendNotSetWarn || isSendPolicyWarn)
                        ? TransferStatusEnum.WARN_WAIT.getStatus() : TransferStatusEnum.WAIT.getStatus());
                transRecordMap.put("guid",guid);
                transRecordMap.put("senderName",senderName);
                transRecordMap.put("ip",clientIp);
                transRecordMap.put("roomConversationId",roomConversationId);
                transRecordMap.put("groupName",groupName);
                transRecordMap.put("custName",custName);
                transRecordMap.put("responsOpenUserId",responsOpenUserId);
                transRecordMap.put("tranType",tranType);
                transRecordMap.put("businessType",businessType);
                transRecordMap.put("agentGroupId",agentGroupId);

                transConfirmMap.put("corporateId",corporateId);
                transConfirmMap.put("transType",TransferTypeEnum.RECHARGE.getName());
                transConfirmMap.put("platform","xhs");
                transConfirmMap.put("custName",custName);
                transConfirmMap.put("agentName",agentName);
                transConfirmMap.put("customerReserveName",customerReserveName);
                transConfirmMap.put("agentDomain",agentDomain);
                transConfirmMap.put("businessType",businessType);
                transConfirmMap.put("batchId",batchId);
                transConfirmMap.put("transRecordArray",transRecordArray);
                transConfirmMap.put("agentGroupId",agentGroupId);
                transConfirmMap.put("guid",guid);
                transConfirmMap.put("clientIp",clientIp);
                transConfirmMap.put("agentWxMsg",wxMsg.toString());
                transConfirmMap.put("requiresWarningConfirmation", isSendNotSetWarn || isSendPolicyWarn);
                transConfirmMap.put("title", "有一笔交易订单待确认");
                // 先准备完整上下文和预警状态，再发布可点击的卡片。
                cacheTradeContext(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY,batchId),transRecordMap);
                cacheTradeContext(String.format(RedisKeyConstant.XHS_SECONDARY_CONFIRM_MSG_KEY,batchId),transConfirmMap);
                if (isSendNotSetWarn || isSendPolicyWarn) {
                    Result<Integer> warningResult = xhsTransRecordNewSecondaryFeignService.updateStatus(
                            ids, TransferStatusEnum.WARN_WAIT.getStatus(), null);
                    if (warningResult == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(warningResult.getCode())
                            || warningResult.getData() == null || warningResult.getData() != ids.length) {
                        throw new IllegalStateException("更新小红书二代预警状态失败");
                    }
                }
                if((isSendNotSetWarn&&isSendPolicyWarn)||(isSendNotSetWarn&&!isSendPolicyWarn)){
                    String tilte = "政策未设置提醒";
                    String tip = "有一笔交易检测到代理商政策还未设置，请确认后是否需要继续交易";
                    transConfirmMap.put("title",tilte);
                    cacheTradeContext(String.format(RedisKeyConstant.XHS_SECONDARY_CONFIRM_MSG_KEY,batchId),transConfirmMap);
                    feishuMessageTemplateUtil.sendXhsRebatePolicyNotSetMsg(corporateId,TransferTypeEnum.RECHARGE,"xhs",custName,agentName,
                            customerReserveName,agentDomain,businessType,batchId,tilte,tip,transRecordArray,Boolean.TRUE);
                }else if (!isSendNotSetWarn&&isSendPolicyWarn){
                    String tilte = "政策预警提醒";
                    String tip =null;
                    if(isLtAgentRebateAmt){
                        tip = "有一笔交易单客户应付金额小于端口应付金额，请核查后确认是否继续交易";
                    }else{
                        tip = "有一笔交易单客户应付金额等于端口应付金额，请核查后确认是否继续交易";
                    }
                    transConfirmMap.put("title",tilte);
                    cacheTradeContext(String.format(RedisKeyConstant.XHS_SECONDARY_CONFIRM_MSG_KEY,batchId),transConfirmMap);
                    feishuMessageTemplateUtil.sendXhsRebatePolicyWarnMsg(corporateId,TransferTypeEnum.RECHARGE,"xhs",custName,agentName,
                            customerReserveName,agentDomain,businessType,batchId,tilte,tip,transRecordArray,Boolean.TRUE);
                }else if (!isSendNotSetWarn&&!isSendPolicyWarn) {
                    feishuMessageTemplateUtil.sendXhsSecondaryRechargeConfirmMsg(corporateId, TransferTypeEnum.RECHARGE, "xhs",
                            custName, agentName, customerReserveName, agentDomain, businessType, batchId, transferRecordArray,Boolean.FALSE);
                    //发送代理商消息
                    if(!StringUtils.isBlank(agentGroupId)) {
                        wxSaasService.sendTextMessage(guid, wxMsg.toString(), agentGroupId, clientIp);
                    }
                }


            } else {
                //获取accessToken
                String accessToken = wechatAbstractServiceImpl.getXhsAccessToken(appId);

                if (StringUtils.isBlank(accessToken)) {
                    log.error("小红书充值-token为空");
                    //发送企业微信消息
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList, clientIp);
                    // 发送飞书消息 小红书token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsgByXhs(groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.RECHARGE);

                    //更新失败状态
                    this.commonUpdateFailStatus(ids, totalRebateAmount, "小红书Token失效", customerReserveId, guid, clientIp, roomConversationId, atList);
                    return;
                }

                //单笔充值 默认取第1条
                AddXhsTransRecordReqVo addTransRecordReqVo = transRecordList.get(0);
                String amount = addTransRecordReqVo.getAmount().toPlainString();

                //获取小红书支付账户配置
                Result<Boolean> booleanResult = customerInfoFeginService.queryXhsPayUserSettingByCustId(addTransRecordReqVo.getCustId());
                if (!booleanResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    //debug
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,"获取小红书支付账户配置失败，请联系销售处理！"), roomConversationId, atList, clientIp);
                    log.error("获取小红书支付账户配置失败,code:{},msg:{}", booleanResult.getCode(), booleanResult.getMsg());
                    //更新失败状态
                    this.commonUpdateFailStatus(ids, totalRebateAmount, "获取小红书支付账户配置失败", customerReserveId, guid, clientIp, roomConversationId, atList);
                    return;
                }

                //资金类型 0:现金  1：:授信  4:赔付返货
                Integer walletType = 0;

                //是否配置了支付顺序，配置了优先扣授信
                Boolean isSettingPay = booleanResult.getData();
                //配置了 优先扣授信
                if (ObjectUtil.equals(isSettingPay, true)) {
                    List<QueryXhsTransferBalanceReq> list = new ArrayList<>();
                    QueryXhsTransferBalanceReq param = new QueryXhsTransferBalanceReq();
                    param.setToken(accessToken);
                    param.setSubAdvertiserId(Arrays.asList(virtualSellerId));
                    param.setVirtualSellerId(acctId);
                    list.add(param);
                    Result<List<QueryXhsTransferBalanceResp>> listResult = xhsSpotLightTransferServiceImpl.queryXhsTransferBalance(list);
                    if (!listResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtil.isEmpty(listResult.getData())) {
                        //debug
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList, clientIp);
                        log.error("获取小红书账户余额失败,code:{},msg:{}", listResult.getCode(), listResult.getMsg());

                        //更新失败状态
                        this.commonUpdateFailStatus(ids, totalRebateAmount, "获取小红书账户余额失败", customerReserveId, guid, clientIp, roomConversationId, atList);
                        return;
                    }
                    QueryXhsTransferBalanceResp queryXhsTransferBalanceResp = listResult.getData().get(0);
                    if (queryXhsTransferBalanceResp.getCreditGrantingAmount().compareTo(new BigDecimal(amount)) >= 0) {
                        //授信金额够就授信
                        walletType = 1;
                    }
                }

                //发起转账申请
                String bizRequestNo = UUidUtil.getUUid();
                log.info("本次小红书转账资金池：{}，转账编号：{}", walletType, bizRequestNo);
                cn.hutool.json.JSONObject data = xhsSpotLightTransferServiceImpl.transfer(amount, virtualSellerId, addTransRecordReqVo.getTranInAdvId(), accessToken, acctId, bizRequestNo, walletType);
                if (StringUtils.isNotBlank(data.getStr("failMsg")) || StringUtils.isAnyBlank(data.getStr("transfer_no"), data.getStr("apply_amount"), data.getStr("actual_amount"))) {
                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "小红书发起充值返回失败,失败原因：" + data.getStr("failMsg"), TransferTypeEnum.RECHARGE);
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId, atList, clientIp);

                    String failmsg = StringUtils.isNotBlank(data.getStr("failMsg")) ? data.getStr("failMsg") : "小红书转账接口返回失败，发起转账失败！";
                    //更新失败状态
                    this.commonUpdateFailStatus(ids, totalRebateAmount, failmsg, customerReserveId, guid, clientIp, roomConversationId, atList);
                    return;
                }

                //校验转账结果
                boolean isSuccess = xhsSpotLightTransferServiceImpl.verificationTransferStatus(data, TransferTypeEnum.RECHARGE, transferJson, bizRequestNo,advList);
                if (!isSuccess) {
                    return;
                }

                //查询转账结果
                transferJson.put("walletType", walletType);
                xhsSpotLightTransferServiceImpl.queryTransferDetail(accessToken, bizRequestNo, transferJson, 1, TransferTypeEnum.RECHARGE, acctId, virtualSellerId,
                        data.getStr("transfer_no"), advList);
            }
        } catch (Exception e) {
            log.error("充值消息 mq 消费异常：{}", ExceptionUtils.getThrowables(e));
//            channel.basicReject(deliveryTag, false);
        } finally {
//            channel.basicAck(deliveryTag, false);
        }
    }


    private void cacheTradeContext(String key, Object value) {
        if (!"OK".equals(redisUtils.setObj(key, value))) {
            throw new IllegalStateException("小红书二代交易上下文保存失败");
        }
    }

    /**
     * 充值失败更新状态
     * @param ids
     * @param totalRebateAmount
     * @param failmsg
     * @param customerReserveId
     * @param guid
     * @param clientIp
     * @param roomConversationId
     * @param atList
     */
    public void commonUpdateFailStatus(String[] ids, BigDecimal totalRebateAmount, String failmsg, String customerReserveId, String guid, String clientIp, String roomConversationId, List<String> atList) {
        XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
        updateRecordStatus.setIds(ids);
        updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
        updateRecordStatus.setRebateAmount(totalRebateAmount);
        updateRecordStatus.setReason(failmsg);
        updateRecordStatus.setCustomerReserveId(customerReserveId);
        updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());

        log.info("小红书充值-更新交易记录-入参：{}", JSONUtil.toJsonStr(updateRecordStatus));
        Result<Integer> updateResult = xhsTransRecordFeginService.updateFailStatus(updateRecordStatus);
        if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            //debug
            wxSaasService.sendRoomAtMessage(guid, "充值失败，更新交易记录-失败！", roomConversationId, atList, clientIp);
            log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
        }
    }
}
