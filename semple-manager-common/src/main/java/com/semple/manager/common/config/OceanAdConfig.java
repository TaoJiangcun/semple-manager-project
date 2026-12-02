package com.semple.manager.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * packageName com.semple.manager.common.config
 *
 * @author feilong
 * @version JDK 8
 * @className 巨量广告配置信息
 * @date 2024/7/23
 * @description TODO
 */
@Configuration
public class OceanAdConfig {
    @Value("${ocean.ad.getAgentInfoUrl}")
    public String getAgentInfoUrl;

    @Value("${ocean.ad.getIndustryListUrl}")
    public String getIndustryListUrl;

    @Value("${ocean.ad.getScoreTotalUrl}")
    public String getScoreTotalUrl;

    @Value("${ocean.ad.getScoreViolationEventUrl}")
    public String getScoreViolationEventUrl;

    @Value("${ocean.ad.getGetImageMaterialUrl}")
    public String getGetImageMaterialUrl;

    @Value("${ocean.ad.getGetVideoMaterialUrl}")
    public String getGetVideoMaterialUrl;

    @Value("${ocean.ad.getRiskPromotionListUrl}")
    public String getRiskPromotionListUrl;

    @Value("${ocean.ad.updatePromotionStatusUrl}")
    public String updatePromotionStatusUrl;

    @Value("${ocean.ad.deletePromotionMaterialUrl}")
    public String deletePromotionMaterialUrl;
}
