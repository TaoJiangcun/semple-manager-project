package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/8/5 16:08
 * @description:
 */
@Data
public class AfterPointApplicationPageReqVo extends PageReqVo{

    /**
     * 审核状态编码 {link ApprovalStatusEnum}
     */
    private String approvalStatusCode;

    private String id;

    /**
     * 所属客户
     */
    private String custId;

    /**
     * 公司id
     */
    @JsonIgnore
    private Long corporateId;
}
