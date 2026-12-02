package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年11月05日 18:15
 * @description
 */
@Data
public class QueryTxWalletRebateInsertApprovalRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 客户信息
    private String custId;
    private String custName;
    // '所属钱包'
    private Long walletId;
    // '钱包账户名称'
    private String walletName;
    // 生效类型
    private Integer effectiveType;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date effectiveTime;
    // 审批编号
    private String approvalCode;

    private String approvalStatusCode;
    private String approvalStatusDesc;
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

    private String applicantId;
    private String applicantName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
