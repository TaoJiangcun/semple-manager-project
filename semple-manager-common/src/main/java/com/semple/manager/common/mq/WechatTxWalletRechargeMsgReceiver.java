package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.core.constants.enums.TencentFundType;
import com.semple.common.core.constants.enums.TencentTransferType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddWalletTransRecordCapitalReqVo;
import com.semple.manager.base.vo.req.AddWalletTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.AddWalletTransRecordReqVo;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.UpdateWalletTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusSuccessReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.entity.WalletCanTransferResultBean;
import com.semple.manager.common.service.OceanWalletService;
import com.semple.manager.common.service.TencentApiService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.FreemarkeTools;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.TxWalletTransRecordFeginService;
import com.semple.manager.feign.base.WalletTransRecordFeginService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class WechatTxWalletRechargeMsgReceiver {


    @Autowired
    private TxWalletTransRecordFeginService txWalletTransRecordFeginService;


    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;


    @Autowired
    private WxSaasService wxSaasService;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private TencentApiService tencentApiService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_TX_WALLET_RECHAGRE_QUEUE), key = RabbitMqConstant.WECHAT_TX_WALLET_RECHAGRE_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_TX_WALLET_RECHAGRE_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        log.info("接收到钱包充值消息：{}", msg);
        try {
            JSONObject transferJson = new JSONObject(msg);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");
            String custId = transferJson.getString("custId");
            Long agentId = transferJson.getLong("agentId");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            String customerReserveId = transferJson.optString("customerReserveId");
            String authOwner = transferJson.optString("authOwner");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String groupName = transferJson.optString("groupName");
            String custName = transferJson.optString("custName");
            Long corporateId = transferJson.getLong("corporateId");
            String agentDomain = transferJson.optString("agentDomain");
            String acctId = transferJson.getString("acctId");
            String acctName = transferJson.optString("acctName");
            String responsOpenUserId = transferJson.getString("responsOpenUserId");
            List<Long> walletIds = new ArrayList<>();
            JSONArray walletIdsJson = transferJson.getJSONArray("walletIds");
            for (int i = 0; i < walletIdsJson.length(); i++) {
                walletIds.add(walletIdsJson.getLong(i));
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
            Map<String, String> payeeIsBrandMap = new HashMap<>();
            List<AddWalletTransRecordReqVo> addWalletTransRecordList = new ArrayList<>();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                AddWalletTransRecordReqVo addTransRecordReqVo = new AddWalletTransRecordReqVo();
                JSONObject transferRecordJson = transferRecordArray.getJSONObject(i);
                addTransRecordReqVo.setId(transferRecordJson.getString("id"));
                addTransRecordReqVo.setAgentId(transferRecordJson.getLong("agentId"));
                addTransRecordReqVo.setTranType(transferRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transferRecordJson.getString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transferRecordJson.getString("customerReserveId"));
                addTransRecordReqVo.setTranInWalletId(transferRecordJson.getLong("tranInWalletId"));
                addTransRecordReqVo.setTranInWalletName(transferRecordJson.getString("tranInWalletName"));
                payeeDetailMap.put(String.valueOf(transferRecordJson.getLong("tranInWalletId")), transferRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setTranOutWalletId(transferRecordJson.getLong("tranOutWalletId"));
                addTransRecordReqVo.setTranOutWalletName(transferRecordJson.getString("tranOutWalletName"));
                addTransRecordReqVo.setCustId(transferRecordJson.getString("custId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setAmount(transferRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setRebatePolicy(transferRecordJson.getBigDecimal("rebatePolicy"));
                addTransRecordReqVo.setRebateTypeName(transferRecordJson.getString("rebateTypeName"));
                addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                addWalletTransRecordList.add(addTransRecordReqVo);
            }
            Result addTransRecordResult = txWalletTransRecordFeginService.add(addWalletTransRecordList);
            if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                return;
            }
            String[] ids = new String[transferRecordArray.length()];
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecordJson = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecordJson.getString("id");
            }

            //获取资金账户余额
            Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
            if (!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取资金账户余额失败,code:{},msg:{}", getReserveAmountResult.getCode(), getReserveAmountResult.getMsg());
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setReason("内部调用失败");
                txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                return;
            }
            //垫款
            BigDecimal availAmount = getReserveAmountResult.getData().getAvailableAmout();
            if (BigDecimal.ZERO.compareTo(availAmount.subtract(totalRebateAmount)) > 0) {
                //备款余额不足
                Result updateStatusResult = txWalletTransRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "资金账户余额不足");
                if (!updateStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("内部调用失败");
                    txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                }
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid, "资金账户余额为：" + availAmount + " 资金账户余额不足!", roomConversationId, atList, clientIp);
                return;
            }
            // 判断是否使用垫款，且垫款当前时间时否能使用
            if (totalRebateAmount.compareTo(availAmount.subtract(getReserveAmountResult.getData().getAvailableAdvances())) > 0 && !getReserveAmountResult.getData().getIsAvailableAdvances()) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid, TransferTypeEnum.RECHARGE.getName() + "失败，请联系销售人员处理", roomConversationId, atList, clientIp);
                String tranInWalletId = String.join(",", payeeDetailMap.keySet());
                // 发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseAdvancesFailMsg(groupName, custName, corporateId,
                        responsOpenUserId, 2, TransferTypeEnum.RECHARGE, tranInWalletId);
                Result updateStatusResult = txWalletTransRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "今日非垫款时间");
                if (!updateStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("代理商备款余额不足,更新钱包充值失败记录失败,code:{},msg:{}", updateStatusResult.getCode(), updateStatusResult.getMsg());
                }
                return;
            }
            //更新备款冻结金额为冻结金额+充值金额
            Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId, totalRebateAmount);
            if (!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setReason("内部调用失败");
                txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                return;
            }
            String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentId);
            if (!redisUtils.exists(accessTokenKey)) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid, "充值失败，请联系销售处理！", roomConversationId, atList, clientIp);
                // token失效发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName, custName, corporateId,
                        responsOpenUserId, "a", TransferTypeEnum.RECHARGE);
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setRebateAmount(totalRebateAmount);
                updateRecordStatus.setReason("token失效");
                updateRecordStatus.setCustomerReserveId(customerReserveId);
                updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                Result<Integer> updateResult = txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("更新钱包充值失败记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                }
                return;
            }
            //获取accessToken
            String accessToken = redisUtils.hget(accessTokenKey,"access_token");
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecordJson = transferRecordArray.getJSONObject(i);
                Long tranInWalletId = transferRecordJson.getLong("tranInWalletId");
                BigDecimal tranAmount = transferRecordJson.getBigDecimal("amount");
                String transferBizRequestNo = UUidUtil.getUUid();
                JSONObject  getFundsResult = tencentApiService.getfunds(accessToken, Long.parseLong(acctId), 1);
                if(getFundsResult == null || (getFundsResult != null && getFundsResult.getInt("code") != 0)){
                    UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setRebateAmount(totalRebateAmount);
                    updateRecordStatus.setReason("查询腾讯广告最大可转余额返回失败");
                    updateRecordStatus.setCustomerReserveId(customerReserveId);
                    updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                    Result<Integer> updateResult = txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                    if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                    }
                    //  发送飞书消息 代理商余额不足
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, clientIp);
                    if (getFundsResult != null && getFundsResult.getInt("code") != 0) {
                        //  发送飞书消息
                        String messageCn = getFundsResult.getString("message_cn");
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告最大可转余额返回失败，失败原因：" + messageCn, TransferTypeEnum.RECHARGE);
                    } else {
                        //  发送飞书消息
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告最大可转余额返回失败。", TransferTypeEnum.RECHARGE);
                    }
                    return;
                } else if (getFundsResult.getInt("code") == 0) {
                    Map<String, BigDecimal> balanceMap = new HashMap<>();
                    JSONObject dataJson = getFundsResult.getJSONObject("data");
                    JSONArray listArray = dataJson.getJSONArray("list");
                    for (int j = 0; j < listArray.length(); j++) {
                        JSONObject listJson = listArray.getJSONObject(j);
                        balanceMap.put(listJson.getString("fund_type"), listJson.getBigDecimal("balance").divide(new BigDecimal(100)));
                    }
                    BigDecimal cashBalance = balanceMap.get(TencentFundType.FUND_TYPE_CASH.getValue());
                    BigDecimal giftBalance = balanceMap.get(TencentFundType.FUND_TYPE_GIFT.getValue());
                    BigDecimal cashCostBalance = balanceMap.get(TencentFundType.FUND_TYPE_CASH_COST.getValue());
                    String fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                    if (tranAmount.compareTo(cashBalance) <= 0) {
                        fundType = TencentFundType.FUND_TYPE_CASH.getValue();
                    } else if (tranAmount.compareTo(cashBalance) > 0 && tranAmount.compareTo(cashCostBalance) <= 0) {
                        fundType = TencentFundType.FUND_TYPE_CASH_COST.getValue();
                    }else if (tranAmount.compareTo(cashBalance) > 0 && tranAmount.compareTo(cashCostBalance) > 0 && tranAmount.compareTo(giftBalance) <= 0){
                        fundType = TencentFundType.FUND_TYPE_GIFT.getValue();
                    }
                    JSONObject walletTransferResultJson = tencentApiService.walletTransfer(accessToken, Long.parseLong(acctId), tranInWalletId, fundType,
                            tranAmount.multiply(new BigDecimal(100)), TencentTransferType.AGENCY_TO_WALLET.getValue(), transferBizRequestNo);
                    if (walletTransferResultJson == null || (walletTransferResultJson != null && walletTransferResultJson.getInt("code") != 0)) {
                        //发起钱包充值失败
                        UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                        updateRecordStatus.setIds(ids);
                        updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateRecordStatus.setRebateAmount(totalRebateAmount);
                        updateRecordStatus.setReason("腾讯广告发起钱包充值返回失败");
                        updateRecordStatus.setCustomerReserveId(customerReserveId);
                        updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                        Result<Integer> updateResult = txWalletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                        if (!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                            log.error("更新交易记录失败,code:{},msg:{}", updateResult.getCode(), updateResult.getMsg());
                        }
                        //  发送飞书消息 代理商余额不足
                        wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, clientIp);
                        if (walletTransferResultJson != null && walletTransferResultJson.getInt("code") != 0) {
                            //  发送飞书消息
                            String messageCn = walletTransferResultJson.getString("message_cn");
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "腾讯广告发起转账返回失败，失败原因：" + messageCn, TransferTypeEnum.RECHARGE);
                        } else {
                            //  发送飞书消息
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "腾讯广告发起转账返回失败。", TransferTypeEnum.RECHARGE);
                        }
                        return;
                    } else if (walletTransferResultJson.getInt("code") == 0) {
                        JSONObject dataJosn = walletTransferResultJson.getJSONObject("data");
                        Long time = dataJosn.getLong("time");
                        String externalBillNo = dataJosn.getString("external_bill_no");
                        String tranTime = DateUtils.timestampToDateString(time, DateUtils.DATETIME_FORMAT);
                        transferSuccess(transferJson, transferRecordJson,externalBillNo, tranTime, transferBizRequestNo);
                    }
                }
            }
        } catch (Exception e) {
            log.error("钱包充值消息处理失败：{}", ExceptionUtils.getThrowables(e));
        }

    }


    private void transferSuccess(JSONObject transferJson,JSONObject transferRecord, String transferSerial, String tranTime, String transferBizRequestNo) {
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String agentDomain = transferJson.getString("agentDomain");
        String customerReserveId = transferJson.optString("customerReserveId");
        BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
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
        updateTransStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
        updateTransStatus.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        updateTransStatus.setTranTime(tranTime);
        JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");

        PayResultScreenshotVo vo = new PayResultScreenshotVo();
        vo.setTranTime(new Date());
        vo.setTranType(1);
        vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInWalletId")));
        vo.setTranInAdvName(transferRecord.getString("tranInWalletName"));
        vo.setAmount(transferRecord.getBigDecimal("amount"));
        payResultScreenshotVoList.add(vo);

        CustBillReqVo bill = new CustBillReqVo();
        bill.setTranContent(BillType.WALLET_RECHARGE.getDesc());
        bill.setTranCode(BillType.WALLET_RECHARGE.getCode());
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

        AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
        addTransDetail.setCustId(transferDetailJson.getString("custId"));
        addTransDetail.setWalletId(transferDetailJson.getLong("walletId"));
        addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
        addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
        addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
        addTransDetail.setWalletName(transferDetailJson.getString("walletName"));
        addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
        addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
        addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
        addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
        addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
        addTransDetail.setTranId(transferDetailJson.getString("tranId"));
        addTransDetail.setTransNo(transferSerial);
        addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
        addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
        addTransDetail.setTranTime(tranTime);

        List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
        detailList.add(addTransDetail);
        updateTransStatus.setDetailList(detailList);
        updateList.add(updateTransStatus);

        String transactionSeq = UUidUtil.getUUid();
        String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
        updateList.forEach(updateBean -> {
            List<String> tranVouchers = new ArrayList<>();
            tranVouchers.add(tranVoucher);
            updateBean.setTranVouchers(tranVouchers);
        });
        //成功更新交易记录，并更新备款
        UpdateWalletTransStatusReqVo updateReqVo = new UpdateWalletTransStatusReqVo();
        updateReqVo.setList(updateList);
        updateReqVo.setCustomerReserveId(customerReserveId);
        updateReqVo.setTotalRebateAmount(totalRebateAmount);
        updateReqVo.setBillList(billList);
        Result<UpdateTransSuccessRespVo> updateStatuResult = txWalletTransRecordFeginService.updateSuccessStatus(updateReqVo);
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
            wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId, clientIp);
        } else {
            log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
        }
    }
}
