package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年11月19日 17:06
 * @description
 */
@Data
public class ReuseContractReqVo {
    @NotNull(message = "合同id不能为空")
    private Long id;
    @NotEmpty(message = "客户不能为空")
    private String custId;
}
