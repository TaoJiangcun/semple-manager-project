package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/6/19 11:16
 * @description: 行业分类全部类型
 */
@Data
public class QueryIndustryTotalInfoRespVo {

    /**
     * 账户类型Id
     */
    private Long acctTypeId;

    /**
     * 一级行业id
     */
    private Long firstIndustryId;

    /**
     * 二级行业id
     */
    private Long secondIndustryId;

    /**
     * 投放形式
     */
    private Long distributionModeId;

    /**
     * 行业分类id
     */
    private Long industryClassId;

}
