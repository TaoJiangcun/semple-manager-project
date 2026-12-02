package com.semple.manager.payrecord.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName CustomerReserveAcct
 * @Description 客户备款账户
 * @Author aofaming
 * @Date 2024/7/26 11:09
 * @Version 1.0
 */
@Data
public class CustomerReserveAcct extends BaseEntity {


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**所属客户**/
    private String custId;

    /**备款账户名称**/
    private String name;

    /**备款账户金额**/
    private BigDecimal reserveAmount;
    /**垫款已用金额**/
    private BigDecimal usedAdvancesAmount;

    /**备款账户冻结金额**/
    private BigDecimal frozenAmount;

    /**打款账户类型**/
    private String businessType;

    /**版本号**/
    @Version
    private Integer version;
}
