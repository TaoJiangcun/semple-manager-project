package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025年12月02日 18:02
 * @description
 */
@Data
public class ExportWalletSecondAcctInfoVo {

    @ExcelColumn(value = 1, title = "钱包名称")
    private String walletName;

    @ExcelColumn(value = 2, title = "钱包ID")
    private String walletIdStr;

    @ExcelColumn(value = 3, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 4, title = "客户负责人")
    private String responsInfo;

    @ExcelColumn(value = 5, title = "代理商")
    private String agentName;

    @ExcelColumn(value = 6, title = "账户分类")
    private String acctTypeNames;

    @ExcelColumn(value = 7, title = "系统标签")
    private String tagNames;

    @ExcelColumn(value = 8, title = "返点类型")
    private String rebateTypeName;

    @ExcelColumn(value = 9, title = "对公政策")
    private String publicPolicyStr;

    @ExcelColumn(value = 10, title = "对私政策")
    private String privatePolicyStr;

    @ExcelColumn(value = 11, title = "对公后返")
    private String publicAfterStr;

    @ExcelColumn(value = 12, title = "对私后返")
    private String privateAfterStr;
}
