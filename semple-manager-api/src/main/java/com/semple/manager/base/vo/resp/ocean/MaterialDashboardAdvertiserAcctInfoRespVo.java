package com.semple.manager.base.vo.resp.ocean;

import lombok.Data;

/**
 * @ClassName MaterialDashboardAdvertiserAcctInfoRespVo
 * @Author feilong
 * @Date 2026/4/27 15:24
 * @Description 素材看板,广告账户返回细腻下
 */
@Data
public class MaterialDashboardAdvertiserAcctInfoRespVo {

    private Long id;

    private Long corporateId;

    private Long agentId;

    private Long advertiserId;


    /**
     * 广告账户主题名称
     */
    private String advertiserSubject;

    //客户id
    private String custId;

    private String custName;

    // 客户商务Id
    private String businessId;
    // 媒介Id
    private String mediumId;
    // 系统标签
    private Long systemTagId;

    private Long firstIndustryId;
    private Long secondIndustryId;
    private Long distributionModeId;

    private Long acctTacctTypeIdypeId;

    private Long acctTypeId;
}
