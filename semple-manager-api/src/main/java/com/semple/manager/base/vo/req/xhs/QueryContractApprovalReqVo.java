package com.semple.manager.base.vo.req.xhs;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class QueryContractApprovalReqVo implements Serializable {


    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;
    private Long id;
    private String approvalStatusCode;
    private Long corporateId;
    private String custId;
    private String companyPrincipa;
    private String custPrincipal;
    private String applicantId;
    private String platformName;
    private Integer contractStatus;
}
