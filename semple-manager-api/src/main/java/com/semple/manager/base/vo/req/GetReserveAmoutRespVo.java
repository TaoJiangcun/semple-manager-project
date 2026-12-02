package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetReserveAmoutRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 11:49
 * @Version 1.0
 */
@Data
public class GetReserveAmoutRespVo implements Serializable {


    private String id;

    private BigDecimal availableAmout;

    private String name;

    private String custId;

    //垫款可用金额
    private BigDecimal availableAdvances;

    // 是否可用垫款
    private Boolean isAvailableAdvances;

}
