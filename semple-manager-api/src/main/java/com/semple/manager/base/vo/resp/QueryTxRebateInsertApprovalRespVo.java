package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryRebateApprovalRespVo
 * @date 2024/8/19
 * @description TODO
 */
@Data
public class QueryTxRebateInsertApprovalRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String applicantName;
    private String custName;
    // 生效类型
    private Integer effectiveType;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date effectiveTime;
    // 审批编号
    private String approvalCode;

    private String approvalStatusCode;
    private String approvalStatusDesc;
    private String agentName;

    private String industryClassName;
    private String rebateTypeDesc;
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    private BigDecimal privatePolicy;
    private BigDecimal privateAfter;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
