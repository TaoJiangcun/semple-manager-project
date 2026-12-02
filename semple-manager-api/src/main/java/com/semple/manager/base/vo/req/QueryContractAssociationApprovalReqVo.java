package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author feilong
 * @date 2026年02月06日 15:30
 * @description
 */
@Data
public class QueryContractAssociationApprovalReqVo {
    private Long  corporateId;
    private String approvalStatusCode;
    private Integer contractStatus;
    private Integer contractType;
    // 公司主体
    private String companyPrincipal;
    // 广告主主体名称
    private String advertiserEntityName;
    // 关联主体名称
    private String associatedEntity;

    private Integer pageIndex;
    private Integer pageSize;
}
