package com.semple.manager.report.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.report.bean.BaseEntity;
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
 * @description 钱包返点信息
 */

@Data
@TableName("wallet_rebate_info")
@EqualsAndHashCode(callSuper = true)
public class WalletRebateInfo extends BaseEntity implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 客户id
    @NotBlank(message = "客户id不可为空")
    private String custId;

    // 代理商code
    @NotBlank(message = "代理商不可为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 钱包id
    private Long walletId;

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
     * 生效状态 {link EffectiveStatusEnum}
     */
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    // 结束时间
    private Date endTime;
}