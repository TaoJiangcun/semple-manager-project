package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddRebateApprovalInfoReqVo
 * @date 2024/8/16
 * @description 返点信息审批新增
 */
@Data
public class AddRebateApprovalInfoReqVo implements Serializable {
    @NotNull(message = "代理商不能为空")
    private Long agentId;
    @NotNull(message = "账户分类不能为空")
    private Long acctTypeId;
    @NotNull(message = "行业分类规则不可为空")
    private Long acctTypeRuleId;
    @NotNull(message = "行业分类不能为空")
    private Long industryTypeId;
    @NotNull(message = "系统标签不能为空")
    private Long systemTagId;
    @NotNull(message = "返点类型不能为空")
    private Long rebateTypeId;
    @NotNull(message = "对公政策不可为空")
    private BigDecimal publicPolicy;
    @NotNull(message = "对公后返不能为空")
    private BigDecimal publicAfter;
    @NotNull(message = "对私政策不能为空")
    private BigDecimal privatePolicy;
    @NotNull(message = "对私后返不能为空")
    private BigDecimal privateAfter;
}
