package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("wallet_trans_record_capital_detail")
public class WalletTransRecordCapitalDetail extends BaseEntity implements Serializable {


    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 交易金额
     */
    private BigDecimal amount;


    /**
     * 转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用
     */
    private String tranCapitalType;


    /**
     * 交易id {@link WalletTransRecord#getId}
     */
    private String tranId;

    /**
     * 转入钱包id {@link WalletAcctInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranInWalletId;

    /**
     * 转入钱包名称
     */
    private String tranInWalletName;

    /**
     * 转出钱包id {@link WalletAcctInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranOutWalletId;

    /**
     * 转出钱包名称
     */
    private String tranOutWalletName;

    /**
     * 交易类型 {@link TransferTypeEnum}
     */
    private Integer tranType;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败
     */
    private Integer tranStatus;

    /**
     * 失败原因
     */
    private String reason;
}
