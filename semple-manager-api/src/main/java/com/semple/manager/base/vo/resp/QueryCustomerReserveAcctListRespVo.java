package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryCustomerReserveAcctListRespVo
 * @Description 查询备款账户列表返回参数vo
 * @Author aofaming
 * @Date 2024/7/29 11:36
 * @Version 1.0
 */
@Data
public class QueryCustomerReserveAcctListRespVo implements Serializable {


    /**所属客户**/
    private String custId;

    /**所属客户名称**/
    private String custName;

    /**备款账户名称**/
    private String name;

    /**备款账户id**/
    private String id;

    /**备款账户总金额**/
    private BigDecimal totalAmount;

    // 备款金额
    private BigDecimal reserveAmount;

    // 冻结金额
    private BigDecimal frozenAmount;

    // 已用垫款金额
    private BigDecimal usedAdvancesAmount;

    /**打款账户类型**/
    private String businessName;

    //创建人
    private String createBy;

    /**
     * 可用余额
     */
    private BigDecimal availableAmount;
}
