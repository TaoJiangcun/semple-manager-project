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
 * @author longfei
 * @classname AdvancesStatusRecord
 * @date 2024-10-15 10:54
 * @description 垫款状态变更记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdvancesStatusRecord extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 垫款记录id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advancesId;

    // 历史垫款状态
    private Integer historyAdvancesStatus;

    // 新垫款状态
    private Integer newAdvancesStatus;

    // 操作原因
    private String operationBecause;

    // 备注
    private String remark;


    // 应回款时间
    private String returnTime;

    // 已垫款金额
    private BigDecimal usedAmount;

    // 已回款金额
    private BigDecimal returnAmount;

    // 未回款金额
    private BigDecimal notReturnAmount;

    //规则结束时间
    private String endTime;

    // 增加垫款金额
    private BigDecimal addAdvancesAmount;

    // 延迟垫款回款时间
    private String delayReturnTime;
}
