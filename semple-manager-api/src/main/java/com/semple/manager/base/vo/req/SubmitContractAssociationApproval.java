package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2026年02月05日 15:27
 * @description 提交合同报备。关联审批
 */
@Data
public class SubmitContractAssociationApproval {
    private Long corporateId;

    // 合同类型 关联合同，报备合同
    @NotNull(message = "合同类型不能为空")
    private Integer contractType;

    // 广告主主体名称
    @NotEmpty(message = "广告主主体名称不能为空")
    private String advertiserEntityName;

    // 关联主体名称
    @NotEmpty(message = "关联/报备主体名称不能为空")
    private List<String> associatedEntitys;

    // 公司主体
    @NotEmpty(message = "我司主体不能为空")
    private String companyPrincipal;

    // 相关截图
    private AddApprovalFilesReqVo relatedScreenshotUrl;

    // 关联合同Id
    private Long contractId;

    private String remark;
}
