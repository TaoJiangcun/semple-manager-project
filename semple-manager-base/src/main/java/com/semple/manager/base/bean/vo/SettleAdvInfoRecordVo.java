package com.semple.manager.base.bean.vo;


import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/***
 * 描述:结算账户信息导入实体类
 */
@Data
public class SettleAdvInfoRecordVo {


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
}
