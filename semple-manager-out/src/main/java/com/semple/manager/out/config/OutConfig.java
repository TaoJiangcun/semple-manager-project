package com.semple.manager.out.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName OutConfig
 * @Description TODO
 * @Author aofaming
 * @Date 2024/3/20 9:42
 * @Version 1.0
 */
@Configuration
public class OutConfig {



    /***广告 操作日志保存路径 **/
    @Value("${optlog.adpath}")
    public String optlogAdPath;


    /***千川 操作日志保存路径 **/
    @Value("${optlog.qianchuanpath}")
    public String optlogQianchuanpath;

    @Value("${huawei.api.userName}")
    public String huaweiApiUserName;
    @Value("${huawei.api.password}")
    public String huaweiApiPassword;
    @Value("${huawei.api.domainName}")
    public String huaweiApiDomainName;

    @Value("${huawei.getTokenUrl}")
    public String huaweiGetTokenUrl;

    @Value("${huawei.ocr.vatInvoiceUrl}")
    public String huaWeiOcrVatInvoiceUrl;
}
