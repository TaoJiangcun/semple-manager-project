package com.semple.manager.data.entity;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName OceanQianchuanLogBean
 * @Description 操作日志查询返回实体bean
 * @Author aofaming
 * @Date 2024/3/14 9:55
 * @Version 1.0
 */
@Data
public class AdvMonitorImportBean implements Serializable {


    //操作对象Id
    @ExcelColumn(value = 0, title = "广告账户ID")
    private String advId;


    @ExcelColumn(value = 1, title = "账户分类")
    private String acctType;

    @ExcelColumn(value = 2, title = "广告账户主体")
    private String advertiserSubject;


    @ExcelColumn(value = 3, title = "渠道")
    private String advChannel;


    @ExcelColumn(value = 4, title = "商务")
    private String advBusiness;

    @ExcelColumn(value = 5, title = "媒介/助理")
    private String advMedium;


    @ExcelColumn(value = 6, title = "支持")
    private String advSupport;
}
