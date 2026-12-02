package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname ExportTxAdvertiserAcctInfoVo
 * @date 2024-11-12 18:15
 * @description 腾讯广告账户导出
 */
@Data
public class ExportTxAdvertiserAcctInfoVo {
    //账户名称
    @ExcelColumn(title = "账户名称" , value = 0)
    private String advertiserName;

    //广告账户
    @ExcelColumn(title = "账户ID" , value = 1)
    private String advertiserId;
    //客户名称
    @ExcelColumn(title = "所属客户", value = 2)
    private String custName;

    //客户负责人名称
    @ExcelColumn(title = "客户负责人", value = 3)
    private String responsName;

    //部门名称
    @ExcelColumn(title = "所属部门", value = 4)
    private String deptName;

    //返点类型
    @ExcelColumn(title = "返点类型", value = 5)
    private String rebateTypeName;
    //对公政策
    @ExcelColumn(title = "对公前返", value = 6)
    private BigDecimal publicPolicy;

    //对公后返
    @ExcelColumn(title = "对公后返", value = 7)
    private BigDecimal publicAfter;

    //对私政策
    @ExcelColumn(title = "对私前返", value = 8)
    private BigDecimal privatePolicy;

    //对私后返
    @ExcelColumn(title = "对私后返", value = 9)
    private BigDecimal privateAfter;
    //代理商
    @ExcelColumn(title = "代理商", value = 10)
    private String agentName;

    //行业类型
    @ExcelColumn(title = "行业分类", value = 11)
    private String industryClassName;

    //投放形式
    @ExcelColumn(title = "投放形式", value = 12)
    private String distributionMode;

    //一级分类
    @ExcelColumn(title = "一级行业", value = 13)
    private String firstIndustry;

    //二级分类
    @ExcelColumn(title = "二级行业", value = 14)
    private String secondIndustry;

    //创建人
    @ExcelColumn(title = "创建人", value = 15)
    private String createUser;
    @ExcelColumn(title = "创建时间", value = 16)
    private String createTimeStr;
    //创建时间
    private Date createTime;
}
