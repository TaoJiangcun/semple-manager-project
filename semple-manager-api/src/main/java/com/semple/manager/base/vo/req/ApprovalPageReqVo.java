package com.semple.manager.base.vo.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/2/19 18:07
 * @description: 退现金审批分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ApprovalPageReqVo  extends PageReqVo{

    /**
     * 审批状态 {link ApprovalStatusEnum}
     */
    private String approvalStatusCode;

    private Long id;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 客户标签
     */
    private Integer custTag;

    /**
     * 我司打款账户id
     */
    private Long payAcctId;

    /**
     * 客户收款账户
     */
    private Long recipientAcctId;

    /**
     * 退款金额
     */
    private BigDecimal amount;

    /**
     * 审批编号
     */
    private String approvalCode;
}
