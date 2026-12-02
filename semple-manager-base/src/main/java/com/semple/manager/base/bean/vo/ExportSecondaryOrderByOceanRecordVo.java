package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/7/21 17:09
 * @description: 导出巨量二代订单
 */
@Data
public class ExportSecondaryOrderByOceanRecordVo {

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
     * 广告账户
     */
    @ExcelColumn(title = "广告账户", value = 5)
    private String accountName;

    /**
     * 账户ID
     */
    @ExcelColumn(title = "账户ID", value = 4)
    private String accountId;

    /**
     * 交易金额（正数）
     */
    @ExcelColumn(title = "交易金额", value = 6)
    private String tranAmount;

    /**
     * 返后金额（充值为负，退款为正）
     */
    @ExcelColumn(title = "实付金额", value = 9)
    private String rebateAmount;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 2)
    private String custName;

    /**
     * 客户负责人
     */
    @ExcelColumn(title = "客户负责人", value = 2)
    private String responseName;

    /**
     * 交易编号
     */
    @ExcelColumn(title = "交易编号", value = 15)
    private String idStr;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    @ExcelColumn(title = "是否扣除资金", value = 15)
    private String changeReserveStr;


}
