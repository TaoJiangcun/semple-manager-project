package com.semple.manager.data.entity;


import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

@Data
public class XhsAccountCountBean {



    @ExcelColumn(value = 0, title = "广告账户ID")
    private String advId;


    @ExcelColumn(value = 1, title = "操作人明细")
    private String accountDetail;
}
