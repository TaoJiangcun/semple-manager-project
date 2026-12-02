package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年03月05日 9:57
 * @description
 */
@Data
public class AddWalletRebateApprovalInfoReqVo implements Serializable {
    @NotNull(message = "代理商不能为空")
    private Long agentId;
    @NotEmpty(message = "钱包id不能为空")
    private String walletId;
    @NotNull(message = "返点类型不能为空")
    private Integer rebateTypeId;
    @NotNull(message = "对公政策不可为空")
    private BigDecimal publicPolicy;
    @NotNull(message = "对公后返不能为空")
    private BigDecimal publicAfter;
    @NotNull(message = "对私政策不能为空")
    private BigDecimal privatePolicy;
    @NotNull(message = "对私后返不能为空")
    private BigDecimal privateAfter;
}
