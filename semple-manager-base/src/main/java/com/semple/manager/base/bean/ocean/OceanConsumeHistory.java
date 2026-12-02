package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年08月20日 17:25
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OceanConsumeHistory extends BaseEntity{
    @TableId(type = IdType.ASSIGN_UUID)
    private Long id;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 代理id
     */
    private Long agentId;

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
     * 公司ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 日期
     */
    private String dateStr;


    /**
     * 赠款消耗
     */
    private BigDecimal grantCost;

    /**
     * 非赠款消耗
     */
    private BigDecimal notGrantCost;

}
