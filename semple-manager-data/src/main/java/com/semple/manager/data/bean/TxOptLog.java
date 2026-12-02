package com.semple.manager.data.bean;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName OceanQianchuanLogBean
 * @Description 操作日志查询返回实体bean
 * @Author aofaming
 * @Date 2024/3/14 9:55
 * @Version 1.0
 */
@Data
public class TxOptLog implements Serializable {


    private Long id;

    private String advId;

    //操作对象Id
    @ExcelColumn(value = 0, title = "操作对象Id")
    private String operationObjectId;

    //操作对象名称
    @ExcelColumn(value = 1, title = "操作对象名称")
    private String operationObjectName;

    //操作内容
    @ExcelColumn(value = 2, title = "操作动作")
    private String operationAction;

    //操作对象类型
    @ExcelColumn(value = 3, title = "操作平台")
    private String operatorPlatform;

    //操作前后内容
    @ExcelColumn(value = 4, title = "操作前后内容")
    private String operationLog;


    @ExcelColumn(value = 5, title = "操作人")
    private String frontedOperator;

    //操作时间
    @ExcelColumn(value = 6, title = "操作时间")
    private String createdTime;


    private String operatorPlatformCode;


    @TableLogic
    private Integer deleted;

    //创建人
    private String createBy;

    //创建时间
    private Date createTime;

    //更新人
    private String updateBy;

    //更新时间
    private Date updateTime;

}
