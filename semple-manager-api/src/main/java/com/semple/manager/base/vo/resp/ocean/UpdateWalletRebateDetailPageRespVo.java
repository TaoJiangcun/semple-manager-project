package com.semple.manager.base.vo.resp.ocean;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/3/16 17:21
 * @description:
 */
@Data
public class UpdateWalletRebateDetailPageRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String custId;

    private String custName;

    private String walletName;

    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicPolicy;

    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicAfter;

    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privatePolicy;

    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privateAfter;

    private String agentName;

    private String businessLinesStr;

    private List<String> businessLines;
}
