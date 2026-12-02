package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/4/9 15:30
 * @description: 新二代巨量导出
 */
@Data
public class ExportNewSecondaryOrderByOceanRecordVo {

    /**
     * 交易时间（yyyy-MM-dd HH:mm:ss）
     */
    @ExcelColumn(title = "交易时间", value = 0)
    private String tranTimeStr;

    /**
     * 交易类型（1：充值  2：退款）
     */
    @ExcelColumn(title = "交易类型", value = 1)
    private String tranTypeName;

    /**
     * 转出账户id
     */
    @ExcelColumn(title = "转出账户id", value = 2)
    private String tranOutAdvId;

    /**
     * 转出账户名称
     */
    @ExcelColumn(title = "转出账户名称", value = 3)
    private String tranOutAdvName;

    /**
     * 转入账户id
     */
    @ExcelColumn(title = "转入账户id", value = 4)
    private String tranInAdvId;

    /**
     * 转入账户名称
     */
    @ExcelColumn(title = "转入账户名称", value = 5)
    private String tranInAdvName;

    /**
     * 交易金额（正数）
     */
    @ExcelColumn(title = "交易金额", value = 6)
    private String tranAmount;

    /**
     * 返后金额（充值为负，退款为正）
     */
    @ExcelColumn(title = "实付金额", value = 7)
    private String rebateAmount;

    /**
     * 剩余金额
     */
    @ExcelColumn(title = "剩余金额", value = 8)
    private String remainAmount;

    /**
     * 代理商实付金额
     */
    @ExcelColumn(title = "代理商实付金额", value = 9)
    private String agentRebateAmount;

    /**
     * 代理商利润
     */
    @ExcelColumn(title = "代理商利润", value = 10)
    private String agentProfit;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 11)
    private String custName;

    /**
     * 客户负责人
     */
    @ExcelColumn(title = "客户负责人", value = 12)
    private String responseName;

    /**
     * 商务
     */
    @ExcelColumn(title = "商务", value = 13)
    private String businessName;

    /**
     * 交易编号
     */
    @ExcelColumn(title = "交易编号", value = 14)
    private String idStr;

    /**
     * 交易状态
     */
    @ExcelColumn(title = "交易状态", value = 15)
    private String tranStatusStr;

}
