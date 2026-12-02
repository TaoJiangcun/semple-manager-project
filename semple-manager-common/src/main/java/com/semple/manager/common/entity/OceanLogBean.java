package com.semple.manager.common.entity;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName OceanQianchuanLogBean
 * @Description 操作日志查询返回实体bean
 * @Author aofaming
 * @Date 2024/3/14 9:55
 * @Version 1.0
 */
@Data
public class OceanLogBean implements Serializable {


    //操作对象Id
    @ExcelColumn(value = 0, title = "操作对象Id")
    private String objectId;

    //操作对象名称
    @ExcelColumn(value = 0, title = "操作对象名称")
    private String objectName;

    //操作内容
    @ExcelColumn(value = 0, title = "操作内容")
    private String contentTitle;

    //操作对象类型
    @ExcelColumn(value = 0, title = "操作对象类型")
    private String objectType;

    //操作前后内容
    @ExcelColumn(value = 0, title = "操作前后内容")
    private List<String> contentLog;

    //操作时间
    @ExcelColumn(value = 0, title = "操作时间")
    private String createTime;

    //操作人
    @ExcelColumn(value = 0, title = "操作人")
    private String operator;

    //操作IP
    @ExcelColumn(value = 0, title = "操作IP")
    private String optIp;
}
