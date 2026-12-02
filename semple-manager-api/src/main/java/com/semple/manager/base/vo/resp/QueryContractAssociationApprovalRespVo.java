package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2026年02月06日 15:23
 * @description
 */
@Data
public class QueryContractAssociationApprovalRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private Long corporateId;

    private String approvalCode;

    // 合同类型
    private Integer contractType;
    private String contractTypeDesc;
    private String approvalStatusCode;
    private String approvalStatusDesc;

    // 关联合同状态
    private Integer contractStatus;
    private String contractStatusDesc;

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

    // 关联合同归档文件
    private String archivedFiles;
    private String remark;

    // 申请人
    private String applicantName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
