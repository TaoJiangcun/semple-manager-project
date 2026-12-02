package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月24日 10:36
 * @description
 */
@Data
public class QueryXhsRebateInsertApprovalRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 所属客户
    private String custId;

    private String custName;

    // 返点类型
    private Integer rebateType;

    private String rebateTypeName;

    // 广告账户数量
    private Integer advertiserAcctNum;

    // 生效类型 1.立即生效 2.指定时间生效
    private Integer effectiveType;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date effectiveTime;

    // 审批code
    private String approvalCode;

    // 申请人id
    private String applicantId;

    private String applicantName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    // 审批状态code
    private String approvalStatusCode;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对私人政策
    private BigDecimal privatePolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私后返
    private BigDecimal privateAfter;
}
