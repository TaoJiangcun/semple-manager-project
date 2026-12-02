package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/2/20 10:26
 * @description: 退款明细单导出
 */
@Data
public class RefundCashApprovalDetailExportRespVo {

    /**
     * 父id
     */
    @ExcelColumn(title = "父ID", value = 0)
    private String parentId;

    /**
     * 子id
     */
    @ExcelColumn(title = "子ID", value = 1)
    private String childId;

    /**
     * 时间 格式：yyyy-MM-dd HH:mm
     */
    @ExcelColumn(title = "时间", value = 2)
    private String createTime;

    /**
     * 类型 1：打款 2：红票
     */
    @ExcelColumn(title = "类型", value = 3)
    private String type;

    /**
     * 金额（打款单总金额或红票总金额）
     */
    @ExcelColumn(title = "金额", value = 4)
    private String amount;

    /**
     * 客户主体
     */
    @ExcelColumn(title = "客户主体", value = 5)
    private String recipientName;
    /**
     * 客户主体账号
     */
    @ExcelColumn(title = "客户主体账号", value = 6)
    private String recipientBankNo;

    /**
     * 我司主体
     */
    @ExcelColumn(title = "我司主体", value = 7)
    private String payBankName;
    /**
     * 我司主体账号
     */
    @ExcelColumn(title = "我司主体账号", value = 8)
    private String payBankNo;

    /**
     * 实际金额
     */
    @ExcelColumn(title = "退款/红字金额", value = 9)
    private String actualAmount;

    /**
     * 关联id
     */
    @ExcelColumn(title = "关联ID", value = 10)
    private String relationId;
}
