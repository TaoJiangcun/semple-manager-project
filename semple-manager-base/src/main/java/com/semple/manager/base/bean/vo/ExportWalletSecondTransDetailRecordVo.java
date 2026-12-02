package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/12/17 17:33
 * @description: 巨量二代钱包导出记录明细
 */
@Data
public class ExportWalletSecondTransDetailRecordVo {

    /**
     * 交易时间（yyyy-MM-dd HH:mm:ss）
     */
    @ExcelColumn(title = "交易时间", value = 0)
    private String transactionTime;

    /**
     * 交易类型（1：充值  2：退款）
     */
    @ExcelColumn(title = "交易类型", value = 1)
    private String tranTypeName;

    /**
     * 钱包名称
     */
    @ExcelColumn(title = "钱包名称", value = 2)
    private String accountName;

    /**
     * 钱包ID
     */
    @ExcelColumn(title = "钱包ID", value = 3)
    private String accountId;


    /**
     * 交易金额
     */
    @ExcelColumn(title = "交易金额", value = 4)
    private String transactionAmount;

    /**
     * 返点类型名称
     */
    @ExcelColumn(title = "返点类型名称", value = 5)
    private String rebateTypeName;

    /**
     * 返点政策
     */
    @ExcelColumn(title = "返点政策", value = 6)
    private String rebatePoint;

    /**
     * 实付金额
     */
    @ExcelColumn(title = "实付金额", value = 7)
    private String paymentAmount;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 8)
    private String custName;

    /**
     * 负责人
     */
    @ExcelColumn(title = "客户负责人", value = 9)
    private String responInfo;

    /**
     * 资金账户
     */
    @ExcelColumn(title = "资金账户名称", value = 10)
    private String customerReserveName;

    /**
     * 资金账户类型
     */
    @ExcelColumn(title = "资金账户类型",value = 11)
    private String customerReserveType;

    /**
     * 代理商名称
     */
    @ExcelColumn(title = "代理商名称", value = 12)
    private String agentName;

    /**
     * 账户分类
     */
    @ExcelColumn(title = "账户分类", value = 13)
    private String acctTypeClassName;

    /**
     * 系统标签
     */
    @ExcelColumn(title = "系统标签", value = 14)
    private String systemTagName;

    /**
     * 关联充值单
     */
    @ExcelColumn(title = "关联充值单", value = 15)
    private String relationRechargeNo;

}
