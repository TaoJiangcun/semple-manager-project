package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/3/18 10:04
 * @description: 垫款延期审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_advances_delay_approval")
public class XhsAdvancesDelayApproval extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 垫款记录id {@link XhsAdvancesApproval#getId()}
     */
    private Long advancesId;

    /**
     * 申请人 {@link SysUser#getId()}
     */
    private String applicantId;

    /**
     * 客户id {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 备款账户id {@link XhsCustomerReserveAcct#getId()}
     */
    private String reserveAcctId;

    /**
     * 已垫款金额
     */
    private BigDecimal usedAmount;

    /**
     * 增加垫款金额
     */
    private BigDecimal addAmount;

    /**
     * 应回款时间
     */
    private Date returnTime;

    /**
     * 延迟回款时间
     */
    private Date delayReturnTime;

    /**
     * 延迟原因
     */
    private String des;

    /**
     * 审批编号
     */
    private String approvalCode;

    /**
     * 审批状态 {@link ApprovalStatusEnum}
     */
    private String approvalStatusCode;

    /**
     * 1-生效中 2-已失效
     */
    private Integer status;
}
