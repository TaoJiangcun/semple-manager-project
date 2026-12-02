package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年11月05日 13:49
 * @description
 */
@Data
public class QueryTxWalletAcctInfoRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // '钱包账户名称'
    private String walletName;
    // 腾讯钱包id
    private Long walletId;

    private String custId;

    private String custName;

    private String responsName;
    // 客户部门id
    private String deptName;

    // 账户id
    private Long accountId;

    private String accountName;
    // 对公政策
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    // 对私政策
    private BigDecimal privatePolicy;
    // 对私后返
    private BigDecimal privateAfter;
    // 返点类型
    private Integer rebateTypeId;
    private String rebateTypeName;

    // 腾讯行业id
    private Long txIndustryId;
    // 广告主行业
    private String txIndustryName;
    // 管联钱包记录id
    private Long associatedWalletId;
}
