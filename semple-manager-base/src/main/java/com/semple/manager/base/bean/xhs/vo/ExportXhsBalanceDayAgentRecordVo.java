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
public class ExportXhsBalanceDayAgentRecordVo {

    @ExcelColumn(value = 0, title = "统计时间")
    private String dateStr;

    @ExcelColumn(value = 1, title = "代理商账户ID")
    private String acctId;

    @ExcelColumn(value = 2, title = "代理商账户名称")
    private String agentName;

    @ExcelColumn(value = 3, title = "账户余额")
    private String balanceStr;
    private BigDecimal balance;
}
