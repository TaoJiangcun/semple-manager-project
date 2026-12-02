package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年03月11日 14:59
 * @description
 */
@Data
public class WalletTransRecordDetailRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private Integer tranType;
    private String tranTypeDesc;
    private String walletName;
    private String walletId;
    private BigDecimal amount;
    private BigDecimal rebatePolicy;
    private BigDecimal rebateAmount;
    private String rebateTypeName;
    private String custId;
    private String custName;
    private String responsName;
    private String responsDept;
    private String customerReserveName;
    private String customerReserveType;
    private String agentName;
    private String acctTypeName;
    private String tranOutId;
    private String transNo;
    private String tranTime;
}
