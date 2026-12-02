package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/11/23 10:36
 * @description: 小红书返点导出实现类
 */
@Data
public class ExportXhsHistoryRebateInfoRecordVo {

    @ExcelColumn(value = 1, title = "子账户名称")
    private String subAdvertiserName;

    @ExcelColumn(value = 2, title = "子账户ID")
    private String subAdvertiserId;

    @ExcelColumn(value = 3, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 4, title = "负责人")
    private String responsName;
    private String deptName;

    @ExcelColumn(value = 5, title = "投放账号ID")
    private String campaignAccountId;

    @ExcelColumn(value = 6, title = "返点类型")
    private String rebateTypeName;

    @ExcelColumn(value = 7, title = "对公政策")
    private String publicPolicyStr;
    private BigDecimal publicPolicy;

    @ExcelColumn(value = 8, title = "对私政策")
    private String privatePolicyStr;
    private BigDecimal privatePolicy;

    @ExcelColumn(value = 9, title = "对公后返")
    private String publicAfterStr;
    private BigDecimal publicAfter;

    @ExcelColumn(value = 10, title = "对私后返")
    private String privateAfterStr;
    private BigDecimal privateAfter;

    @ExcelColumn(value = 11, title = "生效时间")
    private String effectiveTimeStr;
    private Date effectiveTime;

    @ExcelColumn(value = 12, title = "失效时间")
    private String endTimeStr;
    private Date endTime;

    @ExcelColumn(value = 13, title = "所属代理商")
    private String agentName;
}
