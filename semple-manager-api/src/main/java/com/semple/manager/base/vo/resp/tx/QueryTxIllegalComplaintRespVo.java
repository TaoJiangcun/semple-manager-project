package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年12月05日 18:24
 * @description
 */
@Data
public class QueryTxIllegalComplaintRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String custId;
    // 客户名称
    private String custName;

    private String responsName;

    // 客户部门id
    private String deptName;
    // 违规单id
    private  String  illegalOrderId;
    // 广告账号id
    private Long advertiserAccountId;
    // 广告主名称
    private String advertiserName;
    // 处罚动作
    private Integer actionType;
    private String actionTypeDesc;
    // 违规时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date illegalTime;
    // 违规等级
    private Integer illegalLevel;
    private String illegalLevelDesc;
    // 处罚原因
    private String illegalReason;
    // 申述状态   AUDIT_PENDING 待审核 AUDIT_REJECT 审核拒绝 AUDIT_PASS 审核通过
    private String complaintStatus;

    private String complaintStatusDesc;
    // 驳回原因
    private String rejectReason;
    // 驳回凭证 URL 列表
    private String rejectEvidenceList;
}
