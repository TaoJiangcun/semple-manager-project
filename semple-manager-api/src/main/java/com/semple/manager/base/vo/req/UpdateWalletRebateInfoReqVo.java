package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月05日 18:12
 * @description
 */
@Data
public class UpdateWalletRebateInfoReqVo {
    // 客户id
    private String custId;

    // 代理商
    private Long agentId;

    private Long walletId;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型id
    private Integer rebateTypeId;
    // 生效状态
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    private String updateBy;
}
