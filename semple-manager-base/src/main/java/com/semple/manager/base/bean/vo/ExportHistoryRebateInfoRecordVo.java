package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年06月23日 16:38
 * @description
 */
@Data
public class ExportHistoryRebateInfoRecordVo {
    //广告账户
    @JsonSerialize(using = ToStringSerializer.class)
    @ExcelColumn(value = 1, title = "账户ID")
    private Long advertiserId;
    //账户名称
    @ExcelColumn(value = 2, title = "账户名称")
    private String advertiserName;
    @ExcelColumn(value = 3, title = "账户主体")
    private String advertiserSubject;
    // 客户名称
    @ExcelColumn(value = 4, title = "所属客户")
    private String custName;
    //客户负责人
    @ExcelColumn(value = 5, title = "客户负责人")
    private String responsName;
    // 客户负责人部门i
    @ExcelColumn(value = 6, title = "客户负责人部门")
    private String deptName;
    @ExcelColumn(value = 7, title = "所属代理商")
    private String agentName;
    @ExcelColumn(value = 8, title = "账户分类")
    private String acctTypeName;
    @ExcelColumn(value = 9, title = "行业分类")
    private String industryClassName;
    @ExcelColumn(value = 10, title = "系统标签")
    private String systemTagName;
    @ExcelColumn(value = 11, title = "一级行业")
    private String firstIndustryName;
    @ExcelColumn(value = 12, title = "二级行业")
    private String secondIndustryName;
    @ExcelColumn(value = 13, title = "投放形式")
    private String distributionModeName;
    // 返点类型名
    @ExcelColumn(value = 14, title = "返点类型名")
    private String rebateTypeName;
    // 对公政策
    @ExcelColumn(value = 15, title = "对公政策")
    private BigDecimal publicPolicy;
    // 对私政策
    @ExcelColumn(value = 16, title = "对私政策")
    private BigDecimal privatePolicy;
    // 对公后返
    @ExcelColumn(value = 17, title = "对公后返")
    private BigDecimal publicAfter;
    // 对私后返
    @ExcelColumn(value = 18, title = "对私后返")
    private BigDecimal privateAfter;
    private Date effectiveTime;
    @ExcelColumn(value = 19, title = "生效时间")
    private String effectiveTimeStr;
    @ExcelColumn(value = 20, title = "失效时间")
    private String endTimeStr;
    private Date endTime;
}
