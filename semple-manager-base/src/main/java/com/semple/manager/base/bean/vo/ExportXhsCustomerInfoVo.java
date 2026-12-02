package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/4/21 16:00
 * @description: 小红书客户列表导出
 */
@Data
public class ExportXhsCustomerInfoVo {


    // 客户名称
    @ExcelColumn(value = 0, title = "客户名称")
    private String custName;

    @ExcelColumn(value = 1, title = "客户ID")
    private String id;

    //类型id
    @ExcelColumn(value = 2, title = "类型")
    private String  custTypeName;

    //客户联系人
    @ExcelColumn(value = 3, title = "联系人")
    private String liaison;

    // 客户联系电话
    @ExcelColumn(value = 4, title = "联系电话")
    private String phone;

    // 打款类型id
    @ExcelColumn(value = 5, title = "打款类型")
    private String paymentTypeDesc;

    //客户负责人
    @ExcelColumn(value = 6, title = "负责人（负责人/所属部门）")
    private String responsName;
    private String deptName;

    // 客户媒介id
    @ExcelColumn(value = 7, title = "媒介")
    private String mediumName;

    // 客户商务id
    @ExcelColumn(value = 8, title = "商务")
    private String businessName;

    // 所诉代理商
    @ExcelColumn(value = 9, title = "所属代理商")
    private String agentName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @ExcelColumn(value = 10, title = "创建时间")
    private String createTime;

}
