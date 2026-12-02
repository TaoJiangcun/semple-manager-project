package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月06日 11:34
 * @description
 */
@Data
public class QueryTxWalletRebateUpdateApprovalRespVo {
    private Long id;
    // 申请人
    private String applicantId;
    private String applicantName;
    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date effectiveTime;
    // 审批编号
    private String approvalCode;
    private String approvalStatusCode;
    private String approvalStatusDesc;
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    private BigDecimal privatePolicy;
    private BigDecimal privateAfter;
    private String walletNames;
    //钱包数量
    private Integer walletCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
