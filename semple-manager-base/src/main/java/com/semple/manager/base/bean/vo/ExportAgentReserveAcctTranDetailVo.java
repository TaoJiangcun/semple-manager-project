package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;

@Data
public class ExportAgentReserveAcctTranDetailVo implements Serializable {

    @ExcelColumn(value = 0, title = "交易类型")
    private String tranTypeDes;

    @ExcelColumn(value = 1, title = "交易金额")
    private String tranAmount;

    @ExcelColumn(value = 2, title = "账户余额")
    private String totalAmount;

    @ExcelColumn(value = 3, title = "记录ID")
    private String idStr;
    private Long id;

    @ExcelColumn(value = 4, title = "更新时间")
    private String createTime;
}
