package com.semple.manager.out.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.service.impl.WechatAbstractServiceImpl;
import com.semple.manager.out.constants.OutBaseConstant;
import com.semple.manager.out.service.XhsService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName WechatServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/3/19 17:48
 * @Version 1.0
 */
@Service
@Slf4j
public class  WechatServiceImpl extends WechatAbstractServiceImpl {


    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private XhsService xhsService;

    @Override
    public String getXhsAccessToken(String appId) {
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            return redisUtils.get(key);
        }
        return xhsService.refreshToken(appId);
    }
}
