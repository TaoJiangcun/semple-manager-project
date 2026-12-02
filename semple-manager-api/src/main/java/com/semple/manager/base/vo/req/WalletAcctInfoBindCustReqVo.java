package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年03月10日 14:20
 * @description
 */
@Data
public class WalletAcctInfoBindCustReqVo {
    @NotNull(message = "钱包id不能为空")
    private Long walletId;
    private String custId;
}
