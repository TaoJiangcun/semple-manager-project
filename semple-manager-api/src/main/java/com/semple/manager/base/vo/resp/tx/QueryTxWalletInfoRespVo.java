package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年11月04日 18:06
 * @description 钱包信息返回值
 */
@Data
public class QueryTxWalletInfoRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String custId;

    private String custName;

    private String responsName;
    // 客户部门id
    private String deptName;

    // '钱包账户名称'
    private String walletName;
    // 腾讯钱包id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;
    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentName;
    // 腾讯钱包代理商名称
    private String txAgentName;
    // 绑定的广告账户数量
    private Integer bindAdvertiserCnt;
    // 对公政策
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    // 对私政策
    private BigDecimal privatePolicy;
    // 对私后返
    private BigDecimal privateAfter;
    private String rebateTypeName;


}
