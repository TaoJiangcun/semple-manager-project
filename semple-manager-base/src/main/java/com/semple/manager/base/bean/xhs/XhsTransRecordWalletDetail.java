package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.enums.TransferStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2026/5/22 15:59
 * @description: 小红书交易资金类型明细
 */
@Data
public class XhsTransRecordWalletDetail {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 记录id {@link XhsTransRecord#getId()}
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

    /**
     * 交易状态 {@link TransferStatusEnum}
     */
    private Integer tranStatus;

    /**
     * 创建时间
     */
    private Date createTime;
}
