package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/11/7 15:20
 * @description: 腾讯钱包交易明细
 */
@Data
public class ExportTxWalletDetailRecordVo {

    /**
     * 交易类型（1：充值  2：退款）
     */
    @ExcelColumn(title = "交易类型", value = 0)
    private String tranTypeName;

    /**
     * 钱包ID
     */
    @ExcelColumn(title = "钱包ID", value = 1)
    private String accountId;

    /**
     * 钱包名称
     */
    @ExcelColumn(title = "钱包名称", value = 2)
    private String accountName;

    /**
     * 交易金额
     */
    @ExcelColumn(title = "交易金额", value = 3)
    private String transactionAmount;

    /**
     * 返点类型名称
     */
    @ExcelColumn(title = "返点类型名称", value = 4)
    private String rebateTypeName;

    /**
     * 返点政策
     */
    @ExcelColumn(title = "返点政策", value = 5)
    private String rebatePoint;

    /**
     * 实付金额
     */
    @ExcelColumn(title = "实付金额", value = 6)
    private String paymentAmount;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 7)
    private String custName;

    /**
     * 负责人
     */
    @ExcelColumn(title = "负责人", value = 8)
    private String responInfo;

    /**
     * 资金账户
     */
    @ExcelColumn(title = "资金账户", value = 9)
    private String fundAccountName;

    /**
     * 代理商名称
     */
    @ExcelColumn(title = "代理商名称", value = 10)
    private String agentName;

    /**
     * 关联充值单
     */
    @ExcelColumn(title = "关联充值单", value = 11)
    private String relationRechargeNo;

}
