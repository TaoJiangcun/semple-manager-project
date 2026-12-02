package com.semple.manager.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName BaseConfig
 * @Description 基础配置类
 * @Author aofaming
 * @Date 2023/12/4 16:54
 * @Version 1.0
 */
@Configuration
public class BaseConfig {

    @Value("${feishu.getUserOrBotGroupListUrl}")
    public String getUserOrBotGroupListUrl;

    @Value("${feishu.getSendFeishuMessageUrl}")
    public String getSendFeishuMessageUrl;


    @Value("${feishu.getFeishuMessageUrl}")
    public String getFeishuMessageUrl;

    /***巨量广告 代理商星裴，开发者应用ID **/
    @Value("${out.ocean.ad.semple.appId}")
    public String oceanAdSempleAppId;


    /***巨量广告 代理商星裴，代理商ID **/
    @Value("${out.ocean.ad.semple.agentId}")
    public String oceanAdSempleAgentId;

    /***巨量广告 代理商星裴，代理商名称 **/
    @Value("${out.ocean.ad.semple.agentName}")
    public String oceanAdSempleAgentName;

    /***巨量广告 代理商星裴 开发者应用 密匙**/
    @Value("${out.ocean.ad.semple.secret}")
    public String oceanAdSempleSecret;


    /***巨量广告 代理商星裴 授权url**/
    @Value("${out.ocean.ad.semple.authUrl}")
    public String oceanAdSempleAuthUrl;

    /***巨量广告 代理商优嘉泽，开发者应用ID **/
    @Value("${out.ocean.ad.youjiaze.appId}")
    public String oceanAdYoujiazeAppId;

    /***巨量广告 代理商优嘉泽，代理商ID **/
    @Value("${out.ocean.ad.youjiaze.agentId}")
    public String oceanAdYoujiazeAgentId;

    /***巨量广告 代理商优嘉泽，代理商名称 **/
    @Value("${out.ocean.ad.youjiaze.agentName}")
    public String oceanAdYoujiazeAgentName;

    /***巨量广告 代理商优嘉泽 开发者应用 密匙**/
    @Value("${out.ocean.ad.youjiaze.secret}")
    public String oceanAdYoujiazeSecret;

    /***巨量广告 代理商优嘉泽 开发者应用 授权url**/
    @Value("${out.ocean.ad.youjiaze.authUrl}")
    public String oceanAdYoujiazeAuthUrl;

    /***巨量千川 代理商星裴 开发者应用ID **/
    @Value("${out.ocean.qianchuan.semple.appId}")
    public String oceanQianchuanSemplegAppId;

    /***巨量千川 代理商星裴 代理商ID **/
    @Value("${out.ocean.qianchuan.semple.agentId}")
    public String oceanQianchuanSempleAgentId;

    /***巨量千川 代理商星裴 代理商ID **/
    @Value("${out.ocean.qianchuan.semple.agentName}")
    public String oceanQianchuanSempleAgentName;

    /***巨量千川 代理商星裴 开发者应用 密匙**/
    @Value("${out.ocean.qianchuan.semple.secret}")
    public String oceanQianchuanSempleSecret;


    /***巨量千川 代理商星裴 开发者应用 授权url**/
    @Value("${out.ocean.qianchuan.semple.authUrl}")
    public String oceanQianchuanSempleAuthUrl;

    /***巨量千川 代理商星裴 开发者应用ID **/
    @Value("${out.ocean.qianchuan.youjiaze.appId}")
    public String oceanQianchuanYoujiazegAppId;

    /***巨量千川 代理商星裴 代理商ID **/
    @Value("${out.ocean.qianchuan.youjiaze.agentId}")
    public String oceanQianchuanYoujiazegAgentId;

    /***巨量千川 代理商星裴 代理商ID **/
    @Value("${out.ocean.qianchuan.youjiaze.agentName}")
    public String oceanQianchuanYoujiazegAgentName;

    /***巨量千川 代理商星裴 开发者应用 密匙**/
    @Value("${out.ocean.qianchuan.youjiaze.secret}")
    public String oceanQianchuanYoujiazeSecret;

    /***巨量千川 代理商星裴 开发者应用 授权url**/
    @Value("${out.ocean.qianchuan.youjiaze.authUrl}")
    public String oceanQianchuanYoujiazeAuthUrl;

    /***巨量千川 获取千川素材库图片**/
    @Value("${out.ocean.qianchuan.getGetImageMaterialUrl}")
    public String getGetImageMaterialUrl;

    /***巨量千川 获取千川素材库视频**/
    @Value("${out.ocean.qianchuan.getGetVideoMaterialUrl}")
    public String getGetVideoMaterialUrl;

    /***巨量广告获取access_token 接口 url**/
    @Value("${ocean.ad.accessTokenUrl}")
    public String oceanAdAccessTokenUrl;



    /***巨量广告 代理商博芯，开发者应用ID **/
    @Value("${out.ocean.ad.boxin.appId}")
    public String oceanAdBoxinAppId;

    /***巨量广告 代理商博芯，代理商ID **/
    @Value("${out.ocean.ad.boxin.agentId}")
    public String oceanAdBoxinAgentId;

    /***巨量广告 代理商博芯，代理商名称 **/
    @Value("${out.ocean.ad.boxin.agentName}")
    public String oceanAdBoxinAgentName;

    /***巨量广告 代理商博芯 开发者应用 密匙**/
    @Value("${out.ocean.ad.boxin.secret}")
    public String oceanAdBoxinSecret;

    /***巨量千川 代理商星裴 开发者应用ID **/
    @Value("${out.ocean.qianchuan.boxin.appId}")
    public String oceanQianchuanBoxinAppId;

    /***巨量千川 代理商星裴 代理商ID **/
    @Value("${out.ocean.qianchuan.boxin.agentId}")
    public String oceanQianchuanBoxinAgentId;

    /***巨量千川 代理商星裴 代理商ID **/
    @Value("${out.ocean.qianchuan.boxin.agentName}")
    public String oceanQianchuanBoxinAgentName;

    /***巨量千川 代理商星裴 开发者应用 密匙**/
    @Value("${out.ocean.qianchuan.boxin.secret}")
    public String oceanQianchuanBoxinSecret;

    /***巨量千川 代理商星裴 开发者应用 授权url**/
    @Value("${out.ocean.qianchuan.boxin.authUrl}")
    public String oceanQianchuanBoxinAuthUrl;


    /***巨量广告 代理商博芯 授权url**/
    @Value("${out.ocean.ad.boxin.authUrl}")
    public String oceanAdBoxinAuthUrl;


    /***巨量千川获取access_token 接口 url**/
    @Value("${ocean.qianchuan.accessTokenUrl}")
    public String oceanQianchuanAccessTokenUrl;

    /***巨量广告代理商转账 接口 url**/
    @Value("${ocean.ad.rechargeUrl}")
    public String oceanAdRechargeUrl;

    /***巨量广告代理商退款 接口 url**/
    @Value("${ocean.ad.refundUrl}")
    public String oceanAdRefundUrl;

    /***巨量广告 刷新Refresh Token 接口 url**/
    @Value("${ocean.ad.refreshTokenUrl}")
    public String oceanAdRefreshTokenUrl;


    /***巨量千川 刷新Refresh Token 接口 url**/
    @Value("${ocean.qianchuan.refreshTokenUrl}")
    public String oceanQianchuanRefreshTokenUrl;

    /***巨量千川 创建转账交易号（方舟） 接口 url**/
    @Value("${ocean.qianchuan.fundTransferSeqCreateUrl}")
    public String oceanQianchuanFundTransferSeqCreateUrl;

    /***巨量千川 提交转账交易号（方舟）接口 url**/
    @Value("${ocean.qianchuan.fundTransferSeqCommitUrl}")
    public String oceanQianchuanFundTransferSeqCommitUrl;


    /***巨量千川 创建转账交易号（方舟） 接口 url**/
    @Value("${ocean.qianchuan.refundTransferSeqCreateUrl}")
    public String oceanQianchuanRefundTransferSeqCreateUrl;

    /***巨量千川 提交转账交易号（方舟）接口 url**/
    @Value("${ocean.qianchuan.refundTransferSeqCommitUrl}")
    public String oceanQianchuanRefundTransferSeqCommitUrl;

    /***巨量千川 客户查询账号余额 接口 url**/
    @Value("${ocean.qianchuan.getAccountWalletUrl}")
    public String oceanQianchuanGetAccountWalletUrl;

    @Value("${ocean.qianchuan.queryTransferBalance}")
    public String qianchuanQueryTransferBalance;

    @Value("${ocean.ad.queryTransferBalance}")
    public String adQueryTransferBalance;


    /***巨量ad 客户查询账户可转余额 接口 url**/
    @Value("${ocean.ad.getTransferFundUrl}")
    public String oceanAdGetTransferFundUrl;


    /***巨量ad 客户查询账户可转余额 接口 url**/
    @Value("${ocean.qianchuan.getAccountBalanceUrl}")
    public String oceanQianchuanGetAccountBalanceUrl;


    /***巨量  获取行业列表 接口 url**/
    @Value("${ocean.getIndustryListUrl}")
    public String oceanGetIndustryListUrl;


    /***生成截图图片路径**/
    @Value("${out.ocean.transPicPath}")
    public String oceanTransPicPath;

    /***用户重新触发充值**/
    @Value("${feishu.userReissueRechargeUrl}")
    public String oceanUserReissueRechargeUrl;


    /***客户查询账号余额**/
    @Value("${ocean.ad.getAccountBalanceUrl}")
    public String oceanAdGetAccountBalanceUrl;

    /***连山 ad订阅数据库名**/
    @Value("${out.lianshan.ad.dbname}")
    public String lianshanAdDbname;

    /***连山 千川订阅数据库名**/
    @Value("${out.lianshan.qianchuan.dbname}")
    public String lianshanQianchuanDbname;

    /***连山 千川订阅数据库名**/
    @Value("${wechat.corpid}")
    public String wechatCorpid;


    /***连山 千川订阅数据库名**/
    @Value("${wechat.secret}")
    public String wechatSecret;


    /***连山 千川订阅数据库名**/
    @Value("${wechat.agentid}")
    public String wechatAgentid;


    /***连山 千川订阅数据库名**/
    @Value("${wechat.gettokenurl}")
    public String wechatGetokenUrl;


    /***连山 千川订阅数据库名**/
    @Value("${wechat.encodingaeskey}")
    public String wechatEncodingAeskey;


    /***转账短信Url**/
    @Value("${feishu.transferSmsUrl}")
    public String transferSmsUrl;

    /***bearerToken值**/
    @Value("${mail.bearerToken}")
    public String bearerToken;

    /***邮件连接失效发飞书消息**/
    @Value("${feishu.mailConnErrorSendMsgUrl}")
    public String mailConnErrorSendMsgUrl;

    /***添加企业微信群url**/
    @Value("${feishu.addWechatRoomUrl}")
    public String wechatAddWechatRoomUrl;


    /***获取备款地址url**/
    @Value("${feishu.getReserveAmountUrl}")
    public String feishuGetReserveAmountUrl;


    /***获取返点地址url**/
    @Value("${feishu.getReturnPointUrl}")
    public String feishuGetReturnPointUrl;

    /***获取客户信息地址url**/
    @Value("${feishu.getCustInfUrl}")
    public String feishuGetCustInfUrl;

    /***获取广告账户信息地址url**/
    @Value("${feishu.getAdvInfoUrl}")
    public String feishuGetAdvInfoUrl;

    /***添加企业微信发送消息url**/
    @Value("${wechat.sendMsgUrl}")
    public String wechatSendMsgUrl;

    /***获取账户信息 url**/
    @Value("${feishu.getAccountInfoUrl}")
    public String wechatGetAccountInfoUrl;

    /***获取退现金账户信息 url**/
    @Value("${feishu.getCashAccountInfoUrl}")
    public String wechatGetCashAccountInfoUrl;

    /***获取退款用户账户信息 url**/
    @Value("${feishu.getRefundAccountInfoUrl}")
    public String wechatGetRefundAccountInfoUrl;

    /***微信消息客户充值 url**/
    @Value("${feishu.custRechargeUrl}")
    public String wechatCustRechargeUrl;


    /***获取退款账户信息 url**/
    @Value("${feishu.custRefundReturnPointUrl}")
    public String wechatCustRefundReturnPointUrl;

    /***微信消息客户退款 url**/
    @Value("${feishu.custRefundUrl}")
    public String wechatCustRefundUrl;

    /***微信消息客户退款 url**/
    @Value("${feishu.custCashUrl}")
    public String wechatCustCashUrl;

    /***添加交易记录 url**/
    @Value("${feishu.addTransactionUrl}")
    public String feishuAddTransactionUrl;


    /***添加平台交易明细记录 url**/
    @Value("${feishu.addTransactionDetailUrl}")
    public String feishuAddTransactionDetailUrl;

    /***添加更新备款余额 url**/
    @Value("${feishu.updateReserveFundUrl}")
    public String feishuUpdateReserveFundUrl;

    /***微信发送环境 dev,pro,test**/
    @Value("${wechat.sendEnv}")
    public String wechatSendEnv;


    /***tos endpoint**/
    @Value("${tos.endpoint}")
    public String tosEndpoint;

    /***tos region**/
    @Value("${tos.region}")
    public String tosRegion;


    /***tos video-bucket域名**/
    @Value("${tos.video-bucket.domain}")
    public String tosVideoBucketDomain;

    /***tos 桶名称**/
    @Value("${tos.bucket.name}")
    public String tosBucketName;

    /***tos 文件临时目录**/
    @Value("${tos.tempPath}")
    public String tosTempPath;

    /***tos 文件下载临时目录**/
    @Value("${tos.downloadPath}")
    public String downloadPath;

    /***ad 图片上传url**/
    @Value("${ocean.ad.imgUploadUrl}")
    public String oceanAdImgUploadUrl;


    /***ad视频上传url**/
    @Value("${ocean.ad.videoUploadUrl}")
    public String oceanAdVideoUploadUrl;

    /***ad 批量图片删除url**/
    @Value("${ocean.ad.deleteImgUrl}")
    public String oceanAdDeleteImgUrl;


    /***ad 批量视频删除url**/
    @Value("${ocean.ad.deleteVideoUrl}")
    public String oceanAdDeleteVideoUrl;


    /***千川图片上传url**/
    @Value("${ocean.qianchuan.imgUploadUrl}")
    public String oceanQianchuanImgUploadUrl;


    /***千川视频上传url**/
    @Value("${ocean.qianchuan.videoUploadUrl}")
    public String oceanQianchuanVideoUploadUrl;


    /***千川 批量删除视频url**/
    @Value("${ocean.qianchuan.deleteVideoUrl}")
    public String oceanQianchuanDeleteVideoUrl;

    /***千川 批量删除图片url**/
    @Value("${ocean.qianchuan.deleteImgUrl}")
    public String oceanQianchuanDeleteImgUrl;


    /***千川 素材广告数据 url**/
    @Value("${ocean.qianchuan.materialReportUrl}")
    public String oceanQianchuanMaterialReportUrl;


    /***素材管理 更新文件上传状态url**/
    @Value("${feishu.updateFileUploadStatusUrl}")
    public String materialUpdateFileUploadStatusUrl;


    /***千川 素材广告数据 url**/
    @Value("${ocean.materialAttributesListUrl}")
    public String oceanMaterialAttributesListUrl;


    /***千川查询广告违规url**/
    @Value("${ocean.materialAdvertisingViolationUrl}")
    public String materialAdvertisingViolationUrl;

    /***千川 工具查询 日志查询 url**/
    @Value("${ocean.qianchuan.logQueryUrl}")
    public String oceanQianchuanLogQueryUrl;


    /***千川 查询广告计划数据报表url**/
    @Value("${ocean.qianchuan.adReportUrl}")
    public String oceanQianchuanAdReportUrl;


    /***千川 查询广告计划数据报表url**/
    @Value("${ocean.ad.adReportUrl}")
    public String oceanAdAdReportUrl;


    /***千川 获取账户下计划列表（不含创意）url**/
    @Value("${ocean.qianchuan.acctAdListUrl}")
    public String oceanQianchuanAcctAdListUrl;


    /***巨量广告 工具查询 日志查询 url**/
    @Value("${ocean.ad.logQueryUrl}")
    public String oceanAdLogQueryUrl;

    /***巨量广告 查询广告计划url**/
    @Value("${ocean.ad.adPlanUrl}")
    public String oceanAdAdPlanUrl;


    /***巨量广告 转账-发起转账（代理）url**/
    @Value("${ocean.ad.createTransferUrl}")
    public String oceanAdCreateTransferUrl;


    /***巨量千川 转账-发起转账（代理）url**/
    @Value("${ocean.qianchuan.createTransferUrl}")
    public String oceanQianchuanCreateTransferUrl;

    /***巨量广告 获取最大可转余额 url**/
    @Value("${ocean.ad.querycanTransferBalanceUrl}")
    public String oceanAdQueryCanTransferBalanceUrl;

    /***巨量广告 获取最大可转余额 url**/
    @Value("${ocean.qianchuan.querycanTransferBalanceUrl}")
    public String oceanQianchuanQueryCanTransferBalanceUrl;

    /***巨量广告 批量更新广告投放时段 url**/
    @Value("${ocean.ad.batchUpdateScheduleTimeUrl}")
    public String oceanAdBatchUpdateScheduleTimeUrl;


    /***巨量千川 更新广告投放时段 url**/
    @Value("${ocean.qianchuan.updateScheduleTimeUrl}")
    public String oceanQianchuanUpdateScheduleTimeUrl;


    /***巨量千川 广告组列表获取 url**/
    @Value("${ocean.qianchuan.getCampaignListUrl}")
    public String oceanQianchuanGetCampaignListUrl;


    /***巨量千川 获取账户下创意列表 url**/
    @Value("${ocean.qianchuan.getCreativeListUrl}")
    public String oceanQianchuanGetCreativeListUrl;


    /***巨量广告 代理商星裴，代理商名称 **/
    @Value("${ocean.ad.getAccountInfoUrl}")
    public String oceanAdGetAccountInfoUrl;

    @Value("${ocean.ad.queryAdvertiserInfoUrl}")
    public String oceanAdQueryAdvertiserInfoUrl;

    /***巨量广告 代理商星裴，代理商名称 **/
    @Value("${ocean.qianchuan.getAccountInfoUrl}")
    public String oceanQianchuanGetAccountInfoUrl;


    /***巨量广告 获取广告列表 url**/
    @Value("${ocean.ad.promotionListUrl}")
    public String oceanAdPromotionListUrl;



    @Value("${ocean.ad.getStarInfoUrl}")
    public String oceanStarGetStarInfoUrl;


    /***巨量广告 获取广告列表 url**/
    @Value("${ocean.ad.projectListUrl}")
    public String oceanAdProjectListUrl;

    /***从apass获取公司名广告账户名**/
    @Value("${feishu.advertisingAccountBalanceUrl}")
    public String advertisingAccountBalanceUrl;



    /***巨量广告 获取广告列表 url**/
    @Value("${ocean.ad.queryTransferDetailUrl}")
    public String oceanAdQueryTransferDetailUrl;


    /***巨量广告 获取广告列表 url**/
    @Value("${ocean.qianchuan.queryTransferDetailUrl}")
    public String oceanQianchuanQueryTransferDetailUrl;

    /*** 巨量获取广告账户公开信息 **/
    @Value("${ocean.getAdvertiserPublicInfoUrl}")
    public String getAdvertiserPublicInfoUrl;


    /***飞书 获取转账用户账户信息 url**/
    @Value("${feishu.getTransferAccountInfoUrl}")
    public String feishuGetTransferAccountInfoUrl;

    /***调用飞书sdk所用到的应用id**/
    @Value("${feishu.appId}")
    public String feishuAppId;

    /***调用飞书sdk所用到的秘钥**/
    @Value("${feishu.appSecret}")
    public String feishuAppSecret;

    /***调用apass，apass再调用我们的接口回复飞书消息**/
    @Value("feishu.rechargeUrl")
    public String feishuRechargeUrl;

    /***调用apass，apass再调用我们的接口回复飞书消息**/
    @Value("feishu.getTokenExpireUrl")
    public String feishuGetTokenExpireUrl;

     /***书 充值交易详情    **/
    @Value("${feishu.getRechargeOrdreDetailUrl}")
    public String feishuGetRechargeOrdreDetailUrl;

    /***飞书 退款交易详情  **/
    @Value("${feishu.getRefundOrdreDetailUrl}")
    public String feishuGetRefundOrdreDetailUrl;

    /***飞书 转账交易详情   **/
    @Value("${feishu.getTransferOrdreDetailUrl}")
    public String feishuGetTransferOrdreDetailUrl;

    /*** 获取巨量钱包id列表  **/
    @Value("${ocean.getWalletIdsUrl}")
    public String getOceanWalletIdsUrl;

    @Value("${ocean.getWalletInfoUrl}")
    public String getOceanWalletInfoUrl;

    @Value("${ocean.getMainWalletInfoUrl}")
    public String getOceanMainWalletInfoUrl;
    @Value("${ocean.getWalletRelationUrl}")
    public String getOceanWalletRelationUrl;

    @Value("${ocean.getWalletTransferCanTransferBalanceUrl}")
    public String getWalletTransferCanTransferBalanceUrl;

    @Value("${ocean.getCreateWalletTransferUrl}")
    public String getCreateWalletTransferUrl;


    @Value("${ocean.getWalletTransferDetailUrl}")
    public String getWalletTransferDetailUrl;


    @Value("${ocean.getWalletBalanceUrl}")
    public String getWalletBalanceUrl;

    /**
     * 小红书转账url
     */
    @Value("${xhs.transferUrl}")
    public String xhsTransferUrl;
    /**
     * 小红书获取token url
     */
    @Value("${xhs.getTokenUrl}")
    public String xhsGetTokenUrl;
    /**
     * 小红书刷新token url
     */
    @Value("${xhs.refreshTokenUrl}")
    public String xhsRefreshTokenUrl;

    /**
     * 小红书查询转账单 url
     */
    @Value("${xhs.qransferQueryUrl}")
    public String xhsTransferQueryUrl;

    /**巨量消耗报表查询接口地址**/
    @Value("${ocean.consumeReportUrl}")
    public String consumeReportUrl;

    /**
     * 小红书账号余额查询 url
     */
    @Value("${xhs.xhsBalanceQueryUrl}")
    public String xhsBalanceQueryUrl;


    /**
     *  巨量 上传自产首发素材至方舟
     */
    @Value("${ocean.videoMaterialUploadUrl}")
    public String getVideoMaterialUploadUrl;


    /**
     *  巨量 营销素材预审
     */
    @Value("${ocean.openMaterialAuditUrl}")
    public String getOpenMaterialAuditUrl;



    /**
     *  巨量 营营销素材预审结果
     */
    @Value("${ocean.AuditResultUrl}")
    public String getAuditResultUrl;

    /**
     * 腾讯授权URl
     */
    @Value("${tencent.accessTokenUrl}")
    public String getTencentAccessTokenUlr;

    /**
     * 腾讯刷新URl
     */
    @Value("${tencent.refreshTokenUrl}")
    public String getTencentRefreshTokenUrl;
}