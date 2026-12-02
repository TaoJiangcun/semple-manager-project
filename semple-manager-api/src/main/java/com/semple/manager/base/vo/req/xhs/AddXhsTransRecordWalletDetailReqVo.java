package com.semple.manager.base.vo.req.xhs;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/5/22 16:07
 * @description: 小红书资金类型交易明细
 */
@Data
public class AddXhsTransRecordWalletDetailReqVo {

    private Long id;

    /**
     * 记录id {link XhsTransRecord#getId()}
     */
    private String recordId;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 钱包类型（0：现金 1：授信）
     */
    private Integer walletType;

    @JsonIgnore
    private String bizRequestNo;
}
