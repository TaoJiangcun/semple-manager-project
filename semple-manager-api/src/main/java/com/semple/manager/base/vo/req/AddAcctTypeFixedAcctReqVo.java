package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @author feilong
 * @date 2025年07月02日 9:21
 * @description
 */
@Data
public class AddAcctTypeFixedAcctReqVo {
    // 账户分类id
    @NotNull(message = "账户分类id不能为空")
    private Long id;
    // 铆钉账户id
    @NotNull(message = "铆钉账户id不能为空")
    private Long fixedAcctId;
    // 铆钉账户名称
    @NotEmpty(message = "铆钉账户名称不能为空")
    private String fixedAcctName;
}
