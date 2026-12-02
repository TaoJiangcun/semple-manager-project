package com.semple.manager.out.vo.req;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年04月09日 15:21
 * @description
 */
@Data
public class CreateApprovalInstancesReqVo {
    private String tenantAccessToken;
    private String approvalCode;
    private String createUserId;
    private String from;
}
