package com.semple.manager.base.vo.resp;

import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetCustReserveAcctRespVo
 * @Description 获取客户备款账户返回vo
 * @Author aofaming
 * @Date 2024/8/23 13:54
 * @Version 1.0
 */
@Data
public class GetCustReserveAcctRespVo implements Serializable {


    private String id;

    /**所属客户**/
    private String custId;

    /**备款账户名称**/
    private String name;

    /**账户总金额**/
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
