package com.semple.manager.base.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author feilong
 * @date 2026年02月05日 9:11
 * @description 关联或报备合同审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ContractAssociationApproval extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long corporateId;

    private String approvalCode;

    // 合同类型
    private Integer contractType;
    private String approvalStatusCode;

    // 广告主主体名称
    private String advertiserEntityName;

    // 关联主体名称
    private String associatedEntity;

    // 公司主体
    private String companyPrincipal;

    // 相关截图
    private String relatedScreenshot;

     // 关联合同Id
    private Long contractId;

    // 审批时间
    private Date approvalTime;

    private String remark;
}
