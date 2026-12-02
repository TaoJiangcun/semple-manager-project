package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/3/18 10:04
 * @description: 小红书客户对公打款记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_customer_pay_record")
public class XhsCustomerPayRecord extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属客户id {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 打款账户名称 {@link XhsCustomerPayAcct#getName()}
     */
    private String payAcctName;

    /**
     * 打款账户账号 {@link XhsCustomerPayAcct#getBankNo()}
     */
    private String payAcctNo;

    /**
     * 收款账户名称 {@link XhsRecipientInfo#getReceiptName()}
     */
    private String collectAcctName;

    /**
     * 收款账户账号 {@link XhsRecipientInfo#getBankCardNum()}
     */
    private String collectAcctNo;

    /**
     * 打款金额
     */
    private BigDecimal payAmount;

    /**
     * 备款账户 {@link XhsCustomerReserveAcct#getId()}
     */
    private String reserveFundId;

    /**
     * 到账时间
     */
    private Date receivedTime;

    /**
     * 流水号
     */
    private String serialNum;

    /**
     * 审批状态 {@link ApprovalStatusEnum}
     */
    private String approvalStatus;

    /**
     * 类型 1:手动添加 2:邮件推送（BaseConstant.PAYRECORD_TYPE_MANUAL）
     */
    private String recordType;

    /**
     * 认领状态 1:已认领 2:未认领（BaseConstant.PAYRECORD_CLAIM_STATUS_CLAIMED）
     */
    private String claimStatus;

    /**
     * 认领人 {@link SysUser#getId()}
     */
    private String claimBy;

    /**
     * 认领时间
     */
    private Date claimTime;

    /**
     * 打款截图
     */
    private String payScreenshot;

    /**
     * 收款账户银行余额
     */
    private BigDecimal collectBankBalance;

    @Version
    private Integer version;
}
