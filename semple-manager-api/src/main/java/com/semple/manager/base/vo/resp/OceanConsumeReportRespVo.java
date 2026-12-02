package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/9/24 15:09
 * @description:
 */
@Data
public class OceanConsumeReportRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 广告账户id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    /**
     * 广告账户名称
     */
    private String advertiserName;

    /**
     * 日期
     */
    private String dateStr;


    /**
     * 公司ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;


    /**
     * 非赠款消耗
     */
    private BigDecimal noGrantCost;

    /**
     * 代理商ID
     */
    private Long agentId;

}
