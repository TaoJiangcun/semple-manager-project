package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年08月04日 17:57
 */
@Data
public class ExportAccountPenaltyRecordVo {
    private Integer approvalStatus;
    @ExcelColumn(title = "审批状态", value = 0)
    private String approvalStatusStr;

    @ExcelColumn(title = "所属客户", value = 1)
    private String custName;

    // 巨量广告账户id
    @ExcelColumn(title = "账户ID", value = 2)
    private Long advertiserId;

    //账户名称
    @ExcelColumn(title = "账户名称", value = 3)
    private String advertiserName;

    // 消耗金额
    @ExcelColumn(title = "消耗金额", value = 4)
    private BigDecimal consumptionAmount;

    //扣罚倍数
    @ExcelColumn(title = "扣罚倍数", value = 5)
    private BigDecimal penaltyMulti;

    // 返点政策
    @ExcelColumn(title = "返点政策", value = 6)
    private BigDecimal rebatePolicy;

    //罚金
    @ExcelColumn(title = "实际罚金", value = 7)
    private BigDecimal fine;

    // 资金账户
    @ExcelColumn(title = "资金账户", value = 8)
    private String customerReserveAcctName;

    // 红黄牌扣罚
    @ExcelColumn(title = "红黄牌扣罚", value = 9)
    private BigDecimal redYellowPenaltyAmount;

    // 累计罚金
    @ExcelColumn(title = "累计罚金", value = 10)
    private BigDecimal totalFine;

    //备注
    @ExcelColumn(title = "备注", value = 11)
    private String remark;

    // 记录ID
    @ExcelColumn(title = "记录ID", value = 12)
    private String recordId;

    @ExcelColumn(title = "添加人", value = 13)
    private String createName;

    private Date createTime;

    @ExcelColumn(title = "添加时间", value = 14)
    private String createTimeStr;
}
