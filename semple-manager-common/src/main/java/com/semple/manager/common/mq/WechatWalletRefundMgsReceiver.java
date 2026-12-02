package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.manager.base.vo.req.AddWalletTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransRecordFailStatusReqVo;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.WalletCanTransferResultBean;
import com.semple.manager.common.service.OceanWalletService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.WalletTransRecordFeginService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName WechatRefundMgsReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/30 13:03
 * @Version 1.0
 */
@Component
@Slf4j
public class WechatWalletRefundMgsReceiver {


    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;

    @Autowired
    private WechatService wechatAbstractServiceImpl;


    @Autowired
    private WxSaasService wxSaasService;


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private OceanWalletService oceanWalletService;

    @Autowired
    private WalletTransRecordFeginService walletTransRecordFeginService;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_WALLET_REFUND_QUEUE), key = RabbitMqConstant.WECHAT_WALLET_REFUND_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_WALLET_REFUND_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            log.info("收到退款消息，{}", msg);

            JSONObject transferJson = new JSONObject(msg);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");
            String custId = transferJson.getString("custId");

            String groupName = transferJson.optString("groupName");
            String custName = transferJson.optString("custName");
            Long corporateId = transferJson.getLong("corporateId");
            String responsOpenUserId = transferJson.getString("responsOpenUserId");
            Long mainWalletId = transferJson.getLong("mainWalletId");
            String mainWalletName = transferJson.getString("mainWalletName");
            String agentDomain = transferJson.getString("agentDomain");
            BigDecimal totalAmount = transferJson.getBigDecimal("amount");

            Long agentId = transferJson.getLong("agentId");
            String acctId = transferJson.getString("acctId");
            List<Long> walletIds = new ArrayList<>();
            JSONArray walletIdsJson = transferJson.getJSONArray("walletIds");
            for (int i = 0; i < walletIdsJson.length(); i++) {
                walletIds.add(walletIdsJson.getLong(i));
            }

            JSONArray transRecordArray = transferJson.getJSONArray("transferRecordList");
            List<AddWalletTransRecordReqVo> addWalletTransRecordList = new ArrayList<>();
            String[] ids = new String[transRecordArray.length()];
            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            Map<String, String> remitterIsBrandMap = new HashMap<>();
            Map<String,String> remitterBussinessLineMap = new HashMap<>();
            for (int i = 0; i < transRecordArray.length(); i++) {
                JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                AddWalletTransRecordReqVo addTransRecordReqVo = new AddWalletTransRecordReqVo();
                addTransRecordReqVo.setId(transRecordJson.getString("id"));
                ids[i] = transRecordJson.getString("id");
                remitterDetailMap.put(String.valueOf(transRecordJson.getLong("tranOutWalletId")), transRecordJson.getBigDecimal("amount"));
                remitterIsBrandMap.put(String.valueOf(transRecordJson.getLong("tranOutWalletId")), transRecordJson.getString("isBrand"));
                remitterBussinessLineMap.put(String.valueOf(transRecordJson.getLong("tranOutWalletId")), transRecordJson.optString("businessLines", ""));
                if (transRecordJson.getString("isBrand").equals(BaseConstant.CASH_TYPE_NOBRAND)) {
                    remitterDetailMap.put(transRecordJson.getLong("tranOutWalletId") + "_noBrand", transRecordJson.getBigDecimal("amount"));
                    remitterDetailMap.put(transRecordJson.getLong("tranOutWalletId") + "_brand", BigDecimal.ZERO);
                } else {
                    remitterDetailMap.put(transRecordJson.getLong("tranOutWalletId") + "_brand", transRecordJson.getBigDecimal("amount"));
                    remitterDetailMap.put(transRecordJson.getLong("tranOutWalletId") + "_noBrand", BigDecimal.ZERO);
                }
                addTransRecordReqVo.setAgentId(transRecordJson.getLong("agentId"));
                addTransRecordReqVo.setTranType(transRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transRecordJson.getString("acctId"));
                addTransRecordReqVo.setAcctTypeName(transRecordJson.getString("acctTypeName"));
                addTransRecordReqVo.setAcctTypeId(transRecordJson.getLong("acctTypeId"));
                addTransRecordReqVo.setCustomerReserveId(transRecordJson.getString("customerReserveId"));
                addTransRecordReqVo.setTranInWalletId(transRecordJson.getLong("tranInWalletId"));
                addTransRecordReqVo.setTranInWalletName(transRecordJson.getString("tranInWalletName"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setTranOutWalletId(transRecordJson.getLong("tranOutWalletId"));
                addTransRecordReqVo.setTranOutWalletName(transRecordJson.getString("tranOutWalletName"));
                addTransRecordReqVo.setCustId(transRecordJson.getString("custId"));
                addTransRecordReqVo.setAmount(transRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                addWalletTransRecordList.add(addTransRecordReqVo);
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            Result addTransRecordResult = walletTransRecordFeginService.add(addWalletTransRecordList);
            if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                return;
            }

            String adAccessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*");
            String qianchuanAccessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*");
            List<String> adAccessTokens = redisUtils.scan(adAccessTokenKey, -1);
            List<String> qianchuanAccessTokens = redisUtils.scan(qianchuanAccessTokenKey, -1);
            //判断token是否存在
            if (CollectionUtils.isEmpty(adAccessTokens) && CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                // token失效发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName, custName, corporateId,
                        responsOpenUserId, "d", TransferTypeEnum.REFUND);
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());

                updateRecordStatus.setReason("token失效");

                updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                Result<Integer> updateResult = walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("更新钱包充值失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }
            adAccessTokens =adAccessTokens.stream().filter(token -> !token.split(":")[4].equals("5677")).collect(Collectors.toList());
            qianchuanAccessTokens = qianchuanAccessTokens.stream().filter(token -> !token.split(":")[4].equals("56681")).collect(Collectors.toList());
            //获取accessToken
            String accessToken = null;
            if (!CollectionUtils.isEmpty(adAccessTokens)) {
                accessToken = redisUtils.hget(adAccessTokens.get(0), "accessToken");
            } else if (CollectionUtils.isEmpty(adAccessTokens) && !CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                accessToken = redisUtils.hget(qianchuanAccessTokens.get(0), "accessToken");
            }
            //查询最大可转余额
            List<WalletCanTransferResultBean> walletCanTransferResultList = oceanWalletService.queryCanTransferBlance(accessToken, Long.parseLong(acctId), mainWalletId, walletIds, BaseConstant.TRANSFER_DIRECTION_OUT, 1
                    , groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.REFUND, roomConversationId, guid, atList, clientIp);
            if (CollectionUtils.isEmpty(walletCanTransferResultList)) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setReason("字节返回失败，查询最大可转余额失败");
                updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                Result<Integer> updateResult = walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("查询最大可转余额失败，更新钱包充值失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }

            Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
            payeeDetailMap.put(String.valueOf(mainWalletId), totalAmount);
            Map<String, String> payeeIsBrandMap = new HashMap<>();
            List<Map<String, Object>> targetAccountList = new ArrayList<>();
            JSONObject checkResultMap = oceanWalletService.checkTransferAmount(walletCanTransferResultList, remitterIsBrandMap, remitterDetailMap,remitterBussinessLineMap,
                    payeeIsBrandMap, payeeDetailMap, null,atList
                    , roomConversationId, guid, corporateId, groupName, custName, targetAccountList, TransferTypeEnum.REFUND, responsOpenUserId, clientIp);
            if (!checkResultMap.getBoolean("result")) {
                // 校验方法已发送具体失败原因，避免重复发送通用失败提示。
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setReason(checkResultMap.getString("reason"));
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                Result<Integer> updateResult = walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("代理商备款余额不足,更新钱包充值失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }
            String bizRequestNo = UUidUtil.getUUid();
            String transferSerial = oceanWalletService.createTransfer(accessToken, bizRequestNo, mainWalletId, Long.parseLong(acctId), targetAccountList,
                    BaseConstant.TRANSFER_DIRECTION_OUT, groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.REFUND, roomConversationId, guid, atList, clientIp);
            if (StringUtils.isEmpty(transferSerial)) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setReason("发起转账字节返回失败！");
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                Result<Integer> updateResult = walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("发起转账字节返回失败,更新钱包退款失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }

            //查询转账结果
            oceanWalletService.queryWalletTransferDetail(accessToken, Long.parseLong(acctId), bizRequestNo, transferSerial, transferJson, agentDomain, 1, TransferTypeEnum.REFUND);

        } catch (Exception e) {
            log.error("退款mq消息消费 失败，{}", ExceptionUtils.getThrowables(e));
//            channel.basicReject(deliveryTag, false);
        } finally {
//            channel.basicAck(deliveryTag, false);
        }

    }
}
