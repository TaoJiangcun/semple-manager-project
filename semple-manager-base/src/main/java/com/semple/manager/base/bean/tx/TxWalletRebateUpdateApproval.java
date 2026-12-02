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
 * @date 2025年11月03日 13:56
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxWalletRebateUpdateApproval extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long corporateId;

    // 生效时间
    private Date effectiveTime;
    // 对公政策
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    // 对私政策
    private BigDecimal privatePolicy;
    // 对私后返
    private BigDecimal privateAfter;
    // 审批code
    private String approvalCode;
    // 申请人
    private String applicantId;
    // '审批状态'
    private  String approvalStatusCode;

    private String walletNames;
}
