package com.semple.manager.base.vo.resp.xhs;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/3/21 15:29
 * @description: 小红书导入订单失败
 */
@Data
public class ExportXhsTransFailRecordVo {
    /**
     * 投放日期（不关注）
     */
    @ExcelColumn(title = "投放日期", value = 0)
    private String launchDay;

    /**
     * 操作类型（不关注）
     */
    @ExcelColumn(title = "操作类型", value = 1)
    private String operationType;

    /**
     * 业务类型（不关注）
     */
    @ExcelColumn(title = "业务类型", value = 2)
    private String businessType;

    /**
     * 资金类型（不关注）
     */
    @ExcelColumn(title = "资金类型", value = 3)
    private String fundType;

    /**
     * 子账户id
     */
    @ExcelColumn(title = "子账户id", value = 4)
    private String subAdvertiserId;

    /**
     * 数款对象（不关注）
     */
    @ExcelColumn(title = "数款对象", value = 5)
    private String userName;

    /**
     * 发生金额 正数为退款 负数为充值
     */
    @ExcelColumn(title = "发生金额", value = 6)
    private String amount;

    /**
     * 余额（不关注）
     */
    @ExcelColumn(title = "余额", value = 7)
    private String remainAmount;

    /**
     * 操作时间（格式 yyyy-MM-dd HH:mm:ss）
     */
    @ExcelColumn(title = "操作时间", value = 8)
    private String operatorTime;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 9)
    private String custName;

    /**
     * 资金账户id
     */
    @ExcelColumn(title = "资金账户id", value = 10)
    private String customerReserveId;

    /**
     * 是否增减资金账户余额（是/否）
     */
    @ExcelColumn(title = "是否增减资金账户余额（是/否）", value = 11)
    private String changeFundAccount;

    /**
     * 失败原因
     */
    @ExcelColumn(title = "失败原因", value = 12)
    private String failReason;
}
