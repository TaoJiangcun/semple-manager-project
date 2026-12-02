package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName UpdateCustReserveAmout
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/26 14:28
 * @Version 1.0
 */
@Data
public class UpdateCustReserveAmoutReqVo implements Serializable {


    @NotNull(message = "金额不可为空")
    private BigDecimal amount;
}
