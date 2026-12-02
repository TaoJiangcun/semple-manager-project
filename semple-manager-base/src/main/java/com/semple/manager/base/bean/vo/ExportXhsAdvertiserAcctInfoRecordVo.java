package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/4/22 16:21
 * @description: 小红书-导出广告账户
 */
@Data
public class ExportXhsAdvertiserAcctInfoRecordVo {

    @ExcelColumn(value = 0, title = "子账户名称")
    private String subAdvertiserName;

    @ExcelColumn(value = 1, title = "子账户id")
    private String subAdvertiserId;

    @ExcelColumn(value = 2, title = "所属客户")
    private String custName;

    /**
     * 负责人（负责人/所属部门）
     */
    @ExcelColumn(value = 3, title = "负责人")
    private String responsInfo;

    private String responsName;
    private String responsDept;

    @ExcelColumn(value = 4, title = "投放账号id")
    private String campaignAccountId;

    @ExcelColumn(value = 5, title = "品牌广告主")
    private String brandAdvertiser;

    @ExcelColumn(value = 6, title = "开户主体")
    private String openSubject;

    @ExcelColumn(value = 7, title = "账户行业")
    private String accountIndustry;

    @ExcelColumn(value = 8, title = "邮箱")
    private String email;

    @ExcelColumn(value = 9, title = "运营类型")
    private String operationTypeDesc;

    @ExcelColumn(value = 10, title = "代理商")
    private String agentName;

    @ExcelColumn(value = 11, title = "开户日期")
    private String openTimeStr;
    private Date openTime;

    @ExcelColumn(value = 12, title = "返点类型")
    private String rebateTypeName;

    @ExcelColumn(value = 13, title = "对公前")
    private String publicPolicyStr;
    private BigDecimal publicPolicy;

    @ExcelColumn(value = 14, title = "对公后")
    private String publicAfterStr;
    private BigDecimal publicAfter;

    @ExcelColumn(value = 15, title = "对私前")
    private String privatePolicyStr;
    private BigDecimal privatePolicy;

    @ExcelColumn(value = 16, title = "对私后")
    private String privateAfterStr;
    private BigDecimal privateAfter;

    @ExcelColumn(value = 17, title = "创建人")
    private String createdBy;

    @ExcelColumn(value = 18, title = "创建时间")
    private String createdTimeStr;
    private Date createdTime;

}
