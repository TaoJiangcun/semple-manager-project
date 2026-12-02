package com.semple.manager.data.entity;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;

@Data
public class OptLogCountBean implements Serializable {


    @ExcelColumn(value = 0, title = "操作时间")
    private String optTime;

    @ExcelColumn(value = 1, title = "操作账户")
    private String acctNo;

    @ExcelColumn(value = 2, title = "标准客户操作数")
    private Integer custOptCount;

    @ExcelColumn(value = 3, title = "标准系统操作数")
    private Integer sysOptCount;

    @ExcelColumn(value = 4, title = "全域客户操作数")
    private Integer uniCustOptCount;

    @ExcelColumn(value = 5, title = "全域系统操作数")
    private Integer uniSysOptCount;


    @ExcelColumn(value = 6, title = "总客户操作数")
    private Integer custTotalOptCount;

    @ExcelColumn(value = 7, title = "总系统操作数")
    private Integer sysTotalOptCount;

}
