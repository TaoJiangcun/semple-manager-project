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
 * @date 2025年03月20日 14:14
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsRebateInsertApproval extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 所属客户
    private String custId;

    // 返点类型
    private Integer rebateType;

    // 广告账户数量
    private Integer advertiserAcctNum;

    // 生效类型 1.立即生效 2.指定时间生效
    private Integer effectiveType;

    // 生效时间
    private Date effectiveTime;

    // 审批code
    private String approvalCode;

    // 申请人id
    private String applicantId;

    // 审批状态code
    private String approvalStatusCode;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对私人政策
    private BigDecimal privatePolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私后返
    private BigDecimal privateAfter;
}
