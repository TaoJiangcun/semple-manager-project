package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年11月07日 16:39
 * @description
 */
@Data
public class ExportTxWalletAcctInfoRecordVo {
    // '钱包账户名称'
    @ExcelColumn(value = 0, title = "所属钱包名称")
    private String walletName;
    // 腾讯钱包id
    @ExcelColumn(value = 1, title = "所属钱包ID")
    private Long walletId;

    @ExcelColumn(value = 2, title = "所属客户")
    private String custName;
    @ExcelColumn(value = 3, title = "负责人")
    private String responsName;
    // 客户部门id
    @ExcelColumn(value = 4, title = "客户部门")
    private String deptName;
    // 账户id
    @ExcelColumn(value = 5, title = "绑定账户ID")
    private Long accountId;
    @ExcelColumn(value = 6, title = "绑定账户名称")
    private String accountName;

    // 返点类型
    @ExcelColumn(value = 7, title = "返点类型")
    private String rebateTypeName;

    // 对公政策
    @ExcelColumn(value = 8, title = "对公前返")
    private BigDecimal publicPolicy;
    // 对公后返
    @ExcelColumn(value = 9, title = "对公后返")
    private BigDecimal publicAfter;
    // 对私政策
    @ExcelColumn(value = 10, title = "对私前返")
    private BigDecimal privatePolicy;
    // 对私后返
    @ExcelColumn(value = 11, title = "对私后返")
    private BigDecimal privateAfter;


    @ExcelColumn(value = 8, title = "代理商")
    private String txAgentName;
    // 广告主行业
    @ExcelColumn(value = 7, title = "广告主行业")
    private String txIndustryName;

}
