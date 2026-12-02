package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.List;

@Data
public class AdvSubjectContractRespVo {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    //合同状态
    private String contractStatus;

    //合同业务
    private String contractBusiness;

    //所属平台
    private String platformName;

    //所属客户ID
    private String custId;

    //所属客户
    private String custName;

    //客户负责人
    private String responsName;

    //我司主体
    private String companyPrincipal;

    //客户主体
    private String custPrincipal;

    //合同开始时间
    private String startTime;

    //合同结束时间
    private String endTime;

    //合同时长
    private Integer lengthOfTime;

    //文件数量
    private Integer  fileNum;

    //原始文件列表
    private List<String> originalFiles;

    //修订文件列表
    private List<String> updatedFiles;

    //归档文件列表
    private List<String> archivedFiles;

    //申请人ID
    private String applicantId;

    //申请人
    private String applicantName;
}
