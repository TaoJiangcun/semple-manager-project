package com.semple.manager.out.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author feilong
 * @date 2025年08月29日 15:03
 * @description
 */
@Configuration
public class XhsConfig {

    @Value("${xhs.getXhsIndustryInfosUrl}")
    public String getXhsIndustryInfosUrl;

    @Value("${xhs.getXhsAdOrderInfoUrl}")
    public String getXhsAdOrderInfoUrl;

    @Value("${xhs.getTransactionRecordUrl}")
    public String getTransactionRecordUrl;

    /**
     * 获取代理商子账号列表
     */
    @Value("${xhs.getSubAccountsUrl}")
    public String getSubAccountsUrl;

    @Value("${xhs.getReportOfflineAccount}")
    public String getReportOfflineAccountUrl;

    @Value("${xhs.getFinanceBalanceQuery}")
    public String getFinanceBalanceQueryUrl;
}
