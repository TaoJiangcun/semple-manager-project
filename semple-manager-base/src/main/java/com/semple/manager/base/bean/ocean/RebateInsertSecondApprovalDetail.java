package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className RebateApprovalInfo
 * @date 2024/8/16
 * @description 二代新增返点审批详情
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RebateInsertSecondApprovalDetail extends BaseEntity implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long rebateInsertApprovalId;

    private Long acctTypeId;

    private Long acctTypeRuleId;

    private Long industryTypeId;

    private Long systemTagId;

    private Long rebateTypeId;
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    private BigDecimal privatePolicy;
    private BigDecimal privateAfter;
}
