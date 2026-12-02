package com.semple.manager.common.service.feishu.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.CorporateRespVo;
import com.semple.manager.common.config.FeishuConfig;
import com.semple.manager.common.service.feishu.FeishuAuthService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.feign.base.CorporateConfigFeignService;
import com.semple.manager.feign.base.CorporateFeignService;
import com.semple.manager.out.vo.req.FeiShuGetUserAccessToken;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName FeishuAuthServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/30 19:10
 * @Version 1.0
 */
@Service
@Slf4j
public class FeishuAuthServiceImpl implements FeishuAuthService {

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private CorporateConfigFeignService corporateConfigFeignService;

    @Autowired
    private CorporateFeignService corporateFeignService;

    @Override
    public Map<String, Object> getTenantAccessToken(String appId, String appSecret) {
        Map<String, Object> resp = new HashMap<>();
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            Map<String, Object> data = new HashMap<>();
            data.put("app_id", appId);
            data.put("app_secret", appSecret);
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(feishuConfig.feishuGetTenantAccessTokenUrl, d, headers);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String msg = resultJson.getString("msg");
            if (code == 0) {
                resp.put("tenantAccessToken", resultJson.getString("tenant_access_token"));
                resp.put("expire", resultJson.getInt("expire"));
                return resp;
            } else {
                log.error("获取飞书接口access token 失败，返回code ：{},msg:{}", code, msg);
                return resp;
            }
        } catch (Exception e) {
            log.error("获取飞书接口access token 异常：{}", ExceptionUtils.getThrowables(e));
        }
        return resp;
    }

    @Override
    public Map<String, Object> getAppAccessToken(String appid, String appSecret) {
        Map<String, Object> resp = new HashMap<>();
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        Map<String, String> data = new HashMap<>();
        data.put("app_id", appid);
        data.put("app_secret", appSecret);
        String request = JsonUtils.toJson(data);
        try {
            String result = HttpClientUtils.doPost(feishuConfig.getAppAccessTokenUrl, request, headers);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String msg = resultJson.getString("msg");
            if (code == 0) {
                resp.put("appAccessToken", resultJson.getString("app_access_token"));
                resp.put("expire", resultJson.getInt("expire"));
                return resp;
            }
            log.error("获取飞书appAccessToken错误code{},msg{}", code, msg);
        } catch (IOException e) {
            log.error("获取飞书appAccessToken异常e {}", ExceptionUtils.getThrowables(e));
        }
        return resp;
    }

    @Override
    public Map<String, String> getUserAccessToken(String appAccessToken, String code) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + appAccessToken);
        Map<String, String> data = new HashMap<>();
        data.put("grant_type", "authorization_code");
        data.put("code", code);
        String request = JsonUtils.toJson(data);
        try {
            String result = HttpClientUtils.doPost(feishuConfig.getUserAccessTokenUrl, request, headers);
            JSONObject resultJson = new JSONObject(result);
            int respCode = resultJson.getInt("code");
            String msg = resultJson.getString("message");
            if (respCode == 0) {
                JSONObject dataRep = resultJson.getJSONObject("data");
                Map<String, String> token = new HashMap<>();
                token.put("access_token", dataRep.getString("access_token"));
                token.put("refresh_token", dataRep.getString("refresh_token"));
                return token;
            }
            log.error("获取飞书user_access_token错误code{},msg{}", respCode, msg);
        } catch (IOException e) {
            log.error("获取飞书user_access_token异常e {}", ExceptionUtils.getThrowables(e));
        }
        return Collections.emptyMap();
    }

    @Override
    public Map<String, String> refreshUserAccessToken(String appAccessToken, String refreshToken) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + appAccessToken);
        Map<String, String> data = new HashMap<>();
        data.put("grant_type", "refresh_token");
        data.put("refresh_token", refreshToken);
        String request = JsonUtils.toJson(data);
        try {
            String result = HttpClientUtils.doPost(feishuConfig.getUserRefreshTokenUrl, request, headers);
            JSONObject resultJson = new JSONObject(result);
            int respCode = resultJson.getInt("code");
            String msg = resultJson.getString("message");
            if (respCode == 0) {
                JSONObject repData = resultJson.getJSONObject("data");
                Map<String, String> token = new HashMap<>();
                token.put("access_token", repData.getString("access_token"));
                token.put("refresh_token", repData.getString("refresh_token"));
                return token;
            }
            log.error("刷新飞书user_access_token错误code{},msg{}", respCode, msg);
        } catch (IOException e) {
            log.error("刷新飞书user_access_token异常e {}", ExceptionUtils.getThrowables(e));
        }
        return Collections.emptyMap();
    }

    @Override
    public FeiShuUserInfoRespVo getLoginUserInfo(String userAccessToken) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + userAccessToken);
        try {
            String result = HttpClientUtils.doGet(feishuConfig.getLoginUserInfoUrl, headers);
            JSONObject resultJson = new JSONObject(result);
            int respCode = resultJson.getInt("code");
            String msg = resultJson.getString("msg");
            if (respCode == 0) {
                JSONObject userInfo = resultJson.getJSONObject("data");
                FeiShuUserInfoRespVo feiShuUserInfoRespVo = new FeiShuUserInfoRespVo();
                feiShuUserInfoRespVo.setOpenID(userInfo.getString("open_id"));
                feiShuUserInfoRespVo.setName(userInfo.getString("name"));
                feiShuUserInfoRespVo.setAvatarUrl(userInfo.getString("avatar_url"));
                feiShuUserInfoRespVo.setEmail(userInfo.getString("email"));
                feiShuUserInfoRespVo.setMobile(userInfo.getString("mobile").substring(3));
                return feiShuUserInfoRespVo;
            }
            log.error("获取用户信息错误code{},msg{}", respCode, msg);
        } catch (IOException e) {
            log.error("获取用户信息异常e {}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    @Async
    public void BatchRefreshAppAccessToken() {
        log.info("BatchRefreshAppAccessToken开始执行");
        // 获取所有公司
        Result<List<CorporateRespVo>> corporateResp = corporateFeignService.find();
        if (corporateResp.getData()==null || corporateResp.getData().isEmpty()) {
            log.error("获取公司信息失败");
            return;
        }
        corporateResp.getData().forEach(corporateRespVo -> {
            // 判断当前key是否存在
            String appAccessTokenGet = redisUtils.get(String.format(RedisKeyConstant.FEISHU_APP_ACCESS_TOKEN_KEY, corporateRespVo.getId()));
            // 获取剩余时间
            Long ttl = redisUtils.ttl(String.format(RedisKeyConstant.FEISHU_APP_ACCESS_TOKEN_KEY, corporateRespVo.getId()));
            if (!StringUtils.hasLength(appAccessTokenGet) || ttl <= 180L) {
                // 不能存在执行，获取token
                Result<CorporateConfigRespVo> appConfigInfo = corporateConfigFeignService.selectOne(corporateRespVo.getId(), "APP_CONFIG_INFO");
                if (appConfigInfo.getData() == null || !StringUtils.hasLength(appConfigInfo.getData().getConfig())) {
                    return;
                }
                JSONObject appConfig = new JSONObject(appConfigInfo.getData().getConfig());
                Map<String, Object> appAccessToken = this.getAppAccessToken(appConfig.getString("appId"), appConfig.getString("appSecret"));
                if (appAccessToken.isEmpty()) {
                    return;
                }
                redisUtils.set(String.format(RedisKeyConstant.FEISHU_APP_ACCESS_TOKEN_KEY, corporateRespVo.getId()),
                        appAccessToken.get("appAccessToken").toString(), Integer.parseInt(appAccessToken.get("expire").toString()));
            }
        });
        log.info("BatchRefreshAppAccessToken执行结束");
    }

    @Override
    @Async
    public void BatchRefreshUserAccessToken() {
        log.info("BatchRefreshUserAccessToken开始执行");
        // 获取所有飞书用户token,刷新
        List<String> scan = redisUtils.scan("feishu:token:*", -1);
        if (scan == null || scan.isEmpty()){
            return;
        }
       scan.forEach(key -> {
            String tokenStr = redisUtils.get(key);
            JSONObject tokenJson = new JSONObject(tokenStr);
            FeiShuGetUserAccessToken req = new FeiShuGetUserAccessToken();
            req.setRefreshAccessToken(tokenJson.getString("refresh_token"));
            String corporateId = key.split(":")[2];
            String appAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_APP_ACCESS_TOKEN_KEY, Long.parseLong(corporateId)));
            if (StringUtils.isEmpty(appAccessToken)) {
                log.error("获取飞书app_access_token失败，key:{}", key);
                return;
            }
            // 调用飞书获取新的token
            Map<String, String> mapResult = this.refreshUserAccessToken(appAccessToken, req.getRefreshAccessToken());
            if (mapResult.isEmpty()) {
                log.error("刷新飞书用户token失败，key:{}", key);
                redisUtils.delete(key);
                return;
            }
            redisUtils.set(key, JsonUtils.toJson(mapResult), 60 * 60 * 24 * 20);
        });
        log.info("BatchRefreshUserAccessToken执行结束");
    }

    @Override
    @Async
    public void BatchRefreshTenantAccessToken() {
        log.info("BatchRefreshTenantAccessToken开始执行");

        // 获取所有公司
        Result<List<CorporateRespVo>> corporateResp = corporateFeignService.find();
        if (corporateResp.getData() == null || corporateResp.getData().isEmpty()) {
            log.error("获取公司信息失败");
            return;
        }

        corporateResp.getData().forEach(corporateRespVo -> {
            // 判断当前token是否存在
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateRespVo.getId()));
            // 获取剩余时间
            Long ttl = redisUtils.ttl(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateRespVo.getId()));
            if (!StringUtils.hasLength(tenantAccessToken) || ttl <= 180L) {
                Result<CorporateConfigRespVo> appConfigInfo = corporateConfigFeignService.selectOne(corporateRespVo.getId(), "APP_CONFIG_INFO");
                if (appConfigInfo.getData() == null || !StringUtils.hasLength(appConfigInfo.getData().getConfig())) {
                    return;
                }
                JSONObject appConfig = new JSONObject(appConfigInfo.getData().getConfig());
                Map<String, Object> tenantAccessToken1 = this.getTenantAccessToken(appConfig.getString("appId"), appConfig.getString("appSecret"));
                if (tenantAccessToken1.isEmpty()) {
                    return;
                }
                redisUtils.set(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateRespVo.getId()),
                        tenantAccessToken1.get("tenantAccessToken").toString(), Integer.parseInt(tenantAccessToken1.get("expire").toString()));
            }
        });
        log.info("BatchRefreshTenantAccessToken执行结束");
    }

}
