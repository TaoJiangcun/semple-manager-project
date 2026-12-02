package com.semple.manager.out.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.feign.base.OneStopAuthInfoFeignService;
import com.semple.manager.out.service.XhsService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/5/6 14:52
 * @description: 小红书
 */
@Service
@Slf4j
public class XhsServiceImpl implements XhsService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private OneStopAuthInfoFeignService oneStopAuthInfoFeignService;

    @Autowired
    private BaseConfig baseConfig;

    @Override
    public void authCallBack(String code, String appId) {

        //根据appId获取secret
        Result<String> result = oneStopAuthInfoFeignService.querySecretByAppId(appId);
        if (!result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            log.error("获取授权信息失败，code:{},msg:{}", result.getCode(), result.getMsg());
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("app_id", appId);
        body.put("secret", result.getData());
        body.put("auth_code", code);
        String json = HttpUtil.post(baseConfig.xhsGetTokenUrl, JSONUtil.toJsonStr(body));

        JSONObject jsonObject = JSONUtil.parseObj(json);
        if (!jsonObject.getBool("success")) {
            log.error("获取小红书token失败，{}", jsonObject.getStr("msg"));
            oneStopAuthInfoFeignService.changeAuthStatusCode(appId, "UNAUTHORIZED", null, null);
            return;
        }

        JSONObject data = jsonObject.getJSONObject("data");
        String app_id = data.getStr("app_id");
        String access_token = data.getStr("access_token");
        Integer access_token_expires_in = data.getInt("access_token_expires_in");
        String refresh_token = data.getStr("refresh_token");
        Integer refresh_token_expires_in = data.getInt("refresh_token_expires_in");
        String user_id = data.getStr("user_id");
        String virtualSellerId = data.getStr("virtual_seller_id");

        oneStopAuthInfoFeignService.changeAuthStatusCode(appId, "AUTHORIZED", user_id, virtualSellerId);

        //缓存access_token
        redisUtils.set(String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, app_id), access_token, access_token_expires_in - 60);
        //缓存refresh_token
        redisUtils.set(String.format(RedisKeyConstant.XHS_AUTH_REFRESH_ACCESS_TOKEN_KEY, app_id), refresh_token, refresh_token_expires_in - 60);
    }

    @Override
    public String refreshToken(String appId) {
        String refreshTokenKey = String.format(RedisKeyConstant.XHS_AUTH_REFRESH_ACCESS_TOKEN_KEY, appId);
        log.info("刷新小红书token，refreshKey：{}", refreshTokenKey);
        if (!redisUtils.exists(refreshTokenKey)) {
            return null;
        }
        String refreshToken = redisUtils.get(refreshTokenKey);

        //根据appId获取secret
        Result<String> result = oneStopAuthInfoFeignService.querySecretByAppId(appId);
        if (!result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            log.error("获取授权信息失败，code:{},msg:{}", result.getCode(), result.getMsg());
            return null;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("app_id", appId);
        body.put("secret", result.getData());
        body.put("refresh_token", refreshToken);
        String json = HttpUtil.post(baseConfig.xhsRefreshTokenUrl, JSONUtil.toJsonStr(body));

        JSONObject jsonObject = JSONUtil.parseObj(json);
        if (!jsonObject.getBool("success")) {
            log.info("刷新小红书token，接口返回：{}", json);
            log.error("刷新小红书token失败，{}", jsonObject.getStr("msg"));
            oneStopAuthInfoFeignService.changeAuthStatusCode(appId, "UNAUTHORIZED", null, null);
            return null;
        }
        oneStopAuthInfoFeignService.changeAuthStatusCode(appId, "AUTHORIZED", null, null);

        JSONObject data = jsonObject.getJSONObject("data");

        //删除授权广告主账号，几千个 日志太长
        data.remove("approval_advertisers");
        log.info("刷新小红书token，接口返回：{}", JSONUtil.toJsonStr(jsonObject));

        String app_id = data.getStr("app_id");
        String access_token = data.getStr("access_token");
        Integer access_token_expires_in = data.getInt("access_token_expires_in");
        String refresh_token = data.getStr("refresh_token");
        Integer refresh_token_expires_in = data.getInt("refresh_token_expires_in");

        //缓存access_token
        redisUtils.set(String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, app_id), access_token, access_token_expires_in - 60);
        //缓存refresh_token
        redisUtils.set(String.format(RedisKeyConstant.XHS_AUTH_REFRESH_ACCESS_TOKEN_KEY, app_id), refresh_token, refresh_token_expires_in - 60);
        return access_token;
    }

    @Override
    public String getToken(String appId) {
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            return redisUtils.get(key);
        }
        return this.refreshToken(appId);
    }

}
