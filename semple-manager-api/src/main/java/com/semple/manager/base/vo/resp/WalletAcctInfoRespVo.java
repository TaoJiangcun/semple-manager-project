package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author feilong
 * @date 2025年03月10日 11:01
 * @description
 */
@Data
public class WalletAcctInfoRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 钱包账户名称
     */
    private String walletName;

    /**
     * 钱包id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    /**
     * 所属客户
     */
    private String custId;

    private String custName;
    private String responsName;

    private String responsDept;

    /**
     * 代理商ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentName;


    private String acctTypeName;

    private String rebateTypeName;

    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    private BigDecimal privatePolicy;
    private BigDecimal privateAfter;
    private String businessLinesStr;
    private List<String> businessLines;
}
