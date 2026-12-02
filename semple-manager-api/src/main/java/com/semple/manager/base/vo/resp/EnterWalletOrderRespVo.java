package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/4 16:44
 * @description: 钱包补单查询返回
 */
@Data
public class EnterWalletOrderRespVo {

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
     * 数据列表
     */
    private List<EnterWalletOrderTransferRecordRespVo> transferRecordList;

    /**
     * 错误提示类型 1.未查询到该转账编号的交易记录  2.交易单已录入
     */
    private Integer errorType;
}
