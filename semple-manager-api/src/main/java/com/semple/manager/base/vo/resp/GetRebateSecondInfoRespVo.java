package com.semple.manager.base.vo.resp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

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
public class GetRebateSecondInfoRespVo  implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 代理商code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 账户分类code
    private Long acctTypeId;

    private Long acctTypeRuleId;

    // 行业分类code
    private Long industryTypeId;

    // 系统标签code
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
     * 生效状态
     */
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    // 结束时间
    private Date endTime;
}