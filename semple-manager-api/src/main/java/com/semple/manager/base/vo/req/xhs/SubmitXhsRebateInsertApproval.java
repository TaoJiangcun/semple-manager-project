package com.semple.manager.base.vo.req.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月20日 15:29
 * @description 提交返点审批
 */
@Data
public class SubmitXhsRebateInsertApproval {
    @NotNull(message = "审批类型不能为空")
    private Long approvalTypeId;
    // 所属客户
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    // 广告账户
    @NotBlank(message = "广告账户不能为空")
    private String advertiserAcct;

    @NotNull(message = "返点类型不能为空")
    private Integer rebateType;

    // 生效类型 1.立即生效 2.指定时间生效
    @NotNull(message = "生效类型不能为空")
    private Integer effectiveType;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;

    // 对公政策
    @NotNull(message = "对公政策不能为空")
    private BigDecimal publicPolicy;

    // 对私人政策
    @NotNull(message = "对私政策不能为空")
    private BigDecimal privatePolicy;

    // 对公后返
    @NotNull(message = "对公后返不能为空")
    private BigDecimal publicAfter;

    // 对私后返
    @NotNull(message = "对私后返不能为空")
    private BigDecimal privateAfter;
}
