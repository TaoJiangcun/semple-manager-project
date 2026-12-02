package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.enums.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/3/18 10:04
 * @description: 垫款审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_advances_approval")
public class XhsAdvancesApproval extends BaseEntity {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 申请人 {@link SysUser#getId()}
     */
    private String applicantId;

    /**
     * 垫款客户 {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 备款账户id {@link XhsCustomerReserveAcct#getId()}
     */
    private String reserveAcctId;

    /**
     * 垫款类型 {@link AdvancesTypeEnum}
     */
    private Integer advancesType;

    /**
     * 垫款金额
     */
    private BigDecimal amount;

    /**
     * 回款时间类型 {@link AdvancesReturnTimeTypeEnum}
     */
    private Integer returnTimeType;

    /**
     * 回款时间
     */
    private String returnTime;

    /**
     * 附件列表
     */
    private String files;

    /**
     * 客户联系人
     */
    private String custLiaison;

    /**
     * 联系方式
     */
    private String phoneNumber;

    /**
     * 审批编号
     */
    private String approvalCode;

    /**
     * 审批状态 {@link ApprovalStatusEnum}
     */
    private String approvalStatusCode;

    /**
     * 生效时间
     */
    private Date startTime;

    /**
     * 生效结束时间
     */
    private Date endTime;

    /**
     * 垫款状态 {@link AdvancesStatusEnum}
     */
    private Integer advancesStatus;

    /**
     * 下一次任务执行时间
     */
    private Date nextTaskTime;

    /**
     * 回款统计类型 {@link AdvancesCollectionTypeEnum}
     */
    private Integer collectionType;

    /**
     * 主体名称
     */
    private String companyName;

}
