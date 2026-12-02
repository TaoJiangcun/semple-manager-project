package com.semple.manager.base.vo.req;

import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/31 16:18
 * @description: 批量审批对私打款
 */
@Data
public class BatchApprovePrivatePayRecordReqVo {

    /**
     * id
     */
    private List<String> ids;

    /**
     * 审核状态 (1:待审核 2:已审核 3:已驳回)
     */
    private Integer approvalStatus;

    /**
     * 驳回原因
     */
    private String rejectReason;
}
