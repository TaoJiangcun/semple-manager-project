package com.semple.manager.base.vo.resp.xhs;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2026/3/26 16:11
 * @description:
 */
@Data
public class XhsFailReminderInfoNotifyRespVo {

    /**
     * 通知用户
     */
    private String userId;

    private Long corporateId;


    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则ID
     */
    private Long reminderId;

    /**
     * 触发时间
     */
    private Date triggerTime;
    @ExcelColumn(title = "触发时间" , value = 0)
    private String triggerTimeStr;

    /**
     * 主体名称
     */
    @ExcelColumn(title = "未达标主体" , value = 1)
    private String subjectName;

    /**
     * 多个客户对应负责人
     */
    @ExcelColumn(title = "所属客户" , value = 2)
    private String custInfos;

    private String custIds;

    /**
     * 累计消耗
     */
    private BigDecimal totalCost;
    @ExcelColumn(title = "累计消耗" , value = 3)
    private String totalCostStr;

    /**
     * 日均消耗
     */
    private BigDecimal averageCost;
    @ExcelColumn(title = "日均消耗" , value = 4)
    private String averageCostStr;
}
