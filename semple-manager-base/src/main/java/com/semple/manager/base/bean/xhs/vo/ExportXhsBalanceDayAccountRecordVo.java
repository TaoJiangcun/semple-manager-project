package com.semple.manager.base.bean.xhs.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/1/7 14:55
 * @description:
 */
@Data
public class ExportXhsBalanceDayAccountRecordVo {

    @ExcelColumn(value = 0, title = "统计时间")
    private String dateStr;

    @ExcelColumn(value = 1, title = "账户ID")
    private String subAdvertiserId;

    @ExcelColumn(value = 2, title = "账户名称")
    private String subAdvertiserName;

    @ExcelColumn(value = 3, title = "投放账号ID")
    private String campaignAccountId;

    @ExcelColumn(value = 4, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 5, title = "客户负责人")
    private String responsInfo;
    private String responsName;
    private String responsDept;

    @ExcelColumn(value = 6, title = "账户余额")
    private String balanceStr;
    private BigDecimal balance;
}
