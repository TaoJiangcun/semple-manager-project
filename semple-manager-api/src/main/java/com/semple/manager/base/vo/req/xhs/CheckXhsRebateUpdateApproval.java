package com.semple.manager.base.vo.req.xhs;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年03月20日 15:29
 * @description 提交更新返点审批
 */
@Data
public class CheckXhsRebateUpdateApproval {
    // 所属客户
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    // 广告账户
    @NotBlank(message = "广告账户不能为空")
    private String advertiserAcct;
}
