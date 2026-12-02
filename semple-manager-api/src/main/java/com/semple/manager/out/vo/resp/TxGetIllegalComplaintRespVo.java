package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年12月01日 16:09
 * @description
 */
@Data
public class TxGetIllegalComplaintRespVo {

    // 违规单id
    private  String  illegalOrderId;
    // 广告账号id
    private Long advertiserAccountId;
    // 广告主名称
    private String advertiserName;
    // 处罚动作
    private Integer actionType;
    // 违规时间
    private String illegalTime;
    // 违规等级
    private Integer illegalLevel;
    // 处罚原因
    private String illegalReason;
    // 申述状态   AUDIT_PENDING 待审核 AUDIT_REJECT 审核拒绝 AUDIT_PASS 审核通过
    private String complaintStatus;
    // 驳回原因
    private String rejectReason;
    // 驳回凭证 URL 列表
    private List<String> rejectEvidenceList;
}
