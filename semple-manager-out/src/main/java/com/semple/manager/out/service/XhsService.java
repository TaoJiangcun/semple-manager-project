package com.semple.manager.out.service;

/**
 * @author zengzhewen
 * @date 2025/5/6 14:52
 * @description: 小红书
 */
public interface XhsService {

    /**
     * 授权回调
     */
    void authCallBack(String code, String appId);

    /**
     * 刷新token
     * @param appId
     * @return
     */
    String refreshToken(String appId);

    String getToken(String appId);

}
