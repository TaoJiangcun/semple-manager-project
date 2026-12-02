package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年11月19日 10:30
 * @description
 */
@Data
public class QueryContractApprovalRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 复用记录id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long reuseId;
    private Long corporateId;
    private String platformName;

    private String custId;

    private String custName;

    private String responsName;
    // 客户部门id
    private String deptName;

    // 合同业务
    private String contractBusiness ;

    // 合同形式
    private String  contractForm;

    // 公司主体
    private String companyPrincipal;

    // 客户主体
    private String custPrincipal;
    private String approvalCode;
    private String approvalStatusCode;

    private String approvalStatusDesc;

    // 合同开始时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startTime;
    // 合同结束时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endTime;

    private String advanceStatus;
    // 合同时长
    private Integer lengthOfTime;

    private Integer fileNum;

    private String fileName;
    // 原始文件
    private String  originalFiles;

    // 修订文件
    private String updatedFiles;

    // 归档文件
    private String archivedFiles;
    // 申请人
    private String applicantId;

    private String applicantName;

    // 合同状态
    private Integer contractStatus;
    private String contractStatusDesc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date applicantTime;
}
