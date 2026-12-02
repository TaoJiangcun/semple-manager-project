package com.semple.manager.hotmaterialderive.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BaseConfig {

    @Value("${hotMaterialDerive.submitUrl}")
    public String hotMaterialDeriveTaskSubmitUrl;


    @Value("${hotMaterialDerive.queryTaskDetailUrl}")
    public String hotMaterialDeriveQueryTaskDetailUrl;



    @Value("${hotMaterialDerive.oceanAd.getVideoUrl}")
    public String  oceanAdGetVideoUrl;



    @Value("${hotMaterialDerive.oceanQianchuan.getVideoUrl}")
    public String  oceanQianchuanGetVideoUrl;



    @Value("${hotMaterialDerive.ad.uploadVideoUrl}")
    public String  oceanAdUploadVideoUrl;



    @Value("${hotMaterialDerive.advertiserSelectUrl}")
    public String  oceanAdvertiserSelectUrl;



    @Value("${ocean.ad.getAccountInfoUrl}")
    public String oceanAdGetAccountInfoUrl;


    @Value("${ocean.qianchuan.getAccountInfoUrl}")
    public String oceanQianchuanGetAccountInfoUrl;


    @Value("${ocean.ad.getCustomReportUrl}")
    public String oceanAdCustomReportUrl;


    @Value("${ocean.qianchuan.getMaterialReportUrl}")
    public String oceanQianchuanMaterialReportUrl;


    @Value("${ocean.qianchuan.getUniPromotionReportUrl}")
    public String oceanQianchuanUniPromotionReportUrl;


    @Value("${ocean.qianchuan.getUniAwemeAuthorizeUrl}")
    public String oceanQianchuanGetUniAwemeAuthorizeUrl;
}
