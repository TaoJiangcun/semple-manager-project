package com.semple.manager.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName FeishuConfig
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/30 19:23
 * @Version 1.0
 */
@Configuration
public class FeishuConfig {


    /***星裴 飞书机器人Appid**/
    @Value("${feishu.robot.semple.appId}")
    public String feishuRobotSempleAppId;

    /***星裴 飞书机器人App secret**/
    @Value("${feishu.robot.semple.appSecret}")
    public String feishuRobotSempleAppSecret;


    /***博芯 飞书机器人Appid**/
    @Value("${feishu.robot.boxin.appId}")
    public String feishuRobotBoxinAppId;

    /***博芯 飞书机器人App secret**/
    @Value("${feishu.robot.boxin.appSecret}")
    public String feishuRobotBoxinAppSecret;

    /***accessToken **/
    @Value("${feishu.getTenantAccessTokenUrl}")
    public String feishuGetTenantAccessTokenUrl;

    @Value("${feishu.getAppAccessTokenUrl}")
    public String getAppAccessTokenUrl;

    @Value("${feishu.getUserAccessTokenUrl}")
    public String getUserAccessTokenUrl;

    @Value("${feishu.getUserRefreshTokenUrl}")
    public String getUserRefreshTokenUrl;

    @Value("${feishu.getLoginUserInfoUrl}")
    public String getLoginUserInfoUrl;

    @Value("${feishu.getUserInfoUrl}")
    public String getUserInfoUrl;

    @Value("${feishu.getApprovalsUrl}")
    public String getApprovalsUrl;

    @Value("${feishu.getCreateApprovalInstancesUrl}")
    public String getCreateApprovalInstancesUrl;

    @Value("${feishu.getSubscribeApprovalUrl}")
    public String getSubscribeApprovalUrl;

    @Value("${feishu.getUnSubscribeApprovalUrl}")
    public String getUnsubscribeApprovalUrl;

    @Value("${feishu.getApprovalFileUploadUrl}")
    public String getApprovalFileUploadUrl;

    @Value("${feishu.getApprovalInstanceUrl}")
    public String getApprovalInstanceUrl;
}
