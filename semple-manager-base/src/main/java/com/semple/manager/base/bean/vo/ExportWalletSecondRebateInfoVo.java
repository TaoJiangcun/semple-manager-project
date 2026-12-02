package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025年12月19日 09:50
 * @description 巨量二代钱包返点导出
 */
@Data
public class ExportWalletSecondRebateInfoVo {

    @ExcelColumn(value = 0, title = "ID")
    private String id;

    @ExcelColumn(value = 1, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 2, title = "钱包名称")
    private String walletName;

    @ExcelColumn(value = 3, title = "生效时间")
    private String effectiveTime;

    @ExcelColumn(value = 4, title = "返点类型")
    private String rebateTypeName;

    @ExcelColumn(value = 5, title = "对公政策")
    private String publicPolicy;

    @ExcelColumn(value = 6, title = "对私政策")
    private String privatePolicy;

    @ExcelColumn(value = 7, title = "对公后返")
    private String publicAfter;

    @ExcelColumn(value = 8, title = "对私后返")
    private String privateAfter;

    @ExcelColumn(value = 9, title = "代理商")
    private String agentName;

    @ExcelColumn(value = 10, title = "系统标签")
    private String tag;

    @ExcelColumn(value = 11, title = "账户分类")
    private String acctTypeName;

    @ExcelColumn(value = 12, title = "创建人")
    private String createBy;


}
