package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/3/18 10:04
 * @description: 垫款状态变更记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_advances_status_record")
public class XhsAdvancesStatusRecord extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 垫款记录id
     */
    private Long advancesId;

    /**
     * 历史垫款状态 {@link XhsAdvancesApproval#getId()}
     */
    private Integer historyAdvancesStatus;

    /**
     * 新垫款状态 {@link AdvancesStatusEnum}
     */
    private Integer newAdvancesStatus;

    /**
     * 操作原因
     */
    private String operationBecause;

    /**
     * 备注
     */
    private String remark;

    /**
     * 应回款时间
     */
    private String returnTime;

    /**
     * 已垫款金额
     */
    private BigDecimal usedAmount;

    /**
     * 已回款金额
     */
    private BigDecimal returnAmount;

    /**
     * 未回款金额
     */
    private BigDecimal notReturnAmount;

    /**
     * 规则结束时间
     */
    private String endTime;

    /**
     * 增加垫款金额
     */
    private BigDecimal addAdvancesAmount;

    /**
     * 延迟垫款回款时间
     */
    private String delayReturnTime;
}
