package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年06月04日 16:49
 * @description
 */
@Data
public class ExportOceanAdvertiserInfoRecordVo {
    @ExcelColumn(value = 1,  title = "所属钱包ID")
    private Long walletId;
    /**
     * 钱包账户名称
     */
    @ExcelColumn(value = 2,  title = "所属钱包名称")
    private String walletName;
    @ExcelColumn(value = 3,  title = "所属客户")
    private String custName;
    @ExcelColumn(value = 4,  title = "负责人")
    private String responsName;
    //广告账户名
    @ExcelColumn(value = 5,  title = "绑定账户名称")
    private String advertiserName;
    // 广告主id
    @ExcelColumn(value = 6,  title = "绑定账户ID")
    private Long advertiserId;
    // 广告主公司名称
    @ExcelColumn(value = 7,  title = "账户主体")
    private String advCompanyName;
    // 一代代理商公司名称
    @ExcelColumn(value = 8,  title = "代理商")
    private String firstAgentCompanyName;
    // 一级代理商账户名称
    @ExcelColumn(value = 9,  title = "账户分类")
    private String firstAgentName;
    //一级行业名称
    @ExcelColumn(value = 10,  title = "一级行业")
    private String firstIndustryName;
    //二级行业名称
    @ExcelColumn(value = 11,  title = "二级行业")
    private String secondIndustryName;
    @ExcelColumn(value = 12,  title = "返点类型")
    private String rebateTypeName;
    @ExcelColumn(value = 13,  title = "对公前反")
    private BigDecimal publicPolicy;
    @ExcelColumn(value = 14,  title = "对公后反")
    private BigDecimal publicAfter;
    @ExcelColumn(value = 15,  title = "对私前反")
    private BigDecimal privatePolicy;
    @ExcelColumn(value = 16,  title = "对私后反")
    private BigDecimal privateAfter;

}
