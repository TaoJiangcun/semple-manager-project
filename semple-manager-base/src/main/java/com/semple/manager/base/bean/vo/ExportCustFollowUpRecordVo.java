package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/18 17:00
 * @description:
 */
@Data
public class ExportCustFollowUpRecordVo {

    private Long id;

    /**
     * 客户主体
     */
    @ExcelColumn(value = 0, title = "客户主体")
    private String subjectName;

    /**
     * 客户属性
     */
    @ExcelColumn(value = 1, title = "客户属性")
    private String attributeStr;
    private Integer attribute;

    /**
     * 负责人
     */
    @ExcelColumn(value = 2, title = "负责人")
    private String responName;
    private String responId;

    /**
     * 客户产品
     */
    @ExcelColumn(value = 3, title = "客户产品")
    private String product;

    /**
     * 联系人
     */
    @ExcelColumn(value = 4, title = "联系人")
    private String liaison;

    /**
     * 联系方式
     */
    @ExcelColumn(value = 5, title = "联系方式")
    private String liaisonMobile;

    /**
     * 客户职位
     */
    @ExcelColumn(value = 6, title = "客户职位")
    private String position;

    /**
     * 客户行业
     */
    @ExcelColumn(value = 7, title = "客户行业")
    private String industryStr;
    private Integer industry;

    /**
     * 投放平台
     */
    @ExcelColumn(value = 8, title = "投放平台")
    private String platformNameStr;
    private List<String> platformNames;

    /**
     * 客户需求
     */
    @ExcelColumn(value = 9, title = "客户需求")
    private String demand;

    /**
     * 客户预算
     */
    @ExcelColumn(value = 10, title = "客户预算")
    private String budgetStr;
    private BigDecimal budget;

    /**
     * 跟进阶段
     */
    @ExcelColumn(value = 11, title = "跟进阶段")
    private String followStatusStr;
    private Integer followStatus;

//    /**
//     * 丢单原因
//     */
//    @ExcelColumn(value = 11, title = "丢单原因")
//    private String lostTypeStr;
//    private Integer lostType;

    /**
     * 备注
     */
    @ExcelColumn(value = 12, title = "备注")
    private String remarks;


    /**
     * 创建人
     */
    @ExcelColumn(value = 13, title = "创建人")
    private String createName;

    /**
     * 创建时间
     */
    @ExcelColumn(value = 14, title = "创建时间")
    private String createTimeStr;
    private Date createTime;

    /**
     * 流转记录
     */
    @ExcelColumn(value = 15, title = "流转记录")
    private String circulation;



}
