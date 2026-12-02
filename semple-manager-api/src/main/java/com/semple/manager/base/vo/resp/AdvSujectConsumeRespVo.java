package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AdvSujectConsumeRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long companyId;

    //主体名称
    private String companyName;

    //所属客户列表
    private List<CustInfoRespVo> custList;

    //总消耗
    private BigDecimal totalCost;

    //关联数量
    private Long assconciaNum;

    //累计打款金额，未扣减退款
    private BigDecimal cumulativePayAmount;

    //累计退款金额
    private BigDecimal cumulativeRefundAmount;

    //实际打款金额 = 累计打款金额 - 累计退款金额
    private BigDecimal actualPayAmount;

    //打款率
    private BigDecimal payRate;

    //已开票金额
    private BigDecimal invoicedAmount;

    //待开票金额
    private BigDecimal  toBeInvoicedAmount;
}
