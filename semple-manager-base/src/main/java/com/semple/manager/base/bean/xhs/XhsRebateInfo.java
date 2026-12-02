package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月24日 14:26
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsRebateInfo extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //生效时间
    private Date effectiveTime;

    // 结束时间
    private Date endTime;

    //  生效状态
    private String effectiveStatusCode;

    private Long advertiserAcctInfoId;

    // 所属客户
    private String custId;

    // 代理商
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 返点类型
    private Integer rebateType;

    private BigDecimal publicPolicy;

    private BigDecimal publicAfter;

    private BigDecimal privatePolicy;

    private BigDecimal privateAfter;

}
