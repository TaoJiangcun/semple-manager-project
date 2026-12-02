package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/6/11 10:42
 * @description: 资金账户金额更新文件凭证mapper
 */
@Data
@TableName("xhs_customer_reserve_acct_update_record")
public class XhsCustomerReserveAcctUpdateRecord extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private String id;

    /**
     * 所属客户
     */
    private String custId;

    /**
     * 所属资金账户id
     */
    private String reserveFundId;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 资金操作类型 1加款 2减款
     */
    private Integer optType;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 广告账户id
     */
    private String advertiserId;

    /**
     * 广告账户名称
     */
    private String advertiserName;

    /**
     * 审批状态 1 审批中 2 已拒绝 3 已同意
     */
    private Integer approvalStatus;

    /**
     * 审批人
     */
    private String approvalPerson;

    /**
     * 审批时间
     */
    private Date approvalTime;

    /**
     * 拒绝原因
     */
    private String  refuseReason;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 返点政策
     */
    private BigDecimal rebatePolicy;

    /**
     * 实际金额
     */
    private BigDecimal rebateAmount;
}
