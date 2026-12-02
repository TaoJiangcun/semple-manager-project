package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author feilong
 * @date 2025年03月20日 15:29
 * @description 提交更新返点审批
 */
@Data
public class CheckXhsRebateSecondUpdateApproval {
    // 所属客户
    @NotBlank(message = "所属代理商不能为空")
    private Long agentId;

    // 广告账户
    @NotBlank(message = "广告账户不能为空")
    private String advertiserAcct;
}
