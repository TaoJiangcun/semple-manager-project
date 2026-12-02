package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/7/24 14:29
 * @description: 二代对公打款分页入参
 */
@Data
public class CustomerPayRecordSecondaryPageReqVo extends PageReqVo {

    private Long id;

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 代理商ID
     */
    private Long agentId;

    /**
     * 二代收款账户ID
     */
    private Long recipientId;

    /**
     * 打款金额
     */
    private BigDecimal payAmount;


    /***
     * 业务类型 (1 打款 / 2 退款)
     */
    private Integer businessType;

    /**
     * 审批状态 1 审批中 2 已拒绝 3 已同意
     */
    private Integer approvalStatus;

    @JsonIgnore
    private Long corporateId;
}
