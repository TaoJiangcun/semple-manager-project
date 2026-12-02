package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.core.constants.enums.TencentFundType;
import com.semple.common.core.constants.enums.TencentTransferType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddWalletTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.AddWalletTransRecordReqVo;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusSuccessReqVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.service.TencentApiService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.FreemarkeTools;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.TxWalletTransRecordFeginService;
import com.semple.manager.out.vo.resp.TxWalletBasicInfoRespVo;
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

import java.io.File;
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
public class WechatTxWalletRefundMgsReceiver {

    @Autowired
    private WxSaasService wxSaasService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private TencentApiService tencentApiService;

    @Autowired
    private TxWalletTransRecordFeginService txWalletTransRecordFeginService;

    @Autowired
    private BaseConfig baseConfig;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_TX_WALLET_REFUND_QUEUE), key = RabbitMqConstant.WECHAT_TX_WALLET_REFUND_ROUTING_KEY, exchange = @Exchange(value = RabbitMqConstant.WECHAT_TX_WALLET_REFUND_EXCHANGE, type = ExchangeTypes.DIRECT)))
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
            String acctId = transferJson.getString("acctId");
            String acctName = transferJson.getString("acctName");
            String agentDomain = transferJson.getString("agentDomain");
            BigDecimal totalAmount = transferJson.getBigDecimal("amount");
            Long agentId = transferJson.getLong("agentId");
            List<Long> walletIds = new ArrayList<>();
            JSONArray walletIdsJson = transferJson.getJSONArray("walletIds");
            for (int i = 0; i < walletIdsJson.length(); i++) {
                walletIds.add(walletIdsJson.getLong(i));
            }
            JSONArray transRecordArray = transferJson.getJSONArray("transferRecordList");
            List<AddWalletTransRecordReqVo> addWalletTransRecordList = new ArrayList<>();
            String[] ids = new String[transRecordArray.length()];
            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            for (int i = 0; i < transRecordArray.length(); i++) {
                JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                AddWalletTransRecordReqVo addTransRecordReqVo = new AddWalletTransRecordReqVo();
                addTransRecordReqVo.setId(transRecordJson.getString("id"));
                ids[i] = transRecordJson.getString("id");
                remitterDetailMap.put(String.valueOf(transRecordJson.getLong("tranOutWalletId")), transRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setAgentId(transRecordJson.getLong("agentId"));
                addTransRecordReqVo.setTranType(transRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transRecordJson.getString("acctId"));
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
            Result addTransRecordResult = txWalletTransRecordFeginService.add(addWalletTransRecordList);
            if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                return;
            }
            String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentId);
            //判断token是否存在
            if (!redisUtils.exists(accessTokenKey)) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, clientIp);
                // token失效发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName, custName, corporateId, responsOpenUserId, "d", TransferTypeEnum.REFUND);
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setReason("token失效");
                updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                Result<Integer> updateResult = txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("更新钱包充值失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }
            //获取accessToken
            String accessToken = redisUtils.hget(accessTokenKey, "access_token");
            for (int i = 0; i < transRecordArray.length(); i++) {
                JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                Long tranOutWalletId = transRecordJson.getLong("tranOutWalletId");
                BigDecimal amount = transRecordJson.getBigDecimal("amount");
                TxWalletBasicInfoRespVo walletBasicInfo = tencentApiService.getWalletBasicInfo(accessToken, Long.parseLong(acctId), tranOutWalletId, 1);
                if (walletBasicInfo == null || !Integer.valueOf(0).equals(walletBasicInfo.getCode())
                        || walletBasicInfo.getBalanceInfoMap() == null) {
                    //查询钱包信息失败
                    wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, clientIp);
                    UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("腾讯查询最大可转余额失败");
                    updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                    Result<Integer> updateResult = txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("查询最大可转余额失败，更新钱包充值失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    return;

                } else {
                    BigDecimal cashBalance = walletBasicInfo.getBalanceInfoMap().get(TencentFundType.FUND_TYPE_CASH.getValue());
                    BigDecimal giftBalance = walletBasicInfo.getBalanceInfoMap().get(TencentFundType.FUND_TYPE_GIFT.getValue());
                    BigDecimal cashCostBalance = walletBasicInfo.getBalanceInfoMap().get(TencentFundType.FUND_TYPE_CASH_COST.getValue());
                    // 腾讯未返回某资金类型时按 0 处理，兼容键缺失和显式空值。
                    cashBalance = cashBalance == null ? BigDecimal.ZERO : cashBalance;
                    giftBalance = giftBalance == null ? BigDecimal.ZERO : giftBalance;
                    cashCostBalance = cashCostBalance == null ? BigDecimal.ZERO : cashCostBalance;
                    if (cashBalance.compareTo(amount) < 0 && giftBalance.compareTo(amount) < 0 && cashCostBalance.compareTo(amount) < 0) {
                        BigDecimal maxAmount;
                        if (cashBalance.compareTo(giftBalance) > 0 && cashBalance.compareTo(cashCostBalance) > 0) {
                            maxAmount = cashBalance;
                        } else if (giftBalance.compareTo(cashBalance) > 0 && giftBalance.compareTo(cashCostBalance) > 0) {
                            maxAmount = giftBalance;
                        } else if (cashCostBalance.compareTo(cashBalance) > 0 && cashCostBalance.compareTo(giftBalance) > 0) {
                            maxAmount = cashCostBalance;
                        } else {
                            maxAmount = cashBalance;
                        }
                        wxSaasService.sendRoomAtMessage(guid, "【退款失败】\n失败原因：转出账户最大可转金额不足\n钱包ID:" + tranOutWalletId + "\n最大可转现金账户金额：" + maxAmount, roomConversationId, atList, clientIp);
                        UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                        updateRecordStatus.setIds(ids);
                        updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateRecordStatus.setReason("转出账户最大可转金额不足");
                        updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                        Result<Integer> updateResult = txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                        if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                            log.error("转出账户最大可转金额不足，更新钱包充值失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                        }
                        return;
                    }
                    String fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                    if (amount.compareTo(cashBalance) <= 0) {
                        fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                    } else if (amount.compareTo(cashBalance) > 0 && amount.compareTo(cashCostBalance) <= 0) {
                        fundType = TencentFundType.FUND_TYPE_CASH_COST.getValue();
                    } else if (amount.compareTo(cashBalance) > 0 && amount.compareTo(cashCostBalance) > 0 && amount.compareTo(giftBalance) <= 0) {
                        fundType = TencentFundType.FUND_TYPE_GIFT.getValue();
                    }
                    //发起转账
                    String transferBizRequestNo = UUidUtil.getUUid();
                    JSONObject transferResult = tencentApiService.walletTransfer(accessToken, Long.parseLong(acctId), tranOutWalletId, fundType, amount.multiply(new BigDecimal(100)), TencentTransferType.WALLET_TO_AGENCY.getValue(), transferBizRequestNo);
                    if (transferResult == null || (transferResult != null && transferResult.getInt("code") != 0)) {
                        //发送企业微信消息
                        wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, clientIp);
                        UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                        updateRecordStatus.setIds(ids);
                        updateRecordStatus.setReason("腾讯广告发起钱包退返回失败！");
                        updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateRecordStatus.setTransType(TransferTypeEnum.REFUND.getType());
                        Result<Integer> updateResult = txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                        if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                            log.error("发起转账字节返回失败,更新钱包退款失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                        }
                        return;
                    } else {
                        JSONObject dataJosn = transferResult.getJSONObject("data");
                        Long time = dataJosn.getLong("time");
                        String externalBillNo = dataJosn.getString("external_bill_no");
                        String tranTime = DateUtils.timestampToDateString(time, DateUtils.DATETIME_FORMAT);
                        transferSuccess(transferJson, transRecordJson, externalBillNo, tranTime, transferBizRequestNo);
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


    private void transferSuccess(JSONObject transferJson, JSONObject transferRecord, String transferSerial, String tranTime, String transferBizRequestNo) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String agentDomain = transferJson.getString("agentDomain");
        String customerReserveId = transferJson.optString("customerReserveId");
        BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        List<UpdateWalletTransStatusSuccessReqVo> updateList = new ArrayList<>();
        List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
        List<CustBillReqVo> billList = new ArrayList<>();
        UpdateWalletTransStatusSuccessReqVo updateTransStatus = new UpdateWalletTransStatusSuccessReqVo();
        updateTransStatus.setId(transferRecord.getString("id"));
        updateTransStatus.setCustomerReserveId(transferRecord.getString("customerReserveId"));
        updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
        updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
        updateTransStatus.setTransNo(transferSerial);
        updateTransStatus.setBizRequestNo(transferBizRequestNo);
        updateTransStatus.setTransType(TransferTypeEnum.REFUND.getType());
        updateTransStatus.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        updateTransStatus.setTranTime(tranTime);

        PayResultScreenshotVo vo = new PayResultScreenshotVo();
        vo.setTranTime(new Date());
        vo.setTranType(2);
        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutWalletId")));
        vo.setTranOutAdvName(transferRecord.getString("tranOutWalletName"));
        vo.setAmount(transferRecord.getBigDecimal("amount"));
        payResultScreenshotVoList.add(vo);


        CustBillReqVo bill = new CustBillReqVo();
        bill.setTranContent(BillType.WALLET_REFUND.getDesc());
        bill.setTranCode(BillType.WALLET_REFUND.getCode());
        bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutWalletId")));
        bill.setTranOutName(transferRecord.getString("tranOutWalletName"));
        bill.setReserveFundId(transferRecord.getString("customerReserveId"));
        bill.setTranAmount(transferRecord.getBigDecimal("amount"));
        bill.setTranInId(String.valueOf(transferRecord.getLong("tranInWalletId")));
        bill.setTranInName(transferRecord.getString("tranInWalletName"));
        bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount").negate());
        bill.setTranId(transferRecord.getString("id"));
        bill.setTranNo(transferSerial);
        bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
        bill.setCustId(transferRecord.getString("custId"));
        bill.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
        billList.add(bill);

        JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
        List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
        for (int j = 0; j < transferDetailArray.length(); j++) {
            JSONObject detailJson = transferDetailArray.getJSONObject(j);
            AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
            addTransDetail.setCustId(detailJson.getString("custId"));
            addTransDetail.setWalletId(detailJson.getLong("walletId"));
            addTransDetail.setAgentName(detailJson.getString("agentName"));
            addTransDetail.setAgentId(detailJson.getLong("agentId"));
            addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
            addTransDetail.setWalletName(detailJson.getString("walletName"));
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

        String transactionSeq = UUidUtil.getUUid();
        String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                baseConfig.oceanTransPicPath, baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
        updateList.forEach(updatebean -> {
            List<String> tranVouchers = new ArrayList<>();
            tranVouchers.add(tranVoucher);
            updatebean.setTranVouchers(tranVouchers);
        });
        //更新备款+备款交易明细+交易记录 状态+交易明明记录
        UpdateWalletTransStatusReqVo updateReqVo = new UpdateWalletTransStatusReqVo();
        updateReqVo.setList(updateList);
        updateReqVo.setCustomerReserveId(customerReserveId);
        updateReqVo.setTotalRebateAmount(totalRebateAmount);
        Result<UpdateTransSuccessRespVo> updateStatuResult = txWalletTransRecordFeginService.updateSuccessStatus(updateReqVo);
        if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
            //发送微信消息 截图
            JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
            if (uploadJson != null) {
                wxSaasService.sendImage(guid, roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"), uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp, tranVoucher);
            } else {
                log.info("微信cdn图片上传失败！");
            }
            //发送备款账户变更通知
            StringBuilder sb = new StringBuilder("\n");
            sb.append("【资金账户余额变更】").append("\n");
            sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
            sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
            wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId, clientIp);
        } else {
            log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
        }

    }
}
