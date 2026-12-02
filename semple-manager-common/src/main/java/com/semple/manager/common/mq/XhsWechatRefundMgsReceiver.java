package com.semple.manager.common.mq;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordWalletDetailReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsRebateSecondInfoRespVo;
import com.semple.manager.common.entity.QueryXhsTransferBalanceReq;
import com.semple.manager.common.entity.QueryXhsTransferBalanceResp;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.service.XhsTransferService;
import com.semple.manager.common.service.impl.WechatAbstractServiceImpl;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.feign.base.XhsTransRecordDetailNewSecondaryFeignService;
import com.semple.manager.feign.base.XhsTransRecordFeginService;
import com.semple.manager.feign.base.XhsTransRecordNewSecondaryFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.BuildMsgUtil;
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
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/5/13 10:40
 * @description: 小红书微信退款
 */
@Component
@Slf4j
public class XhsWechatRefundMgsReceiver {

    @Autowired
    private XhsTransRecordFeginService xhsTransRecordFeginService;

    @Autowired
    private XhsTransRecordNewSecondaryFeignService xhsTransRecordNewSecondaryFeignService;


    @Autowired
    private XhsTransRecordDetailNewSecondaryFeignService xhsTransRecordDetailNewSecondaryFeignService;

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
    private RedissonClientTemplate redissonClientTemplate;

    /**
     * 小红书转账接口参数代理商vsellerId
     */
    //@Value("${xhs.transferParam.vsellerId}")
    //public String xhsVsellerId;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_XHS_REFUND_QUEUE), key = RabbitMqConstant.WECHAT_XHS_REFUND_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_XHS_REFUND_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        List<String> acquiredRefundLockKeys = new ArrayList<>();
        try {
            log.info("收到退款消息，{}", msg);
            JSONObject transferJson = new JSONObject(msg);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");
            Long agentId = transferJson.getLong("agentId");
            String agentName = transferJson.optString("agentName");
            int agentType = transferJson.optInt("agentType");
            int tranType = transferJson.getInt("tranType");
            //Long acctId = transferJson.getLong("acctId");
            //String acctTypeClassName = transferJson.getString("acctTypeClassName");
            String customerReserveId = transferJson.getString("customerReserveId");
            String customerReserveName = transferJson.optString("customerReserveName");
            String businessType =transferJson.optString("businessType");
            String agentGroupId =transferJson.optString("agentGroupId");
            String responsOpenUserId = transferJson.optString("responsOpenUserId");
            String groupName = transferJson.optString("groupName");
            String custName = transferJson.optString("custName");
            Long corporateId = transferJson.getLong("corporateId");
            String authOwner = transferJson.optString("authOwner");
            String agentDomain = transferJson.optString("agentDomain");
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            String appId = transferJson.optString("appId");
            String virtualSellerId = transferJson.optString("virtualSellerId");
            String acctId = transferJson.optString("acctId");
            List<String> campaignAccountIds = new ArrayList<>();
            JSONArray accountIdsJson = transferJson.getJSONArray("accountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                campaignAccountIds.add(accountIdsJson.getString(i));
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            JSONArray transRecordArray = transferJson.getJSONArray("transferRecordList");

            /*
             * 退款链接中保存的 transferDetail 只是发链接时的预览快照。链接可能在
             * 30 分钟后才被点击，期间同一子账户可能已有其它退款被确认，因此不能再
             * 使用快照中的充值单明细。二代退款在消费时根据当前可退额度重新分摊。
             */
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                if (!tryLockSecondaryRefundAccounts(transRecordArray, agentId, acquiredRefundLockKeys)) {
                    wxSaasService.sendRoomAtMessage(guid, "退款处理中，请稍后重新发送退款！", roomConversationId, atList, clientIp);
                    return;
                }
                JSONArray refreshedRecords = rebuildSecondaryRefundRecords(transRecordArray, agentId);
                if (refreshedRecords == null) {
                    log.warn("小红书二代退款-消费时重新计算退款明细失败，退款额度已变化，原请求：{}", transRecordArray);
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
                transferJson.put("customerReserveId", customerReserveId);
                transferJson.put("customerReserveName", customerReserveName);
                transferJson.put("businessType", businessType);
                log.info("小红书二代退款-消费时重新计算后的退款明细：{}", refreshedRecords);
            }
            List<AddXhsTransRecordReqVo> addTransRecordList = new ArrayList<>();
            String[] ids = new String[transRecordArray.length()];
            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            String batchId = String.valueOf(IdWorker.getId());
            List<Map<String,String>> advList =new ArrayList<>();
            for (int i = 0; i < transRecordArray.length(); i++) {
                JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                AddXhsTransRecordReqVo addTransRecordReqVo = new AddXhsTransRecordReqVo();
                addTransRecordReqVo.setId(transRecordJson.getString("id"));
                ids[i] = transRecordJson.getString("id");
                addTransRecordReqVo.setAgentId(transRecordJson.getLong("agentId"));
                addTransRecordReqVo.setAcctTypeName(transRecordJson.optString("acctTypeName"));
                remitterDetailMap.put(String.valueOf(transRecordJson.getString("tranOutAdvId")), transRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setAcctTypeId(transRecordJson.optLong("acctTypeId"));
                addTransRecordReqVo.setTranType(transRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transRecordJson.optString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transRecordJson.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transRecordJson.getString("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transRecordJson.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transRecordJson.getString("tranOutAdvId"));
                addTransRecordReqVo.setTranOutAdvName(transRecordJson.getString("tranOutAdvName"));
                addTransRecordReqVo.setCustId(transRecordJson.getString("custId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setAmount(transRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setBatchId(batchId);
                Map<String,String> aMap = new HashMap<>();
                aMap.put("subAdvertiserId",transRecordJson.getString("tranOutAdvId"));
                aMap.put("subAdvertiserName",transRecordJson.getString("tranOutAdvName"));
                advList.add(aMap);
                if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.WAIT.getStatus());
                }else{
                    addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                }
                addTransRecordList.add(addTransRecordReqVo);
            }
            log.info("小红书退款-添加交易记录入参：{}", JSONUtil.toJsonStr(addTransRecordList));
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result<Integer> addTransRecordResult = xhsTransRecordNewSecondaryFeignService.add(addTransRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    //debug
                    wxSaasService.sendRoomAtMessage(guid,"退款失败，添加交易记录失败！", roomConversationId, atList,clientIp);
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
                StringBuilder wxMsg = new StringBuilder("\n");
                wxMsg.append("【你有一个待处理订单】").append("\n");
                wxMsg.append("交易类型：").append("【退款】").append("\n");
                List<UpdateTranDetailFrozenAmountReqVo> updateDetailList = new ArrayList<>();
                Map<String,Object> transRecordMap = new HashMap<>();
                Map<String,Object> batchMap = new HashMap<>();
                for (int i = 0; i < transRecordArray.length(); i++) {
                    JSONObject transferRecord = transRecordArray.getJSONObject(i);
                    String campaignAccountId = transferRecord.optString("campaignAccountId");
                    String subAdvertiserId = transferRecord.optString("tranOutAdvId");
                    String subAdvertiserName = transferRecord.optString("tranOutAdvName");
                    String email = transferRecord.optString("email");
                    BigDecimal amount = transferRecord.getBigDecimal("amount");
                    BigDecimal rebateAmount = transferRecord.getBigDecimal("rebateAmount");
                    String id = transferRecord.getString("id");

                    JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                    List<AddXhsTransRecordDetailReqVo> detailList = new ArrayList<>();
                    BigDecimal agentRebateAmount = BigDecimal.ZERO;
                    for (int j = 0; j < transferDetailArray.length(); j++) {
                        org.json.JSONObject detailJson = transferDetailArray.getJSONObject(j);
                        AddXhsTransRecordDetailReqVo addTransDetail = new AddXhsTransRecordDetailReqVo();
                        addTransDetail.setCustId(detailJson.getString("custId"));
                        addTransDetail.setAcctTypeName(detailJson.optString("acctTypeName"));
                        addTransDetail.setAcctTypeId(detailJson.optLong("acctTypeId"));
                        addTransDetail.setAdvertiserId(detailJson.getString("advertiserId"));
                        addTransDetail.setAgentName(detailJson.getString("agentName"));
                        addTransDetail.setAgentId(detailJson.getLong("agentId"));
                        addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
                        addTransDetail.setAdvertiserName(detailJson.getString("advertiserName"));
                        addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
                        addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                        addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                        addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                        addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
                        addTransDetail.setTranId(detailJson.getString("tranId"));
                        addTransDetail.setTranOutId(detailJson.getString("tranOutId"));
                        addTransDetail.setPlatformName(detailJson.getString("platformName"));
                        addTransDetail.setTranType(detailJson.getInt("tranType"));
                        addTransDetail.setTranTime(detailJson.optString("tranTime"));
                        detailList.add(addTransDetail);
                        UpdateTranDetailFrozenAmountReqVo updateDetail = new UpdateTranDetailFrozenAmountReqVo();
                        updateDetail.setId(Long.parseLong(detailJson.optString("tranOutId")));
                        updateDetail.setFrozenAmount(detailJson.getBigDecimal("frozenAmount"));
                        updateDetailList.add(updateDetail);
                        String agentRebateTypeName =detailJson.optString("agentRebateTypeName");
                        BigDecimal agentRebatePolicy = detailJson.optBigDecimal("agentRebatePolicy",BigDecimal.ZERO);
                        if (!StringUtils.isEmpty(agentRebateTypeName)) {
                            addTransDetail.setAgentRebateTypeName(agentRebateTypeName);
                            addTransDetail.setAgentRebatePolicy(agentRebatePolicy);
                            BigDecimal aRebateAmount = ReturnPointUtil.getPostReturnAmount(agentRebateTypeName,
                                    agentRebatePolicy, addTransDetail.getAmount());
                            agentRebateAmount = agentRebateAmount.add(aRebateAmount);
                            addTransDetail.setAgentRebateAmount(aRebateAmount);
                        }else{
                            addTransDetail.setAgentRebatePolicy(BigDecimal.ZERO);
                            addTransDetail.setAgentRebateAmount(addTransDetail.getAmount());
                            agentRebateAmount= agentRebateAmount.add(addTransDetail.getAmount());
                        }
                    }
                    wxMsg.append("子账户ID：").append(subAdvertiserId).append("\n");
                    wxMsg.append("投放账户ID：").append(campaignAccountId).append("\n");
                    wxMsg.append("账户名称：").append(subAdvertiserName).append("\n");
                    wxMsg.append("邮箱：").append(email).append("\n");
                    wxMsg.append("退款金额：").append(amount).append("\n");
                    wxMsg.append("应退金额：").append(agentRebateAmount).append("\n");
                    wxMsg.append("\n");

                    List<CustBillReqVo> billList = new ArrayList<>();
                    CustBillReqVo bill = new CustBillReqVo();
                    bill.setTranContent(BillType.REFUND_RESERVE.getDesc());
                    bill.setTranCode(BillType.REFUND_RESERVE.getCode());
                    bill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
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
                    redisUtils.setObj(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY,transferRecord.getString("id")),transDetailMap);
                    Map<String,Object> batchTransDetailMap = new HashMap<>();
                    batchTransDetailMap.put("transDetail",detailList);
                    batchTransDetailMap.put("transBill",billList);
                    batchMap.put(id,batchTransDetailMap);
                }
                transRecordMap.put("batchMap",batchMap);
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
                redisUtils.setObj(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY,batchId),transRecordMap);

                feishuMessageTemplateUtil.sendXhsSecondaryRefundConfirmMsg(corporateId,TransferTypeEnum.REFUND,"xhs",custName,agentName
                        ,customerReserveName,businessType,agentDomain,batchId,transRecordArray,Boolean.TRUE);

                //更新对应充值单冻结金额
                if (!CollectionUtils.isEmpty(updateDetailList)){
                    xhsTransRecordDetailNewSecondaryFeignService.updateFrozenAmount(updateDetailList);
                }
                //发送代理商消息
                if(!StringUtils.isBlank(agentGroupId)) {
                    wxSaasService.sendTextMessage(guid, wxMsg.toString(), agentGroupId, clientIp);
                }

            } else {

                Result<Integer> addTransRecordResult = xhsTransRecordFeginService.add(addTransRecordList);
                if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    //debug
                    wxSaasService.sendRoomAtMessage(guid, "退款失败，添加交易记录失败！", roomConversationId, atList, clientIp);
                    log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                    return;
                }
                //获取accessToken
                String accessToken = wechatAbstractServiceImpl.getXhsAccessToken(appId);

                if (StringUtils.isBlank(accessToken)) {
                    log.error("小红书退款-token为空");
                    //发送企业微信消息
                    wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, clientIp);
                    // 发送飞书消息 小红书token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsgByXhs(groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.REFUND);
                    //更新失败状态
                    this.commonUpdateFailStatus(ids, "小红书Token失效", guid, clientIp, roomConversationId, atList);
                    return;
                }

                //单笔充值 默认取第1条
                AddXhsTransRecordReqVo addTransRecordReqVo = addTransRecordList.get(0);
                String amount = addTransRecordReqVo.getAmount().toPlainString();

                // 获取退款对应充值明细的资金类型
                Map<Integer, BigDecimal> walletTypeAmountMap = new HashMap<>();
                JSONObject transferRecord = transRecordArray.getJSONObject(0);
                JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                for (int j = 0; j < transferDetailArray.length(); j++) {
                    org.json.JSONObject detailJson = transferDetailArray.getJSONObject(j);
                    BigDecimal detailAmount = detailJson.getBigDecimal("amount");
                    Integer walletType = parseWalletType(detailJson);
                    if (walletTypeAmountMap.containsKey(walletType)) {
                        walletTypeAmountMap.put(walletType, walletTypeAmountMap.get(walletType).add(detailAmount));
                    } else {
                        walletTypeAmountMap.put(walletType, detailAmount);
                    }
                }

                //逻辑判断 使用那个资金类型
                Map<Integer, BigDecimal> walletAmountMap = new HashMap<>();
                if (walletTypeAmountMap.size() == 1) {
                    //只有一条充值单明细
                    Integer walletType = walletTypeAmountMap.keySet().stream().collect(Collectors.toList()).get(0);
                    //补录的就用现金，非补录就用对应充值记录的类型
                    walletType = walletType == -1 ? 0 : walletType;
                    walletAmountMap.put(walletType, new BigDecimal(amount));
                } else if (walletTypeAmountMap.containsKey(-1)) {
                    //有补录充值单（资金类型空）
                    if (walletTypeAmountMap.size() == 2) {
                        //补录+现金 或者 补录+授信时，用现金|授信
                        Integer walletType = walletTypeAmountMap.keySet().stream().filter(x -> !ObjectUtil.equals(x, -1)).findAny().get();
                        walletAmountMap.put(walletType, new BigDecimal(amount));
                    } else {
                        //补录+现金+授信时，用现金
                        walletAmountMap.put(0, new BigDecimal(amount));
                    }
                } else {
                    //没补录充值单，原路
                    walletAmountMap = walletTypeAmountMap;
                }
                log.info("小红书一代退款，资金类型：{}", JSONUtil.toJsonStr(walletAmountMap));

                //只有一个资金类型退款
                if (walletAmountMap.size() == 1) {
                    //发起转账申请
                    String bizRequestNo = UUidUtil.getUUid();
                    Integer walletType = walletAmountMap.keySet().stream().collect(Collectors.toList()).get(0);
                    cn.hutool.json.JSONObject data = xhsSpotLightTransferServiceImpl.transfer(amount, addTransRecordReqVo.getTranOutAdvId(), virtualSellerId, accessToken, acctId, bizRequestNo, walletType);
                    if (StringUtils.isNotBlank(data.getStr("failMsg")) || StringUtils.isAnyBlank(data.getStr("transfer_no"), data.getStr("apply_amount"), data.getStr("actual_amount"))) {

                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "小红书发起退款返回失败，失败原因：" + data.getStr("failMsg"), TransferTypeEnum.RECHARGE);
                        wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, clientIp);

                        String failmsg = StringUtils.isNotBlank(data.getStr("failMsg")) ? data.getStr("failMsg") : "小红书转账接口返回失败，发起转账失败！";
                        //更新失败状态
                        this.commonUpdateFailStatus(ids, failmsg, guid, clientIp, roomConversationId, atList);
                        return;
                    }

                    //校验转账金额
                    boolean isSuccess = xhsSpotLightTransferServiceImpl.verificationTransferStatus(data, TransferTypeEnum.RECHARGE, transferJson, bizRequestNo,advList);
                    if (!isSuccess) {
                        return;
                    }

                    //查询转账结果
                    xhsSpotLightTransferServiceImpl.queryTransferDetail(accessToken, bizRequestNo, transferJson, 1, TransferTypeEnum.REFUND, acctId, addTransRecordReqVo.getTranOutAdvId(), data.getStr("transfer_no"), advList);
                } else {

                    //多个资金类型退款
                    List<QueryXhsTransferBalanceReq> list = new ArrayList<>();
                    QueryXhsTransferBalanceReq param = new QueryXhsTransferBalanceReq();
                    param.setToken(accessToken);
                    param.setSubAdvertiserId(Arrays.asList(addTransRecordReqVo.getTranOutAdvId()));
                    param.setVirtualSellerId(acctId);
                    list.add(param);
                    Result<List<QueryXhsTransferBalanceResp>> listResult = xhsSpotLightTransferServiceImpl.queryXhsTransferBalance(list);
                    if (!listResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtil.isEmpty(listResult.getData())) {
                        //debug
                        wxSaasService.sendRoomAtMessage(guid, "获取小红书账户余额失败！", roomConversationId, atList, clientIp);
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "小红书发起退款返回失败，失败原因：获取小红书账户余额失败！", TransferTypeEnum.RECHARGE);
                        //更新失败状态
                        this.commonUpdateFailStatus(ids, "获取小红书账户余额失败", guid, clientIp, roomConversationId, atList);
                        return;
                    }

                    //判断资金账户余额不足
                    QueryXhsTransferBalanceResp queryXhsTransferBalanceResp = listResult.getData().get(0);
                    for (Map.Entry<Integer, BigDecimal> entry : walletAmountMap.entrySet()) {
                        if ((entry.getKey() == 0 && queryXhsTransferBalanceResp.getCashAmount().compareTo(entry.getValue()) < 0) || (entry.getKey() == 1 && queryXhsTransferBalanceResp.getCreditGrantingAmount().compareTo(entry.getValue()) < 0)) {
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "小红书发起退款返回失败，失败原因：余额不足", TransferTypeEnum.RECHARGE);
                            wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, clientIp);

                            //更新失败状态
                            this.commonUpdateFailStatus(ids, "小红书退款余额不足", guid, clientIp, roomConversationId, atList);
                            return;
                        }
                    }


                    //多资金类型 分别调用api接口发起支付
                    String failmsg = null;
                    List<AddXhsTransRecordWalletDetailReqVo> walletDetailReqVoList = new ArrayList<>();
                    for (Map.Entry<Integer, BigDecimal> entry : walletAmountMap.entrySet()) {
                        String bizRequestNo = UUidUtil.getUUid();
                        cn.hutool.json.JSONObject data = xhsSpotLightTransferServiceImpl.transfer(entry.getValue().toPlainString(), addTransRecordReqVo.getTranOutAdvId(), virtualSellerId, accessToken, acctId, bizRequestNo, entry.getKey());
                        if (StringUtils.isNotBlank(data.getStr("failMsg")) || StringUtils.isAnyBlank(data.getStr("transfer_no"), data.getStr("apply_amount"), data.getStr("actual_amount"))) {
                            failmsg = StringUtils.isNotBlank(data.getStr("failMsg")) ? data.getStr("failMsg") : "小红书转账接口返回失败，发起转账失败！";
                            log.info("小红书多资金账户退款失败：{}", failmsg);
                            //有一条失败 后面也不执行
                            break;
                        }
                        AddXhsTransRecordWalletDetailReqVo reqVo = new AddXhsTransRecordWalletDetailReqVo();
                        reqVo.setId(IdUtil.getSnowflakeNextId());
                        reqVo.setTransNo(data.getStr("transfer_no"));
                        reqVo.setBizRequestNo(bizRequestNo);
                        reqVo.setRecordId(addTransRecordList.get(0).getId());
                        reqVo.setAmount(entry.getValue());
                        reqVo.setWalletType(entry.getKey());
                        xhsTransRecordFeginService.addXhsTransRecordWalletDetail(reqVo);
                        walletDetailReqVoList.add(reqVo);
                    }

                    if (walletDetailReqVoList.size() != 2) {
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "小红书发起退款返回失败，失败原因：" + failmsg, TransferTypeEnum.RECHARGE);
                        wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, clientIp);

                        //更新失败状态
                        this.commonUpdateFailStatus(ids, failmsg, guid, clientIp, roomConversationId, atList);
                    } else {
                        //查询转账结果
                        for (AddXhsTransRecordWalletDetailReqVo reqVo : walletDetailReqVoList) {
                            xhsSpotLightTransferServiceImpl.queryTransferDetailByWallet(accessToken, reqVo.getBizRequestNo(), transferJson, 1, TransferTypeEnum.REFUND, acctId, addTransRecordReqVo.getTranOutAdvId(), reqVo,advList);
                        }
                    }
                }


            }
        } catch (Exception e) {
            log.error("退款mq消息消费 失败，{}", ExceptionUtils.getThrowables(e));
//            channel.basicReject(deliveryTag, false);
        } finally {
            for (int i = acquiredRefundLockKeys.size() - 1; i >= 0; i--) {
                redissonClientTemplate.unlock(acquiredRefundLockKeys.get(i));
            }
//            channel.basicAck(deliveryTag, false);
        }
    }

    static Integer parseWalletType(JSONObject detailJson) {
        Object walletTypeObj = detailJson.opt("walletType");
        if (walletTypeObj == null || JSONObject.NULL.equals(walletTypeObj)) {
            return -1;
        }
        if (walletTypeObj instanceof Number) {
            return ((Number) walletTypeObj).intValue();
        }
        String walletTypeStr = walletTypeObj.toString().trim();
        if (StringUtils.isBlank(walletTypeStr) || "null".equalsIgnoreCase(walletTypeStr)) {
            return -1;
        }
        return Integer.parseInt(walletTypeStr);
    }

    /**
     * 使用消费时最新的充值记录重建二代退款明细。
     *
     * <p>queryAdvRechagreList 返回的 amount 已扣除冻结金额；再减去 refundAmount
     * 即为本次可用额度。列表由基础服务按交易时间倒序返回，因此按返回顺序扣减即可。</p>
     *
     * @return 重建后的记录；任一子账户额度不足时返回 {@code null}
     */
    private JSONArray rebuildSecondaryRefundRecords(JSONArray originalRecords, Long agentId) {
        List<String> subAdvertiserIds = new ArrayList<>();
        Map<String, BigDecimal> requestAmountBySubAdvertiser = new LinkedHashMap<>();
        for (int i = 0; i < originalRecords.length(); i++) {
            JSONObject record = originalRecords.getJSONObject(i);
            String subAdvertiserId = record.optString("tranOutAdvId");
            BigDecimal amount = record.optBigDecimal("amount", BigDecimal.ZERO);
            if (StringUtils.isBlank(subAdvertiserId) || amount.compareTo(BigDecimal.ZERO) <= 0
                    || requestAmountBySubAdvertiser.put(subAdvertiserId, amount) != null) {
                log.error("小红书二代退款-退款请求参数不合法或子账户重复：{}", record);
                return null;
            }
            subAdvertiserIds.add(subAdvertiserId);
        }

        Result<Map<String, List<GetAdvRechargeRespVo>>> rechargeResult =
                xhsTransRecordNewSecondaryFeignService.queryAdvRechagreList(subAdvertiserIds, agentId);
        if (!ResponseExceptionEnum.SUCCESS.getCode().equals(rechargeResult.getCode())
                || CollectionUtils.isEmpty(rechargeResult.getData())) {
            log.error("小红书二代退款-消费时查询充值记录失败，code:{}, msg:{}",
                    rechargeResult.getCode(), rechargeResult.getMsg());
            return null;
        }

        JSONArray refreshedRecords = new JSONArray();
        for (int i = 0; i < originalRecords.length(); i++) {
            JSONObject record = new JSONObject(originalRecords.getJSONObject(i).toString());
            String subAdvertiserId = record.getString("tranOutAdvId");
            BigDecimal remainingAmount = requestAmountBySubAdvertiser.get(subAdvertiserId);
            List<GetAdvRechargeRespVo> rechargeRecords = rechargeResult.getData().get(subAdvertiserId);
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
                details.put(buildRefundDetail(record, recharge, allocatedAmount));
                rebateAmount = rebateAmount.add(ReturnPointUtil.getPostReturnAmount(
                        recharge.getRebateTypeName(), recharge.getRebatePolicy(), allocatedAmount));
                remainingAmount = remainingAmount.subtract(allocatedAmount);
                if (remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
            }
            if (remainingAmount.compareTo(BigDecimal.ZERO) > 0 || details.length() == 0) {
                log.warn("小红书二代退款-子账户{}可退款额度不足，请求:{}, 未覆盖:{}",
                        subAdvertiserId, requestAmountBySubAdvertiser.get(subAdvertiserId), remainingAmount);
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

    private JSONObject buildRefundDetail(JSONObject record, GetAdvRechargeRespVo recharge, BigDecimal amount) {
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
        detail.put("advertiserId", record.getString("tranOutAdvId"));
        detail.put("advertiserName", record.optString("tranOutAdvName"));
        detail.put("acctTypeName", recharge.getAcctTypeName());
        detail.put("acctTypeId", recharge.getAcctTypeId());
        detail.put("agentName", recharge.getAgentName());
        detail.put("agentId", recharge.getAgentId());
        detail.put("platformName", "小红书");
        detail.put("tranId", record.getString("id"));
        detail.put("tranType", TransferTypeEnum.REFUND.getType());
        detail.put("agentRebatePolicy", recharge.getAgentRebatePolicy());
        detail.put("agentRebateTypeName", recharge.getAgentRebateTypeName());
        detail.put("tranTime", recharge.getTranTime() == null ? "" : DateUtils.dateTimeToStr(recharge.getTranTime(), DateUtils.DATETIME_FORMAT));
        detail.put("walletType", recharge.getWalletType());
        return detail;
    }

    private BigDecimal calculateTotalRebateAmount(JSONArray records) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < records.length(); i++) {
            total = total.add(records.getJSONObject(i).getBigDecimal("rebateAmount"));
        }
        return total;
    }

    /**
     * 按子账户 ID 的固定顺序加锁，覆盖“重查可退额度 -> 创建退款单 -> 写冻结金额”这段窗口。
     * 多账户请求也按相同顺序加锁，避免相互等待造成死锁。
     */
    private boolean tryLockSecondaryRefundAccounts(JSONArray records, Long agentId, List<String> acquiredLockKeys) {
        Set<String> subAdvertiserIds = new TreeSet<>();
        for (int i = 0; i < records.length(); i++) {
            String subAdvertiserId = records.getJSONObject(i).optString("tranOutAdvId");
            if (StringUtils.isBlank(subAdvertiserId)) {
                return false;
            }
            subAdvertiserIds.add(subAdvertiserId);
        }
        for (String subAdvertiserId : subAdvertiserIds) {
            String lockKey = "xhs:secondary:refund:" + agentId + ":" + subAdvertiserId;
            if (!redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 15, 120)) {
                return false;
            }
            acquiredLockKeys.add(lockKey);
        }
        return true;
    }

    /**
     * 消费阶段额度变化的反馈与发链接阶段保持一致：群内给出标准退款失败明细，
     * 并通知客户负责人核查对应投放账户的充值记录。
     */
    private void notifySecondaryRefundRebuildFailure(JSONArray records, String guid, String clientIp,
                                                      String roomConversationId, List<String> atList,
                                                      Long corporateId, String responsOpenUserId, String groupName) {
        List<Map<String, String>> advList = new ArrayList<>();
        String campaignAccountId = null;
        for (int i = 0; i < records.length(); i++) {
            JSONObject record = records.getJSONObject(i);
            Map<String, String> adv = new HashMap<>();
            adv.put("subAdvertiserId", record.optString("tranOutAdvId"));
            adv.put("subAdvertiserName", record.optString("tranOutAdvName"));
            advList.add(adv);
            if (campaignAccountId == null) {
                campaignAccountId = record.optString("campaignAccountId");
                if (StringUtils.isBlank(campaignAccountId)) {
                    campaignAccountId = record.optString("tranOutAdvId");
                }
            }
        }
        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildXhsRefundFailMsg(advList, null),
                roomConversationId, atList, clientIp);
        if (StringUtils.isNotBlank(campaignAccountId)) {
            feishuMessageTemplateUtil.sendRefundQueryPayRecordFailMsgByXhs(corporateId, responsOpenUserId,
                    campaignAccountId, groupName, TransferTypeEnum.REFUND);
        }
    }

    /**
     * 退款失败更新状态
     * @param ids
     * @param failmsg
     * @param guid
     * @param clientIp
     * @param roomConversationId
     * @param atList
     */
    public void commonUpdateFailStatus(String[] ids, String failmsg, String guid, String clientIp, String roomConversationId, List<String> atList) {
        XhsUpdateTransRecordFailStatusReqVo updateRecordStatus = new XhsUpdateTransRecordFailStatusReqVo();
        updateRecordStatus.setIds(ids);
        updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
        updateRecordStatus.setReason(failmsg);
        updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());

        log.info("小红书退款-更新交易记录-入参：{}", JSONUtil.toJsonStr(updateRecordStatus));
        Result<Integer> updateResult = xhsTransRecordFeginService.updateFailStatus(updateRecordStatus);
        if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            //debug
            wxSaasService.sendRoomAtMessage(guid, "退款失败，更新交易记录-失败！", roomConversationId, atList, clientIp);
            log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
        }
    }

}
