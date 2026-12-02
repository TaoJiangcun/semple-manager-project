package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/7/21 17:09
 * @description: 导出腾讯二代订单
 */
@Data
public class ExportSecondaryOrderByTencentRecordVo extends ExportSecondaryOrderCommonRecordVo {

    /**
     * 交易时间（yyyy-MM-dd HH:mm:ss）
     */
    @ExcelColumn(title = "交易时间", value = 0)
    private String tranTimeStr;
    private Date tranTime;

    /**
     * 交易类型（1：充值  2：退款）
     */
    @ExcelColumn(title = "交易类型", value = 1)
    private String tranTypeName;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 2)
    private String custName;

    /**
     * 资金账户
     */
    @ExcelColumn(title = "资金账户", value = 3)
    private String customerReserveName;

    /**
     * 账户ID
     */
    @ExcelColumn(title = "账户ID", value = 4)
    private String accountId;

    /**
     * 账户名称
     */
    @ExcelColumn(title = "账户名称", value = 5)
    private String accountName;

    /**
     * 交易金额（正数）
     */
    @ExcelColumn(title = "交易金额", value = 6)
    private String tranAmount;

    /**
     * 返点类型
     */
    @ExcelColumn(title = "返点类型", value = 7)
    private String rebateTypeName;

    /**
     * 返点政策
     */
    @ExcelColumn(title = "返点政策", value = 8)
    private String rebatePolicy;

    /**
     * 返后金额（充值为负，退款为正）
     */
    @ExcelColumn(title = "实付金额", value = 9)
    private String rebateAmount;

    /**
     * 所属代理商
     */
    @ExcelColumn(title = "所属代理商", value = 10)
    private String agentName;

    /**
     * 备注
     */
    @ExcelColumn(title = "备注", value = 14)
    private String remark;

    /**
     * 交易编号
     */
    @ExcelColumn(title = "交易编号", value = 15)
    private String idStr;
    private Long id;

    /**
     * 添加人
     */
    @ExcelColumn(title = "添加人", value = 16)
    private String createdName;

    /**
     * 添加时间
     */
    @ExcelColumn(title = "添加时间", value = 17)
    private String createTimeStr;
    private Date createTime;

    /**
     * 行业分类名称（巨量、腾讯）
     */
    @ExcelColumn(title = "行业分类", value = 11)
    private String industryClassName;

    /**
     * 行业平台名称（腾讯）
     */
    @ExcelColumn(title = "行业平台", value = 12)
    private String industryPlatformName;

}
