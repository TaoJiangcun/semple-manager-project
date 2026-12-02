package com.semple.manager.base.vo.req.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月05日 10:00
 * @description
 */
@Data
public class AddTxWalletRebateApprovalReqVo implements Serializable {
    private String applicantId;
    @NotBlank(message = "客户不能为空")
    private String custId;

    @NotNull(message = "审批生效时间不能为空")
    private Integer effectiveType; //1.立即生效，2.指定时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;
    @NotNull(message = "代理商不能为空")
    private Long agentId;
    @NotNull(message = "钱包不能为空")
    private Long walletId;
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
