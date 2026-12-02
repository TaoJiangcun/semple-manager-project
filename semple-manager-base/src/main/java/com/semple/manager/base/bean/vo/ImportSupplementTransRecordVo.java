package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/4/15 10:10
 * @description: 导入钱包订单补录信息
 */
@Data
public class ImportSupplementTransRecordVo {
    @ExcelColumn(value = 0, title = "交易时间（格式:2025-01-01 00:00:00）")
    private String tranTime;

    @ExcelColumn(value = 1, title = "交易编号")
    private String transNo;

    @ExcelColumn(value = 2, title = "转出方名称")
    private String tranOutAdvName;

    @ExcelColumn(value = 3, title = "转出方账户ID")
    private String tranOutAdvId;

    @ExcelColumn(value = 4, title = "转出方账户类型")
    private String tranOutType;

    @ExcelColumn(value = 5, title = "转入方账户名称")
    private String tranInAdvName;

    @ExcelColumn(value = 6, title = "转入方账户ID")
    private String tranInAdvId;

    @ExcelColumn(value = 7, title = "转入方账户类型")
    private String tranInType;

    /**
     * 转账类型 加款/退款
     */
    @ExcelColumn(value = 8, title = "转账类型")
    private String tranType;

    @ExcelColumn(value = 9, title = "转账总金额")
    private String totalAmount;

    @ExcelColumn(value = 10, title = "预付金额")
    private String prepayGeneralAmount;

    @ExcelColumn(value = 11, title = "授信金额")
    private String creditBrandAmount;

    @ExcelColumn(value = 12, title = "转账状态")
    private String tranStatusStr;

    @ExcelColumn(value = 13, title = "转账成功时间（格式:2025-01-01 00:00:00）")
    private String tranSuccessTime;

    @ExcelColumn(value = 14, title = "操作人名称")
    private String operateName;

    @ExcelColumn(value = 15, title = "操作人ID")
    private String operateId;

    @ExcelColumn(value = 16, title = "业务平台")
    private String platform;

    @ExcelColumn(value = 17, title = "所属客户ID")
    private String custId;

    @ExcelColumn(value = 18, title = "资金账户ID")
    private String customerReserveId;

    @ExcelColumn(value = 19, title = "是否增减资金账户余额（是/否）")
    private String changeFundAccount;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

}
