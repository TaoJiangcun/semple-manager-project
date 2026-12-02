package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月26日 17:39
 * @classname ExportAdvancesInfoDataDetailRespVo
 * @description 导出垫款明细数据明细
 */
@Data
public class ExportAdvancesInfoDataDetailRespVo {
    private Integer advancesStatus;
    @ExcelColumn(value = 0, title = "垫款状态")
    private String advancesStatusDesc;

    @ExcelColumn(value = 1, title = "垫款客户")
    private String custName;

    @ExcelColumn(value = 2, title = "客户负责人")
    private String responsName;

    @ExcelColumn(value = 3, title = "客户标签")
    private String tagStr;

    @ExcelColumn(value = 4, title = "商务")
    private String businessName;

    // 垫款金额
    private BigDecimal amount;
    @ExcelColumn(value = 5, title = "垫款额度")
    private String amountStr;

    // 已使用垫款金额
    private BigDecimal usedAdvancesAmount;
    @ExcelColumn(value = 6, title = "已使用垫款")
    private String usedAdvancesAmountStr;
    // 可使用垫款金额
    private BigDecimal unUsedAdvancesAmount;
    @ExcelColumn(value = 7, title = "可使用垫款")
    private String unUsedAdvancesAmountStr;

    @ExcelColumn(value = 8, title = "逾期次数")
    private String overdueNumStr;
    private Integer overdueNum;

}
