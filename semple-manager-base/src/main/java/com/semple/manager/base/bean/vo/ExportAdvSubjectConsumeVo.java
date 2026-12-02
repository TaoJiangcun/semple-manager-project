package com.semple.manager.base.bean.vo;


import com.semple.manager.base.vo.resp.CustInfoRespVo;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ExportAdvSubjectConsumeVo {

    //主体名称
    @ExcelColumn(value = 0,title = "主体名称")
    private String companyName;

    //所属客户列表
    @ExcelColumn(value = 1,title = "所属客户")
    private String custName;

    //总消耗
    @ExcelColumn(value = 2,title = "消耗")
    private BigDecimal totalCost;

    //关联数量
    @ExcelColumn(value = 3,title = "关联合同")
    private Long assconciaNum;
    //累计打款金额，未扣减退款
    @ExcelColumn(value = 4, title = "累计打款")
    private BigDecimal cumulativePayAmount;

    //累计退款金额
    @ExcelColumn(value = 5, title = "累计退款")
    private BigDecimal cumulativeRefundAmount;
    //打款金额
    @ExcelColumn(value = 6,title = "打款金额")
    private BigDecimal actualPayAmount;

    //打款率
    @ExcelColumn(value = 7,title = "打款率")
    private BigDecimal payRate;

    //已开票金额
    @ExcelColumn(value = 8,title = "已开票金额")
    private BigDecimal invoicedAmount;

    //待开票金额
    @ExcelColumn(value = 9,title = "待开票金额")
    private BigDecimal  toBeInvoicedAmount;
}
