package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/4 16:44
 * @description: 钱包转账记录
 */
@Data
public class EnterWalletOrderTransferRecordRespVo {

    /**
     * uuid
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 交易时间
     */
    private String transactionTime;

    /**
     * 交易类型
     * 充值（大钱包转账到小钱包）
     * 退款（小钱包转账到大钱包）
     */
    private String type;

    /**
     * 转出钱包
     */
    private String TransferOutWalletName;

    /**
     * 转出钱包ID
     */
    private Long TransferOutWalletId;

    /**
     * 转入钱包名称
     */
    private String TransferIntoWalletName;

    /**
     * 转入钱包ID
     */
    private Long TransferIntoWalletId;

    /**
     * 交易金额（单位：元）
     */
    private String amount;

    /**
     * 资金类型 {link OceanTransferCapitalTypeEnum}
     */
    //private String capitalType;

    /**
     * 所属客户
     */
    private String custName;
    private String custId;

    /**
     * 负责人
     */
    private String responName;

    /**
     * 交易状态 {link OceanTransferStatusEnum}
     */
    private String transferStatus;

    /**
     * 代理商
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 小钱包id
     */
    private Long subWalletId;

    /**
     * 交易明细
     */
    private List<EnterWalletOrderTransactionDetailsRespVo> children;

    /**
     * 转账资金类型列表
     */
    @JsonIgnore
    private List<TransferCapital> transferCapitalRecordList;
}
