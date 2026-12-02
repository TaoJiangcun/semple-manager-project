package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/3/12 10:04
 * @description: 导入客户信息失败记录
 */
@Data
public class ExportSettleAdvFailRecordVo {



    @ExcelColumn(value = 0, title = "广告账户ID")
    private String advertiserId;


    @ExcelColumn(value = 1, title = "结算标准")
    private String settleStandard;


    @ExcelColumn(value = 2, title = "消耗金额")
    private BigDecimal costAmount;


    @ExcelColumn(value = 3, title = "服务费点数")
    private BigDecimal serviceFeesRate;


    @ExcelColumn(value = 4, title = "备注")
    private String remark;

    /**
     * 失败原因
     */
    @ExcelColumn(title = "失败原因", value = 5)
    private String failReason;
}
