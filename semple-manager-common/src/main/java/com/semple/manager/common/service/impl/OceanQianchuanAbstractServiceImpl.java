package com.semple.manager.common.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.AccountInfoBean;
import com.semple.manager.common.entity.CapitalDetailBean;
import com.semple.manager.common.entity.QueryTransferBalance;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanQianchuanService;
import com.semple.manager.common.util.*;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.feign.base.OneStopAuthInfoFeignService;
import com.semple.manager.out.vo.req.*;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import lombok.extern.slf4j.Slf4j;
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
 * @ClassName OceanQianchuanServiceImpl
 * @Description 巨量千川接口service
 * @Author aofaming
 * @Date 2023/12/6 10:27
 * @Version 1.0
 */
@Service
@Slf4j
public  class OceanQianchuanAbstractServiceImpl implements OceanQianchuanService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private AgentConfigInfoFeignService agentConfigInfoFeignService;

    @Autowired
    private OneStopAuthInfoFeignService oneStopAuthInfoFeignService;


    @Override
    public Result getAccessToken(String state, String authCode) {
        Result r = new Result();
        String userId = state.split("_")[1];
        String authUser = state.split("_")[2];
        Long agentId = Long.parseLong(state.split("_")[0]);
        try {
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN);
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
                    String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, userId);
                    data.put("grant_type", "auth_code");
                    data.put("auth_code", authCode);
                    String d = JsonUtils.toJson(data);
                    String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanAccessTokenUrl, d, header);
                    JSONObject resultJson = new JSONObject(result);
                    int code = resultJson.getInt("code");
                    String message = resultJson.getString("message");
                    String requestId = resultJson.getString("request_id");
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

                        //授权成功  更新一站式授权为 已授权
                        oneStopAuthInfoFeignService.updateAuthStatusCode(agentId, authUser,BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN, BaseConstant.ONE_STOP_AUTH_STATUS_AUTHORIZED);
                        r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                        r.setMsg("授权成功");
                        return r;
                    } else {
                        log.error("{}用户授权失败！失败原因：code:{}，message:{},requestId:{}", userId, code, message, requestId);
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
            log.error("巨量千川获取access_token 异常：{}", ExceptionUtils.getThrowables(e));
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
            if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
                return redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId));
            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
                return redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId));
            } else {
                throw new OutServiceException(ExceptionEnum.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("巨量千川判断是否授权 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public void batchRefreshToken() {
        log.info("调用巨量千川刷新refresh token 开始！");
        List<String> keys = redisUtils.scan("ocean:qianchuan:accesstoken:*:*",-1);
        for (String key : keys) {
            refreshToken(key, 1);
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
        String url = baseConfig.oceanQianchuanGetAccountWalletUrl + "?advertiser_id=" + advertiserId;
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject getbalanceResult = resultJson.getJSONObject("data");
                BigDecimal total_balance_abs = getbalanceResult.getBigDecimal("total_balance_abs");
                BigDecimal totalBalance = total_balance_abs.divide(new BigDecimal(10000));
                //若代理商可用余额小于转账余额
                if (totalBalance.compareTo(amount) < 0) {
                    throw new OutServiceException(ExceptionEnum.BALANCE_ERROR);
                }
            } else {
                log.error("调用巨量千川查询账户余额 返回失败！code:{},message:{}", code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川查询账户余额 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public void refreshToken(String key, int retry) {
        String oldRefreshToken = redisUtils.hget(key, "refreshToken");
        Long agentId = Long.parseLong(redisUtils.hget(key, "agentId"));
        try {
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN);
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
                    data.put("grant_type", "refresh_token");
                    data.put("refresh_token", oldRefreshToken);
                    String d = JsonUtils.toJson(data);
                    String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanRefreshTokenUrl, d, header);
                    JSONObject jsonObject = new JSONObject(result);
                    int code = jsonObject.getInt("code");
                    String message = jsonObject.getString("message");
                    if (code == 0) {
                        JSONObject resultData = jsonObject.getJSONObject("data");
                        String accessToken = resultData.getString("access_token");
                        String refreshToken = resultData.getString("refresh_token");
                        Long exipreIn = resultData.getLong("expires_in");
                        Long refreshTokenExpiresIn = resultData.getLong("refresh_token_expires_in");
                        //设置到redis 缓存中
                        Map<String, String> tokenMap = new HashMap<>();
                        tokenMap.put("accessToken", accessToken);
                        tokenMap.put("refreshToken", refreshToken);
                        tokenMap.put("exipreIn", exipreIn + "");
                        tokenMap.put("refreshTokenExpiresIn", refreshTokenExpiresIn + "");
                        tokenMap.put("agentId", agentId + "");
                        redisUtils.hmset(key, tokenMap, exipreIn.intValue());
                    } else {
                        log.info("巨量千川刷新refresh token 接口返回code:{},message:{},重试！key:{}",code,message,key);
                        retry++;
                        if (retry > 5) {
                            //授权成功 更新一站式授权为 授权失败
                            oneStopAuthInfoFeignService.updateAuthStatusCode(agentId, null,BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN, BaseConstant.ONE_STOP_AUTH_STATUS_UNAUTHORIZED);
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新巨量千川刷新refresh token 接口，次数：{}", retry);
                        refreshToken(key, retry);
                    }
                } else {
                    log.error("授权时获取代理商配置信息为空！agentId:{}", agentId);
                }
            } else {
                log.error("授权时获取代理商配置信息异常！code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
            }
        } catch (Exception e) {
            log.error("调用巨量千川刷新refresh token 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

//    @Override
//    public List<OceanBatchRechargeRespVo> batchRecharge(OceanBatchRechargeReqVo reqVo) {
//
//        String userId = reqVo.getUserId();
//        List<RecharegReqVo> list = reqVo.getList();
//        List<OceanBatchRechargeRespVo> resultList = new ArrayList<>();
//        for (RecharegReqVo recharegReqVo : list) {
//
//            String agentType = recharegReqVo.getAgentType();
//            String accessToken = null;
//
//            Long agentId = null;
//            String agentName = null;
//            if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
//                if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
//                    throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
//                }
//                //从redis缓存中获取用户 accesstoken
//                accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//                agentId = Long.parseLong(baseConfig.oceanQianchuanSempleAgentId);
//                agentName = baseConfig.oceanQianchuanSempleAgentName;
//            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
//                if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
//                    throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
//                }
//                //从redis缓存中获取用户 accesstoken
//                accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//                agentId = Long.parseLong(baseConfig.oceanQianchuanYoujiazegAgentId);
//                agentName = baseConfig.oceanQianchuanYoujiazegAgentName;
//            }
//
//            //检查代理商可用余额
//            checkAccountBalance(accessToken, agentId, recharegReqVo.getAmount());
//            Map<String, String> header = new HashMap<>();
//            header.put("Content-Type", "application/json");
//            header.put("Access-Token", accessToken);
//            Map<String, Object> data = new HashMap<>();
//            data.put("account_id", recharegReqVo.getAdvertiserId());
//            data.put("agent_id", agentId);
//            data.put("transfer_type", BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_GENERAL);
//            data.put("amount", recharegReqVo.getAmount());
//            try {
//                String d = JsonUtils.toJson(data);
//                String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanFundTransferSeqCreateUrl, d, header);
//                Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
//                BigDecimal code = (BigDecimal) resultMap.get("code");
//                String message = String.valueOf(resultMap.get("message"));
//                String requestId = String.valueOf(resultMap.get("request_id"));
//                OceanBatchRechargeRespVo rs = new OceanBatchRechargeRespVo();
//                if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
//                    String resultData = String.valueOf(resultMap.get("data"));
//                    Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
//                    BigDecimal transferSeq = (BigDecimal) resultDataMap.get("transfer_seq");
//
//                    String picUrl = transferCommit(transferSeq, agentId, accessToken, userId, recharegReqVo.getAdvertiserId(),
//                            agentName, recharegReqVo.getAdvertiserName(), DecimalFormatUtils.formatData(recharegReqVo.getAmount()));
//
//                    rs.setCode(ResponseExceptionEnum.SUCCESS.getCode());
//                    rs.setMsg(ResponseExceptionEnum.SUCCESS.getMsg());
//                    rs.setRecordId(recharegReqVo.getRecordId());
//                    rs.setPicUrl(picUrl);
//                    resultList.add(rs);
//                } else {
//                    log.error("用户:{}，调用巨量千川创建转账交易号(方舟) 返回失败 code:{},message:{},requestId:{}", userId, code, message, requestId);
//                    rs.setCode(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode());
//                    rs.setMsg(message);
//                    rs.setRecordId(recharegReqVo.getRecordId());
//                    resultList.add(rs);
//                }
//            } catch (OutServiceException e) {
//                throw e;
//            } catch (Exception e) {
//                log.error("调用巨量千川批量转账 异常：{}", ExceptionUtils.getThrowables(e));
//                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
//            }
//        }
//        return resultList;
//    }
//
//    @Override
//    public String recharge(OceanQianchuanRechargeReqVo reqVo) {
//        String userId = reqVo.getUserId();
//        String agentType = reqVo.getAgentType();
//        String accessToken = null;
//
//        Long agentId = null;
//        String agentName = null;
//        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
//            }
//
//            //从redis缓存中获取用户 accesstoken
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanQianchuanSempleAgentId);
//            agentName = baseConfig.oceanQianchuanSempleAgentName;
//        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
//            }
//            //从redis缓存中获取用户 accesstoken
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanQianchuanYoujiazegAgentId);
//            agentName = baseConfig.oceanQianchuanYoujiazegAgentName;
//        }
//
//        //检查代理商可用余额
////        checkAccountBalance(accessToken, agentId, reqVo.getAmount());
//
//        QueryTransferBalance queryTransferBalance = queryTransferBalance(agentType, accessToken, agentId);
//
//        Map<String, Object> data = new HashMap<>();
//
//        BigDecimal prepayBiddingDb = null;
//        BigDecimal prepayGeneralDb = null;
//
//        if (queryTransferBalance != null) {
//            List<CapitalDetailBean> capitalList = queryTransferBalance.getCapitalList();
//            for (CapitalDetailBean cd : capitalList) {
//                if (cd.getCapitalType().equals(BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_BIDDING)) {
//                    prepayBiddingDb = cd.getTransferBalance();
//                } else if (cd.getCapitalType().equals(BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_GENERAL)) {
//                    prepayGeneralDb = cd.getTransferBalance();
//                }
//            }
//        }
//
//        if (prepayBiddingDb != null && (prepayBiddingDb.compareTo(reqVo.getAmount()) > 0 || prepayBiddingDb.compareTo(reqVo.getAmount()) == 0)) {
//            data.put("transfer_type", BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_BIDDING);
//        } else if (prepayBiddingDb != null && prepayGeneralDb != null && prepayBiddingDb.compareTo(reqVo.getAmount()) < 0 &&
//                (prepayGeneralDb.compareTo(reqVo.getAmount()) > 0 || prepayGeneralDb.compareTo(reqVo.getAmount()) == 0)) {
//            data.put("transfer_type", BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_GENERAL);
//        } else {
//            data.put("transfer_type", BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_BIDDING);
//        }
//        Map<String, String> header = new HashMap<>();
//        header.put("Content-Type", "application/json");
//        header.put("Access-Token", accessToken);
//
//        data.put("account_id", reqVo.getAdvertiserId());
//        data.put("agent_id", agentId);
//
//        data.put("amount", reqVo.getAmount());
//        try {
//            String d = JsonUtils.toJson(data);
//            String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanFundTransferSeqCreateUrl, d, header);
//            Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
//            BigDecimal code = (BigDecimal) resultMap.get("code");
//            String message = String.valueOf(resultMap.get("message"));
//            String requestId = String.valueOf(resultMap.get("request_id"));
//            if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
//                String resultData = String.valueOf(resultMap.get("data"));
//                Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
//                BigDecimal transferSeq = (BigDecimal) resultDataMap.get("transfer_seq");
//                return transferCommit(transferSeq, agentId, accessToken, userId, reqVo.getAdvertiserId(), agentName,
//                        reqVo.getAdvertiserName(), DecimalFormatUtils.formatData(reqVo.getAmount()));
//            } else {
//                log.error("用户:{}，调用巨量千川创建交易号(方舟) 返回失败 code:{},message:{},requestId:{}", userId, code, message, requestId);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
//            }
//        } catch (OutServiceException e) {
//            throw e;
//        } catch (Exception e) {
//            log.error("调用巨量千川转账 异常：{}", ExceptionUtils.getThrowables(e));
//            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
//        }
//    }
//
//
//    @Override
//    public String refund(OceanQianchuanRefundReqVo reqVo) {
//        String userId = reqVo.getUserId();
//        String agentType = reqVo.getAgentType();
//        String accessToken = null;
//
//        Long agentId = null;
//        String agentName = null;
//        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
//            }
//            //查询部门负责人token是否失效
//
//
//            //从redis缓存中获取用户 accesstoken
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanQianchuanSempleAgentId);
//            agentName = baseConfig.oceanQianchuanSempleAgentName;
//        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
//            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
//                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
//            }
//
//            //从redis缓存中获取用户 accesstoken
//            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
//            agentId = Long.parseLong(baseConfig.oceanQianchuanYoujiazegAgentId);
//            agentName = baseConfig.oceanQianchuanYoujiazegAgentName;
//        }
//
//        //检查客户广告账户可用余额
////        checkAccountBalance(accessToken, reqVo.getAdvertiserId(), reqVo.getAmount());
//
//        QueryTransferBalance queryTransferBalance = queryTransferBalance(agentType, accessToken, reqVo.getAdvertiserId());
//
//        Map<String, Object> data = new HashMap<>();
//
//        BigDecimal prepayBiddingDb = null;
//        BigDecimal prepayGeneralDb = null;
//
//        if (queryTransferBalance != null) {
//            List<CapitalDetailBean> capitalList = queryTransferBalance.getCapitalList();
//            for (CapitalDetailBean cd : capitalList) {
//                if (cd.getCapitalType().equals(BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_BIDDING)) {
//                    prepayBiddingDb = cd.getTransferBalance();
//                } else if (cd.getCapitalType().equals(BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_GENERAL)) {
//                    prepayGeneralDb = cd.getTransferBalance();
//                }
//            }
//        }
//        if (prepayBiddingDb != null && (prepayBiddingDb.compareTo(reqVo.getAmount()) > 0 || prepayBiddingDb.compareTo(reqVo.getAmount()) == 0)) {
//            data.put("transfer_type", BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_BIDDING);
//        } else if (prepayBiddingDb != null && prepayGeneralDb != null && prepayBiddingDb.compareTo(reqVo.getAmount()) < 0 &&
//                (prepayGeneralDb.compareTo(reqVo.getAmount()) > 0 || prepayGeneralDb.compareTo(reqVo.getAmount()) == 0)) {
//            data.put("transfer_type", BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_GENERAL);
//        } else {
//            data.put("transfer_type", BaseConstant.OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_BIDDING);
//        }
//        Map<String, String> header = new HashMap<>();
//        header.put("Content-Type", "application/json");
//        header.put("Access-Token", accessToken);
//        data.put("account_id", reqVo.getAdvertiserId());
//        data.put("agent_id", agentId);
//        data.put("amount", reqVo.getAmount());
//        try {
//            String d = JsonUtils.toJson(data);
//            String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanRefundTransferSeqCreateUrl, d, header);
//            Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
//            BigDecimal code = (BigDecimal) resultMap.get("code");
//            String message = String.valueOf(resultMap.get("message"));
//            String requestId = String.valueOf(resultMap.get("request_id"));
//            if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
//                String resultData = String.valueOf(resultMap.get("data"));
//                Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
//                BigDecimal transferSeq = (BigDecimal) resultDataMap.get("refund_seq");
//                return refundtransferCommit(transferSeq, agentId, accessToken, userId, reqVo.getAdvertiserId(), agentName,
//                        reqVo.getAdvertiserName(), DecimalFormatUtils.formatData(reqVo.getAmount()));
//            } else {
//                log.error("用户:{}，调用巨量千川创建退款交易号(方舟) 返回失败 code:{},message:{},requestId:{}", userId, code, message, requestId);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
//            }
//        } catch (OutServiceException e) {
//            throw e;
//        } catch (Exception e) {
//            log.error("调用巨量千川退款异常：{}", ExceptionUtils.getThrowables(e));
//            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
//        }
//    }


    /***
     * 提交转账交易号（方舟）
     * @author aofaming
     * @date 2023/12/6 14:40
     * @param transferSeq
     * @param agentId
     * @param accessToken
     * @param userId
     * @return BigDecimal
     */
    private String transferCommit(BigDecimal transferSeq, Long agentId, String accessToken, String userId, Long acctountId, String agentName, String advertiserName, String amount) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("agent_id", agentId);
        data.put("transfer_seq", transferSeq);
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanFundTransferSeqCommitUrl, d, header);
            Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
            BigDecimal code = (BigDecimal) resultMap.get("code");
            String message = String.valueOf(resultMap.get("message"));
            if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
                String resultData = String.valueOf(resultMap.get("data"));
                Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
                BigDecimal tSeq = (BigDecimal) resultDataMap.get("transfer_seq");

                //生成转账图片
                return generateScreenshot(agentId, acctountId, agentName, advertiserName, transferSeq.toString(), amount, "加款");
            } else {
                log.error("用户:{}，调用巨量千川提交转账交易号（方舟） 返回失败 code:{},message:{}", userId, code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川提交转账交易号（方舟） 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    /***
     * 提交转账交易号（方舟）
     * @author aofaming
     * @date 2023/12/6 14:40
     * @param transferSeq
     * @param agentId
     * @param accessToken
     * @param userId
     * @return BigDecimal
     */
    private String refundtransferCommit(BigDecimal transferSeq, Long agentId, String accessToken, String userId, Long acctountId,
                                        String agentName, String advertiserName, String amount) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("agent_id", agentId);
        data.put("refund_seq", transferSeq);
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanRefundTransferSeqCommitUrl, d, header);
            Map<String, Object> resultMap = JsonUtils.fromJsonMapDeserializer(result, Map.class);
            BigDecimal code = (BigDecimal) resultMap.get("code");
            String message = String.valueOf(resultMap.get("message"));
            String requestId = String.valueOf(resultMap.get("request_id"));
            if (BaseConstant.OCEAN_SUCCESS_CODE.compareTo(code) == 0) {
                String resultData = String.valueOf(resultMap.get("data"));
                Map<String, Object> resultDataMap = JsonUtils.fromJsonMapDeserializer(resultData, Map.class);
                BigDecimal tSeq = (BigDecimal) resultDataMap.get("transfer_seq");

                //生成转账图片
                return generateScreenshot(agentId, acctountId, agentName, advertiserName, transferSeq.toString(), amount, "退款");
            } else {
                log.error("用户:{}，调用巨量千川提交退款交易号（方舟） 返回失败 code:{},message:{},requestId:{}", userId, code, message, requestId);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川提交退款交易号（方舟） 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    public String generateScreenshot(Long agentId, Long advertierId, String agentName, String advertiserName, String transactionSeq,
                                     String amount, String transationType) {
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
        modelMap.put("agentId", String.valueOf(agentId));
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
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        FreemarkeTools.convert(allPath.concat(File.separator).concat(filename), allPath.concat(File.separator).concat(picName),tos,bucketName,objectKey,2);
        return tosVideoBucketDomain.concat(objectKey);
    }

    @Override
    public List<IndustryRespVo> getIndustryList(Integer level, String userId, String agentType) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }

        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {

        }
        return null;
    }

    @Override
    public Map<String, Object> videoUpload(BatchVideoUploadReqVo reqVo) {
        String userId = reqVo.getUserId();

        Map<String, Object> resultMap = new HashMap<>();
        List<VideoUploadReqVo> list = reqVo.getList();

        for (VideoUploadReqVo v : list) {
            String agentType = v.getAgentType();
            String id = v.getId();
            String accessToken = null;
            if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
                if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
                }
                //从redis缓存中获取用户 accesstoken
                accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
                if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
                }
                //从redis缓存中获取用户 accesstoken
                accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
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
                String result = HttpClientUtils.doPostForm(baseConfig.oceanQianchuanVideoUploadUrl, data, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                Result<VideoUploadRespVo> r = new Result<>();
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
                    log.error("调用巨量千川上传视频素材接口返回失败！返回code:{},message:{}", code, message);
                    r.setCode("" + code);
                    r.setMsg(message);
                    resultMap.put(id, r);
                }
            } catch (OutServiceException e) {
                throw e;
            } catch (Exception e) {
                log.error("调用巨量千川上传视频素材接口 异常：{}", ExceptionUtils.getThrowables(e));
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
                if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
                }
                //从redis缓存中获取用户 accesstoken
                accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
            } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
                if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                    throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
                }
                //从redis缓存中获取用户 accesstoken
                accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
            }

            Map<String, String> header = new HashMap<>();
            header.put("Access-Token", accessToken);
            Map<String, Object> data = new HashMap<>();
            data.put("advertiser_id", i.getAdvertiserId());
            data.put("upload_type", BaseConstant.UPLOAD_TYPE_URL);
            data.put("image_url", i.getImageUrl());
            data.put("filename", i.getFilename());
            data.put("is_aigc", Boolean.FALSE);
            try {
                String result = HttpClientUtils.doPostForm(baseConfig.oceanQianchuanImgUploadUrl, data, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                Result<ImgUploadRespVo> r = new Result<>();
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
                    log.error("调用巨量千川上传图片素材接口返回失败！返回code:{},message:{},requestId:{}", code, message);
                    r.setCode("" + code);
                    r.setMsg(message);
                    resultMap.put(id, r);
                }
            } catch (OutServiceException e) {
                throw e;
            } catch (Exception e) {
                log.error("调用巨量千川上传图片素材接口 异常：{}", ExceptionUtils.getThrowables(e));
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
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", Long.parseLong(reqVo.getAdvertiserId()));
        data.put("video_ids", reqVo.getVideoIdList());
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanDeleteVideoUrl, d, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray failVideoIds = dataJson.getJSONArray("fail_video_ids");
                String[] failIds = new String[failVideoIds.length()];
                for (int i = 0; i < failVideoIds.length(); i++) {
                    failIds[i] = failVideoIds.getString(i);
                }
                return failIds;
            } else {
                log.error("调用巨量千川批量删除视频素材接口返回失败！返回code:{},message:{}", code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川批量删除视频素材接口 异常：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public String[] deleteImage(DeleteImgReqVo reqVo) {
        String userId = reqVo.getUserId();
        String agentType = reqVo.getAgentType();
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", Long.parseLong(reqVo.getAdvertiserId()));
        data.put("image_ids", reqVo.getImageIdList());
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(baseConfig.oceanQianchuanDeleteImgUrl, d, header);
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
                log.error("调用巨量千川批量删除图片素材接口返回失败！返回code:{},message:{}", code, message);
                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川批量删除图片素材接口 异常：{}", ExceptionUtils.getThrowables(e));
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
    public BigDecimal getAccountBalance(String agentType, String userId, Long advertiserId) {
        String accessToken = null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", advertiserId);
        String url = baseConfig.oceanQianchuanGetAccountWalletUrl + "?advertiser_id=" + advertiserId;

        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject getbalanceResult = resultJson.getJSONObject("data");
                BigDecimal total_balance_abs = getbalanceResult.getBigDecimal("total_balance_abs"); //账户总余额
                BigDecimal grant_balance = getbalanceResult.getBigDecimal("grant_balance");  //赠款余额
                BigDecimal totalBalance = total_balance_abs.divide(new BigDecimal(100000));
                BigDecimal grantBalance = grant_balance.divide(new BigDecimal(100000));
                return totalBalance.subtract(grantBalance);
            } else {
                log.error("调用巨量千川查询账户余额 返回失败！code:{},message:{}", code, message);
//                throw new OutServiceException(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), message);
                return BigDecimal.ZERO;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川查询账户余额 异常：{}", ExceptionUtils.getStackTrace(e));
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
    public QueryTransferBalance queryTransferBalance(Long agentId, String accessToken, Long advertiserId) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        // 创建一个新的UUID
        UUID uuid = UUID.randomUUID();

        // 将UUID转换为字符串
        String uuidString = uuid.toString();
        String url = baseConfig.qianchuanQueryTransferBalance + "?biz_request_no=" + uuidString + "&agent_id=" + agentId + "&account_id_list=[" + advertiserId + "]";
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


                JSONArray capitalArray = accont_amount_detail.getJSONArray("capital_detail_list");

                List<CapitalDetailBean> capitalList = new ArrayList<>();
                for (int i = 0; i < capitalArray.length(); i++) {
                    CapitalDetailBean cd = new CapitalDetailBean();
                    cd.setCapitalType(capitalArray.getJSONObject(i).getString("capital_type"));
                    cd.setTransferBalance(capitalArray.getJSONObject(i).getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                    capitalList.add(cd);
                }
                BigDecimal account_balance = total_transfer_amount.subtract(deposit_amount);
                deposit_amount = deposit_amount.divide(new BigDecimal(100));
                total_transfer_amount = total_transfer_amount.divide(new BigDecimal(100));
                account_balance = account_balance.divide(new BigDecimal(100));
                QueryTransferBalance queryTransferBalance = new QueryTransferBalance();
                queryTransferBalance.setAccount_balance(account_balance);
                queryTransferBalance.setDeposit_amount(deposit_amount);
                queryTransferBalance.setTotal_transfer_amount(total_transfer_amount);
                queryTransferBalance.setCapitalList(capitalList);
                return queryTransferBalance;
            } else {
                log.error("调用巨量千川查询账户余额 返回失败！code:{},message:{},requestId:{}", code, message);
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
            log.error("调用巨量千川查询账户余额 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public GetAdvAcctInfoRespVo getAccountInfo(String agentType, String userId, Long advertiserId) {
        String accessToken = null;
        GetAdvAcctInfoRespVo advAcctInfo=null;
        if (agentType.equals(BaseConstant.AGENT_TYPE_SEMPLE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        } else if (agentType.equals(BaseConstant.AGENT_TYPE_YOUJIAZE)) {
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }else if(agentType.equals(BaseConstant.AGENT_TYPE_BOXIN)){
            if (!redisUtils.exists(BaseConstant.OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY.concat(userId))) {
                throw new OutServiceException(ExceptionEnum.QIANCHUAN_TOKEN_EXPIRE);
            }
            //从redis缓存中获取用户 accesstoken
            accessToken = redisUtils.hget(BaseConstant.OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY.concat(userId), "accessToken");
        }
        List<AccountInfoBean> acctList = new ArrayList<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        List<Long> advList = new ArrayList<>();
        advList.add(advertiserId);
        String url = baseConfig.oceanQianchuanGetAccountInfoUrl + "?advertiser_ids=" + JsonUtils.toJson(advList);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONArray getAccountInfoArray = resultJson.getJSONArray("data");
                if (getAccountInfoArray.length() > 0) {
                    JSONObject acctInfo = getAccountInfoArray.getJSONObject(0);
                    advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setStatus(acctInfo.getString("status"));
                    advAcctInfo.setFirstIndustryName(acctInfo.getString("first_industry_name"));
                    advAcctInfo.setSecondIndustryName(acctInfo.getString("second_industry_name"));
                    return advAcctInfo;
                } else {
                    return null;
                }
            } else {
                log.error("调用巨量千川查询账户信息 返回失败！code:{},message:{},requestId:{}", code, message);
                return null;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public GetAdvAcctInfoRespVo getAccountInfo(String accessToken, Long advertiserId) {
        GetAdvAcctInfoRespVo advAcctInfo;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        List<Long> advList = new ArrayList<>();
        advList.add(advertiserId);
        String url = baseConfig.oceanQianchuanGetAccountInfoUrl + "?advertiser_ids=" + JsonUtils.toJson(advList);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONArray getAccountInfoArray = resultJson.getJSONArray("data");
                if (getAccountInfoArray.length() > 0) {
                    JSONObject acctInfo = getAccountInfoArray.getJSONObject(0);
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
                log.error("调用巨量千川查询账户信息 返回失败！code:{},message:{}", code, message);
                advAcctInfo = new GetAdvAcctInfoRespVo();
                advAcctInfo.setCode(code);
                advAcctInfo.setMessage(message);
                return advAcctInfo;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量千川查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}
