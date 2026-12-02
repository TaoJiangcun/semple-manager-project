package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetReserveAcctRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/21 17:03
 * @Version 1.0
 */
@Data
public class GetReserveAcctRespVo  implements Serializable {

    private String id;

    /**所属客户**/
    private String custId;

    /**备款账户名称**/
    private String name;

    /**备款账户总金额**/
    private BigDecimal totalAmount;
    // 备款金额
    private BigDecimal reserveAmount;
    // 垫款已用金额
    private BigDecimal usedAdvancesAmount;

    /**备款账户冻结金额**/
    private BigDecimal frozenAmount;

    /**打款账户类型**/
    private String businessType;

    /**版本号**/
    private Integer version;
}
