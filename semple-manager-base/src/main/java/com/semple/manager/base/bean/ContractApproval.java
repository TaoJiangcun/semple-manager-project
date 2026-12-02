package com.semple.manager.base.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.ContractStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年11月18日 9:19
 * @description 合同审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ContractApproval extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 复用记录id
    private Long reuseId;
    private Long corporateId;
    private String platformName;

    private String custId;

    // 合同形式
    private String  contractForm;

    // 合同业务
    private String contractBusiness ;

    // 公司主体
    private String companyPrincipal;

    // 客户主体
    private String custPrincipal;
    private String approvalCode;
    /**
     * {@link ApprovalStatusEnum#getCode()}
     */
    private String approvalStatusCode;

    // 合同开始时间
    private Date startTime;
    // 合同结束时间
    private Date endTime;

    /**
     * {@link AdvancesStatusEnum#getCode()}
     */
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

    /**
     * 合同状态
     * {@link ContractStatusEnum#getCode()}
     */
    private Integer contractStatus;
    // 申请人
    private String applicantId;

    private Date applicantTime;
}
