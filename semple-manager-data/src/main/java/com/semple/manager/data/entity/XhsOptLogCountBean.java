package com.semple.manager.data.entity;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;

@Data
public class XhsOptLogCountBean implements Serializable {


    @ExcelColumn(value = 0, title = "操作时间")
    private String optTime;

    @ExcelColumn(value = 1, title = "操作账户")
    private String acctNo;

    @ExcelColumn(value = 2, title = "客户操作数")
    private Integer custOptCount;

    @ExcelColumn(value = 3, title = "系统操作数")
    private Integer sysOptCount;

}
