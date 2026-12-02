package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import com.semple.manager.utils.enums.TransferStatusEnum;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/12/17 17:33
 * @description: 巨量二代钱包导出记录
 */
@Data
public class ExportWalletSecondTransRecordVo {

    /**
     * 交易时间（yyyy-MM-dd HH:mm:ss）
     */
    @ExcelColumn(title = "交易时间", value = 0)
    private String transactionTime;

    /**
     * 交易类型（1：充值  2：退款）
     */
    @ExcelColumn(title = "交易类型", value = 1)
    private String tranTypeName;
    private Integer type;

    /**
     * 交易钱包名称
     */
    @ExcelColumn(title = "交易钱包名称", value = 2)
    private String advertiserName;

    /**
     * 交易钱包id
     */
    @ExcelColumn(title = "交易钱包ID", value = 3)
    private String advertiserId;

    /**
     * 交易金额（单位：元）
     */
    @ExcelColumn(title = "交易金额", value = 4)
    private String amount;

    /**
     * 实付金额（单位：元 带正负号）
     */
    @ExcelColumn(title = "实付金额", value = 5)
    private String paymentAmount;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 6)
    private String custName;

    /**
     * 负责人
     */
    @ExcelColumn(title = "客户负责人", value = 7)
    private String responInfo;

    /**
     * 交易编号
     */
    @ExcelColumn(title = "交易编号", value = 8)
    private String transNo;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    @ExcelColumn(title = "是否扣除资金", value = 9)
    private String changeReserveStr;
}
