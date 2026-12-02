package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年03月05日 10:00
 * @description
 */
@Data
public class AddWalletRebateApprovalReqVo implements Serializable {
    private String applicantId;
    @NotBlank(message = "客户不能为空")
    private String custId;

    @NotNull(message = "审批生效时间不能为空")
    private Integer effectiveType; //1.立即生效，2.指定时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;
    @NotNull(message = "返点信息不能为空")
    @Valid
    private List<AddWalletRebateApprovalInfoReqVo> walletRebateApprovalInfoReqVos;
}
