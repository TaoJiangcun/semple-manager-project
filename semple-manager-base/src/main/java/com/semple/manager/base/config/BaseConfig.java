package com.semple.manager.base.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName: BaseConfig
 * @Description: 基础配置类
 * @Author: qinjing
 * @Date:2024/5/22 13:55
 * @Version: 1.0
 */

@Configuration
public class BaseConfig {


    @Value("${ocean.platformTransferDetailData}")
    public String platformTransferDetailData;

    @Value("${ocean.platformTransfer}")
    public String platformTransfer;


    @Value("${system.domain}")
    public String systemDomain;

    @Value("${system.customer.downloadpath}")
    public String customerDownloadPath;


    /***tos endpoint**/
    @Value("${tos.endpoint}")
    public String tosEndpoint;

    /***tos region**/
    @Value("${tos.region}")
    public String tosRegion;

    /***生成截图图片路径**/
    @Value("${tos.transPicPath}")
    public String oceanTransPicPath;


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

    /***垫款延期申请 url**/
    @Value("${advances.advancesDelayUrl}")
    public String advancesDelayUrl;

    @Value("${push.accountViolationDetailsKey}")
    public String pushAccountViolationDetailsKey;
    @Value("${push.scoreDisposalKey}")
    public String pushScoreDisposalKey;


    @Value("${feishu.getApprovalFileUploadUrl}")
    public String getApprovalFileUploadUrl;
}
