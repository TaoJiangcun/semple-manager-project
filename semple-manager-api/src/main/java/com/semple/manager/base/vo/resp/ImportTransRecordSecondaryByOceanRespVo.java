package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/7/21 10:36
 * @description: 二代订单导入
 */
@Data
public class ImportTransRecordSecondaryByOceanRespVo {

    /**
     * 交易时间（yyyy-MM-dd HH:mm:ss）
     */
    @ExcelColumn(title = "交易时间", value = 0)
    private String tranTime;

    /**
     * 交易类型（1：充值  2：退款）
     */
    @ExcelColumn(title = "交易类型", value = 1)
    private String tranType;

    /**
     * 所属代理商
     */
    @ExcelColumn(title = "所属代理商", value = 2)
    private String agentName;

    /**
     * 所属客户ID
     */
    @ExcelColumn(title = "所属客户ID", value = 3)
    private String custId;

    /**
     * 资金账户ID
     */
    @ExcelColumn(title = "资金账户ID", value = 4)
    private String customerReserveId;

    /**
     * 账户ID
     */
    @ExcelColumn(title = "账户ID", value = 5)
    private String accountId;

    /**
     * 账户名称
     */
    @ExcelColumn(title = "账户名称", value = 6)
    private String accountName;



    /**
     * 交易金额（正数）
     */
    @ExcelColumn(title = "交易金额", value = 10)
    private String tranAmount;

    /**
     * 返点类型
     */
    @ExcelColumn(title = "返点类型", value = 11)
    private String rebateTypeName;

    /**
     * 返点政策
     */
    @ExcelColumn(title = "返点政策", value = 12)
    private String rebatePolicy;

    /**
     * 是否增减资金账户余额（是/否）（1：是  0：否）
     */
    @ExcelColumn(title = "是否增减资金账户余额（是/否）", value = 13)
    private String changeReserve;

    /**
     * 备注
     */
    @ExcelColumn(title = "备注", value = 14)
    private String remark;

    /**
     * 账户分类名称（巨量、快手）
     */
    @ExcelColumn(title = "账户分类", value = 7)
    private String acctTypeName;

    /**
     * 行业分类名称（巨量、腾讯）
     */
    @ExcelColumn(title = "行业分类", value = 8)
    private String industryClassName;

    /**
     * 系统标签名称（巨量）
     */
    @ExcelColumn(title = "系统标签", value = 9)
    private String systemTagName;
}
