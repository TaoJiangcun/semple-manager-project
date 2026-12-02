package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author longfei
 * @classname ExportCustomerInfoVo
 * @date 2024-11-12 14:11
 * @description 导出客户信息Vo
 */
@Data
public class ExportCustomerInfoVo {
    @ExcelColumn(value = 0, title = "客户ID")
    private String id;

    // 客户名称
    @ExcelColumn(value = 1, title = "客户名称")
    private String custName;

    //类型id
    @ExcelColumn(value = 2, title = "客户类型")
    private String  custTypeName;

    @ExcelColumn(value = 3, title = "客户标签")
    private String tags;

    @ExcelColumn(value = 4, title = "关联商机")
    private String followUpName;
    private Long followUpId;

    //客户联系人
    @ExcelColumn(value = 5, title = "联系人")
    private String liaison;

    // 客户联系电话
    @ExcelColumn(value = 6, title = "联系电话")
    private String phone;

    // 打款类型id
    @ExcelColumn(value = 7, title = "打款类型")
    private String paymentTypeDesc;

    //客户负责人
    @ExcelColumn(value = 8, title = "负责人")
    private String responsName;

    @ExcelColumn(value = 9, title = "所属部门")
    private String deptName;

    // 客户媒介id
    @ExcelColumn(value = 10, title = "媒介")
    private String mediumName;

    // 客户商务id
    @ExcelColumn(value = 11, title = "商务")
    private String businessName;

    @ExcelColumn(value = 12, title = "收款账户")
    private String receiptNames;

    @ExcelColumn(value = 13, title = "创建人")
    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @ExcelColumn(value = 14, title = "创建时间")
    private String createTime;

    private String tagStr;

    private String custMarker;


    private String recipientIds;

}
