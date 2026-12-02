package com.semple.manager.payrecord.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.semple.manager.payrecord.bean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/3/12 17:42
 * @description: 小红书客户备款账户
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_customer_reserve_acct")
public class XhsCustomerReserveAcct extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属客户 {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 备款账户名称
     */
    private String name;

    /**
     * 备款账户金额
     */
    private BigDecimal reserveAmount;
    /**
     * 垫款已用金额
     */
    private BigDecimal usedAdvancesAmount;

    /**
     * 备款账户冻结金额
     */
    private BigDecimal frozenAmount;

    /**
     * 打款账户类型 （字典值：BUSINESS_TYPE）
     * BaseConstant.BUSINESS_TYPE_BUSINESS
     */
    private String businessType;

    /**
     * 版本号
     */
    @Version
    private Integer version;
}
