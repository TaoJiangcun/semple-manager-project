package com.semple.manager.common.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.AccountInfoBean;
import com.semple.manager.common.entity.QueryTransferBalance;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanAdApiService;
import com.semple.manager.common.util.*;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.feign.base.OneStopAuthInfoFeignService;
import com.semple.manager.out.vo.req.*;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.math.BigDecimal;
import java.util.*;

/**
 * @ClassName OceanAdApiServiceImpl
 * @Description 巨量广告api
 * @Author aofaming
 * @Date 2023/12/4 14:16
 * @Version 1.0
 */
@Service
@Slf4j
public abstract class OceanAdApiAbstractServiceImpl implements OceanAdApiService {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private AgentConfigInfoFeignService agentConfigInfoFeignService;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    @Autowired
    private OneStopAuthInfoFeignService oneStopAuthInfoFeignService;

    public Result getAccessToken(String state, String authCode) {
        Result r = new Result();
        String userId = state.split("_")[1];
        String authUser = state.split("_")[2];
        Long agentId = Long.parseLong(state.split("_")[0]);
        try {
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, BaseConstant.AGENT_TYPE_OCEAN_AD);
            if (agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                if (!CollectionUtils.isEmpty(agentConfigResult.getData())) {
                    AgentConfigInfoRespVo agentConfigInfo = agentConfigResult.getData().get(0);
                    JSONObject agentConfigJson = new JSONObject(agentConfigInfo.getConfig());
                    String appid = agentConfigJson.getString("appid");
                    String secret = agentConfigJson.getString("secret");
                    Map<String, String> header = new HashMap<>();
                    header.put("Content-Type", "application/json");
                    Map<String, Object> data = new HashMap<>();
                    data.put("app_id", appid);
                    data.put("secret", secret);
                    String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, userId);
                    data.put("grant_type", "auth_code");
                    data.put("auth_code", authCode);

                    String d = JsonUtils.toJson(data);
                    String result = HttpClientUtils.doPost(baseConfig.oceanAdAccessTokenUrl, d, header);
                    JSONObject resultJson = new JSONObject(result);
                    int code = resultJson.getInt("code");
                    String message = resultJson.getString("message");
                    if (code == 0) {
                        JSONObject dataJson = resultJson.getJSONObject("data");
                        String accessToken = dataJson.getString("access_token");
                        String refreshToken = dataJson.getString("refresh_token");
                        int exipreIn = dataJson.getInt("expires_in");
                        Long refreshTokenExpiresIn = dataJson.getLong("refresh_token_expires_in");
                        //设置到redis 缓存中
                        Map<String, String> tokenMap = new HashMap<>();
                        tokenMap.put("accessToken", accessToken);
                        tokenMap.put("refreshToken", refreshToken);
                        tokenMap.put("exipreIn", exipreIn + "");
                        tokenMap.put("agentId", agentId + "");
                        tokenMap.put("refreshTokenExpiresIn", refreshTokenExpiresIn + "");
                        redisUtils.hmset(accessTokenKey, tokenMap, exipreIn);

                        //授权成功 更新一站式授权为 已授权
                        oneStopAuthInfoFeignService.updateAuthStatusCode(agentId,authUser, BaseConstant.AGENT_TYPE_OCEAN_AD, BaseConstant.ONE_STOP_AUTH_STATUS_AUTHORIZED);
                        r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                        r.setMsg("授权成功");
                        return r;
                    } else {
                        log.error("{}用户授权失败！失败原因：code:{}，message:{}", userId, code, message);
                        r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
                        r.setMsg("授权失败，请重试！");
                        return r;
                    }
                } else {
                    log.error("授权时获取代理商配置信息为空！agentId:{},userId:{}", agentId, userId);
                    r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
                    r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
                    return r;
                }
            } else {
                log.error("授权时获取代理商配置信息异常！code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
                r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
                return r;
            }
        } catch (Exception e) {
            log.error("巨量广告获取access_token 异常：{}", ExceptionUtils.getThrowables(e));
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            return r;
        }
    }


    /***
     * 授权成功 用户重新触发充值
     * @author aofaming
     * @date 2024/1/6 18:52
     * @param userId

     */
    public void userReissueRecharge(String userId, String accountType, String agentType) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("userId", Long.parseLong(userId));
        paramMap.put("accountType", accountType);
        paramMap.put("agentType", agentType);
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
        String data = JsonUtils.toJson(paramMap);
        try {
            String result = HttpClientUtils.doPost(baseConfig.oceanUserReissueRechargeUrl, data, headers);
        } catch (Exception e) {
            log.error("授权成功 用户重新触发充值 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public Boolean isAuth(String userId, String agentType) {
        try {
            if (StringUtils.isBlank(userId) || StringUtils.isBlank(agentType)) {
                throw new OutServiceException(ExceptionEnum.PARAM_ERROR);
            }
            if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
                return redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId));
            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
                return redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId));
            } else {
                throw new OutServiceException(ExceptionEnum.PARAM_ERROR);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("巨量广告判断是否授权 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    /***
     * 判断代理商余额是否充足
     * @author aofaming
     * @date 2024/1/8 13:59
     * @param accessToken
     * @param advertiserId
     * @param amount

     */
    public void checkAccountBalance(String accessToken, Long advertiserId, BigDecimal amount) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", advertiserId);
        String url = baseConfig.oceanAdGetAccountBalanceUrl + "?advertiser_id=" + advertiserId;
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject getbalanceResult = resultJson.getJSONObject("data");
                BigDecimal validBalance = getbalanceResult.getBigDecimal("valid_balance");
                //若代理商可用余额小于转账余额
                if (validBalance.compareTo(amount) < 0) {
                    throw new OutServiceException(ExceptionEnum.BALANCE_ERROR);
                }
            } else {
                log.error("调用巨量查询代理商余额 返回失败！code:{},message:{}", code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量查询代理商余额 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

//    @Override
//    public String recharge(OceanAdRechargeReqVo reqVo) {
//        String userId = reqVo.getUserId();
//        String agentType = reqVo.getAgentType();
//
//        String accessToken = null;
//        Long agentId = null;
//        String agentName = null;
//        BigDecimal accountBalance = null;
//        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
//            }
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanAdSempleAgentId);
//            agentName = baseConfig.oceanAdSempleAgentName;
//            accountBalance = getAccountBalance(BaseConstant.AGENT_TYPE_SEMPLE, userId, agentId);
//        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
//            }
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanAdYoujiazeAgentId);
//            agentName = baseConfig.oceanAdYoujiazeAgentName;
//            accountBalance = getAccountBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, userId, agentId);
//        }
//
//        //判断代理商余额是否充足。
////        BigDecimal accountBalance = getAccountBalance(accessToken, agentId);
//        Map<String, Object> data = new HashMap<>();
//        Map<String, Object> getTransferFundMap = getTransferFund(accessToken, agentId);
//        if (!CollectionUtils.isEmpty(getTransferFundMap)) {
//            BigDecimal bidCreditValid = (BigDecimal) getTransferFundMap.get("bidCreditValid");
//            BigDecimal bidPrepayValid = (BigDecimal) getTransferFundMap.get("bidPrepayValid");
//            if (reqVo.getAmount().compareTo(bidCreditValid) < 0 || reqVo.getAmount().compareTo(bidCreditValid) == 0) {
//                data.put("transfer_type", BaseConstant.OCEAN_AD_TRANSFER_TYPE_CREDIT_BID);
//            } else if (reqVo.getAmount().compareTo(bidCreditValid) > 0 && (reqVo.getAmount().compareTo(bidPrepayValid) < 0 || reqVo.getAmount().compareTo(bidPrepayValid) == 0)) {
//                data.put("transfer_type", BaseConstant.OCEAN_AD_TRANSFER_TYPE_PREPAY_BID);
//            } else if (reqVo.getAmount().compareTo(bidCreditValid) > 0 && reqVo.getAmount().compareTo(bidCreditValid) > 0) {
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), "金额大于授信经济和预付竞价，余额不足");
//            }
//        } else {
//
//            throw new OutServiceException(ExceptionEnum.BALANCE_ERROR);
//        }
//        Map<String, String> header = new HashMap<>();
//        header.put("Content-Type", "application/json");
//        header.put("Access-Token", accessToken);
//
//        data.put("agent_id", agentId);
//        data.put("advertiser_id", reqVo.getAdvertiserId());
//        data.put("amount", reqVo.getAmount());
//        try {
//            String d = JsonUtils.toJson(data);
//            String result = HttpClientUtils.doPost(baseConfig.oceanAdRechargeUrl, d, header);
//            Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
//            BigDecimal code = (BigDecimal) resultMap.get("code");
//            String message = String.valueOf(resultMap.get("message"));
//            String requestId = String.valueOf(resultMap.get("request_id"));
//            if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
//                String resultData = String.valueOf(resultMap.get("data"));
//                Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
//                BigDecimal transactionSeq = (BigDecimal) resultDataMap.get("transaction_seq");
//                return generateScreenshot(agentId, reqVo.getAdvertiserId(), agentName, reqVo.getAdvertiserName(), transactionSeq.toString(), DecimalFormatUtils.formatData(reqVo.getAmount()), "加款");
//            } else {
//                log.error("用户:{}，调用巨量广告代理商转账 返回失败 code:{},message:{},requestId:{}", userId, code, message, requestId);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
//            }
//        } catch (OutServiceException e) {
//            throw e;
//        } catch (Exception e) {
//            log.error("调用巨量广告代理商转账 异常：{}", ExceptionUtils.getStackTrace(e));
//            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
//        }
//    }
//
//
//    @Override
//    public String refund(OceanAdRefundReqVo reqVo) {
//
//        String userId = reqVo.getUserId();
//        String agentType = reqVo.getAgentType();
//
//        String accessToken = null;
//        Long agentId = null;
//        String agentName = null;
//        BigDecimal accountBalance = null;
//        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
//            }
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanAdSempleAgentId);
//            agentName = baseConfig.oceanAdSempleAgentName;
//            accountBalance = getAccountBalance(BaseConstant.AGENT_TYPE_SEMPLE, userId, reqVo.getAdvertiserId());
//        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
//            }
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanAdYoujiazeAgentId);
//            agentName = baseConfig.oceanAdYoujiazeAgentName;
//            accountBalance = getAccountBalance(BaseConstant.AGENT_TYPE_YOUJIAZE, userId, reqVo.getAdvertiserId());
//        }
//
//        Map<String, Object> data = new HashMap<>();
//        Map<String, Object> getTransferFundMap = getTransferFund(accessToken, reqVo.getAdvertiserId());
//        if (!CollectionUtils.isEmpty(getTransferFundMap)) {
//            BigDecimal bidCreditValid = (BigDecimal) getTransferFundMap.get("bidCreditValid");
//            BigDecimal bidPrepayValid = (BigDecimal) getTransferFundMap.get("bidPrepayValid");
//            if (reqVo.getAmount().compareTo(bidCreditValid) < 0 || reqVo.getAmount().compareTo(bidCreditValid) == 0) {
//                data.put("transfer_type", BaseConstant.OCEAN_AD_TRANSFER_TYPE_CREDIT_BID);
//            } else if (reqVo.getAmount().compareTo(bidCreditValid) > 0 && (reqVo.getAmount().compareTo(bidPrepayValid) < 0 || reqVo.getAmount().compareTo(bidPrepayValid) == 0)) {
//                data.put("transfer_type", BaseConstant.OCEAN_AD_TRANSFER_TYPE_PREPAY_BID);
//            } else if (reqVo.getAmount().compareTo(bidCreditValid) > 0 && reqVo.getAmount().compareTo(bidCreditValid) > 0) {
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), "金额大于授信经济和预付竞价，余额不足");
//            }
//        } else {
//            throw new OutServiceException(ExceptionEnum.BALANCE_ERROR);
//        }
//        Map<String, String> header = new HashMap<>();
//        header.put("Content-Type", "application/json");
//        header.put("Access-Token", accessToken);
//
//        data.put("agent_id", agentId);
//        data.put("advertiser_id", reqVo.getAdvertiserId());
//        data.put("amount", reqVo.getAmount());
//        try {
//            String d = JsonUtils.toJson(data);
//            String result = HttpClientUtils.doPost(baseConfig.oceanAdRefundUrl, d, header);
//            Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
//            BigDecimal code = (BigDecimal) resultMap.get("code");
//            String message = String.valueOf(resultMap.get("message"));
//            String requestId = String.valueOf(resultMap.get("request_id"));
//            if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
//                String resultData = String.valueOf(resultMap.get("data"));
//                Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
//                BigDecimal transactionSeq = (BigDecimal) resultDataMap.get("transaction_seq");
//                return generateScreenshot(agentId, reqVo.getAdvertiserId(), agentName, reqVo.getAdvertiserName(), transactionSeq.toString(), DecimalFormatUtils.formatData(reqVo.getAmount()), "退款");
//            } else {
//                log.error("用户:{}，调用巨量广告代理商退款 返回失败 code:{},message:{},requestId:{}", userId, code, message, requestId);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
//            }
//        } catch (OutServiceException e) {
//            throw e;
//        } catch (Exception e) {
//            log.error("调用巨量广告代理商退款 异常：{}", ExceptionUtils.getStackTrace(e));
//            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
//        }
//    }


    public String createTransfer(String accessToken, Long agentId, Long accountId, List<Map<String, Object>> targetAccountList, String transferDirection) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("biz_request_no", UUidUtil.getUUid());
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
                return dataJson.getString("transfer_serial");
            } else {
                log.error("用户:{}，调用巨量广告发起转账（代理）返回失败 code:{},message:{}", code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告发起转账（代理） 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


//    public BigDecimal canTransferBalance(String accessToken, Long agentId, Long accountId, List<Long> targetAccountIdList, String transferDirection) {
//        Map<String, String> header = new HashMap<>();
//        header.put("Content-Type", "application/json");
//        header.put("Access-Token", accessToken);
//        try {
//            String url = baseConfig.oceanAdQueryCanTransferBalanceUrl + "?biz_request_no=" + UUidUtil.getUUid() + "&agent_id=" + agentId + "&account_id="
//                    + accountId + "&target_account_id_list=" + JsonUtils.toJson(targetAccountIdList) + "&transfer_direction=" + transferDirection;
//            String result = HttpClientUtils.doGet(url, header);
//            JSONObject resultJson = new JSONObject(result);
//            int code = resultJson.getInt("code");
//            String message = resultJson.getString("message");
//            String requestId = resultJson.getString("request_id");
//            if (code == 0) {
//                JSONObject dataJson = resultJson.getJSONObject("data");
//                JSONArray canTransferList = dataJson.getJSONArray("can_transfer_detail_list");
//                for (int i = 0; i < canTransferList.length(); i++) {
//                    int remitterAccountId = canTransferList.getJSONObject(i).getInt("remitter_account_id");
//                    JSONArray capitalList = canTransferList.getJSONObject(i).getJSONArray("capital_detail_list");
//                    for (int j = 0; j < capitalList.length(); j++) {
//                        String capital_type = capitalList.getJSONObject(j).getString("capital_type");
//                        if (capital_type.equals(BaseConstant.OCEAN_AD_TRANSFER_TYPE_PREPAY_UNIVERSAL)) {
//                            BigDecimal transferBalance = capitalList.getJSONObject(j).getBigDecimal("transfer_balance");
//                            return transferBalance;
//                        }
//                    }
//                }
//            } else {
//                log.error("用户:{}，调用巨量广告代理商退款 返回失败 code:{},message:{},requestId:{}", code, message, requestId);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
//            }
//        } catch (OutServiceException e) {
//            throw e;
//        } catch (Exception e) {
//            log.error("调用巨量广告代理商退款 异常：{}", ExceptionUtils.getStackTrace(e));
//            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
//        }
//        return BigDecimal.ZERO;
//    }

//    @Override
//    public List<OceanBatchRechargeRespVo> batchRecharge(OceanBatchRechargeReqVo reqVo) {
//        String userId = reqVo.getUserId();
//        List<RecharegReqVo> list = reqVo.getList();
//        List<OceanBatchRechargeRespVo> resultList = new ArrayList<>();
//
//        for (RecharegReqVo recharegReqVo : list) {
//
//            String agentType = recharegReqVo.getAgentType();
//            String accessToken = null;
//            Long agentId = null;
//            String agentName = null;
//            if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
//                if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
//                    throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
//                }
//                accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//                agentId = Long.parseLong(baseConfig.oceanAdSempleAgentId);
//                agentName = baseConfig.oceanAdSempleAgentName;
//            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
//                if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
//                    throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
//                }
//                accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//                agentId = Long.parseLong(baseConfig.oceanAdYoujiazeAgentId);
//                agentName = baseConfig.oceanAdYoujiazeAgentName;
//            }
//
//
//            //判断代理商余额是否充足
//            Map<String, Object> data = new HashMap<>();
//            Map<String, Object> getTransferFundMap = getTransferFund(accessToken, agentId);
//            if (!CollectionUtils.isEmpty(getTransferFundMap)) {
//                BigDecimal bidCreditValid = (BigDecimal) getTransferFundMap.get("bidCreditValid");
//                BigDecimal bidPrepayValid = (BigDecimal) getTransferFundMap.get("bidPrepayValid");
//                if (recharegReqVo.getAmount().compareTo(bidCreditValid) < 0 || recharegReqVo.getAmount().compareTo(bidCreditValid) == 0) {
//                    data.put("transfer_type", BaseConstant.OCEAN_AD_TRANSFER_TYPE_CREDIT_BID);
//                } else if (recharegReqVo.getAmount().compareTo(bidCreditValid) > 0 && (recharegReqVo.getAmount().compareTo(bidPrepayValid) < 0 || recharegReqVo.getAmount().compareTo(bidPrepayValid) == 0)) {
//                    data.put("transfer_type", BaseConstant.OCEAN_AD_TRANSFER_TYPE_PREPAY_BID);
//                } else if (recharegReqVo.getAmount().compareTo(bidCreditValid) > 0 && recharegReqVo.getAmount().compareTo(bidCreditValid) > 0) {
//                    throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), "金额大于授信经济和预付竞价，余额不足");
//                }
//            } else {
//                throw new OutServiceException(ExceptionEnum.BALANCE_ERROR);
//            }
//            Map<String, String> header = new HashMap<>();
//            header.put("Content-Type", "application/json");
//            header.put("Access-Token", accessToken);
//            data.put("agent_id", agentId);
//            data.put("advertiser_id", recharegReqVo.getAdvertiserId());
//            data.put("amount", recharegReqVo.getAmount());
//
//            try {
//                String d = JsonUtils.toJson(data);
//                String result = HttpClientUtils.doPost(baseConfig.oceanAdRechargeUrl, d, header);
//                Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
//                BigDecimal code = (BigDecimal) resultMap.get("code");
//                String message = String.valueOf(resultMap.get("message"));
//                String requestId = String.valueOf(resultMap.get("request_id"));
//                OceanBatchRechargeRespVo rs = new OceanBatchRechargeRespVo();
//                if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
//                    String resultData = String.valueOf(resultMap.get("data"));
//                    Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
//                    BigDecimal transactionSeq = (BigDecimal) resultDataMap.get("transaction_seq");
//                    String picUrl = generateScreenshot(agentId, recharegReqVo.getAdvertiserId(), agentName, recharegReqVo.getAdvertiserName(), transactionSeq.toString(), DecimalFormatUtils.formatData(recharegReqVo.getAmount()), "加款");
//
//                    rs.setCode(ResponseExceptionEnum.SUCCESS.getCode());
//                    rs.setMsg(ResponseExceptionEnum.SUCCESS.getMsg());
//                    rs.setRecordId(recharegReqVo.getRecordId());
//                    rs.setPicUrl(picUrl);
//                    resultList.add(rs);
//                } else {
//                    log.error("用户:{}，调用巨量广告代理商转账 返回失败 code:{},message:{},requestId:{}", userId, code, message, requestId);
//                    rs.setCode(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode());
//                    rs.setMsg(message);
//                    rs.setRecordId(recharegReqVo.getRecordId());
//                    resultList.add(rs);
//                }
//            } catch (Exception e) {
//                log.error("调用巨量广告代理商转账 异常：{}", ExceptionUtils.getStackTrace(e));
//                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
//            }
//        }
//        return resultList;
//    }

    public String generateScreenshot(Long agentId, Long advertierId, String agentName, String advertiserName, String transactionSeq, String amount, String transationType) {
        String transDate = DateUtils.dateTimeToStr(new Date());
        String day = DateUtils.dateToStr(new Date());
        String path = "transpic".concat(File.separator).concat(day);
        String allPath = baseConfig.oceanTransPicPath.concat(path);
        String filename = transactionSeq.concat(".html");
        String picName = transactionSeq.concat(".jpg");
        Map<String, String> modelMap = new HashMap<>();
        modelMap.put("transDate", transDate);
        modelMap.put("agentName", agentName);
        modelMap.put("advertierName", advertiserName);
        modelMap.put("transationType", transationType);
        modelMap.put("amount", amount);
        modelMap.put("agentId", agentId + "");
        modelMap.put("advertierId", String.valueOf(advertierId));
        FreemarkeTools.turnImage(FreemarkeTools.htmlText(modelMap), allPath, filename);
        String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
        String timestamp = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_LONG_FORMAT);
        String objectKey = day.concat("/").concat(timestamp).concat("/").concat(picName);

        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        log.info("tos参数 region:{}，endpoint:{},accessKey:{},secretKey:{}",region,endpoint,accessKey,secretKey);
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        FreemarkeTools.convert(allPath.concat(File.separator).concat(filename), allPath.concat(File.separator).concat(picName),tos,bucketName,objectKey,2);
        return tosVideoBucketDomain.concat(objectKey);
    }

    @Override
    public void batchRefreshToken() {
        log.info("调用巨量广告刷新refresh token 开始！");
        List<String> keys = redisUtils.scan("ocean:ad:accesstoken:*:*",-1);
        for (String key : keys) {
            refreshToken(key, 1);
        }
    }

    @Override
    public void refreshToken(String key, int retry) {
        String oldRefreshToken = redisUtils.hget(key, "refreshToken");
        Long agentId = Long.parseLong(redisUtils.hget(key, "agentId"));
        try {
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, BaseConstant.AGENT_TYPE_OCEAN_AD);
            if (agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                if (!CollectionUtils.isEmpty(agentConfigResult.getData())) {
                    AgentConfigInfoRespVo agentConfigInfo = agentConfigResult.getData().get(0);
                    JSONObject agentConfigJson = new JSONObject(agentConfigInfo.getConfig());
                    String appid = agentConfigJson.getString("appid");
                    String secret = agentConfigJson.getString("secret");
                    Map<String, String> header = new HashMap<>();
                    header.put("Content-Type", "application/json");
                    Map<String, Object> data = new HashMap<>();
                    data.put("app_id", appid);
                    data.put("secret", secret);
                    data.put("refresh_token", oldRefreshToken);
                    String d = JsonUtils.toJson(data);
                    String result = HttpClientUtils.doPost(baseConfig.oceanAdRefreshTokenUrl, d, header);
                    JSONObject jsonObject = new JSONObject(result);
                    int code = jsonObject.getInt("code");
                    String message = jsonObject.getString("message");
                    if (code == 0) {
                        JSONObject dataJson = jsonObject.getJSONObject("data");
                        String accessToken = dataJson.getString("access_token");
                        String refreshToken = dataJson.getString("refresh_token");
                        int exipreIn = dataJson.getInt("expires_in");
                        Long refreshTokenExpiresIn = dataJson.getLong("refresh_token_expires_in");
                        //设置到redis 缓存中
                        Map<String, String> tokenMap = new HashMap<>();
                        tokenMap.put("accessToken", accessToken);
                        tokenMap.put("refreshToken", refreshToken);
                        tokenMap.put("exipreIn", exipreIn + "");
                        tokenMap.put("refreshTokenExpiresIn", refreshTokenExpiresIn + "");
                        tokenMap.put("agentId", agentId + "");
                        redisUtils.hmset(key, tokenMap, exipreIn);
                    } else {
                        log.info("巨量广告刷新refresh token 接口返回code:{},message:{}, 重试！key:{}",code,message, key);
                        retry++;
                        if (retry > 5) {
                            //授权成功 更新一站式授权为 授权失败
                            oneStopAuthInfoFeignService.updateAuthStatusCode(agentId, null,BaseConstant.AGENT_TYPE_OCEAN_AD, BaseConstant.ONE_STOP_AUTH_STATUS_UNAUTHORIZED);
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新巨量广告刷新refresh token 接口，次数：{}", retry);
                        refreshToken(key, retry);
                    }
                } else {
                    log.error("授权时获取代理商配置信息为空！agentId:{}", agentId);
                }
            } else {
                log.error("授权时获取代理商配置信息异常！code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
            }
        } catch (Exception e) {
            log.error("调用巨量广告刷新refresh token 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public Map<String, Object> videoUpload(BatchVideoUploadReqVo reqVo) {

        String userId = reqVo.getUserId();
        Map<String, Object> resultMap = new HashMap<>();
        List<VideoUploadReqVo> videoList = reqVo.getList();

        for (VideoUploadReqVo v : videoList) {
            String agentType = v.getAgentType();
            String id = v.getId();
            String accessToken = null;
            if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
                if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
                }
                accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
                if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
                }
                accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
            }
            Map<String, String> header = new HashMap<>();
            header.put("Access-Token", accessToken);
            Map<String, Object> data = new HashMap<>();
            data.put("advertiser_id", v.getAdvertiserId());
            data.put("upload_type", BaseConstant.UPLOAD_TYPE_URL);
            data.put("filename", v.getFilename());
            data.put("video_url", v.getVideoUrl());
            data.put("is_aigc", Boolean.FALSE);
            try {
                String result = HttpClientUtils.doPostForm(baseConfig.oceanAdVideoUploadUrl, data, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                Result<VideoUploadRespVo> r = new Result<VideoUploadRespVo>();
                if (code == 0) {
                    r.setCode("" + code);
                    r.setMsg(message);
                    JSONObject dataJson = resultJson.getJSONObject("data");
                    VideoUploadRespVo videoUploadRespVo = new VideoUploadRespVo();
                    videoUploadRespVo.setVideoId(dataJson.getString("video_id"));
                    videoUploadRespVo.setSize(dataJson.getInt("size"));
                    videoUploadRespVo.setWidth(dataJson.getInt("width"));
                    videoUploadRespVo.setHeight(dataJson.getInt("height"));
                    videoUploadRespVo.setVideoUrl(dataJson.getString("video_url"));
                    videoUploadRespVo.setDuration(dataJson.getInt("duration"));
                    videoUploadRespVo.setMaterialId(dataJson.getInt("material_id"));
                    r.setData(videoUploadRespVo);
                    resultMap.put(id, r);
                } else {
                    log.error("调用巨量广告上传视频素材接口返回失败！返回code:{},message:{}", code, message);
                    r.setCode("" + code);
                    r.setMsg(message);
                    resultMap.put(id, r);
                }
            } catch (Exception e) {
                log.error("调用巨量广告上传视频素材接口 异常：{}", ExceptionUtils.getThrowables(e));
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
            }
        }

        return resultMap;
    }

    @Override
    public Map<String, Object> imgUpload(BatchImgUploadReqVo reqVo) {
        String userId = reqVo.getUserId();
        Map<String, Object> resultMap = new HashMap<>();
        List<ImgUploadReqVo> list = reqVo.getList();
        for (ImgUploadReqVo i : list) {
            String agentType = i.getAgentType();
            String id = i.getId();
            String accessToken = null;
            if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
                if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
                }
                accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
                if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
                }
                accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
            }

            Map<String, String> header = new HashMap<>();
            header.put("Access-Token", accessToken);
            Map<String, Object> data = new HashMap<>();
            data.put("advertiser_id", i.getAdvertiserId());
            data.put("upload_type", BaseConstant.UPLOAD_TYPE_URL);
            data.put("filename", i.getFilename());
            data.put("image_url", i.getImageUrl());
            data.put("is_aigc", Boolean.FALSE);
            try {
                String result = HttpClientUtils.doPostForm(baseConfig.oceanAdImgUploadUrl, data, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                String requestId = resultJson.getString("request_id");
                Result<ImgUploadRespVo> r = new Result<ImgUploadRespVo>();
                if (code == 0) {
                    r.setCode("" + code);
                    r.setMsg(message);
                    JSONObject dataJson = resultJson.getJSONObject("data");
                    ImgUploadRespVo imgUploadRespVo = new ImgUploadRespVo();
                    imgUploadRespVo.setId(dataJson.getString("id"));
                    imgUploadRespVo.setSize(dataJson.getInt("size"));
                    imgUploadRespVo.setWidth(dataJson.getInt("width"));
                    imgUploadRespVo.setHeight(dataJson.getInt("height"));
                    imgUploadRespVo.setUrl(dataJson.getString("url"));
                    imgUploadRespVo.setFormat(dataJson.getString("format"));
                    imgUploadRespVo.setSignature(dataJson.getString("signature"));
                    imgUploadRespVo.setMaterialId(dataJson.getLong("material_id"));
                    r.setData(imgUploadRespVo);
                    resultMap.put(id, r);
                } else {
                    log.error("调用巨量广告上传图片素材接口返回失败！返回code:{},message:{},requestId:{}", code, message, requestId);
                    r.setCode("" + code);
                    r.setMsg(message);
                    resultMap.put(id, r);
                }

            } catch (OutServiceException e) {
                throw e;
            } catch (Exception e) {
                log.error("调用巨量广告上传图片素材接口 异常：{}", ExceptionUtils.getThrowables(e));
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
            }
        }
        return resultMap;
    }

    @Override
    public String[] deleteVideo(DeleteVideoReqVo reqVo) {
        String userId = reqVo.getUserId();
        String agentType = reqVo.getAgentType();
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", Long.parseLong(reqVo.getAdvertiserId()));
        if (!CollectionUtils.isEmpty(reqVo.getVideoIdList())) {
            data.put("video_ids", reqVo.getVideoIdList());
        }
        if (!CollectionUtils.isEmpty(reqVo.getMaterialIdList())) {
            data.put("material_ids", reqVo.getMaterialIdList());
        }
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanAdDeleteVideoUrl, d, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                if (dataJson.has("fail_video_ids")) {
                    JSONArray failVideoIds = dataJson.getJSONArray("fail_video_ids");
                    String[] failIds = new String[failVideoIds.length()];
                    for (int i = 0; i < failVideoIds.length(); i++) {
                        failIds[i] = failVideoIds.getString(i);
                    }
                    return failIds;
                } else if (dataJson.has(" fail_material_ids")) {
                    JSONArray failVideoIds = dataJson.getJSONArray("fail_material_ids");
                    String[] failIds = new String[failVideoIds.length()];
                    for (int i = 0; i < failVideoIds.length(); i++) {
                        failIds[i] = failVideoIds.getString(i);
                    }
                    return failIds;
                } else {
                    return new String[0];
                }
            } else {
                log.error("调用巨量广告批量删除视频素材接口返回失败！返回code:{},message:{}", code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告批量删除视频素材接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public String[] deleteImage(DeleteImgReqVo reqVo) {
        String userId = reqVo.getUserId();
        String agentType = reqVo.getAgentType();

        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", Long.parseLong(reqVo.getAdvertiserId()));
        data.put("image_ids", reqVo.getImageIdList());
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanAdDeleteImgUrl, d, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray failImgIds = dataJson.getJSONArray("fail_image_ids");
                String[] failIds = new String[failImgIds.length()];
                for (int i = 0; i < failImgIds.length(); i++) {
                    failIds[i] = failImgIds.getString(i);
                }
                return failIds;
            } else {
                log.error("调用巨量广告批量删除图片素材接口返回失败！返回code:{},message:{}", code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告批量删除图片素材接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    /***
     * 判断代理商余额是否充足
     * @author aofaming
     * @date 2024/1/8 13:59
     * @param
     * @param advertiserId
     * @param

     */
    public BigDecimal getAccountBalance(String agentType, String userId, Long advertiserId) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", advertiserId);
        String url = baseConfig.oceanAdGetAccountBalanceUrl + "?advertiser_id=" + advertiserId;
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject getbalanceResult = resultJson.getJSONObject("data");
                BigDecimal validBalance = getbalanceResult.getBigDecimal("valid_balance");
                BigDecimal grant = getbalanceResult.getBigDecimal("grant");
                return validBalance.subtract(grant);
            } else {
                log.error("调用巨量查询代理商余额 返回失败！code:{},message:{}", code, message);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
                return BigDecimal.ZERO;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量查询代理商余额 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    /***
     * 判断代理商可转余额
     * @author aofaming
     * @date 2024/1/8 13:59
     * @param accessToken
     * @param advertiserId
     * @param

     */
    public Map<String, Object> getTransferFund(String accessToken, Long advertiserId) {
        Map<String, Object> resultMap = new HashMap<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", advertiserId);
        String url = baseConfig.oceanAdGetTransferFundUrl + "?advertiser_id=" + advertiserId;
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject getbalanceResult = resultJson.getJSONObject("data");
                //竞价授信可转余额(单位元)
                BigDecimal bidCreditValid = getbalanceResult.getBigDecimal("bid_credit_valid");
                //预付-竞价专用金额(元)
                BigDecimal bidPrepayValid = getbalanceResult.getBigDecimal("bid_prepay_valid");

                resultMap.put("bidCreditValid", bidCreditValid);
                resultMap.put("bidPrepayValid", bidPrepayValid);
                return resultMap;
            } else {
                log.error("调用巨量查询代理商余额 返回失败！code:{},message:{}", code, message);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
                return resultMap;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量查询代理商余额 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public List<QueryAdvAcctInfoRespVo> queryAccountInfo(String accessToken, List<Long> accountIds){
        List<QueryAdvAcctInfoRespVo> advAcctInfoList = new ArrayList<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        String url = baseConfig.oceanAdQueryAdvertiserInfoUrl + "?account_ids=" + JsonUtils.toJson(accountIds);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject data = resultJson.getJSONObject("data");
                if (data == null){
                    return advAcctInfoList;
                }
                JSONArray accountDetailJsonArray = data.getJSONArray("account_detail_list");
                if (accountDetailJsonArray == null || accountDetailJsonArray.isEmpty()){
                    return advAcctInfoList;
                }
                for (Object o : accountDetailJsonArray) {
                    QueryAdvAcctInfoRespVo queryAdvAcctInfoRespVo = new QueryAdvAcctInfoRespVo();
                    JSONObject accountDetailJson = (JSONObject) o;
                    queryAdvAcctInfoRespVo.setAdvertiserId(accountDetailJson.optLong("advertiser_id"));
                    queryAdvAcctInfoRespVo.setAdvertiserName(accountDetailJson.optString("advertiser_name"));
                    queryAdvAcctInfoRespVo.setAdvertiserStatus( accountDetailJson.optString("advertiser_status"));
                    queryAdvAcctInfoRespVo.setFirstIndustryName(accountDetailJson.optString("first_industry_name"));
                    queryAdvAcctInfoRespVo.setSecondIndustryName( accountDetailJson.optString("second_industry_name"));
                    queryAdvAcctInfoRespVo.setCreateTime(accountDetailJson.optString("create_time"));
                    queryAdvAcctInfoRespVo.setBindTime(accountDetailJson.optString("bind_time"));
                    queryAdvAcctInfoRespVo.setSelfOperationTag(accountDetailJson.optString("self_operation_tag"));
                    queryAdvAcctInfoRespVo.setFirstAgentCompanyName(accountDetailJson.optString("first_agent_company_name"));
                    queryAdvAcctInfoRespVo.setFirstAgentCompanyId(accountDetailJson.optLong("first_agent_company_id"));
                    queryAdvAcctInfoRespVo.setFirstAgentName(accountDetailJson.optString("first_agent_name"));
                    queryAdvAcctInfoRespVo.setFirstAgentId(accountDetailJson.optLong("first_agent_id"));
                    queryAdvAcctInfoRespVo.setAdvCompanyName(accountDetailJson.optString("adv_company_name"));
                    queryAdvAcctInfoRespVo.setAdvCompanyId(accountDetailJson.optLong("adv_company_id"));
                    queryAdvAcctInfoRespVo.setCustomerSaleName(accountDetailJson.optString("customer_sale_name"));
                    queryAdvAcctInfoRespVo.setAuthExpireDate(accountDetailJson.optString("auth_expire_date"));
                    queryAdvAcctInfoRespVo.setContactName(accountDetailJson.optString("contact_name"));
                    queryAdvAcctInfoRespVo.setOptimizerId(accountDetailJson.optLong("optimizer_id"));
                    queryAdvAcctInfoRespVo.setOptimizerName(accountDetailJson.optString("optimizer_name"));
                    queryAdvAcctInfoRespVo.setCollaborators(accountDetailJson.optJSONArray("collaborators").toString());
                    queryAdvAcctInfoRespVo.setBrandOptimizerId(accountDetailJson.optLong("brand_optimizer_id"));
                    queryAdvAcctInfoRespVo.setBrandOptimizerName(accountDetailJson.optString("brand_optimizer_name"));
                    queryAdvAcctInfoRespVo.setBrandCollaborators(accountDetailJson.optJSONArray("brand_collaborators").toString());
                    queryAdvAcctInfoRespVo.setSaleId(accountDetailJson.optLong("sale_id"));
                    queryAdvAcctInfoRespVo.setSaleName(accountDetailJson.optString("sale_name"));
                    advAcctInfoList.add(queryAdvAcctInfoRespVo);
                }
            } else {
                log.error("调用巨量广告主查询账户信息 返回失败！code:{},message:{}", code, message);
                return null;
            }
        } catch (Exception e) {
            log.error("调用巨量广告主查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            return null;
        }
        return advAcctInfoList;
    }

    @Override
    public GetAdvAcctInfoRespVo getAccountInfo(String agentType, String userId, Long advertiserId) {
        String accessToken = null;
        GetAdvAcctInfoRespVo advAcctInfo = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.AD_TOKEN_EXPIRE);
            }
            accessToken = redisUtils.hget(BaseConstant.OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        List<AccountInfoBean> acctList = new ArrayList<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        List<Long> advList = new ArrayList<>();
        advList.add(advertiserId);
        String url = baseConfig.oceanAdGetAccountInfoUrl + "?advertiser_ids=" + JsonUtils.toJson(advList);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONArray getAccountInfoArray = resultJson.getJSONArray("data");
                JSONObject acctInfo = getAccountInfoArray.getJSONObject(0);
                if (acctInfo.length() > 0) {
                    advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setStatus(acctInfo.getString("status"));
                    advAcctInfo.setFirstIndustryName(acctInfo.getString("first_industry_name"));
                    advAcctInfo.setSecondIndustryName(acctInfo.getString("second_industry_name"));
                    advAcctInfo.setName(acctInfo.getString("name"));
                    return advAcctInfo;
                } else {
                    return null;
                }
            } else {
                log.error("调用巨量广告查询账户信息 返回失败！code:{},message:{}", code, message);
                return null;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }



    @Override
    public List<GetAdvAcctInfoRespVo> getAccountInfo(String accessToken, List<Long> advList,Long corporateId,
                                                     String openUserId, String groupName, String custName, TransferTypeEnum typeEnum, int retry) {
        List<GetAdvAcctInfoRespVo> resultList = null;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        String url = baseConfig.oceanAdGetAccountInfoUrl + "?advertiser_ids=" + JsonUtils.toJson(advList);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONArray getAccountInfoArray = resultJson.getJSONArray("data");
                resultList= new ArrayList<>();
                for(int i=0;i<getAccountInfoArray.length();i++){
                    JSONObject acctInfo =getAccountInfoArray.getJSONObject(i);
                    GetAdvAcctInfoRespVo advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setStatus(acctInfo.getString("status"));
                    advAcctInfo.setAccountId(acctInfo.getLong("id"));
                    advAcctInfo.setFirstIndustryName(acctInfo.getString("first_industry_name"));
                    advAcctInfo.setSecondIndustryName(acctInfo.getString("second_industry_name"));
                    advAcctInfo.setName(acctInfo.getString("name"));
                    advAcctInfo.setCompany(acctInfo.getString("company"));
                    resultList.add(advAcctInfo);
                }
                return resultList;
            } else {
                retry++;
                if(retry>5){
                    feishuMessageTemplateUtil.sendGetAcctInfoFailMsg(corporateId,openUserId,groupName,custName,typeEnum,"code:"+code+",message:"+message);
                    return null;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                return getAccountInfo(accessToken, advList,corporateId, openUserId, groupName, custName, typeEnum,retry);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public GetAdvAcctInfoRespVo getAccountInfo(String accessToken, Long advertiserId) {
        GetAdvAcctInfoRespVo advAcctInfo = null;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        List<Long> advList = new ArrayList<>();
        advList.add(advertiserId);
        String url = baseConfig.oceanAdGetAccountInfoUrl + "?advertiser_ids=" + JsonUtils.toJson(advList);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONArray getAccountInfoArray = resultJson.getJSONArray("data");
                JSONObject acctInfo = getAccountInfoArray.getJSONObject(0);
                if (acctInfo.length() > 0) {
                    advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setStatus(acctInfo.getString("status"));
                    advAcctInfo.setFirstIndustryName(acctInfo.getString("first_industry_name"));
                    advAcctInfo.setSecondIndustryName(acctInfo.getString("second_industry_name"));
                    advAcctInfo.setName(acctInfo.getString("name"));
                    advAcctInfo.setCompany(acctInfo.getString("company"));
                    advAcctInfo.setCode(code);
                    advAcctInfo.setMessage(message);
                    return advAcctInfo;
                } else {
                    advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setCode(code);
                    advAcctInfo.setMessage(message);
                    return advAcctInfo;
                }
            } else {
                log.error("调用巨量广告查询账户信息 返回失败！code:{},message:{}", code, message);
                advAcctInfo = new GetAdvAcctInfoRespVo();
                advAcctInfo.setCode(code);
                advAcctInfo.setMessage(message);
                return advAcctInfo;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量广告查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    /***
     * 判断代理商余额是否充足
     * @author aofaming
     * @date 2024/1/8 13:59
     * @param accessToken
     * @param advertiserId
     * @param

     */
    public QueryTransferBalance queryTransferBalance(String agentType, String accessToken, Long advertiserId) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        // 创建一个新的UUID
        UUID uuid = UUID.randomUUID();

        String agent_id = "";
        if (BaseConstant.AGENT_TYPE_SEMPLE.equals(agentType)) {
            agent_id = baseConfig.oceanAdSempleAgentId;
        } else if (BaseConstant.AGENT_TYPE_YOUJIAZE.equals(agentType)) {
            agent_id = baseConfig.oceanAdYoujiazeAgentId;
        }
        // 将UUID转换为字符串
        String uuidString = uuid.toString();
        String url = baseConfig.qianchuanQueryTransferBalance + "?biz_request_no=" + uuidString + "&agent_id=" + agent_id + "&account_id_list=[" + advertiserId + "]";
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject returnData = resultJson.getJSONObject("data");
                JSONArray accont_amount_detail_list = returnData.getJSONArray("accont_amount_detail_list");
                JSONObject accont_amount_detail = accont_amount_detail_list.getJSONObject(0);
                BigDecimal deposit_amount = accont_amount_detail.getBigDecimal("deposit_amount");
                BigDecimal total_transfer_amount = accont_amount_detail.getBigDecimal("total_transfer_amount");


                BigDecimal account_balance = total_transfer_amount.subtract(deposit_amount);
                deposit_amount = deposit_amount.divide(new BigDecimal(100));
                total_transfer_amount = total_transfer_amount.divide(new BigDecimal(100));
                account_balance = account_balance.divide(new BigDecimal(100));
                QueryTransferBalance queryTransferBalance = new QueryTransferBalance();
                queryTransferBalance.setAccount_balance(account_balance);
                queryTransferBalance.setDeposit_amount(deposit_amount);
                queryTransferBalance.setTotal_transfer_amount(total_transfer_amount);
                return queryTransferBalance;
            } else {
                log.error("调用巨量AD查询账户余额 返回失败！code:{},message:{}", code, message);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);

                QueryTransferBalance queryTransferBalance = new QueryTransferBalance();
                queryTransferBalance.setAccount_balance(new BigDecimal(0));
                queryTransferBalance.setDeposit_amount(new BigDecimal(0));
                queryTransferBalance.setTotal_transfer_amount(new BigDecimal(0));
                return queryTransferBalance;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量AD查询账户余额 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}
