package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/3/11 10:22
 * @description: 钱包转账资金类型
 */
@Data
public class TransferCapital {

    /**
     * 转账资金类型 {link OceanTransferCapitalTypeEnum}
     */
    private String capitalType;

    /**
     * 转账金额(单位：分)
     */
    private BigDecimal transferAmount;

    /**
     * 转账资金状态 {link OceanTransferStatusEnum}
     */
    private String transferStatus;

    /**
     * 失败原因
     */
    private String failReason;
}
