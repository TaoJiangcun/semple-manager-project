package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年11月03日 10:57
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxWalletRebateInsertApproval extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long corporateId;
    // 客户Id
    private String custId;
    // '所属钱包'
    private Long walletId;
    //  生效类型 1.立即生效，2.指定时间
    private Integer effectiveType;
    // 生效时间
    private Date effectiveTime;
    // 对公政策
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    // 对私政策
    private BigDecimal privatePolicy;
    // 对私后返
    private BigDecimal privateAfter;
    // 返点类型
    private Integer rebateTypeId;
    // 审批code
    private String approvalCode;
    // 申请人
    private String applicantId;
    // '审批状态'
    private  String approvalStatusCode;
}
