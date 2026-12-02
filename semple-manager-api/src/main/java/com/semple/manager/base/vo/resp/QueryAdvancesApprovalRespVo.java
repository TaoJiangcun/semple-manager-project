package com.semple.manager.base.vo.resp;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname QueryAdvancesApprovalRespVo
 * @date 2024-10-17 11:41
 * @description 垫款审批列表查询返回对象
 */
@Data
public class QueryAdvancesApprovalRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 申请人
    private String applicantId;

    private String applicantName;

    // 垫款客户
    private String custId;

    private String custName;

    //备款账户id
    private String reserveAcctId;

    private String reserveAcctName;

    // 垫款类型 金额 时间
    private Integer advancesType;

    // 垫款金额
    private BigDecimal amount;

    // 垫款已用金额
    private BigDecimal usedAmount;

    // 回款时间类型 次日 次周 次月 自定义
    private Integer returnTimeType;

    // 回款时间
    private String returnTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date startTime;

    // 附件列表
    private String files;

    //客户联系人
    private String custLiaison;

    // 联系方式
    private String phoneNumber;

    // 审批编号
    private String approvalCode;
    // '应回款时间'
    private String expectedPaymentTime;

    // '非垫款时间类型' 1.按月（默认）2.按周
    private Integer noAdvanceType;
    //  '非垫款时间'
    private String noAdvanceTime;

    // 审批状态
    private String approvalStatusCode;
    private String approvalStatusDesc;
    private Integer advancesStatus;
    private Integer collectionType;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date nextTaskTime;
    // 主体名称
    private String companyName;
    //1.立即生效，2.指定时间
    private Integer effectiveType;

    //  生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date effectiveTime;
    // 逾期应回款时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date dueReturnTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 备注
     */
    private String remark;

}
