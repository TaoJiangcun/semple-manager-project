package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author longfei
 * @classname ExportAdvertiserAcctInfoVo
 * @date 2024-11-12 18:15
 * @description TODO
 */
@Data
public class ExportAdvertiserAcctInfoVo {

    //账户名称
    @ExcelColumn(value = 0,title = "账户名称")
    private String advertiserName;

    //广告账户
    @ExcelColumn(value = 1,title = "账户ID")
    private String advertiserId;
    @ExcelColumn(value = 2, title = "所属客户id")
    private String custId;
    //客户名称
    @ExcelColumn(value = 3,title = "所属客户")
    private String custName;
    //客户负责人名称
    @ExcelColumn(value = 4,title = "负责人")
    private String responsName;

    //部门名称
    @ExcelColumn(value = 5,title = "所属部门")
    private String deptName;

    //账户主体
    @ExcelColumn(value = 6,title = "账户主体")
    private String advertiserSubject;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    //代理商
    @ExcelColumn(value = 7,title = "代理商")
    private String agentName;

    private Long acctTypeId;
    //账户类型名称
    @ExcelColumn(value = 8,title = "账户分类")
    private String acctTypeName;

    private Long systemTagId;
    //系统标签
    @ExcelColumn(value =9,title = "系统标签")
    private String systemTagName;

    //行业类型
    @ExcelColumn(value = 10,title = "行业分类")
    private String industryTypeName;

    private Long firstIndustryId;
    //一级分类
    @ExcelColumn(value = 11,title = "一级行业")
    private String firstIndustryName;

    private Long secondIndustryId;
    //二级分类
    @ExcelColumn(value = 12,title = "二级行业")
    private String secondIndustryName;

    private Long distributionModeId;
    //投放形式
    @ExcelColumn(value = 13,title = "投放形式")
    private String distributionModeName;


    //返点类型
    @ExcelColumn(value = 14,title = "返点类型")
    private String rebateTypeName;

    //对公政策
    @ExcelColumn(value = 15,title = "对公前")
    private BigDecimal publicPolicy;

    //对公后返
    @ExcelColumn(value = 16,title = "对公后")
    private BigDecimal publicAfter;

    //对私政策
    @ExcelColumn(value = 17,title = "对私前")
    private BigDecimal privatePolicy;

    //对私后返
    @ExcelColumn(value = 18,title = "对私后")
    private BigDecimal privateAfter;

    //账户状态 1，启用 2，禁用
    @ExcelColumn(value = 19,title = "状态")
    private String acctStatusStr;
    private Integer acctStatus;

    //创建人
    @ExcelColumn(value = 20,title = "创建人")
    private String createBy;

    //创建时间
    @ExcelColumn(value = 21,title = "创建时间")
    private String createTime;
}
