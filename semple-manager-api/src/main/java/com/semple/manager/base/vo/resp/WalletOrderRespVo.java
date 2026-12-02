package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:28
 * @description: 手动补单接口返回
 */
@Data
public class WalletOrderRespVo {

    /**
     * 交易类型 {@link TransferTypeEnum}
     * 充值（大钱包转账到小钱包）
     * 退款（小钱包转账到大钱包）
     * 转账（客户小钱包A转账到小钱包B）
     */
    private Integer type;

    /**
     * 转账单号
     */
    private String transferSerial;

    /**
     * 转账记录
     */
    private EnterOrderTransferRecordRespVo transferRecord;

    /**
     * 交易明细
     */
    private List<EnterOrderTransactionDetailsRespVo> transactionDetailList;

    /**
     * 错误提示类型 1.未查询到该转账编号的交易记录  2.交易单已录入
     */
    private Integer errorType;
}
