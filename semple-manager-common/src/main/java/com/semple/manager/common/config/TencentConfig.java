package com.semple.manager.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TencentConfig {


    /*** 腾讯 发起代理商与子客户之间转账  **/
    @Value("${tencent.ad.fundTransferAddUrl}")
    public String fundTransferAddUrl;



    @Value("${tencent.ad.walletTransferAddUrl}")
    public String walletTransferAddUrl;



    /*** 腾讯 获取资金账户信息  **/
    @Value("${tencent.ad.fundGetUrl}")
    public String fundGetUrl;


    /*** 获取代理商创建的共享钱包信息列表url  **/
    @Value("${tencent.ad.agencyWalletListGetUrl}")
    public String agencyWalletListGetUrl;


    /*** 通过钱包 id 去查询共享钱包基础信息  **/
    @Value("${tencent.ad.getWalletBasicInfoUrl}")
    public String getWalletBasicInfoUrl;

    @Value("${tencent.ad.getAdvertiserUrl}")
    public String getAdvertiserUrl;

    /*** 获取违规处罚列表  **/
    @Value("${tencent.ad.getPunishmentQuery}")
    public String getPunishmentQueryUrl;

    /*** 获取违规申诉列表url  **/
    @Value("${tencent.ad.getIllegalComplaintUrl}")
    public String getIllegalComplaintUrl;

    @Value("${tencent.ad.getWalletUrl}")
    public String getWalletUrl;

    @Value("${tencent.ad.getWalletBindingAdvertiserUrl}")
    public String getWalletBindingAdvertiserUrl;
}
