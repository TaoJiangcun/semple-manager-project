package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月20日 10:38
 * @description
 */
@Data
public class ExportPointsAccountInfoRecordVo {

    //账户名称
    @ExcelColumn(value = 0, title = "账户名称")
    private String advertiserName;
    //广告账户
    @ExcelColumn(value = 1, title = "账号ID")
    private String advertiserId;
    @ExcelColumn(value =2, title = "严重违规")
    private Integer majorViolation;
    @ExcelColumn(value =3, title = "一般违规")
    private Integer minorViolation;
    //客户名称
    @ExcelColumn(value =4, title = "所属客户")
    private String custName;

    //客户负责人名称
    @ExcelColumn(value =5, title = "客户负责人")
    private String responsName;
    //部门名称
    @ExcelColumn(value =6, title = "客户负责人部门")
    private String deptName;
    //账户主体
    @ExcelColumn(value =7, title = "账户主体")
    private String advertiserSubject;
    //代理商
    @ExcelColumn(value =8, title = "代理商")
    private String agentName;
    //账户类型名称
    @ExcelColumn(value =9, title = "账户分类")
    private String acctTypeName;
    //一级分类
    @ExcelColumn(value =10, title = "一级行业")
    private String firstIndustryName;
    //二级分类
    @ExcelColumn(value =11, title = "二级行业")
    private String secondIndustryName;


}
