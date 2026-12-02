package com.semple.manager.report.vo;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class BatchInsertSpuCustReportVo implements java.io.Serializable {



    /**
     * 日期 (yyyy-MM-dd)
     */
    private String dateStr;

    /**
     * 客户主体名称
     */
    private String custSubjectName;

    /**
     * 客户主体ID
     */
    private String custSubjectId;

    /**
     * spu ID
     */
    private String spuId;

    /**
     * spu 名称
     */
    private String spuName;


    /**
     * 专业号一级行业
     */
    private String primaryIndustry;

    /**
     * 专业号二级行业
     */
    private String secondIndustry;

    /**
     * SPU广告流水
     */
    private String spuAdRevenue;

    /**
     * SPU竞价种草广告流水
     */
    private String spuRecommendAdRevenue;

    /**
     * SPU竞价线索广告流水
     */
    private String spuClueAdRevenue;

    /**
     * SPU竞价闭环电商广告流水
     */
    private String spuCloseGoodsAdRevenue;

    /**
     * SPU竞价非闭环电商广告流水
     */
    private String spuNoCloseGoodsAdRevenue;
}
