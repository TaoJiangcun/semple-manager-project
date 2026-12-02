package com.semple.manager.file.config;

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



    /***生成截图图片路径**/
    @Value("${out.ocean.transPicPath}")
    public String oceanTransPicPath;

    /***星裴域名**/
    @Value("${out.ocean.sempleDomainName}")
    public String oceanSempleDomainName;

    /***tos endpoint**/
    @Value("${tos.endpoint}")
    public String tosEndpoint;

    /***tos region**/
    @Value("${tos.region}")
    public String tosRegion;


    /***tos video-bucket域名**/
    @Value("${tos.video-bucket.domain}")
    public String tosVideoBucketDomain;


    /***tos 文件临时目录**/
    @Value("${tos.tempPath}")
    public String tosTempPath;

    /***tos 文件下载临时目录**/
    @Value("${tos.downloadPath}")
    public String downloadPath;
}