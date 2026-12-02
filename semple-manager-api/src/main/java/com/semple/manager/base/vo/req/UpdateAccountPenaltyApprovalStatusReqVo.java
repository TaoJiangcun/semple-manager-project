package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @author feilong
 * @date 2025年07月30日 18:35
 * @description
 */
@Data
public class UpdateAccountPenaltyApprovalStatusReqVo {
    @NotNull(message = "id不可为空")
    private Long id;
    @NotNull(message = "审批状态不可为空")
    private Integer approvalStatus;
    private String updateUser;
}
