package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年03月05日 18:36
 * @description
 */
@Data
public class WalletRebateInfoRespVo {
    private String id;

    // 客户id
    private String custId;

    // 客户名称
    private String custName;

    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 代理商名称
    private String agentName;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    private String walletName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long originalWalletId;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型名
    private String rebateTypeName;

    // 返点类型code
    private Long rebateTypeId;

    // 生效状态
    private String effectiveStatusCode;
    private String effectiveStatusDesc;
    private String businessLinesStr;
    private List<String> businessLines;

    // 生效时间
    private String effectiveTime;

    // 结束时间
    private String endTime;
    // 创建人
    private String createBy;
}
