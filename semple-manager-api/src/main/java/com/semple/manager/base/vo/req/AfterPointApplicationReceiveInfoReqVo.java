package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/8/5 14:34
 * @description:
 */
@Data
public class AfterPointApplicationReceiveInfoReqVo {

    /**
     * 收款人
     */
    private String receiptName;

    /**
     * 收款账号
     */
    private String bankCardNum;

    /**
     * 开户银行
     */
    private String openingBank;

    /**
     * 收款金额
     */
    private BigDecimal amount;

    /**
     * 税点
     */
    private BigDecimal point;

    /**
     * 发票
     */
    private AddApprovalFilesReqVo file;
}
