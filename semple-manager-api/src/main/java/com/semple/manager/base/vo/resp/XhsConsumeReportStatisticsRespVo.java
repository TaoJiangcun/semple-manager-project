package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToBankStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/6/18 11:54
 * @description: 巨量消耗报表统计回显
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class XhsConsumeReportStatisticsRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 广告账户id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private String subAdvertiserId;

    /**
     * 广告账户名称
     */
    private String subAdvertiserName;

    // 投放账号id
    private String campaignAccountId;

    /**
     * 日期
     */
    private String dateStr;

    /**
     * 主体名称
     */
    private String openSubject;

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 客户名称
     */
    private String custName;

    /**
     * 客户负责人id
     */
    private String responsId;

    /**
     * 客户负责人名称
     */
    private String responsName;

    /**
     * 客户负责人部门
     */
    private String responsDept;

    /**
     * 商务名称
     */
    private String businessName;

    /**
     * 客户媒介名称
     */
    private String mediumName;

    /**
     * 消耗
     */
    @JsonSerialize(using = BigDecimalToBankStringSerializer.class)
    private BigDecimal fee;

    private String operationTypeDesc;

    private String  custTypeName;

}
