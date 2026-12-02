package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfo
 * @date 2024/7/2
 * @description 二代返点信息
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class RebateSecondInfo extends BaseEntity implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 代理商code
    @NotBlank(message = "代理商不可为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 账户分类code
    @NotBlank(message = "账户分类不可为空")
    private Long acctTypeId;

    private Long acctTypeRuleId;

    // 行业分类code
    @NotBlank(message = "行业分类不可为空")
    private Long industryTypeId;

    // 系统标签code
    @NotBlank(message = "系统标签")
    private Long systemTagId;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型id
    @NotNull(message = "返点类型不可为空")
    private Long rebateTypeId;


    /**
     * 生效状态 {@link EffectiveStatusEnum#getCode()}
     */
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    // 结束时间
    private Date endTime;
}