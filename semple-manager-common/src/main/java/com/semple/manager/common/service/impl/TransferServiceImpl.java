package com.semple.manager.common.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddTransRecordCapitalReqVo;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusSuccessReqVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.service.TransferService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.FreemarkeTools;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.TransRecordFeginService;
import com.semple.manager.out.vo.resp.RpaCallbackReqVo;
import com.semple.manager.out.vo.resp.RpaTransferDetailReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class TransferServiceImpl implements TransferService {

    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private TransRecordFeginService transRecordFeginService;

    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private WxSaasService wxSaasService;
    @Override
    public void callback(RpaCallbackReqVo reqVo) {
        String id =    reqVo.getId();
        redisUtils.set(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id), "true");
        String msg = redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_RECHARGE_KEY, id));
        JSONObject transferJson = new JSONObject(msg);
        if(reqVo.getStatus().equals("error")){
            transferFail(transferJson, reqVo.getMessage());
        }else if (reqVo.getStatus().equals("success")){
            transferSuccess(transferJson,reqVo.getOrder_id(),null,reqVo.getTransfer_time(),reqVo.getTransfer_details());
        }else{
            log.error("交易失败，未知错误！");
        }
    }


    public void transferFail(JSONObject transferJson,String failReason) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String customerReserveId = transferJson.getString("customerReserveId");
        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.getLong("corporateId");
        String responsOpenUserId = transferJson.optString("responsOpenUserId");
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            UpdateTransRecordFailStatusReqVo updateFailStatus = new UpdateTransRecordFailStatusReqVo();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setCustomerReserveId(customerReserveId);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
            updateFailStatus.setReason(failReason);
            updateFailStatus.setRebateAmount(totalRebateAmount);
            Result<Integer> updateFailStatusResult = transRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {

                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendRoomAtMessage( guid,"充值失败，请联系销售处理！", roomConversationId,atList,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, failReason, TransferTypeEnum.RECHARGE);
        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            UpdateTransRecordFailStatusReqVo updateFailStatus = new UpdateTransRecordFailStatusReqVo();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.REFUND.getType());
            updateFailStatus.setReason(failReason);
            Result<Integer> updateFailStatusResult = transRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendRoomAtMessage( guid,"退款失败，请联系销售处理！", roomConversationId,atList,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, failReason, TransferTypeEnum.REFUND);
        } else if (tranType == TransferTypeEnum.TRANS.getType()) {
            BigDecimal totalTransferOutRebateAmount = transferJson.getBigDecimal("totalTransferOutRebateAmount");
            BigDecimal totalTransferInRebateAmount = transferJson.getBigDecimal("totalTransferInRebateAmount");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            UpdateTransRecordFailStatusReqVo updateFailStatus = new UpdateTransRecordFailStatusReqVo();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
            }
            updateFailStatus.setIds(ids);
            if (totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount) < 0) {
                updateFailStatus.setCustomerReserveId(customerReserveId);
                updateFailStatus.setRebateAmount(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
            }
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.TRANS.getType());
            updateFailStatus.setReason(failReason);
            Result<Integer> updateFailStatusResult = transRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendRoomAtMessage( guid,"转账失败，请联系销售处理！", roomConversationId,atList,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, failReason, TransferTypeEnum.TRANS);
        }
    }



    public void transferSuccess(JSONObject transferJson, String transferSerial, String transferBizRequestNo, String tranTime, RpaTransferDetailReqVo transfer_details) {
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
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            for (int i = 0; i < transferRecordList.length(); i++) {
                JSONObject transferRecord = transferRecordList.getJSONObject(i);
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

                AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                addTransDetail.setCustId(transferDetailJson.getString("custId"));
                addTransDetail.setAcctTypeName(transferDetailJson.getString("acctTypeName"));
                addTransDetail.setAcctTypeId(transferDetailJson.getLong("acctTypeId"));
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
                addTransDetail.setSystemTagName(transferDetailJson.getString("systemTagName"));
                addTransDetail.setSystemTagId(transferDetailJson.getLong("systemTagId"));
                addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
                addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                addTransDetail.setTranTime(tranTime);
                List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                detailList.add(addTransDetail);
                updateTransStatus.setDetailList(detailList);
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                if(StringUtils.isNotBlank(transfer_details.getCredit_brand())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_BRAND);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getCredit_general())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_general()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_GENERAL);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                    capitalList.add(capitalDetail);
                }else if(StringUtils.isNotBlank(transfer_details.getCredit_bidding())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_BIDDING);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_brand())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_brand()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_BRAND);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_bidding())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_BIDDING);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_general())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_general()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_GENERAL);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                    capitalList.add(capitalDetail);
                }
                updateTransStatus.setCapitalList(capitalList);
                updateList.add(updateTransStatus);
            }
            String  transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateList.forEach(updateTransStatus -> {
                updateTransStatus.setTranVoucher(tranVoucher);
            });
            //成功更新交易记录，并更新备款
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);
            Result<UpdateTransSuccessRespVo> updateStatuResult = transRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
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
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            for (int i = 0; i < transferRecordList.length(); i++) {
                JSONObject transferRecord = transferRecordList.getJSONObject(i);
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
                vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                vo.setAmount(transferRecord.getBigDecimal("amount"));
                payResultScreenshotVoList.add(vo);
                JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                for (int j = 0; j < transferDetailArray.length(); j++) {
                    JSONObject detailJson = transferDetailArray.getJSONObject(j);
                    AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                    addTransDetail.setCustId(detailJson.getString("custId"));
                    addTransDetail.setAcctTypeName(detailJson.getString("acctTypeName"));
                    addTransDetail.setAcctTypeId(detailJson.getLong("acctTypeId"));
                    addTransDetail.setAdvertiserId(detailJson.getLong("advertiserId"));
                    addTransDetail.setAgentName(detailJson.getString("agentName"));
                    addTransDetail.setAgentId(detailJson.getLong("agentId"));
                    addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
                    addTransDetail.setAdvertiserName(detailJson.getString("advertiserName"));
                    addTransDetail.setIndustryClassName(detailJson.getString("industryClassName"));
                    addTransDetail.setIndustryClassId(detailJson.getLong("industryClassId"));
                    addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
                    addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
                    addTransDetail.setTranId(detailJson.getString("tranId"));
                    addTransDetail.setTransNo(transferSerial);
                    addTransDetail.setTranOutId(detailJson.getString("tranOutId"));
                    addTransDetail.setSystemTagName(detailJson.getString("systemTagName"));
                    addTransDetail.setSystemTagId(detailJson.getLong("systemTagId"));
                    addTransDetail.setPlatformName(detailJson.getString("platformName"));
                    addTransDetail.setTranType(detailJson.getInt("tranType"));
                    addTransDetail.setTranTime(tranTime);
                    detailList.add(addTransDetail);
                }
                updateTransStatus.setDetailList(detailList);
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                if(StringUtils.isNotBlank(transfer_details.getCredit_brand())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_BRAND);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getCredit_general())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_general()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_GENERAL);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                    capitalList.add(capitalDetail);
                }else if(StringUtils.isNotBlank(transfer_details.getCredit_bidding())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_BIDDING);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_brand())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_brand()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_BRAND);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_bidding())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_BIDDING);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_general())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_general()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_GENERAL);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                    capitalList.add(capitalDetail);
                }
                updateTransStatus.setCapitalList(capitalList);
                updateList.add(updateTransStatus);
            }
            String transactionSeq  =  UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateList.forEach(updatebean -> {
                updatebean.setTranVoucher(tranVoucher);
            });
            //更新备款+备款交易明细+交易记录 状态+交易明明记录
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateList);
            Result<UpdateTransSuccessRespVo> updateStatuResult = transRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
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
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
        } else if (tranType == TransferTypeEnum.TRANS.getType()) {
            BigDecimal totalTransferOutRebateAmount = transferJson.getBigDecimal("totalTransferOutRebateAmount");
            BigDecimal totalTransferInRebateAmount = transferJson.getBigDecimal("totalTransferInRebateAmount");
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            for (int i = 0; i < transferRecordList.length(); i++) {
                JSONObject transferRecord = transferRecordList.getJSONObject(i);
                UpdateTransStatusSuccessReqVo updateTransStatus = new UpdateTransStatusSuccessReqVo();
                updateTransStatus.setId(transferRecord.getString("id"));
                updateTransStatus.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                updateTransStatus.setTransNo(transferSerial);
                updateTransStatus.setPayRebateAmount(transferRecord.getBigDecimal("payRebateAmount"));
                updateTransStatus.setTranTime(tranTime);
                updateTransStatus.setCollectRebateAmount(transferRecord.getBigDecimal("collectRebateAmount"));
                if (transferRecord.getBigDecimal("payRebateAmount").compareTo(transferRecord.getBigDecimal("collectRebateAmount")) >= 0) {
                    updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("amount"));
                    updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("payRebateAmount").subtract(transferRecord.getBigDecimal("collectRebateAmount")));
                } else {
                    updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("amount"));
                    updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("collectRebateAmount").subtract(transferRecord.getBigDecimal("payRebateAmount")).negate());
                }

                updateTransStatus.setTransType(TransferTypeEnum.TRANS.getType());
                updateTransStatus.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                //生成截图
                PayResultScreenshotVo vo = new PayResultScreenshotVo();
                vo.setTranTime(new Date());
                vo.setTranType(3);
                vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                vo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                vo.setAmount(transferRecord.getBigDecimal("amount"));
                payResultScreenshotVoList.add(vo);
                JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                for (int j = 0; j < transferDetailArray.length(); j++) {
                    JSONObject detailJson = transferDetailArray.getJSONObject(j);
                    AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                    addTransDetail.setCustId(detailJson.getString("custId"));
                    addTransDetail.setAcctTypeName(detailJson.getString("acctTypeName"));
                    addTransDetail.setAcctTypeId(detailJson.getLong("acctTypeId"));
                    addTransDetail.setAdvertiserId(detailJson.getLong("advertiserId"));
                    addTransDetail.setAgentName(detailJson.getString("agentName"));
                    addTransDetail.setAgentId(detailJson.getLong("agentId"));
                    addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
                    addTransDetail.setAdvertiserName(detailJson.getString("advertiserName"));
                    addTransDetail.setIndustryClassName(detailJson.getString("industryClassName"));
                    addTransDetail.setIndustryClassId(detailJson.getLong("industryClassId"));
                    addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
                    addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
                    addTransDetail.setTranId(detailJson.getString("tranId"));
                    addTransDetail.setTransNo(transferSerial);
                    addTransDetail.setTranOutId(detailJson.optString("tranOutId"));
                    addTransDetail.setSystemTagName(detailJson.getString("systemTagName"));
                    addTransDetail.setSystemTagId(detailJson.getLong("systemTagId"));
                    addTransDetail.setPlatformName(detailJson.getString("platformName"));
                    addTransDetail.setTranType(detailJson.getInt("tranType"));
                    addTransDetail.setTranTime(tranTime);
                    detailList.add(addTransDetail);
                }
                updateTransStatus.setDetailList(detailList);
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                if(StringUtils.isNotBlank(transfer_details.getCredit_brand())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_BRAND);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getCredit_general())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_general()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_GENERAL);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                    capitalList.add(capitalDetail);
                }else if(StringUtils.isNotBlank(transfer_details.getCredit_bidding())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getCredit_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_CREDIT_BIDDING);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_brand())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_brand()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_BRAND);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_bidding())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_bidding()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_BIDDING);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                    capitalList.add(capitalDetail);
                }else if (StringUtils.isNotBlank(transfer_details.getPrepay_general())){
                    AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                    capitalDetail.setTranId(transferRecord.getString("id"));
                    capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                    capitalDetail.setAmount(new BigDecimal(transfer_details.getPrepay_general()));
                    capitalDetail.setTranCapitalType(BaseConstant.TRANSFER_PREPAY_GENERAL);
                    capitalDetail.setTranTime(tranTime);
                    capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                    capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                    capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                    capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                    capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                    capitalList.add(capitalDetail);
                }
                updateTransStatus.setCapitalList(capitalList);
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
            if (totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount) < 0) {
                updateReqVo.setCustomerReserveId(customerReserveId);
                updateReqVo.setTotalRebateAmount(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
            }
            Result<UpdateTransSuccessRespVo> updateStatuResult = transRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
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
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
        }
    }
}
