package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月05日 14:26
 * @description
 */
@Data
public class QueryAddWalletRebateApprovalRespVo implements Serializable {
    private Long id;

    // 申请人
    private String applicantId;
    private String applicantName;
    // 客户信息
    private String custId;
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
