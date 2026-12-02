package com.semple.manager.base.bean.vo;

import com.semple.manager.base.enums.AdvancesCollectionTypeEnum;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/4/17 14:39
 * @description: 导出垫款明细
 */
@Data
public class ExportAdvancesApprovalRecordVo {

    @ExcelColumn(value = 0, title = "垫款状态")
    private String advancesStatusStr;

    @ExcelColumn(value = 1, title = "垫款客户")
    private String custName;

    @ExcelColumn(value = 2, title = "客户负责人")
    private String responsName;

    @ExcelColumn(value = 3, title = "客户标签")
    private String tagStr;

    @ExcelColumn(value = 4, title = "垫款金额")
    private String advancesAmountStr;

    @ExcelColumn(value = 5, title = "回款时间")
    private String advancesTimeStr;

    @ExcelColumn(value = 6, title = "回款统计")
    private String collectionTypeStr;

    @ExcelColumn(value = 7, title = "资金账户")
    private String reserveAcctName;

    @ExcelColumn(value = 8, title = "非垫款时间")
    private String noAdvanceTimeStr;

    @ExcelColumn(value = 9, title = "主体名称")
    private String companyName;

    @ExcelColumn(value = 10, title = "联系人")
    private String custLiaison;

    @ExcelColumn(value = 11, title = "联系方式")
    private String phoneNumber;

    @ExcelColumn(value = 12, title = "申请人")
    private String applicantName;

    @ExcelColumn(value = 13, title = "生效时间")
    private String startTimeStr;

    /**
     * 垫款状态 {@link AdvancesStatusEnum}
     */
    private Integer advancesStatus;
    /**
     * 垫款金额
     */
    private BigDecimal amount;
    /**
     * 下次任务时间
     */
    private Date nextTaskTime;
    /**
     * 回款统计类型 {@link AdvancesCollectionTypeEnum}
     */
    private Integer collectionType;

    /**
     * 生效时间
     */
    private Date startTime;

    /**
     * 回款时间类型 次日 次周 次月 自定义
     */
    private Integer returnTimeType;

    /**
     * 垫款类型 金额 时间
     */
    private Integer advancesType;

    /**
     * 回款时间
     */
    private String returnTime;

    /**
     * 应回款时间
     */
    private String expectedPaymentTime;

    /**
     * 非垫款时间类型
     */
    private Integer noAdvanceType;

    /**
     * 非垫款时间
     */
    private String noAdvanceTime;
}
