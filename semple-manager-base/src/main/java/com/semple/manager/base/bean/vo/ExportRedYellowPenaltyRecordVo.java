package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 红黄牌扣罚记录的 Excel 导出行，ID 使用文本避免精度丢失。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
public class ExportRedYellowPenaltyRecordVo {

    /**
     * 审批状态名称。
     */
    @ExcelColumn(title = "审批状态", value = 0)
    private String approvalStatusStr;

    /**
     * 所属客户名称。
     */
    @ExcelColumn(title = "所属客户", value = 1)
    private String custName;

    /**
     * 广告账户 ID。
     */
    @ExcelColumn(title = "账户ID", value = 2)
    private String advertiserId;

    /**
     * 广告账户名称。
     */
    @ExcelColumn(title = "账户名称", value = 3)
    private String advertiserName;

    /**
     * 红黄牌类型名称。
     */
    @ExcelColumn(title = "红黄牌类型", value = 4)
    private String cardTypeStr;

    /**
     * 扣罚金额。
     */
    @ExcelColumn(title = "扣罚金额", value = 5)
    private BigDecimal penaltyAmount;

    /**
     * 承担罚金的客户资金账户名称。
     */
    @ExcelColumn(title = "资金账户", value = 6)
    private String customerReserveAcctName;

    /**
     * 关联的原账户扣罚记录 ID。
     */
    @ExcelColumn(title = "关联记录ID", value = 7)
    private String accountPenaltyId;

    /**
     * 扣罚备注。
     */
    @ExcelColumn(title = "备注", value = 8)
    private String remark;

    /**
     * 添加人名称。
     */
    @ExcelColumn(title = "添加人", value = 9)
    private String createName;

    /**
     * 添加时间，格式为 yyyy-MM-dd HH:mm。
     */
    @ExcelColumn(title = "添加时间", value = 10)
    private String createTimeStr;
}
