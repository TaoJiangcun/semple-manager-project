package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新红黄牌扣罚审批状态的请求参数。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
public class UpdateRedYellowPenaltyApprovalStatusReqVo {

    /**
     * 待审批的红黄牌扣罚记录 ID。
     */
    @NotNull(message = "记录ID不可为空")
    private Long id;

    /**
     * 目标审批状态：2-已拒绝，3-已同意。
     */
    @NotNull(message = "审批状态不可为空")
    @Min(value = 2, message = "审批状态只能为已拒绝或已同意")
    @Max(value = 3, message = "审批状态只能为已拒绝或已同意")
    private Integer approvalStatus;

    /**
     * 审批操作人 ID，由控制器使用当前登录用户 ID 设置。
     */
    private String updateUser;
}
