package com.semple.manager.common.service.impl;

import com.semple.common.core.constants.enums.BillType;
import com.semple.common.core.constants.enums.CapitalType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.entity.PayeeTransferAmoutDetail;
import com.semple.manager.common.entity.QueryCanTransferResultBean;
import com.semple.manager.common.entity.RemitterCapitalDetail;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.FreemarkeTools;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.PlatformTransferFeginService;
import com.semple.manager.feign.base.TransRecordFeginService;
import com.semple.manager.feign.base.TransferTotalFeginService;
import com.semple.manager.out.vo.resp.PayeeTransferAmoutDetailRespVo;
import com.semple.manager.out.vo.resp.QueryCanTransferResultRespVo;
import com.semple.manager.out.vo.resp.RemitterCapitalDetailRespVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import com.semple.manager.utils.util.ThreadPoolUtil;
import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @ClassName OceanAdTransferServiceImpl
 * @Description 巨量广告交易流水管理接口
 * @Author aofaming
 * @Date 2024/5/13 11:37
 * @Version 1.0
 */
@Service
@Slf4j
public class OceanTransferServiceImpl implements OceanTransferService {


    @Autowired
    private BaseConfig baseConfig;


    @Autowired
    private TransRecordFeginService transRecordFeginService;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private WxSaasService wxSaasService;


    @Override
    public List<QueryCanTransferResultBean> queryCanTransferBlance(String accessToken, Long agentId, Long accountId, List<Long> targetAccountIdList, String transferDirection, int retryCount, String groupName, String custName, Long corporateId, String responsOpenUserId, TransferTypeEnum typeEnum, String roomConversationId, String guid, List<String> atList, String clientIp) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            String url = baseConfig.oceanAdQueryCanTransferBalanceUrl + "?biz_request_no=" + UUidUtil.getUUid() + "&agent_id=" + agentId + "&account_id="
                    + accountId + "&target_account_id_list=" + JsonUtils.toJson(targetAccountIdList) + "&transfer_direction=" + transferDirection;
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                List<QueryCanTransferResultBean> canTransferMap = new ArrayList<QueryCanTransferResultBean>();
                JSONArray canTransferList = dataJson.getJSONArray("can_transfer_detail_list");
                for (int i = 0; i < canTransferList.length(); i++) {
                    QueryCanTransferResultBean queryCanTransferResultBean = new QueryCanTransferResultBean();
                    RemitterCapitalDetail remitterCapitalDetail = new RemitterCapitalDetail();
                    Long remitterAccountId = canTransferList.getJSONObject(i).getLong("remitter_account_id");
                    remitterCapitalDetail.setRemitterId(remitterAccountId);
                    //减款方
                    JSONArray capitalList = canTransferList.getJSONObject(i).getJSONArray("capital_detail_list");
                    //加款方
                    JSONArray payeeTransferAccountList = canTransferList.getJSONObject(i).getJSONArray("payee_transfer_amount_detail_list");
                    BigDecimal transferOutAmountLimit = new BigDecimal(0);
                    for (int j = 0; j < capitalList.length(); j++) {
                        String capital_type = capitalList.getJSONObject(j).getString("capital_type");
                        Long transfer_balance = capitalList.getJSONObject(j).getLong("transfer_balance");
                        if (capital_type.equals(BaseConstant.TRANSFER_PREPAY_BIDDING)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setPrepayBidding(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_PREPAY_GENERAL)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setPrepayGeneral(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_CREDIT_GENERAL)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setCreditGeneral(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_CREDIT_BIDDING)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setCreditBidding(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_CREDIT_BRAND)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setCreditBrand(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_PREPAY_BRAND)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setPrepayBrand(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        }
                    }
                    remitterCapitalDetail.setTotalAmountLimit(transferOutAmountLimit);
                    queryCanTransferResultBean.setRemitterCapitalDetail(remitterCapitalDetail);
                    List<PayeeTransferAmoutDetail> payeeTransferAmountDetailList = new ArrayList<PayeeTransferAmoutDetail>();
                    for (int k = 0; k < payeeTransferAccountList.length(); k++) {
                        JSONObject payeeTransferAccountJson = payeeTransferAccountList.getJSONObject(k);
                        Long payeeAccountId = payeeTransferAccountJson.getLong("payee_account_id");
                        PayeeTransferAmoutDetail payeeTransferAmoutDetail = new PayeeTransferAmoutDetail();
                        payeeTransferAmoutDetail.setPayeeId(payeeAccountId);
                        JSONArray capitalJsonArray = payeeTransferAccountJson.getJSONArray("capital_detail_list");
                        BigDecimal transferInAmountLimit = new BigDecimal(0);
                        for (int n = 0; n < capitalJsonArray.length(); n++) {
                            String capitalType = capitalJsonArray.getJSONObject(n).getString("capital_type");
                            Long transferBalance = capitalJsonArray.getJSONObject(n).getLong("transfer_balance");
                            if (capitalType.equals(BaseConstant.TRANSFER_PREPAY_BIDDING)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setPrepayBidding(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_PREPAY_GENERAL)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setPrepayGeneral(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_CREDIT_GENERAL)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setCreditGeneral(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_CREDIT_BIDDING)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setCreditBidding(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_CREDIT_BRAND)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setCreditBrand(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_PREPAY_BRAND)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setPrepayBrand(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            }
                        }
                        payeeTransferAmoutDetail.setTotalAmountLimit(transferInAmountLimit);
                        payeeTransferAmountDetailList.add(payeeTransferAmoutDetail);
                    }
                    queryCanTransferResultBean.setPayeeTransferAmountDetailList(payeeTransferAmountDetailList);
                    canTransferMap.add(queryCanTransferResultBean);
                }
                return canTransferMap;
            } else {
                log.error("用户:{}，调用巨量广告 获取最大可转余额 返回失败 code:{},message:{}", code, message);
                retryCount++;
                if (retryCount > 5) {
                    //查询最大可转余额，字节返回失败发送飞书消息
                    wxSaasService.sendRoomAtMessage(guid,typeEnum.getName() + "失败，请联系销售处理！", roomConversationId, atList,clientIp);
                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节查询最大可转余额失败,code:" + code + ",message:" + message + "", typeEnum);
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 查询最大可转金额结果，次数：{}", retryCount);
                return queryCanTransferBlance(accessToken, agentId, accountId, targetAccountIdList, transferDirection, retryCount, groupName, custName, corporateId, responsOpenUserId, typeEnum, roomConversationId, guid, atList, clientIp);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告 查询最大可转金额结果 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public List<QueryCanTransferResultRespVo> queryCanTransferBlance(String acctTypeClassName,String authOwner,Long agentId, Long accountId, List<Long> targetAccountIdList, String transferDirection, int retryCount) {
        String accessTokenKey =null;
        switch (acctTypeClassName) {
            case "巨量广告":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                break;
            case "信息流":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                break;
            case "本地推":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                break;
            case "巨量千川":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY,agentId,authOwner);
                break;
            case "巨量星图":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,authOwner);
                break;
            default:
                log.info("账户分类：{} 不支持充值", acctTypeClassName);
                break;
        }
        if (!redisUtils.exists(accessTokenKey)){
            log.error("查询可退余额失败，accessToken不存在，key:{}", accessTokenKey);
            return  null;
        }
        //获取accessToken
        String accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            String url = baseConfig.oceanAdQueryCanTransferBalanceUrl + "?biz_request_no=" + UUidUtil.getUUid() + "&agent_id=" + accountId + "&account_id="
                    + accountId + "&target_account_id_list=" + JsonUtils.toJson(targetAccountIdList) + "&transfer_direction=" + transferDirection;
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                List<QueryCanTransferResultRespVo> canTransferMap = new ArrayList<QueryCanTransferResultRespVo>();
                JSONArray canTransferList = dataJson.getJSONArray("can_transfer_detail_list");
                for (int i = 0; i < canTransferList.length(); i++) {
                    QueryCanTransferResultRespVo queryCanTransferResultBean = new QueryCanTransferResultRespVo();
                    RemitterCapitalDetailRespVo remitterCapitalDetail = new RemitterCapitalDetailRespVo();
                    Long remitterAccountId = canTransferList.getJSONObject(i).getLong("remitter_account_id");
                    remitterCapitalDetail.setRemitterId(remitterAccountId);
                    //减款方
                    JSONArray capitalList = canTransferList.getJSONObject(i).getJSONArray("capital_detail_list");
                    //加款方
                    JSONArray payeeTransferAccountList = canTransferList.getJSONObject(i).getJSONArray("payee_transfer_amount_detail_list");
                    BigDecimal transferOutAmountLimit = new BigDecimal(0);
                    for (int j = 0; j < capitalList.length(); j++) {
                        String capital_type = capitalList.getJSONObject(j).getString("capital_type");
                        Long transfer_balance = capitalList.getJSONObject(j).getLong("transfer_balance");
                        if (capital_type.equals(BaseConstant.TRANSFER_PREPAY_BIDDING)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setPrepayBidding(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_PREPAY_GENERAL)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setPrepayGeneral(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_CREDIT_GENERAL)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setCreditGeneral(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_CREDIT_BIDDING)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setCreditBidding(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_CREDIT_BRAND)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setCreditBrand(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        } else if (capital_type.equals(BaseConstant.TRANSFER_PREPAY_BRAND)) {
                            transferOutAmountLimit = transferOutAmountLimit.add(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                            remitterCapitalDetail.setPrepayBrand(new BigDecimal(transfer_balance).divide(new BigDecimal(100)));
                        }
                    }
                    remitterCapitalDetail.setTotalAmountLimit(transferOutAmountLimit);
                    queryCanTransferResultBean.setRemitterCapitalDetail(remitterCapitalDetail);
                    List<PayeeTransferAmoutDetailRespVo> payeeTransferAmountDetailList = new ArrayList<PayeeTransferAmoutDetailRespVo>();
                    for (int k = 0; k < payeeTransferAccountList.length(); k++) {
                        JSONObject payeeTransferAccountJson = payeeTransferAccountList.getJSONObject(k);
                        Long payeeAccountId = payeeTransferAccountJson.getLong("payee_account_id");
                        PayeeTransferAmoutDetailRespVo payeeTransferAmoutDetail = new PayeeTransferAmoutDetailRespVo();
                        payeeTransferAmoutDetail.setPayeeId(payeeAccountId);
                        JSONArray capitalJsonArray = payeeTransferAccountJson.getJSONArray("capital_detail_list");
                        BigDecimal transferInAmountLimit = new BigDecimal(0);
                        for (int n = 0; n < capitalJsonArray.length(); n++) {
                            String capitalType = capitalJsonArray.getJSONObject(n).getString("capital_type");
                            Long transferBalance = capitalJsonArray.getJSONObject(n).getLong("transfer_balance");
                            if (capitalType.equals(BaseConstant.TRANSFER_PREPAY_BIDDING)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setPrepayBidding(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_PREPAY_GENERAL)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setPrepayGeneral(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_CREDIT_GENERAL)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setCreditGeneral(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_CREDIT_BIDDING)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setCreditBidding(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_CREDIT_BRAND)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setCreditBrand(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            } else if (capitalType.equals(BaseConstant.TRANSFER_PREPAY_BRAND)) {
                                transferInAmountLimit = transferInAmountLimit.add(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                                payeeTransferAmoutDetail.setPrepayBrand(new BigDecimal(transferBalance).divide(new BigDecimal(100)));
                            }
                        }
                        payeeTransferAmoutDetail.setTotalAmountLimit(transferInAmountLimit);
                        payeeTransferAmountDetailList.add(payeeTransferAmoutDetail);
                    }
                    queryCanTransferResultBean.setPayeeTransferAmountDetailList(payeeTransferAmountDetailList);
                    canTransferMap.add(queryCanTransferResultBean);
                }
                return canTransferMap;
            } else {
                log.error("用户:{}，调用巨量广告 获取最大可转余额 返回失败 code:{},message:{}", code, message);
                retryCount++;
                if (retryCount > 5) {
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 查询最大可转金额结果，次数：{}", retryCount);
                return queryCanTransferBlance(acctTypeClassName,authOwner, agentId, accountId, targetAccountIdList, transferDirection, retryCount);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告 查询最大可转金额结果 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public String createTransfer(String accessToken, String bizRequestNo, Long agentId, Long accountId, List<Map<String, Object>> targetAccountList, String transferDirection, String groupName, String custName, Long corporateId, String responsOpenUserId, TransferTypeEnum typeEnum, String roomConversationId, String guid, List<String> atList, String clientIp,String optType) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("biz_request_no", bizRequestNo);
        data.put("agent_id", agentId);
        data.put("account_id", accountId);
        data.put("target_account_detail_list", targetAccountList);
        data.put("transfer_direction", transferDirection);
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanAdCreateTransferUrl, d, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                String transferSerial = dataJson.getString("transfer_serial");
                return transferSerial;
            } else {
                log.error("用户:{}，调用巨量广告发起转账（代理）返回失败 code:{},message:{},requestId:{}", code, message);
                if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                    wxSaasService.sendRoomAtMessage(guid, typeEnum.getName() + "失败，请联系销售处理！", roomConversationId, atList, clientIp);
                    //查询最大可转余额，字节返回失败发送飞书消息
                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账（代理）返回失败,code:" + code + ",message:" + message + "", typeEnum);
                }
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告发起转账（代理） 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public void queryTransferDetail(String accessToken, Long agentId, String transferBizRequestNo, String transferSerial, JSONObject transferJson,
                                    String domainName, int retryCount, TransferTypeEnum typeEnum,String optType,List<Long> accountIds) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            String groupName = transferJson.optString("groupName");
            String custName = transferJson.optString("custName");
            Long corporateId = transferJson.optLong("corporateId");
            String responsOpenUserId = transferJson.optString("responsOpenUserId");
            String guid = transferJson.optString("guid");
            String clientIp = transferJson.optString("ip");
            String roomConversationId = transferJson.optString("roomConversationId");
            String senderName = transferJson.optString("senderName");
            String uuid = UUidUtil.getUUid();
            String url = baseConfig.oceanAdQueryTransferDetailUrl + "?biz_request_no=" + uuid + "&agent_id=" + agentId + "&transfer_biz_request_no="
                    + transferBizRequestNo + "&transfer_serial=" + transferSerial;
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                String transfer_status = dataJson.getString("transfer_status");
                switch (transfer_status) {
                    case "TRANSFER_SUCCESS":
                        //转账成功
                        log.info("转账成功！");
                        transferSuccess(transferJson, transferSerial, dataJson, transferBizRequestNo,optType);
                        break;
                    case "TRANSFER_FAILED":
                        //转账失败
                        log.info("转账失败！");
                        transferFail(transferJson, typeEnum, dataJson, transferBizRequestNo,optType,accountIds);
                        break;
                    case "TRANSFER_PART":
                        //转账部分成功
                        log.info("转账部分成功！");
                        transferPart(transferJson, transferSerial, dataJson, typeEnum, transferBizRequestNo,optType);
                        break;
                    case "TRANSFER_ING":
                        //转账中
                        log.info("转账中！");
                        retryCount++;
                        if (retryCount > 60) {
                            ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
                            final int retryC = retryCount;
                            executor.submit(() -> {
                                queryTransferDetailRetry(accessToken,agentId,transferBizRequestNo,transferSerial,transferJson,domainName,retryC,typeEnum,optType,accountIds);
                            });
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryTransferDetail(accessToken, agentId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum,optType,accountIds);
                        break;
                    case "NO_TRANSFER":
                        //未转账
                        log.info("未转账！");
                        retryCount++;
                        if (retryCount > 60) {
                            ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
                            final int retryC = retryCount;
                            executor.submit(() -> {
                                queryTransferDetailRetry(accessToken,agentId,transferBizRequestNo,transferSerial,transferJson,domainName,retryC,typeEnum,optType,accountIds);
                            });
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryTransferDetail(accessToken, agentId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum,optType,accountIds);
                        break;
                    default:
                        log.info("查询转账获取到未知结果！");
                        break;
                }


            } else {
                log.error("用户:{}，巨量广告 查询转账单信息（代理） 返回失败 code:{},message:{}", code, message);
                retryCount++;
                if (retryCount > 7) {
                    if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                        List<String> atList = new ArrayList<>();
                        atList.add(senderName);
                        //查询最大可转余额，字节返回失败发送飞书消息
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, typeEnum.getName() + "失败，请联系销售处理！"), roomConversationId, atList, clientIp);

                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账（代理）返回失败,code:" + code + ",message:" + message + "", typeEnum);
                    }
                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 转账结果，次数：{}", retryCount);
                queryTransferDetail(accessToken, agentId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum,optType,accountIds);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告 查询转账单信息（代理） 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public void queryTransferDetailRetry(String accessToken, Long agentId, String transferBizRequestNo, String transferSerial, JSONObject transferJson, String domainName, int retryCount, TransferTypeEnum typeEnum,
                                         String optType,List<Long> accountIds) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            log.info("查询转账单重试：{}",JsonUtils.toJson(transferJson));
            String groupName = transferJson.optString("groupName");
            String custName = transferJson.optString("custName");
            Long corporateId = transferJson.optLong("corporateId");
            String responsOpenUserId = transferJson.optString("responsOpenUserId");
            String guid = transferJson.optString("guid");
            String clientIp = transferJson.optString("ip");
            String roomConversationId = transferJson.optString("roomConversationId");
            String senderName = transferJson.optString("senderName");

            String uuid = UUidUtil.getUUid();
            String url = baseConfig.oceanAdQueryTransferDetailUrl + "?biz_request_no=" + uuid + "&agent_id=" + agentId + "&transfer_biz_request_no="
                    + transferBizRequestNo + "&transfer_serial=" + transferSerial;
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                String transfer_status = dataJson.getString("transfer_status");
                switch (transfer_status) {
                    case "TRANSFER_SUCCESS":
                        //转账成功
                        log.info("转账成功！");
                        transferSuccess(transferJson, transferSerial, dataJson, transferBizRequestNo,optType);
                        break;
                    case "TRANSFER_FAILED":
                        //转账失败
                        log.info("转账失败！");
                        transferFail(transferJson, typeEnum, dataJson, transferBizRequestNo,optType,accountIds);
                        break;
                    case "TRANSFER_PART":
                        //转账部分成功
                        log.info("转账部分成功！");
                        transferPart(transferJson, transferSerial, dataJson, typeEnum, transferBizRequestNo,optType);
                        break;
                    case "TRANSFER_ING":
                        //转账中
                        log.info("转账中！");
                        retryCount++;
                        try {
                            Thread.sleep(10000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryTransferDetailRetry(accessToken, agentId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum,optType,accountIds);
                        break;
                    case "NO_TRANSFER":
                        //未转账
                        log.info("未转账！");
                        retryCount++;
                        try {
                            Thread.sleep(10000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryTransferDetailRetry(accessToken, agentId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum,optType,accountIds);
                        break;
                    default:
                        log.info("查询转账获取到未知结果！");
                        break;
                }


            } else {
                log.error("用户:{}，巨量广告 查询转账单信息（代理） 返回失败 code:{},message:{}", code, message);
                retryCount++;
                if (retryCount > 7) {
                    if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                        List<String> atList = new ArrayList<>();
                        atList.add(senderName);
                        //查询最大可转余额，字节返回失败发送飞书消息
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, typeEnum.getName() + "失败，请联系销售处理！"), roomConversationId, atList, clientIp);

                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账（代理）返回失败,code:" + code + ",message:" + message + "", typeEnum);
                    }
                    return;
                }
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 转账结果，次数：{}", retryCount);
                queryTransferDetail(accessToken, agentId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum,optType,accountIds);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告 查询转账单信息（代理） 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    public void transferSuccess(JSONObject transferJson, String transferSerial, JSONObject dataJson, String transferBizRequestNo,String optType) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.optString("guid");
        String clientIp = transferJson.optString("ip");
        String roomConversationId = transferJson.optString("roomConversationId");
        String senderName = transferJson.optString("senderName");
        String agentDomain = transferJson.optString("agentDomain");
        String customerReserveId = transferJson.optString("customerReserveId");
        String tranTime = dataJson.optString("transfer_finish_time");
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<CustBillReqVo> billList = new ArrayList<>();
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
                addTransDetail.setTransNo(transferSerial);
                addTransDetail.setSystemTagName(transferDetailJson.optString("systemTagName"));
                addTransDetail.setSystemTagId(transferDetailJson.optLong("systemTagId"));
                addTransDetail.setPlatformName(transferDetailJson.optString("platformName"));
                addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                addTransDetail.setTranTime(tranTime);
                List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                detailList.add(addTransDetail);
                updateTransStatus.setDetailList(detailList);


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
                bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                billList.add(bill);
                JSONArray transfeTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transfeTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transfeTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferDetailJson.getLong("advertiserId")) {
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateTransStatus.setCapitalList(capitalList);
                    }
                }
                updateList.add(updateTransStatus);
            }
            String transactionSeq =UUidUtil.getUUid();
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
            updateReqVo.setBillList(billList);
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
            List<CustBillReqVo> billList = new ArrayList<>();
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
                    addTransDetail.setCustId(detailJson.optString("custId"));
                    addTransDetail.setAcctTypeName(detailJson.optString("acctTypeName",""));
                    addTransDetail.setAcctTypeId(detailJson.optLong("acctTypeId"));
                    addTransDetail.setAdvertiserId(detailJson.optLong("advertiserId"));
                    addTransDetail.setAgentName(detailJson.optString("agentName"));
                    addTransDetail.setAgentId(detailJson.optLong("agentId"));
                    addTransDetail.setCustomerReserveId(detailJson.optString("customerReserveId"));
                    addTransDetail.setAdvertiserName(detailJson.optString("advertiserName"));
                    addTransDetail.setIndustryClassName(detailJson.optString("industryClassName"));
                    addTransDetail.setIndustryClassId(detailJson.optLong("industryClassId"));
                    addTransDetail.setCustomerReserveName(detailJson.optString("customerReserveName"));
                    addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(detailJson.optString("rebateTypeName"));
                    addTransDetail.setTranId(detailJson.optString("tranId"));
                    addTransDetail.setTransNo(transferSerial);
                    addTransDetail.setTranOutId(detailJson.optString("tranOutId"));
                    addTransDetail.setSystemTagName(detailJson.optString("systemTagName"));
                    addTransDetail.setSystemTagId(detailJson.optLong("systemTagId"));
                    addTransDetail.setPlatformName(detailJson.optString("platformName"));
                    addTransDetail.setTranType(detailJson.getInt("tranType"));
                    addTransDetail.setTranTime(tranTime);
                    detailList.add(addTransDetail);
                }
                updateTransStatus.setDetailList(detailList);


                CustBillReqVo bill = new CustBillReqVo();
                bill.setTranContent(BillType.REFUND_RESERVE.getDesc());
                bill.setTranCode(BillType.REFUND_RESERVE.getCode());
                bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                bill.setTranOutName(transferRecord.getString("tranOutAdvName"));
                bill.setReserveFundId(transferRecord.getString("customerReserveId"));
                bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                bill.setTranInId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                bill.setTranInName(transferRecord.getString("tranInAdvName"));
                bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
                bill.setTranId(transferRecord.getString("id"));
                bill.setTranNo(transferSerial);
                bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
                bill.setCustId(transferRecord.getString("custId"));
                bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                billList.add(bill);
                JSONArray transferTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transferTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranOutAdvId")) {
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateTransStatus.setCapitalList(capitalList);
                    }
                }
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
            Result<UpdateTransSuccessRespVo> updateStatuResult = transRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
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
                }
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
        } else if (tranType == TransferTypeEnum.TRANS.getType()) {
            BigDecimal totalTransferOutRebateAmount = transferJson.getBigDecimal("totalTransferOutRebateAmount");
            BigDecimal totalTransferInRebateAmount = transferJson.getBigDecimal("totalTransferInRebateAmount");
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<CustBillReqVo> billList = new ArrayList<>();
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

                CustBillReqVo bill = new CustBillReqVo();
                if (transferRecord.getBigDecimal("payRebateAmount").compareTo(transferRecord.getBigDecimal("collectRebateAmount")) >= 0) {
                    updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("amount"));
                    updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("payRebateAmount").subtract(transferRecord.getBigDecimal("collectRebateAmount")));
                    bill.setTranContent(BillType.TRANS_RESERVE.getDesc());
                    bill.setTranCode(BillType.TRANS_RESERVE.getCode());
                    bill.setTruthAmount(transferRecord.getBigDecimal("payRebateAmount").subtract(transferRecord.getBigDecimal("collectRebateAmount")));
                } else {
                    updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("amount"));
                    updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("collectRebateAmount").subtract(transferRecord.getBigDecimal("payRebateAmount")).negate());
                    bill.setTranContent(BillType.TRANS_SUPPLY.getDesc());
                    bill.setTranCode(BillType.TRANS_SUPPLY.getCode());
                    bill.setTruthAmount(transferRecord.getBigDecimal("collectRebateAmount").subtract(transferRecord.getBigDecimal("payRebateAmount")).negate());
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
                    addTransDetail.setTransNo(transferSerial);
                    addTransDetail.setTranOutId(detailJson.optString("tranOutId"));
                    addTransDetail.setSystemTagName(detailJson.optString("systemTagName"));
                    addTransDetail.setSystemTagId(detailJson.optLong("systemTagId"));
                    addTransDetail.setPlatformName(detailJson.optString("platformName"));
                    addTransDetail.setTranType(detailJson.getInt("tranType"));
                    addTransDetail.setTranTime(tranTime);
                    detailList.add(addTransDetail);
                }
                updateTransStatus.setDetailList(detailList);

                bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                bill.setTranOutName(transferRecord.getString("tranOutAdvName"));
                bill.setReserveFundId(transferRecord.optString("customerReserveId"));
                bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                bill.setTranInId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                bill.setTranInName(transferRecord.getString("tranInAdvName"));
                bill.setTranId(transferRecord.getString("id"));
                bill.setTranNo(transferSerial);
                bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
                bill.setCustId(transferRecord.getString("custId"));
                bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                billList.add(bill);
                JSONArray transferTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transferTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranInAdvId")) {
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateTransStatus.setCapitalList(capitalList);
                    }
                }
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


    public void transferFail(JSONObject transferJson, TransferTypeEnum typeEnum, JSONObject dataJson, String transferBizRequestNo,String optType,List<Long> accountIds) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.optString("guid");
        String clientIp = transferJson.optString("ip");
        String roomConversationId = transferJson.optString("roomConversationId");
        String senderName = transferJson.optString("senderName");
        String customerReserveId = transferJson.optString("customerReserveId");

        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.optLong("corporateId");
        String responsOpenUserId = transferJson.optString("responsOpenUserId");
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            UpdateTransRecordFailStatusReqVo updateFailStatus = new UpdateTransRecordFailStatusReqVo();
            StringBuilder failReason = new StringBuilder();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
                JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
                JSONArray transferTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transferTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferDetailJson.getLong("advertiserId")) {
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        failReason.append("充值账户：").append(transferTargetRecord.getLong("target_account_id")).append(",");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            failReason.append("资金类型：").append(CapitalType.getNameByCode(capitalRecord.getString("capital_type"))).append(",");
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            failReason.append("失败原因：").append(capitalRecord.getString("fail_reason")).append(",");
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalList.add(capitalDetail);
                        }
                        String failStr = failReason.toString();
                        failReason.deleteCharAt(failStr.lastIndexOf(","));
                        failReason.append(";");
                        updateFailStatus.setCapitalList(capitalList);
                    }
                }
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setBizRequestNo(transferBizRequestNo);
            updateFailStatus.setCustomerReserveId(customerReserveId);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
            updateFailStatus.setReason("巨量查询转账单返回失败");
            updateFailStatus.setRebateAmount(totalRebateAmount);
            Result<Integer> updateFailStatusResult = transRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {

                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendTextMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds,null), roomConversationId,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "账户充值字节返回失败,原因："+ failReason, typeEnum);
        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            UpdateTransRecordFailStatusReqVo updateFailStatus = new UpdateTransRecordFailStatusReqVo();
            StringBuilder failReason = new StringBuilder();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
                JSONArray transferTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transferTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranOutAdvId")) {
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        failReason.append("退款账户：").append(transferTargetRecord.getLong("target_account_id")).append(",");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            failReason.append("资金类型：").append(CapitalType.getNameByCode(capitalRecord.getString("capital_type"))).append(",");
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            failReason.append("失败原因：").append(capitalRecord.getString("fail_reason")).append(",");
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalList.add(capitalDetail);
                        }
                        String failStr = failReason.toString();
                        failReason.deleteCharAt(failStr.lastIndexOf(","));
                        failReason.append(";");
                        updateFailStatus.setCapitalList(capitalList);
                    }
                }
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setBizRequestNo(transferBizRequestNo);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.REFUND.getType());
            updateFailStatus.setReason("巨量查询转账单返回失败");
            Result<Integer> updateFailStatusResult = transRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                wxSaasService.sendTextMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, clientIp);
                //  发送飞书消息
                feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "账户退款字节返回失败,原因：" + failReason, typeEnum);
            }
        } else if (tranType == TransferTypeEnum.TRANS.getType()) {
            BigDecimal totalTransferOutRebateAmount = transferJson.getBigDecimal("totalTransferOutRebateAmount");
            BigDecimal totalTransferInRebateAmount = transferJson.getBigDecimal("totalTransferInRebateAmount");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            StringBuilder failReason = new StringBuilder();
            UpdateTransRecordFailStatusReqVo updateFailStatus = new UpdateTransRecordFailStatusReqVo();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
                JSONArray transferTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transferTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranInAdvId")) {
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        failReason.append("转入账户：").append(transferTargetRecord.getLong("target_account_id")).append(",");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            failReason.append("资金类型：").append(CapitalType.getNameByCode(capitalRecord.getString("capital_type"))).append(",");
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            failReason.append("失败原因：").append(capitalRecord.getString("fail_reason")).append(",");
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                            capitalList.add(capitalDetail);
                        }
                        String failStr = failReason.toString();
                        failReason.deleteCharAt(failStr.lastIndexOf(","));
                        failReason.append(";");
                        updateFailStatus.setCapitalList(capitalList);
                    }
                }
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setBizRequestNo(transferBizRequestNo);
            if (totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount) < 0) {
                updateFailStatus.setCustomerReserveId(customerReserveId);
                updateFailStatus.setRebateAmount(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
            }
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.TRANS.getType());
            updateFailStatus.setReason("巨量查询转账单返回失败");
            Result<Integer> updateFailStatusResult = transRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendTextMessage(guid,BuildMsgUtil.buildTransferFailMsg(accountIds,null), roomConversationId,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "账户转账字节返回失败,原因："+ failReason, typeEnum);
        }
    }


    private void transferPart(JSONObject transferJson, String transferSerial, JSONObject dataJson, TransferTypeEnum typeEnum, String transferBizRequestNo,String optType) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.optString("guid");
        String clientIp = transferJson.optString("ip");
        String roomConversationId = transferJson.optString("roomConversationId");
        String customerReserveId = transferJson.getString("customerReserveId");
        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.optLong("corporateId");
        String agentDomain = transferJson.getString("agentDomain");
        String responsOpenUserId = transferJson.getString("responsOpenUserId");
        BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
        String tranTime = dataJson.optString("transfer_finish_time");
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateSuccessList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            StringBuilder sb = new StringBuilder("\n");
            sb.append(typeEnum.getName()).append("部分成功，部分失败");

            StringBuilder feishuMsg = new StringBuilder();
            feishuMsg.append("客户（").append(custName).append("）在群聊（").append(groupName).append("）内发起（")
                    .append(typeEnum.getName()).append("），").append(typeEnum.getName()).append("部分成功部分失败");
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
                JSONArray transferTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                for (int j = 0; j < transferTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transferTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferDetailJson.getLong("advertiserId")
                            && transferTargetRecord.getString("transfer_status").equals("TRANSFER_SUCCESS")) {
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount").negate());
                        updateSuccess.setTruthAmount(transferRecord.getBigDecimal("amount"));
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.RECHARGE.getType());
                        updateSuccess.setTranTime(tranTime);

                        //生成截图
                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(1);
                        vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                        vo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                        sb.append("账户名称:").append(transferDetailJson.getString("advertiserName")).append("\n");
                        sb.append("账户ID:").append(transferDetailJson.getLong("advertiserId")).append("\n");
                        sb.append("成功:").append(transferRecord.getBigDecimal("amount")).append(",").append("失败：").append("0").append("\n");
                        sb.append("失败原因请联系销售咨询");

                        feishuMsg.append("账户名称:").append(transferDetailJson.getString("advertiserName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferDetailJson.getLong("advertiserId")).append("\n");
                        feishuMsg.append("成功:").append(transferRecord.getBigDecimal("amount")).append("\n");
                        feishuMsg.append("失败：").append("0").append("\n");
                        feishuMsg.append("原因：").append("\n");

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
                        updateSuccess.setDetailList(detailList);
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        updateSuccessList.add(updateSuccess);
                    } else if (transferTargetRecord.getLong("target_account_id") == transferDetailJson.getLong("advertiserId") &&
                            transferTargetRecord.getString("transfer_status").equals("TRANSFER_FAILED")) {
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.RECHARGE.getType());
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranTime(tranTime);
                        updateSuccess.setReason("巨量查询转账单返回失败");
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        sb.append("账户名称:").append(transferDetailJson.getString("advertiserName")).append("\n");
                        sb.append("账户ID:").append(transferDetailJson.getLong("advertiserId")).append("\n");
                        sb.append("成功：").append("0").append(",").append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        sb.append("失败原因请联系销售咨询");

                        feishuMsg.append("账户名称:").append(transferDetailJson.getString("advertiserName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferDetailJson.getLong("advertiserId")).append("\n");
                        feishuMsg.append("成功:").append(0).append("\n");
                        feishuMsg.append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        feishuMsg.append("原因：").append("\n");
                    } else if (transferTargetRecord.getLong("target_account_id") == transferDetailJson.getLong("advertiserId") &&
                            transferTargetRecord.getString("transfer_status").equals("TRANSFER_PART")) {
                        BigDecimal amount = transferRecord.getBigDecimal("amount");
                        BigDecimal rebatePolicy = transferRecord.getBigDecimal("rebatePolicy");
                        String rebateTypeName = transferRecord.getString("rebateTypeName");
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount").negate());
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.RECHARGE.getType());
                        updateSuccess.setTranTime(tranTime);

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
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        BigDecimal truthAmount = new BigDecimal("0");
                        BigDecimal totalSuccessAmount = new BigDecimal("0");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        sb.append("账户名称:").append(transferDetailJson.getString("advertiserName")).append("\n");
                        sb.append("账户ID:").append(transferDetailJson.getLong("advertiserId"));

                        feishuMsg.append("账户名称:").append(transferDetailJson.getString("advertiserName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferDetailJson.getLong("advertiserId")).append("\n");
                        String failReson = "";
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            String capitalStatus = capitalRecord.getString("transfer_status");
                            BigDecimal capitalAmount = capitalRecord.getBigDecimal("transfer_amount");
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            failReson = capitalRecord.getString("fail_reason");
                            if (capitalStatus.equals("TRANSFER_SUCCESS")) {
                                totalSuccessAmount = totalSuccessAmount.add(capitalAmount.divide(new BigDecimal("100")));
                                //返点后金额
                                BigDecimal capitalRebateAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, capitalAmount);
                                truthAmount = truthAmount.add(capitalRebateAmount.divide(new BigDecimal("100")));
                                capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            } else if (capitalStatus.equals("TRANSFER_FAILED")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            } else if (capitalStatus.equals("TRANSFER_PART")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            }
                            capitalList.add(capitalDetail);
                        }
                        sb.append("成功：").append(totalSuccessAmount.toString()).append(",").append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        sb.append("失败原因请联系销售咨询");

                        feishuMsg.append("账户名称:").append(transferDetailJson.getString("advertiserName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferDetailJson.getLong("advertiserId")).append("\n");
                        feishuMsg.append("成功:").append(totalSuccessAmount.toString()).append("\n");
                        feishuMsg.append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        feishuMsg.append("原因：").append(failReson).append("\n");

                        addTransDetail.setAmount(totalSuccessAmount);
                        addTransDetail.setRebateAmount(truthAmount);
                        List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                        detailList.add(addTransDetail);
                        updateSuccess.setDetailList(detailList);
                        updateSuccess.setTruthAmount(truthAmount);
                        updateSuccess.setCapitalList(capitalList);
                        updateSuccessList.add(updateSuccess);

                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(1);
                        vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                        vo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                    }
                }
            }
            String transactionSeq =  UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateSuccessList.forEach(updateTransStatus -> {
                if (updateTransStatus.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || updateTransStatus.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    updateTransStatus.setTranVoucher(tranVoucher);
                }
            });
            //成功更新交易记录，并更新备款
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateSuccessList);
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
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId,clientIp);
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
            //发送部分成功部分失败的飞书消息
            feishuMessageTemplateUtil.sendTransPartMsg(groupName, custName, corporateId, responsOpenUserId, feishuMsg.toString(), typeEnum);
        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            List<UpdateTransStatusSuccessReqVo> updateSuccessList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            StringBuilder sb = new StringBuilder("\n");
            sb.append(typeEnum.getName()).append("部分成功，部分失败");
            StringBuilder feishuMsg = new StringBuilder();
            feishuMsg.append("客户（").append(custName).append("）在群聊（").append(groupName).append("）内发起（")
                    .append(typeEnum.getName()).append("），").append(typeEnum.getName()).append("部分成功部分失败");
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                JSONArray transfeTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                for (int j = 0; j < transfeTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transfeTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranOutAdvId")
                            && transferTargetRecord.getString("transfer_status").equals("TRANSFER_SUCCESS")) {
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setTruthAmount(transferRecord.getBigDecimal("amount"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.REFUND.getType());
                        updateSuccess.setTranTime(tranTime);

                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(2);
                        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                        vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                        sb.append("账户名称:").append(transferRecord.getString("tranOutAdvName")).append("\n");
                        sb.append("账户ID:").append(transferRecord.getLong("tranOutAdvId")).append("\n");
                        sb.append("成功:").append(transferRecord.getBigDecimal("amount")).append(",").append("失败：").append("0").append("\n");
                        sb.append("失败原因请联系销售咨询");

                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranOutAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getLong("tranOutAdvId")).append("\n");
                        feishuMsg.append("成功:").append(transferRecord.getBigDecimal("amount")).append("\n");
                        feishuMsg.append("失败：").append("0").append("\n");
                        feishuMsg.append("原因：").append("\n");


                        JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                        List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                        for (int k = 0; k < transferDetailArray.length(); k++) {
                            JSONObject transferDetailJson = transferDetailArray.getJSONObject(k);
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
                            detailList.add(addTransDetail);
                        }
                        updateSuccess.setDetailList(detailList);
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        updateSuccessList.add(updateSuccess);
                    } else if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranOutAdvId") &&
                            transferTargetRecord.getString("transfer_status").equals("TRANSFER_FAILED")) {
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.REFUND.getType());
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranTime(tranTime);
                        updateSuccess.setReason("巨量查询转账单返回失败");
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        sb.append("账户名称:").append(transferRecord.getString("tranOutAdvName")).append("\n");
                        sb.append("账户ID:").append(transferRecord.getLong("tranOutAdvId")).append("\n");
                        sb.append("成功：").append("0").append(",").append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        sb.append("失败原因请联系销售咨询");

                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranOutAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getLong("tranOutAdvId")).append("\n");
                        feishuMsg.append("成功:").append(0).append("\n");
                        feishuMsg.append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        feishuMsg.append("原因：").append("\n");
                        updateSuccessList.add(updateSuccess);
                    } else if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranOutAdvId") &&
                            transferTargetRecord.getString("transfer_status").equals("TRANSFER_PART")) {
                        BigDecimal amount = transferRecord.getBigDecimal("amount");
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.REFUND.getType());
                        updateSuccess.setTranTime(tranTime);

                        List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                        BigDecimal totalSuccessAmount = new BigDecimal("0");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        sb.append("账户名称:").append(transferRecord.getString("tranOutAdvName")).append("\n");
                        sb.append("账户ID:").append(transferRecord.getLong("tranOutAdvId"));
                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranOutAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getString("tranOutAdvId")).append("\n");
                        String failReson = "";
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            String capitalStatus = capitalRecord.getString("transfer_status");
                            BigDecimal capitalAmount = capitalRecord.getBigDecimal("transfer_amount");
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            failReson = capitalRecord.getString("fail_reason");
                            if (capitalStatus.equals("TRANSFER_SUCCESS")) {
                                totalSuccessAmount = totalSuccessAmount.add(capitalAmount.divide(new BigDecimal("100")));
                                capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            } else if (capitalStatus.equals("TRANSFER_FAILED")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            } else if (capitalStatus.equals("TRANSFER_PART")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            }
                            capitalList.add(capitalDetail);
                        }
                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(2);
                        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                        vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                        sb.append("成功：").append(totalSuccessAmount.toString()).append(",").append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        sb.append("失败原因请联系销售咨询");
                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranOutAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getLong("tranOutAdvId")).append("\n");
                        feishuMsg.append("成功:").append(totalSuccessAmount.toString()).append("\n");
                        feishuMsg.append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        feishuMsg.append("原因：").append(failReson).append("\n");
                        JSONObject rechargeListJson = transferJson.getJSONObject("rechargeList");
                        JSONArray walletIdRechargeArray = rechargeListJson.getJSONArray(transferRecord.getLong("tranOutAdvId") + "");
                        List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                        BigDecimal transferOutAmount = totalSuccessAmount;
                        for (int k = 0; k < walletIdRechargeArray.length(); k++) {
                            Map<String, Object> transferOutDetailMap = new HashMap<>();
                            JSONObject rechargeDetail = walletIdRechargeArray.getJSONObject(k);
                            if (rechargeDetail.getBigDecimal("amount").compareTo(rechargeDetail.getBigDecimal("refundAmount")) == 0) {
                                continue;
                            } else if (rechargeDetail.getBigDecimal("amount").compareTo(rechargeDetail.getBigDecimal("refundAmount")) > 0) {
                                BigDecimal canRefundAmount = rechargeDetail.getBigDecimal("amount").subtract(rechargeDetail.getBigDecimal("refundAmount"));
                                if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                                    continue;
                                }
                                // 如果转出金额大于可转金额
                                if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                                    transferOutDetailMap.put("amount", canRefundAmount);
                                    transferOutDetailMap.put("rebateTypeName", rechargeDetail.getString("rebateTypeName"));
                                    transferOutDetailMap.put("rebatePolicy", rechargeDetail.getBigDecimal("rebatePolicy"));
                                    transferOutDetailMap.put("customerReserveId", rechargeDetail.getString("customerReserveId"));
                                    transferOutDetailMap.put("customerReserveName", rechargeDetail.getString("customerReserveName"));
                                    transferOutDetailMap.put("custId", rechargeDetail.getString("custId"));
                                    transferOutDetailMap.put("id", rechargeDetail.getString("id"));
                                    transferOutDetailMap.put("transNo", rechargeDetail.getString("transNo"));
                                    transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                                    transferOutRefundDetailList.add(transferOutDetailMap);
                                    continue;
                                } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                                    // 如果转出金额小于等于可转金额
                                    transferOutDetailMap.put("amount", transferOutAmount);
                                    transferOutDetailMap.put("rebateTypeName", rechargeDetail.getString("rebateTypeName"));
                                    transferOutDetailMap.put("rebatePolicy", rechargeDetail.getBigDecimal("rebatePolicy"));
                                    transferOutDetailMap.put("customerReserveId", rechargeDetail.getString("customerReserveId"));
                                    transferOutDetailMap.put("customerReserveName", rechargeDetail.getString("customerReserveName"));
                                    transferOutDetailMap.put("custId", rechargeDetail.getString("custId"));
                                    transferOutDetailMap.put("id", rechargeDetail.getString("id"));
                                    transferOutDetailMap.put("transNo", rechargeDetail.getString("transNo"));
                                    transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                                    transferOutRefundDetailList.add(transferOutDetailMap);
                                    break;
                                }
                            } else {
                                continue;
                            }
                        }
                        BigDecimal truthAmount = new BigDecimal("0");
                        JSONObject firstRechargeDetail = walletIdRechargeArray.length() > 0 ? walletIdRechargeArray.getJSONObject(0) : new JSONObject();
                        for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                            Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                            BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                            BigDecimal rechargeAmount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                            String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                            BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, rechargeAmount);
                            truthAmount = truthAmount.add(pointAmount);
                            AddTransRecordDetailReqVo addTransDetail = new AddTransRecordDetailReqVo();
                            addTransDetail.setCustId(transferRecord.getString("custId"));
                            addTransDetail.setAcctTypeName(transferRecord.getString("acctTypeName"));
                            addTransDetail.setAcctTypeId(transferRecord.getLong("acctTypeId"));
                            addTransDetail.setAdvertiserId(transferRecord.getLong("tranOutAdvId"));
                            addTransDetail.setAgentName(firstRechargeDetail.optString("agentName", ""));
                            addTransDetail.setAgentId(transferRecord.getLong("agentId"));
                            addTransDetail.setCustomerReserveId((String) transferOutRefundDetailMap.get("customerReserveId"));
                            addTransDetail.setAdvertiserName(transferRecord.getString("tranOutAdvName"));
                            addTransDetail.setIndustryClassName(firstRechargeDetail.optString("industryClassName", ""));
                            addTransDetail.setIndustryClassId(firstRechargeDetail.optLong("industryClassId", 0L));
                            addTransDetail.setCustomerReserveName((String) transferOutRefundDetailMap.get("customerReserveName"));
                            addTransDetail.setAmount((BigDecimal) transferOutRefundDetailMap.get("amount"));
                            addTransDetail.setRebateAmount(pointAmount);
                            addTransDetail.setRebatePolicy(rebatePolicy);
                            addTransDetail.setRebateTypeName((String) transferOutRefundDetailMap.get("rebateTypeName"));
                            addTransDetail.setTranId(transferRecord.getString("id"));
                            addTransDetail.setTransNo(transferSerial);
                            addTransDetail.setTranOutId((String) transferOutRefundDetailMap.get("transNo"));
                            addTransDetail.setSystemTagName(firstRechargeDetail.optString("systemTagName", ""));
                            addTransDetail.setSystemTagId(firstRechargeDetail.optLong("systemTagId", 0L));
                            addTransDetail.setPlatformName("巨量引擎");
                            addTransDetail.setTranType(transferRecord.getInt("tranType"));
                            addTransDetail.setTranTime(tranTime);
                            detailList.add(addTransDetail);
                        }
                        updateSuccess.setDetailList(detailList);
                        updateSuccess.setTruthAmount(truthAmount);
                        updateSuccessList.add(updateSuccess);
                    }
                }
            }
            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateSuccessList.forEach(updateTransStatus -> {
                if (updateTransStatus.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || updateTransStatus.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    updateTransStatus.setTranVoucher(tranVoucher);
                }
            });
            //成功更新交易记录，并更新备款
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateSuccessList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);
            Result<UpdateTransSuccessRespVo> updateStatuResult = transRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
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
                    sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                    sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                    wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId, clientIp);
                }
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
            if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                //发送部分成功部分失败的飞书消息
                feishuMessageTemplateUtil.sendTransPartMsg(groupName, custName, corporateId, responsOpenUserId, feishuMsg.toString(), typeEnum);
            }
        } else if (tranType == TransferTypeEnum.TRANS.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            JSONObject advInfoJson = transferJson.getJSONObject("advInfo");
            JSONObject rebateInfoJson = transferJson.getJSONObject("rebateInfo");
            String remitterAccountId = transferJson.getString("remitterAccountId");
            JSONArray rechargJson = transferJson.getJSONArray("rechargeList");
            JSONObject reserveAcctJson = transferJson.getJSONObject("reserveAcctInfo");
            Map<String, UpdateTransStatusSuccessReqVo> updateSuccessMap = new HashMap<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            StringBuilder sb = new StringBuilder("\n");
            sb.append(typeEnum.getName()).append("部分成功，部分失败");
            StringBuilder feishuMsg = new StringBuilder();
            feishuMsg.append("客户（").append(custName).append("）在群聊（").append(groupName).append("）内发起（")
                    .append(typeEnum.getName()).append("），").append(typeEnum.getName()).append("部分成功部分失败");
            Map<String, BigDecimal> payeeAccountMap = new HashMap<>();
            List<UpdateTransStatusSuccessReqVo> updateSuccessList = new ArrayList<>();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                JSONArray transfeTargetRecordArray = dataJson.getJSONArray("transfer_target_record_list");
                for (int j = 0; j < transfeTargetRecordArray.length(); j++) {
                    JSONObject transferTargetRecord = transfeTargetRecordArray.getJSONObject(j);
                    if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranInAdvId")
                            && transferTargetRecord.getString("transfer_status").equals("TRANSFER_SUCCESS")) {
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.TRANS.getType());
                        if (transferRecord.getBigDecimal("payRebateAmount").compareTo(transferRecord.getBigDecimal("collectRebateAmount")) >= 0) {
                            updateSuccess.setTruthAmount(transferRecord.getBigDecimal("amount"));
                            updateSuccess.setReabteAmount(transferRecord.getBigDecimal("payRebateAmount").subtract(transferRecord.getBigDecimal("collectRebateAmount")));
                        } else {
                            updateSuccess.setTruthAmount(transferRecord.getBigDecimal("amount"));
                            updateSuccess.setReabteAmount(transferRecord.getBigDecimal("collectRebateAmount").subtract(transferRecord.getBigDecimal("payRebateAmount")).negate());
                        }
                        updateSuccess.setTranTime(tranTime);
                        payeeAccountMap.put(transferRecord.getLong("tranInAdvId") + "", transferRecord.getBigDecimal("amount"));
                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(3);
                        vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                        vo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                        vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                        sb.append("账户名称:").append(transferRecord.getString("tranInAdvName")).append("\n");
                        sb.append("账户ID:").append(transferRecord.getLong("tranInAdvId")).append("\n");
                        sb.append("成功:").append(transferRecord.getBigDecimal("amount")).append(",").append("失败：").append("0").append("\n");
                        sb.append("失败原因请联系销售咨询");
                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranInAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getLong("tranInAdvId")).append("\n");
                        feishuMsg.append("成功:").append(transferRecord.getBigDecimal("amount")).append("\n");
                        feishuMsg.append("失败：").append("0").append("\n");
                        feishuMsg.append("原因：").append("\n");
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        updateSuccessMap.put(transferRecord.getLong("tranInAdvId") + "", updateSuccess);
                    } else if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranInAdvId") &&
                            transferTargetRecord.getString("transfer_status").equals("TRANSFER_FAILED")) {
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.TRANS.getType());
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranTime(tranTime);
                        updateSuccess.setReason("巨量查询转账单返回失败");
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        sb.append("账户名称:").append(transferRecord.getString("tranInAdvName")).append("\n");
                        sb.append("账户ID:").append(transferRecord.getLong("tranInAdvId")).append("\n");
                        sb.append("成功：").append("0").append(",").append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        sb.append("失败原因请联系销售咨询");
                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranInAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getLong("tranInAdvId")).append("\n");
                        feishuMsg.append("成功:").append(0).append("\n");
                        feishuMsg.append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        feishuMsg.append("原因：").append("\n");
                        updateSuccessList.add(updateSuccess);
                    } else if (transferTargetRecord.getLong("target_account_id") == transferRecord.getLong("tranInAdvId") &&
                            transferTargetRecord.getString("transfer_status").equals("TRANSFER_PART")) {
                        BigDecimal amount = transferRecord.getBigDecimal("amount");
                        UpdateTransStatusSuccessReqVo updateSuccess = new UpdateTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.TRANS.getType());
                        updateSuccess.setTranTime(tranTime);
                        BigDecimal totalSuccessAmount = new BigDecimal("0");
                        List<AddTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        sb.append("账户名称:").append(transferRecord.getString("tranInAdvName")).append("\n");
                        sb.append("账户ID:").append(transferRecord.getLong("tranInAdvId"));
                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranInAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getString("tranInAdvId")).append("\n");
                        String failReson = "";
                        JSONArray transferCapitalRecordArray = transferTargetRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            String capitalStatus = capitalRecord.getString("transfer_status");
                            BigDecimal capitalAmount = capitalRecord.getBigDecimal("transfer_amount");
                            AddTransRecordCapitalReqVo capitalDetail = new AddTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                            capitalDetail.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                            capitalDetail.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                            capitalDetail.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                            capitalDetail.setTranType(TransferTypeEnum.TRANS.getType());
                            failReson = capitalRecord.getString("fail_reason");
                            if (capitalStatus.equals("TRANSFER_SUCCESS")) {
                                totalSuccessAmount = totalSuccessAmount.add(capitalAmount.divide(new BigDecimal("100")));
                                capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            } else if (capitalStatus.equals("TRANSFER_FAILED")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            } else if (capitalStatus.equals("TRANSFER_PART")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            }
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setTruthAmount(totalSuccessAmount);
                        updateSuccess.setCapitalList(capitalList);
                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(3);
                        vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInAdvId")));
                        vo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutAdvId")));
                        vo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                        payeeAccountMap.put(transferRecord.getLong("tranInAdvId") + "", totalSuccessAmount);
                        sb.append("成功：").append(totalSuccessAmount).append(",").append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        sb.append("失败原因请联系销售咨询");
                        feishuMsg.append("账户名称:").append(transferRecord.getString("tranInAdvName")).append("\n");
                        feishuMsg.append("账户ID:").append(transferRecord.getLong("tranInAdvId")).append("\n");
                        feishuMsg.append("成功:").append(totalSuccessAmount).append("\n");
                        feishuMsg.append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        feishuMsg.append("原因：").append(failReson).append("\n");
                        updateSuccessMap.put(transferRecord.getLong("tranInAdvId") + "", updateSuccess);
                    }
                }
            }
            //部分成功部分失败 需要根据成功的交易金额，重新计算转出返点后金额 和转入返点后金额，
            JSONArray rechargeArray = rechargJson;
            BigDecimal totalTransferOutRebateAmount = new BigDecimal(0);
            BigDecimal totalTransferInRebateAmount = new BigDecimal(0);
            for (Map.Entry<String, BigDecimal> entry : payeeAccountMap.entrySet()) {
                String advId = entry.getKey();
                BigDecimal acctCoindb = entry.getValue();
                UpdateTransStatusSuccessReqVo updateSuccess = updateSuccessMap.get(advId);
                JSONObject rebateInfo = rebateInfoJson.getJSONObject(advId);
                JSONObject payeeAdvInfo = advInfoJson.getJSONObject(advId);
                JSONObject remitterAdvInfo = advInfoJson.getJSONObject(remitterAccountId);
                String tranId = updateSuccess.getId();
                List<AddTransRecordDetailReqVo> detailList = new ArrayList<>();
                AddTransRecordDetailReqVo transInDetail = new AddTransRecordDetailReqVo();
                transInDetail.setCustId(payeeAdvInfo.getString("custId"));
                transInDetail.setAcctTypeName(payeeAdvInfo.getString("acctTypeName"));
                transInDetail.setAcctTypeId(payeeAdvInfo.getLong("acctTypeId"));
                transInDetail.setAdvertiserId(payeeAdvInfo.getLong("advertiserId"));
                transInDetail.setAgentName(payeeAdvInfo.getString("agentName"));
                transInDetail.setAgentId(payeeAdvInfo.getLong("agentId"));
                transInDetail.setCustomerReserveId(payeeAdvInfo.getString("customerReserveId"));
                transInDetail.setAdvertiserName(payeeAdvInfo.getString("advertiserName"));
                transInDetail.setIndustryClassName(payeeAdvInfo.getString("industryClassName"));
                transInDetail.setIndustryClassId(payeeAdvInfo.getLong("industryClassId"));
                transInDetail.setCustomerReserveName(payeeAdvInfo.getString("customerReserveName"));
                transInDetail.setAmount(acctCoindb);
                transInDetail.setTranId(tranId);
                transInDetail.setTransNo(transferSerial);
                transInDetail.setSystemTagName(payeeAdvInfo.getString("systemTagName"));
                transInDetail.setSystemTagId(payeeAdvInfo.getLong("systemTagId"));
                transInDetail.setPlatformName("巨量引擎");
                transInDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                transInDetail.setTranTime(tranTime);
                BigDecimal rechargeTotalAmount = new BigDecimal(0);
                for (int i = 0; i < rechargeArray.length(); i++) {
                    JSONObject advRechargeJson = rechargeArray.getJSONObject(i);
                    rechargeTotalAmount = rechargeTotalAmount.add(advRechargeJson.getBigDecimal("amount"));
                }
                BigDecimal transferOutAmount = acctCoindb;
                List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                for (int i = 0; i < rechargeArray.length(); i++) {
                    JSONObject advRechargeJson = rechargeArray.getJSONObject(i);
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    if (advRechargeJson.getBigDecimal("amount").compareTo(advRechargeJson.getBigDecimal("refundAmount")) == 0) {
                        continue;
                    } else if (advRechargeJson.getBigDecimal("amount").compareTo(advRechargeJson.getBigDecimal("refundAmount")) > 0) {
                        //可转金额 = 返点前金额 - 已退总金额
                        BigDecimal canRefundAmount = advRechargeJson.getBigDecimal("amount").subtract(advRechargeJson.getBigDecimal("refundAmount"));
                        if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                            continue;
                        }
                        // 如果转出金额大于可转金额
                        if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                            transferOutDetailMap.put("amount", canRefundAmount);
                            transferOutDetailMap.put("rebateTypeName", advRechargeJson.getString("rebateTypeName"));
                            transferOutDetailMap.put("rebatePolicy", advRechargeJson.getBigDecimal("rebatePolicy"));
                            transferOutDetailMap.put("customerReserveId", advRechargeJson.getString("customerReserveId"));
                            transferOutDetailMap.put("customerReserveName", advRechargeJson.getString("customerReserveName"));
                            transferOutDetailMap.put("custId", advRechargeJson.getString("custId"));
                            transferOutDetailMap.put("id", advRechargeJson.getString("id"));
                            transferOutDetailMap.put("transNo", advRechargeJson.getString("transNo"));
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            advRechargeJson.put("refundAmount", advRechargeJson.getBigDecimal("amount"));
                            continue;
                        } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                            // 如果转出金额小于等于可转金额
                            transferOutDetailMap.put("amount", transferOutAmount);
                            transferOutDetailMap.put("rebateTypeName", advRechargeJson.getString("rebateTypeName"));
                            transferOutDetailMap.put("rebatePolicy", advRechargeJson.getBigDecimal("rebatePolicy"));
                            transferOutDetailMap.put("customerReserveId", advRechargeJson.getString("customerReserveId"));
                            transferOutDetailMap.put("customerReserveName", advRechargeJson.getString("customerReserveName"));
                            transferOutDetailMap.put("custId", advRechargeJson.getString("custId"));
                            transferOutDetailMap.put("id", advRechargeJson.getString("id"));
                            transferOutDetailMap.put("transNo", advRechargeJson.getString("transNo"));
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            advRechargeJson.put("refundAmount", advRechargeJson.getBigDecimal("refundAmount").add(transferOutAmount));
                            break;
                        }
                    } else {
                        log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", advRechargeJson.getString("id"));
                        continue;
                    }
                }
                BigDecimal transferOutRebateAmount = new BigDecimal(0);
                for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                    Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                    BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                    BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                    String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                    String tranOutId = (String) transferOutRefundDetailMap.get("id");
                    String transNo = (String) transferOutRefundDetailMap.get("transNo");
                    String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                    AddTransRecordDetailReqVo transOutDetail = new AddTransRecordDetailReqVo();
                    BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                    transOutDetail.setTranOutId(transNo);
                    transOutDetail.setTranId(tranId);
                    transOutDetail.setRebatePolicy(rebatePolicy);
                    transOutDetail.setRebateTypeName(rebateTypeName);
                    transOutDetail.setAmount(amount);
                    transOutDetail.setRebateAmount(pointAmount);
                    transOutDetail.setCustomerReserveId(customerReserveId);
                    transOutDetail.setCustomerReserveName(customerReserveName);
                    transOutDetail.setCustId((String) transferOutRefundDetailMap.get("custId"));
                    transOutDetail.setAdvertiserId(Long.parseLong(remitterAccountId));
                    transOutDetail.setAdvertiserName(remitterAdvInfo.getString("advertiserName"));
                    transOutDetail.setSystemTagName(remitterAdvInfo.getString("systemTagName"));
                    transOutDetail.setSystemTagId(remitterAdvInfo.getLong("systemTagId"));
                    transOutDetail.setAcctTypeName(remitterAdvInfo.getString("acctTypeName"));
                    transOutDetail.setAcctTypeId(remitterAdvInfo.getLong("acctTypeId"));
                    transOutDetail.setIndustryClassName(remitterAdvInfo.getString("industryTypeName"));
                    transOutDetail.setIndustryClassId(remitterAdvInfo.getLong("industryTypeId"));
                    transOutDetail.setAgentName(remitterAdvInfo.getString("agentName"));
                    transOutDetail.setAgentId(remitterAdvInfo.getLong("agentId"));
                    transOutDetail.setPlatformName(remitterAdvInfo.getString("platformName"));
                    transOutDetail.setTranType(TransferTypeEnum.REFUND.getType());
                    transferOutRebateAmount = transferOutRebateAmount.add(pointAmount);
                    detailList.add(transOutDetail);
                }
                totalTransferOutRebateAmount = totalTransferOutRebateAmount.add(transferOutRebateAmount);
                BigDecimal rebateAmount = null;
                BigDecimal rebatePolicy = null;
                String rebateName = null;
                if (reserveAcctJson.getString("businessType").equals("BUSINESS_TO_BUSINESS")) {
                    rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getString("rebateTypeName"), rebateInfo.getBigDecimal("publicPolicy"), acctCoindb);
                    rebatePolicy = rebateInfo.getBigDecimal("publicPolicy");
                    rebateName = rebateInfo.getString("rebateTypeName");
                } else {
                    rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getString("rebateTypeName"), rebateInfo.getBigDecimal("privatePolicy"), acctCoindb);
                    rebatePolicy = rebateInfo.getBigDecimal("privatePolicy");
                    rebateName = rebateInfo.getString("rebateTypeName");
                }
                totalTransferInRebateAmount = totalTransferInRebateAmount.add(rebateAmount);
                updateSuccess.setPayRebateAmount(transferOutRebateAmount);
                updateSuccess.setCollectRebateAmount(rebateAmount);
                if (transferOutRebateAmount.compareTo(rebateAmount) >= 0) {
                    updateSuccess.setReabteAmount(transferOutRebateAmount.subtract(rebateAmount));
                } else {
                    updateSuccess.setReabteAmount(rebateAmount.subtract(transferOutRebateAmount).negate());
                }
                transInDetail.setRebateAmount(rebateAmount);
                transInDetail.setRebatePolicy(rebatePolicy);
                transInDetail.setRebateTypeName(rebateName);
                transInDetail.setCustomerReserveId(reserveAcctJson.getString("id"));
                transInDetail.setCustomerReserveName(reserveAcctJson.getString("name"));
                detailList.add(transInDetail);
                updateSuccess.setDetailList(detailList);
                updateSuccessList.add(updateSuccess);
            }
            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateSuccessList.forEach(updateTransStatus -> {
                if (updateTransStatus.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || updateTransStatus.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    updateTransStatus.setTranVoucher(tranVoucher);
                }
            });
            //成功更新交易记录，并更新备款
            UpdateTransStatusReqVo updateReqVo = new UpdateTransStatusReqVo();
            updateReqVo.setList(updateSuccessList);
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
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid, sb.toString(), roomConversationId,clientIp);
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
            //发送部分成功部分失败的飞书消息
            feishuMessageTemplateUtil.sendTransPartMsg(groupName, custName, corporateId, responsOpenUserId, feishuMsg.toString(), typeEnum);
        }
    }


    public boolean checkTransferAmount(List<QueryCanTransferResultBean> queryCanTransferResult, Map<String, String> remitterIsBrandMap, Map<String, BigDecimal> remitterDetailMap, Map<String, String> payeeIsBrandMap,
                                       Map<String, BigDecimal> payeeDetailMap, String roomConversationId, String guid, List<String> atList, Long corporateId, String groupNam, String custName, List<Map<String, Object>> targetAccountList, TransferTypeEnum transEnum, String responsOpenUserId, String clientIp,String optType) {
        Boolean flag = Boolean.TRUE;
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("【").append(transEnum.getName()).append("失败】").append("\n");
        for (QueryCanTransferResultBean canTransfer : queryCanTransferResult) {
            RemitterCapitalDetail remitterCapitalDetail = canTransfer.getRemitterCapitalDetail();
            List<PayeeTransferAmoutDetail> payeeTransferAmountDetailList = canTransfer.getPayeeTransferAmountDetailList();
            Long remitterId = remitterCapitalDetail.getRemitterId();
            BigDecimal creditGeneral = remitterCapitalDetail.getCreditGeneral();
            BigDecimal creditBidding = remitterCapitalDetail.getCreditBidding();
            BigDecimal prepayGeneral = remitterCapitalDetail.getPrepayGeneral();
            BigDecimal prepayBidding = remitterCapitalDetail.getPrepayBidding();
            BigDecimal creditBrand = remitterCapitalDetail.getCreditBrand();
            BigDecimal prepayBrand = remitterCapitalDetail.getPrepayBrand();
            BigDecimal transAmount = remitterDetailMap.get(String.valueOf(remitterId));
            BigDecimal brandAmount = remitterDetailMap.get(remitterId + "_brand");
            BigDecimal noBrandAmount = remitterDetailMap.get(remitterId + "_noBrand");
            BigDecimal totalAmountLimit = remitterCapitalDetail.getTotalAmountLimit();
            BigDecimal brandAmountLimit = creditGeneral.add(creditBrand).add(prepayGeneral).add(prepayBrand);
            BigDecimal noBrandAmountLimit = creditGeneral.add(creditBidding).add(prepayGeneral).add(prepayBidding);
            if (transAmount.compareTo(totalAmountLimit) > 0 ||
                    (brandAmount.compareTo(BigDecimal.ZERO) != 0 && brandAmount.compareTo(brandAmountLimit) > 0) ||
                    (noBrandAmount.compareTo(BigDecimal.ZERO) != 0 && noBrandAmount.compareTo(noBrandAmountLimit) > 0)) {
                if (transEnum == TransferTypeEnum.RECHARGE) {
                    //  发送飞书消息 代理商余额不足
                    wxSaasService.sendRoomAtMessage(guid,"充值失败，请联系销售处理！", roomConversationId, atList,clientIp);
                    String reason ="";
                    if(transAmount.compareTo(totalAmountLimit) > 0){
                        reason = "代理商最大可转金额不足，金额：" + totalAmountLimit;
                    }else if (brandAmount.compareTo(BigDecimal.ZERO) != 0 && brandAmount.compareTo(brandAmountLimit) > 0){
                        reason = "代理商品牌方: (授信品牌+预付品牌+预付通用+授信通用)资金池金额不足不足，总金额："+brandAmountLimit;
                    }else if (noBrandAmount.compareTo(BigDecimal.ZERO) != 0 && noBrandAmount.compareTo(noBrandAmountLimit) > 0){
                        reason = "代理商非品牌方: (授信通用+授信竞价+ 预付通用+预付竞价)资金池金额不足不足，总金额："+noBrandAmountLimit;
                    }else{
                        reason = "代理商余额不足";
                    }
                    feishuMessageTemplateUtil.sendAgentAmountNotEnoughMsg(corporateId, responsOpenUserId, custName, groupNam, transEnum,reason);
                } else {
                    sbMsg.append("失败原因：转出账户最大可转金额不足").append("\n");
                    sbMsg.append("账户ID：").append(remitterId).append("\n");
                    sbMsg.append("最大可转金额：").append(totalAmountLimit).append("\n");
                }
                flag = Boolean.FALSE;
            }
            if (flag) {
                if (transEnum == TransferTypeEnum.RECHARGE || transEnum == TransferTypeEnum.TRANS) {
                    for (PayeeTransferAmoutDetail payeeTransferAmountDetail : payeeTransferAmountDetailList) {
                        Long payeeId = payeeTransferAmountDetail.getPayeeId();
                        BigDecimal amount = payeeDetailMap.get(String.valueOf(payeeId));
                        String isBrand = payeeIsBrandMap.get(String.valueOf(payeeId));
                        // 品牌扣款顺序：授信通用>授信品牌>预付通用>预付品牌
                        if (isBrand.equals(BaseConstant.CASH_TYPE_BRAND)) {
                            brandSplitAmount(amount, payeeId, targetAccountList, remitterCapitalDetail);
                        } else {
                            //非品牌扣款顺序：授信通用>授信竞价>预付通用>预付竞价
                            noBrandSplitAmount(amount, payeeId, targetAccountList, remitterCapitalDetail);
                        }
                    }
                } else {
                    String isBrand = remitterIsBrandMap.get(String.valueOf(remitterId));
                    if (isBrand.equals(BaseConstant.CASH_TYPE_BRAND)) {
                        brandSplitAmount(transAmount, remitterId, targetAccountList, remitterCapitalDetail);
                    } else {
                        noBrandSplitAmount(transAmount, remitterId, targetAccountList, remitterCapitalDetail);
                    }
                }
            }
        }
        if (!flag && transEnum != TransferTypeEnum.RECHARGE) {
            if(StringUtils.isBlank(optType)|| (StringUtils.isNotBlank(optType)&& optType.equals("0"))) {
                wxSaasService.sendRoomAtMessage(guid, sbMsg.toString(), roomConversationId, atList, clientIp);
            }
        }
        return flag;
    }


    public void noBrandSplitAmount(BigDecimal amount, Long accountId, List<Map<String, Object>> targetAccountList, RemitterCapitalDetail remitterCapitalDetail) {
        BigDecimal creditGeneral = remitterCapitalDetail.getCreditGeneral();
        BigDecimal creditBidding = remitterCapitalDetail.getCreditBidding();
        BigDecimal prepayGeneral = remitterCapitalDetail.getPrepayGeneral();
        BigDecimal prepayBidding = remitterCapitalDetail.getPrepayBidding();
        BigDecimal creditBrand = remitterCapitalDetail.getCreditBrand();
        BigDecimal prepayBrand = remitterCapitalDetail.getPrepayBrand();
        Map<String, Object> targetAccountMap = new HashMap<>();
        targetAccountMap.put("account_id", accountId);
        if (amount.compareTo(creditGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> capitalDetailMap = new HashMap<>();
            capitalDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            capitalDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(capitalDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setCreditGeneral(creditGeneral.subtract(amount));
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            creditBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setCreditBidding(creditBidding.subtract(amount.subtract(creditGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);

        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBidding) > 0 && creditBidding.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(creditBidding)).compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            creditBiddingDetailMap.put("transfer_amount", creditBidding.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(creditBidding)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount.subtract(creditGeneral).subtract(creditBidding)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setCreditBidding(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBidding) > 0 && creditBidding.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(creditBidding)).compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(creditBidding).subtract(prepayGeneral)).compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            creditBiddingDetailMap.put("transfer_amount", creditBidding.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(creditBidding).subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayGeneral.subtract(amount.subtract(creditGeneral).subtract(creditBidding).subtract(prepayGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setCreditBidding(BigDecimal.ZERO);
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> capitalDetailMap = new HashMap<>();
            capitalDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            capitalDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(capitalDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setCreditBidding(creditBidding.subtract(amount));
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBidding) > 0 && creditBidding.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditBidding)).compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            creditBiddingDetailMap.put("transfer_amount", creditBidding.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", (amount.subtract(creditBidding)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount.subtract(creditBidding)));
            remitterCapitalDetail.setCreditBidding(BigDecimal.ZERO);

        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBidding) > 0 && creditBidding.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditBidding)).compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditBidding).subtract(prepayGeneral)).compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            creditBiddingDetailMap.put("transfer_amount", creditBidding.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditBidding).subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayBidding.subtract(amount.subtract(creditBidding).subtract(prepayGeneral)));
            remitterCapitalDetail.setCreditBidding(BigDecimal.ZERO);
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && creditBidding.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount));
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && creditBidding.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(prepayGeneral)).compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayBidding.subtract(amount.subtract(prepayGeneral)));
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && creditBidding.compareTo(BigDecimal.ZERO) == 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayBidding.subtract(amount));
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBidding) > 0 && creditBidding.compareTo(BigDecimal.ZERO) > 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditBidding)).compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            creditBiddingDetailMap.put("transfer_amount", creditBidding.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditBidding)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayBidding.subtract(amount.subtract(creditBidding)));
            remitterCapitalDetail.setCreditBidding(BigDecimal.ZERO);

        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && creditBidding.compareTo(BigDecimal.ZERO) == 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral)).compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayBidding.subtract(amount.subtract(creditGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);

        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && creditBidding.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral)).compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", (amount.subtract(creditGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount.subtract(creditGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && creditBidding.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral)).compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(prepayGeneral)).compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayBidding.subtract(amount.subtract(creditGeneral).subtract(prepayGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBidding) > 0 && creditBidding.compareTo(BigDecimal.ZERO) > 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral).subtract(creditBidding)).compareTo(prepayBidding) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BIDDING);
            creditBiddingDetailMap.put("transfer_amount", creditBidding.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BIDDING);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(creditBidding)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBidding(prepayBidding.subtract(amount.subtract(creditGeneral).subtract(creditBidding)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setCreditBidding(BigDecimal.ZERO);
        }
    }


    public void brandSplitAmount(BigDecimal amount, Long accountId, List<Map<String, Object>> targetAccountList, RemitterCapitalDetail remitterCapitalDetail) {
        BigDecimal creditGeneral = remitterCapitalDetail.getCreditGeneral();
        BigDecimal prepayGeneral = remitterCapitalDetail.getPrepayGeneral();
        BigDecimal creditBrand = remitterCapitalDetail.getCreditBrand();
        BigDecimal prepayBrand = remitterCapitalDetail.getPrepayBrand();
        Map<String, Object> targetAccountMap = new HashMap<>();
        targetAccountMap.put("account_id", accountId);
        if (amount.compareTo(creditGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> capitalDetailMap = new HashMap<>();
            capitalDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            capitalDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(capitalDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setCreditGeneral(creditGeneral.subtract(amount));
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBrandDetailMap = new HashMap<>();
            creditBrandDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            creditBrandDetailMap.put("transfer_amount", (amount.subtract(creditGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBrandDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setCreditBrand(creditBrand.subtract(amount.subtract(creditGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBrand) > 0 && creditBrand.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(creditBrand)).compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBrandDetailMap = new HashMap<>();
            creditBrandDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            creditBrandDetailMap.put("transfer_amount", creditBrand.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(creditBrand)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBrandDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount.subtract(creditGeneral).subtract(creditBrand)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setCreditBrand(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBrand) > 0 && creditBrand.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(creditBrand)).compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(creditBrand).subtract(prepayGeneral)).compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            creditBiddingDetailMap.put("transfer_amount", creditBrand.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(creditBrand).subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayGeneral.subtract(amount.subtract(creditGeneral).subtract(creditBrand).subtract(prepayGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setCreditBrand(BigDecimal.ZERO);
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> capitalDetailMap = new HashMap<>();
            capitalDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            capitalDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(capitalDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setCreditBrand(creditBrand.subtract(amount));
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBrand) > 0 && creditBrand.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditBrand)).compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            creditBiddingDetailMap.put("transfer_amount", creditBrand.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", (amount.subtract(creditBrand)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount.subtract(creditBrand)));
            remitterCapitalDetail.setCreditBrand(BigDecimal.ZERO);
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBrand) > 0 && creditBrand.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditBrand)).compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditBrand).subtract(prepayGeneral)).compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            creditBiddingDetailMap.put("transfer_amount", creditBrand.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditBrand).subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayBrand.subtract(amount.subtract(creditBrand).subtract(prepayGeneral)));
            remitterCapitalDetail.setCreditBrand(BigDecimal.ZERO);
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && creditBrand.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount));
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && creditBrand.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(prepayGeneral)).compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayBrand.subtract(amount.subtract(prepayGeneral)));
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && creditBrand.compareTo(BigDecimal.ZERO) == 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", amount.multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayBrand.subtract(amount));
        } else if (creditGeneral.compareTo(BigDecimal.ZERO) == 0
                && amount.compareTo(creditBrand) > 0 && creditBrand.compareTo(BigDecimal.ZERO) > 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditBrand)).compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            creditBiddingDetailMap.put("transfer_amount", creditBrand.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditBrand)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayBrand.subtract(amount.subtract(creditBrand)));
            remitterCapitalDetail.setCreditBrand(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && creditBrand.compareTo(BigDecimal.ZERO) == 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral)).compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayBrand.subtract(amount.subtract(creditGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && creditBrand.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral)).compareTo(prepayGeneral) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", (amount.subtract(creditGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayGeneral(prepayGeneral.subtract(amount.subtract(creditGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && creditBrand.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral)).compareTo(prepayGeneral) > 0 && prepayGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral).subtract(prepayGeneral)).compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayGeneralDetailMap = new HashMap<>();
            prepayGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_GENERAL);
            prepayGeneralDetailMap.put("transfer_amount", prepayGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(prepayGeneral)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(prepayGeneralDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayBrand.subtract(amount.subtract(creditGeneral).subtract(prepayGeneral)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setPrepayGeneral(BigDecimal.ZERO);
        } else if (amount.compareTo(creditGeneral) > 0 && creditGeneral.compareTo(BigDecimal.ZERO) > 0
                && (amount.subtract(creditGeneral)).compareTo(creditBrand) > 0 && creditBrand.compareTo(BigDecimal.ZERO) > 0
                && prepayGeneral.compareTo(BigDecimal.ZERO) == 0
                && (amount.subtract(creditGeneral).subtract(creditBrand)).compareTo(prepayBrand) <= 0) {
            List<Map<String, Object>> transferCapitalDetailList = new ArrayList();
            Map<String, Object> creditGeneralDetailMap = new HashMap<>();
            creditGeneralDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_GENERAL);
            creditGeneralDetailMap.put("transfer_amount", creditGeneral.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> creditBiddingDetailMap = new HashMap<>();
            creditBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_CREDIT_BRAND);
            creditBiddingDetailMap.put("transfer_amount", creditBrand.multiply(new BigDecimal(100)).longValue());
            Map<String, Object> prepayBiddingDetailMap = new HashMap<>();
            prepayBiddingDetailMap.put("capital_type", BaseConstant.TRANSFER_PREPAY_BRAND);
            prepayBiddingDetailMap.put("transfer_amount", (amount.subtract(creditGeneral).subtract(creditBrand)).multiply(new BigDecimal(100)).longValue());
            transferCapitalDetailList.add(creditGeneralDetailMap);
            transferCapitalDetailList.add(creditBiddingDetailMap);
            transferCapitalDetailList.add(prepayBiddingDetailMap);
            targetAccountMap.put("transfer_capital_detail_list", transferCapitalDetailList);
            targetAccountList.add(targetAccountMap);
            remitterCapitalDetail.setPrepayBrand(prepayBrand.subtract(amount.subtract(creditGeneral).subtract(creditBrand)));
            remitterCapitalDetail.setCreditGeneral(BigDecimal.ZERO);
            remitterCapitalDetail.setCreditBrand(BigDecimal.ZERO);
        }
    }


    public String generateScreenshot(List<PayResultScreenshotVo> payResultScreenshotVoList, String transactionSeq, String domainName) {
        String day = DateUtils.dateToStr(new Date());
        String path = "transpic".concat(File.separator).concat(day);
        String allPath = baseConfig.oceanTransPicPath.concat(path);
        String filename = transactionSeq.concat(".html");
        String picName = transactionSeq.concat(".jpg");

        FreemarkeTools.turnImage(FreemarkeTools.buildHtmlText(payResultScreenshotVoList), allPath, filename);

        String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
        String timestamp = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_LONG_FORMAT);
        String objectKey = day.concat("/").concat(timestamp).concat("/").concat(picName);

        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);

        int type = payResultScreenshotVoList.get(0).getTranType() == 3 ? 2 : 1;
        FreemarkeTools.convert(allPath.concat(File.separator).concat(filename), allPath.concat(File.separator).concat(picName), tos, bucketName, objectKey, type);
        return tosVideoBucketDomain.concat(objectKey);
    }


    @Override
    public Map<String,BigDecimal> queryTransferBalance(String accessToken, Long agentId, List<Long> accountIdList,int retryCount) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try{

            String uuid = UUidUtil.getUUid();
            String url = baseConfig.adQueryTransferBalance + "?biz_request_no=" + uuid + "&agent_id=" + agentId + "&account_id_list="+JsonUtils.toJson(accountIdList);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                Map<String,BigDecimal> advBalanceMap = new HashMap<>();
                JSONObject dataJson =resultJson.getJSONObject("data");
                JSONObject amountDetailJson = dataJson.getJSONArray("accont_amount_detail_list").getJSONObject(0);
                BigDecimal depositAmount =amountDetailJson.getBigDecimal("deposit_amount");
                BigDecimal totalTransferAmount =amountDetailJson.getBigDecimal("total_transfer_amount");
                advBalanceMap.put("totalTransferAmount",totalTransferAmount.divide(new BigDecimal(100)));
                JSONArray capitalDetailArray=  amountDetailJson.getJSONArray("capital_detail_list");
                for (int i = 0; i < capitalDetailArray.length(); i++){
                    JSONObject capitalDetailJson = capitalDetailArray.getJSONObject(i);
                    if(capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND")){
                        advBalanceMap.put("creditBrand",capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                    }else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL")){
                        advBalanceMap.put("creditGeneral",capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                    }else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING")){
                        advBalanceMap.put("prepayBidding",capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                    }else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND")){
                        advBalanceMap.put("prepayBrand",capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                    }else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL")){
                        advBalanceMap.put("prepayGeneral",capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                    }else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING")){
                        advBalanceMap.put("creditBidding",capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                    }
                }
                return  advBalanceMap;
            }else{
                log.error("转账-巨量查询账户转账余额（代理）返回失败 code:{},message:{}", code, message);
                retryCount++;
                if (retryCount > 7) {
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新 查询账户转账余额（代理）返回，次数：{}", retryCount);
                return queryTransferBalance(accessToken, agentId, accountIdList, retryCount);
            }
        }catch (Exception e){
            log.error("调用巨量账户转账余额（代理）返回失败 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }
}
