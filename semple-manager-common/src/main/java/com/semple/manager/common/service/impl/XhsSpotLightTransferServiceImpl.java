package com.semple.manager.common.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.semple.common.core.constants.enums.BillType;
import com.semple.manager.base.vo.req.CustBillReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusSuccessReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordWalletDetailReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.entity.QueryXhsTransferBalanceReq;
import com.semple.manager.common.entity.QueryXhsTransferBalanceResp;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.service.XhsTransferService;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.XhsTransRecordFeginService;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author zengzhewen
 * @date 2025/5/13 14:29
 * @description: 小红书交易-聚光
 */
@Service
@Slf4j
public class XhsSpotLightTransferServiceImpl implements XhsTransferService {

    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private XhsTransRecordFeginService xhsTransRecordFeginService;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private WxSaasService wxSaasService;

    @Override
    public JSONObject transfer(String amount, String fromWalletId, String toWalletId, String token, String xhsUserId, String uuid, Integer walletType) {

        Map<String, Object> fromWalletMap = new HashMap<>();
        fromWalletMap.put("virtual_seller_id", fromWalletId);
        fromWalletMap.put("wallet_type", walletType);

        Map<String, Object> toWalletMap = new HashMap<>();
        toWalletMap.put("virtual_seller_id", toWalletId);
        toWalletMap.put("wallet_type", walletType);

        //String uuid = UUidUtil.getUUid();
        Map<String, Object> body = new HashMap<>();
        //主账户id
        body.put("user_id", xhsUserId);
        body.put("from_wallet", fromWalletMap);
        body.put("to_wallet", toWalletMap);
        body.put("business_no", uuid);
        body.put("request_no", uuid);
        body.put("amount", amount);
        body.put("partTransfer", false);

        log.info("调用小红书转账入参：{}", JSONUtil.toJsonStr(body));

        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("access-token", token);

        try {
            String json = HttpClientUtils.doPost(baseConfig.xhsTransferUrl, JSONUtil.toJsonStr(body), header);

            JSONObject jsonObject = JSONUtil.parseObj(json);
            log.info("调用小红书转账返回：{}", JSONUtil.toJsonStr(jsonObject));

            if (!jsonObject.getBool("success")) {
                log.error("调用小红书发起转账（代理）返回失败 code:{},message:{},requestId:{}", jsonObject.getInt("code"), jsonObject.getStr("msg"), jsonObject.getStr("request_id"));
                JSONObject data = new JSONObject();
                data.set("failMsg", jsonObject.getStr("msg"));
                return data;
            }

            JSONObject data = jsonObject.getJSONObject("data");
            //log.info("调用小红书转账返回：{}", JSONUtil.toJsonStr(data));
            return data;
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用小红书发起转账异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public boolean verificationTransferStatus(JSONObject jsonObject, TransferTypeEnum typeEnum, org.json.JSONObject transferJson, String transferBizRequestNo,List<Map<String,String>> advList) {
        String transfer_no = jsonObject.getStr("transfer_no");
        String apply_amount = jsonObject.getStr("apply_amount");
        String actual_amount = jsonObject.getStr("actual_amount");
        if (new BigDecimal(apply_amount).compareTo(new BigDecimal(actual_amount)) == 0) {
            //transferSuccess(transferJson, transfer_no, transferBizRequestNo);
            return true;
        } else {
            log.info("小红书校验转账结果，申请转账金额：{}，实际转账金额：{}", apply_amount, actual_amount);
            transferFail(transferJson, transferBizRequestNo,advList);
            return false;
        }
    }

    /**
     * 转账成功
     * @param transferJson
     * @param transferSerial
     * @param transferBizRequestNo
     */
    public void transferSuccess(org.json.JSONObject transferJson, String transferSerial, String transferBizRequestNo) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String agentDomain = transferJson.optString("agentDomain");
        String customerReserveId = transferJson.getString("customerReserveId");
        String tranTime = DateUtil.formatDateTime(new Date());
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<CustBillReqVo> billList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            for (int i = 0; i < transferRecordList.length(); i++) {
                org.json.JSONObject transferRecord = transferRecordList.getJSONObject(i);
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
                org.json.JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");

                PayResultScreenshotVo vo = new PayResultScreenshotVo();
                vo.setTranTime(new Date());
                vo.setTranType(1);
                vo.setTranInAdvId(transferRecord.getString("tranInAdvId"));
                vo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                vo.setAmount(transferRecord.getBigDecimal("amount"));
                payResultScreenshotVoList.add(vo);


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
                bill.setTranNo(transferSerial);
                bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
                bill.setCustId(transferRecord.getString("custId"));
                bill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
                billList.add(bill);

                AddXhsTransRecordDetailReqVo addTransDetail = new AddXhsTransRecordDetailReqVo();
                addTransDetail.setCustId(transferDetailJson.getString("custId"));
                addTransDetail.setAcctTypeName(transferDetailJson.getString("acctTypeName"));
                addTransDetail.setAcctTypeId(transferDetailJson.getLong("acctTypeId"));
                addTransDetail.setAdvertiserId(transferDetailJson.getString("advertiserId"));
                addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
                addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
                addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
                addTransDetail.setAdvertiserName(transferDetailJson.getString("advertiserName"));
                //addTransDetail.setIndustryClassName(transferDetailJson.getString("industryClassName"));
                //addTransDetail.setIndustryClassId(transferDetailJson.getLong("industryClassId"));
                addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
                addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
                addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
                addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
                addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
                addTransDetail.setTranId(transferRecord.getString("id"));
                addTransDetail.setTransNo(transferSerial);
                //addTransDetail.setSystemTagName(transferDetailJson.getString("systemTagName"));
                //addTransDetail.setSystemTagId(transferDetailJson.getLong("systemTagId"));
                addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
                addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                addTransDetail.setTranTime(tranTime);
                addTransDetail.setWalletType(transferJson.getInt("walletType"));
                List<AddXhsTransRecordDetailReqVo> detailList = new ArrayList<>();
                detailList.add(addTransDetail);
                updateTransStatus.setXhsDetailList(detailList);

                updateList.add(updateTransStatus);
            }
            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateList.forEach(updateTransStatus -> {
                updateTransStatus.setTranVoucher(tranVoucher);
            });
            //成功更新交易记录，并更新备款
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateList);
            updateReqVo.setBillList(billList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);

            log.info("小红书充值成功更新状态入参：{}", JSONUtil.toJsonStr(updateReqVo));
            Result<UpdateTransSuccessRespVo> updateStatuResult = xhsTransRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                org.json.JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
                if (uploadJson!=null){
                    wxSaasService.sendImage(guid,roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"),
                            uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp,tranVoucher);
                }else{
                    log.info("微信cdn图片上传失败！");
                }

                //发送备款账户变更通知
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【资金账户余额变更】").append("\n");
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId,clientIp);
            } else {
                log.error("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            List<CustBillReqVo> billList = new ArrayList<>();
            for (int i = 0; i < transferRecordList.length(); i++) {
                org.json.JSONObject transferRecord = transferRecordList.getJSONObject(i);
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
                vo.setTranOutAdvId(transferRecord.getString("tranOutAdvId"));
                vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                vo.setAmount(transferRecord.getBigDecimal("amount"));
                payResultScreenshotVoList.add(vo);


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
                bill.setTranNo(transferSerial);
                bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
                bill.setCustId(transferRecord.getString("custId"));
                billList.add(bill);

                JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                List<AddXhsTransRecordDetailReqVo> detailList = new ArrayList<>();
                for (int j = 0; j < transferDetailArray.length(); j++) {
                    org.json.JSONObject detailJson = transferDetailArray.getJSONObject(j);
                    AddXhsTransRecordDetailReqVo addTransDetail = new AddXhsTransRecordDetailReqVo();
                    addTransDetail.setCustId(detailJson.getString("custId"));
                    addTransDetail.setAcctTypeName(detailJson.getString("acctTypeName"));
                    addTransDetail.setAcctTypeId(detailJson.getLong("acctTypeId"));
                    addTransDetail.setAdvertiserId(detailJson.getString("advertiserId"));
                    addTransDetail.setAgentName(detailJson.getString("agentName"));
                    addTransDetail.setAgentId(detailJson.getLong("agentId"));
                    addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
                    addTransDetail.setAdvertiserName(detailJson.getString("advertiserName"));
//                    addTransDetail.setIndustryClassName(detailJson.getString("industryClassName"));
//                    addTransDetail.setIndustryClassId(detailJson.getLong("industryClassId"));
                    addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
                    addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
                    addTransDetail.setTranId(detailJson.getString("tranId"));
                    addTransDetail.setTransNo(transferSerial);
                    addTransDetail.setTranOutId(detailJson.getString("tranOutId"));
//                    addTransDetail.setSystemTagName(detailJson.getString("systemTagName"));
//                    addTransDetail.setSystemTagId(detailJson.getLong("systemTagId"));
                    addTransDetail.setPlatformName(detailJson.getString("platformName"));
                    addTransDetail.setTranType(detailJson.getInt("tranType"));
                    addTransDetail.setTranTime(tranTime);
                    detailList.add(addTransDetail);
                }
                updateTransStatus.setXhsDetailList(detailList);
                updateList.add(updateTransStatus);
            }
            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateList.forEach(updatebean -> {
                updatebean.setTranVoucher(tranVoucher);
            });
            //更新备款+备款交易明细+交易记录 状态+交易明明记录
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateList);
            updateReqVo.setBillList(billList);
            log.info("小红书退款成功更新状态入参：{}", JSONUtil.toJsonStr(updateReqVo));
            Result<UpdateTransSuccessRespVo> updateStatuResult = xhsTransRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                org.json.JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
                if (uploadJson!=null){
                    wxSaasService.sendImage(guid,roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"),
                            uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp,tranVoucher);
                }else{
                    log.info("微信cdn图片上传失败！");
                }
                //发送备款账户变更通知
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【资金账户余额变更】").append("\n");
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId,clientIp);
            } else {
                log.error("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
        }
    }


    /**
     * 转账失败
     * @param transferJson
     * @param transferBizRequestNo
     */
    public void transferFail(org.json.JSONObject transferJson, String transferBizRequestNo,List<Map<String,String>> advList) {
        int tranType = transferJson.getInt("tranType");
        TransferTypeEnum typeEnum = TransferTypeEnum.getByType(tranType);
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String customerReserveId = transferJson.getString("customerReserveId");

        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.getLong("corporateId");
        String responsOpenUserId = transferJson.optString("responsOpenUserId");
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            XhsUpdateTransRecordFailStatusReqVo updateFailStatus = new XhsUpdateTransRecordFailStatusReqVo();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                org.json.JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
                org.json.JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setBizRequestNo(transferBizRequestNo);
            updateFailStatus.setCustomerReserveId(customerReserveId);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
            updateFailStatus.setReason("小红书转账单金额校验失败");
            updateFailStatus.setRebateAmount(totalRebateAmount);
            log.info("小红书充值失败更新状态入参：{}", JSONUtil.toJsonStr(updateFailStatus));
            Result<Integer> updateFailStatusResult = xhsTransRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendTextMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,null), roomConversationId,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "账户充值转账单金额校验失败", typeEnum);
        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            XhsUpdateTransRecordFailStatusReqVo updateFailStatus = new XhsUpdateTransRecordFailStatusReqVo();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                org.json.JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setBizRequestNo(transferBizRequestNo);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.REFUND.getType());
            updateFailStatus.setReason("小红书转账单金额校验失败");
            log.info("小红书退款失败更新状态入参：{}", JSONUtil.toJsonStr(updateFailStatus));
            Result<Integer> updateFailStatusResult = xhsTransRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendTextMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "账户退款转账单金额校验失败", typeEnum);
        }
    }

    @Override
    public void queryTransferDetail(String token, String transferBizRequestNo, org.json.JSONObject transferJson, int retryCount, TransferTypeEnum typeEnum,
                                    String xhsUserId, String virtualSellerId, String transfer_no,List<Map<String,String>> advList) {
        Map<String, Object> body = new HashMap<>();
        //主账户id
        body.put("user_id", xhsUserId);
        body.put("virtual_seller_id", virtualSellerId);
        body.put("request_no", transferBizRequestNo);
        log.info("调用小红书查询转账单入参：{}", JSONUtil.toJsonStr(body));

        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("access-token", token);

        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.getLong("corporateId");
        String responsOpenUserId = transferJson.optString("responsOpenUserId");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");

        try {
            String json = HttpClientUtils.doPost(baseConfig.xhsTransferQueryUrl, JSONUtil.toJsonStr(body), header);

            JSONObject resultJson = JSONUtil.parseObj(json);
            log.info("调用小红书查询转账单返回：{}", JSONUtil.toJsonStr(resultJson));

            if (!resultJson.getBool("success")) {
                log.error("调用小红书查询转账单返回失败 code:{},message:{},requestId:{}", resultJson.getInt("code"), resultJson.getStr("msg"), resultJson.getStr("request_id"));
                retryCount++;
                if (retryCount > 7) {

                    List<String> atList = new ArrayList<>();
                    atList.add(senderName);
                    //查询最大可转余额，字节返回失败发送飞书消息
                    wxSaasService.sendTextMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList,typeEnum.getName() + "失败，请联系销售处理！"), roomConversationId,clientIp);

                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账（代理）返回失败,code:" + resultJson.getInt("code") + ",message:" + resultJson.getStr("msg") + "", typeEnum);
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 转账结果，次数：{}", retryCount);
                queryTransferDetail(token, transferBizRequestNo, transferJson, retryCount, typeEnum, xhsUserId, virtualSellerId, transfer_no,advList);
            } else {
                JSONObject data = resultJson.getJSONObject("data");
                String status = data.getStr("status");
                switch (status) {
                    case "SUCCESS":
                        //转账成功
                        log.info("转账成功！");
                        transferSuccess(transferJson, transfer_no, transferBizRequestNo);
                        break;
                    case "FAIL":
                        //转账失败
                        log.info("转账失败！");
                        transferFail(transferJson, transferBizRequestNo,advList);
                        break;
                    case "PROCESSING":
                        //转账中
                        log.info("转账中！");
                        retryCount++;
                        if (retryCount > 20) {
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryTransferDetail(token, transferBizRequestNo, transferJson, retryCount, typeEnum, xhsUserId, virtualSellerId, transfer_no,advList);
                        break;
                    default:
                        log.info("查询转账获取到未知结果！");
                        break;
                }
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用小红书查询转账单详情异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }

    @Override
    public Result<List<QueryXhsTransferBalanceResp>> queryXhsTransferBalance(List<QueryXhsTransferBalanceReq> param) {

        List<QueryXhsTransferBalanceResp> retList = new ArrayList<>();
        QueryXhsTransferBalanceResp resp = null;

        for (QueryXhsTransferBalanceReq req : param) {
            Map<String, Object> body = new HashMap<>();
            //主账户id
            body.put("user_id", req.getVirtualSellerId());
            body.put("virtual_seller_id_list", req.getSubAdvertiserId());

            log.info("调用小红书账号余额查询入参：{}", JSONUtil.toJsonStr(body));

            Map<String, String> header = new HashMap<>();
            header.put("Content-Type", "application/json");
            header.put("access-token", req.getToken());

            try {
                String json = HttpClientUtils.doPost(baseConfig.xhsBalanceQueryUrl, JSONUtil.toJsonStr(body), header);

                JSONObject jsonObject = JSONUtil.parseObj(json);
                log.info("调用小红书账号余额查询返回：{}", JSONUtil.toJsonStr(jsonObject));

                if (!jsonObject.getBool("success")) {
                    log.error("调用小红书账号余额查询返回失败 code:{},message:{},requestId:{}", jsonObject.getInt("code"), jsonObject.getStr("msg"), jsonObject.getStr("request_id"));
                    return Result.error(jsonObject.getStr("msg"));
                }

                JSONObject data = jsonObject.getJSONObject("data");

                //分账户余额信息(多账户)
                cn.hutool.json.JSONArray wallet_balance_list = data.getJSONArray("wallet_balance_list");
                if (CollectionUtil.isEmpty(wallet_balance_list)) {
                    return Result.success(Collections.EMPTY_LIST);
                }

                JSONObject walletBalance = null;
                JSONObject balance = null;
                for (Object obj : wallet_balance_list) {
                    if (obj instanceof JSONObject) {
                        walletBalance = (JSONObject) obj;
                        resp = new QueryXhsTransferBalanceResp();
                        resp.setVsellerId(walletBalance.getStr("virtual_seller_id"));
                        resp.setCashAmount(BigDecimal.ZERO);
                        resp.setCompensationReturnAmount(BigDecimal.ZERO);

                        //分资金类型的余额明细
                        cn.hutool.json.JSONArray balance_list = walletBalance.getJSONArray("balance_list");
                        for (Object o : balance_list) {
                            balance = (JSONObject) o;
                            Integer wallet_type = balance.getInt("wallet_type");
                            BigDecimal amount = new BigDecimal(balance.getStr("available_balance"));
                            //0:现金  1：:授信  4:赔付返货
                            if (wallet_type == 0) {
                                resp.setCashAmount(amount);
                            } else if (wallet_type == 1) {
                                resp.setCreditGrantingAmount(amount);
                            } else if (wallet_type == 4) {
                                resp.setCompensationReturnAmount(amount);
                            }
                        }
                        retList.add(resp);
                    }
                }

            } catch (OutServiceException e) {
                throw e;
            } catch (Exception e) {
                log.error("调用小红书账号余额查询异常：{}", ExceptionUtils.getStackTrace(e));
            }
        }
        return Result.success(retList);
    }

    @Override
    public void queryTransferDetailByWallet(String token, String transferBizRequestNo, org.json.JSONObject transferJson, int retryCount, TransferTypeEnum typeEnum, String xhsUserId,
                                            String virtualSellerId, AddXhsTransRecordWalletDetailReqVo reqVo,List<Map<String,String>> advList) {
        Map<String, Object> body = new HashMap<>();
        //主账户id
        body.put("user_id", xhsUserId);
        body.put("virtual_seller_id", virtualSellerId);
        body.put("request_no", transferBizRequestNo);
        log.info("调用小红书查询转账单入参：{}", JSONUtil.toJsonStr(body));

        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("access-token", token);

        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.getLong("corporateId");
        String responsOpenUserId = transferJson.optString("responsOpenUserId");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");

        try {
            String json = HttpClientUtils.doPost(baseConfig.xhsTransferQueryUrl, JSONUtil.toJsonStr(body), header);

            JSONObject resultJson = JSONUtil.parseObj(json);
            log.info("调用小红书查询转账单返回：{}", JSONUtil.toJsonStr(resultJson));

            if (!resultJson.getBool("success")) {
                log.error("调用小红书查询转账单返回失败 code:{},message:{},requestId:{}", resultJson.getInt("code"), resultJson.getStr("msg"), resultJson.getStr("request_id"));
                retryCount++;
                if (retryCount > 7) {

                    List<String> atList = new ArrayList<>();
                    atList.add(senderName);
                    //查询最大可转余额，字节返回失败发送飞书消息
                    wxSaasService.sendTextMessage(guid, typeEnum.getName() + "失败，请联系销售处理！", roomConversationId,clientIp);

                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账（代理）返回失败,code:" + resultJson.getInt("code") + ",message:" + resultJson.getStr("msg") + "", typeEnum);
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 转账结果，次数：{}", retryCount);
                queryTransferDetailByWallet(token, transferBizRequestNo, transferJson, retryCount, typeEnum, xhsUserId, virtualSellerId, reqVo,advList);
            } else {
                JSONObject data = resultJson.getJSONObject("data");
                String status = data.getStr("status");
                switch (status) {
                    case "SUCCESS":
                        //转账成功
                        log.info("单资金账户转账成功！");
                        Result<Integer> successResult = xhsTransRecordFeginService.updateXhsTransRecordWalletStatus(reqVo.getId(), true);
                        if (successResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && ObjectUtil.equals(successResult.getData(), 1)) {
                            log.info("转账全部成功！");
                            transferSuccess(transferJson, reqVo.getTransNo(), transferBizRequestNo);
                        }
                        break;
                    case "FAIL":
                        //转账失败
                        log.info("单资金账户转账失败！");
                        Result<Integer> failResult = xhsTransRecordFeginService.updateXhsTransRecordWalletStatus(reqVo.getId(), false);
                        if (failResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && ObjectUtil.equals(failResult.getData(), 2)) {
                            log.info("转账全部失败！");
                            transferFail(transferJson, transferBizRequestNo,advList);
                        }
                        break;
                    case "PROCESSING":
                        //转账中
                        log.info("转账中！");
                        retryCount++;
                        if (retryCount > 20) {
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryTransferDetailByWallet(token, transferBizRequestNo, transferJson, retryCount, typeEnum, xhsUserId, virtualSellerId, reqVo,advList);
                        break;
                    default:
                        log.info("查询转账获取到未知结果！");
                        break;
                }
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用小红书查询转账单详情异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }
}
