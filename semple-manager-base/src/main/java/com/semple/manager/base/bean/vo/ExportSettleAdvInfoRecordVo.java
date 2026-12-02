package com.semple.manager.base.bean.vo;


import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExportSettleAdvInfoRecordVo {


    @ExcelColumn(value = 0, title = "结算时间")
    private String settleTime;


    //广告账户id
    @ExcelColumn(value = 1, title = "账户ID")
    private String advertiserId;

    //广告账户名称
    @ExcelColumn(value = 2, title = "账户名称")
    private String advertiserName;

    //结算标准 1 赠款，2非赠款，3赠款+非赠款
    @ExcelColumn(value = 3, title = "结算标准")
    private String settleStandardName;


    @ExcelColumn(value = 4, title = "消耗金额")
    private BigDecimal costAmount;


    //服务费点数
    @ExcelColumn(value = 5, title = "服务费点数")
    private BigDecimal serviceFeesRate;

    //服务费金额
    @ExcelColumn(value = 6, title = "服务费金额")
    private BigDecimal serviceFeesAmount;



    //代理商id
    @ExcelColumn(value = 7, title = "所属代理商")
    private String agentName;

    //账户类型id
    @ExcelColumn(value = 8, title = "账户分类")
    private String acctTypeName;


}
