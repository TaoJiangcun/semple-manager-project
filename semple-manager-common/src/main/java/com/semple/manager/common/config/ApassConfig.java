package com.semple.manager.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName ApassConfig
 * @Description apass系统参数
 * @Author aofaming
 * @Date 2024/5/31 12:15
 * @Version 1.0
 */
@Configuration
public class ApassConfig {


    /***营销平台  巨量引擎 **/
    @Value("${apass.platform.ocean}")
    public String apassPlatformOcean;


    /***营销平台  小红书 **/
    @Value("${apass.platform.xiaohongshu}")
    public String apassPlatformXiaohongshu;

    /***营销平台  快手 **/
    @Value("${apass.platform.kuaishou}")
    public String apassPlatformKuaishou;

    /***账户分类 巨量千川   **/
    @Value("${apass.accountClass.oceanQianchuan}")
    public String apassAccountClassOceanQianchuan;

    /***账户分类 巨量千川   **/
    @Value("${apass.accountClass.benditui}")
    public String apassAccountClassBenditui;

    /***账户分类 巨量星图   **/
    @Value("${apass.accountClass.oceanXingtu}")
    public String apassAccountClassOceanXingtu;


    /***账户分类 巨量广告   **/
    @Value("${apass.accountClass.oceanAd}")
    public String apassAccountClassOceanAd;

    /***代理商  星裴快手   **/
    @Value("${apass.agent.sempleKuaishou}")
    public String apassAgentSempleKuaishou;

    /***代理商  星裴小红书   **/
    @Value("${apass.agent.sempleXiaohongshu}")
    public String apassAgentSempleXiaohongshu;

    /***代理商  星裴 巨量引擎   **/
    @Value("${apass.agent.sempleOcean}")
    public String apassAgentSempleOcean;

    /***代理商  优嘉泽 巨量引擎   **/
    @Value("${apass.agent.youjiazeOcean}")
    public String apassAgentYoujiazeOcean;

    /***代理商  博芯 巨量引擎   **/
    @Value("${apass.agent.boxinOcean}")
    public String apassAgentBoxinOcean;
}
