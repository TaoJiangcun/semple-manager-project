package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname AdvancesApproval
 * @date 2024-10-12 14:14
 * @description 垫款审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdvancesApproval extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 申请人
    private String applicantId;

    // 垫款客户
    private String custId;

    //备款账户id
    private String reserveAcctId;

    // 垫款类型 金额 时间
    private Integer advancesType;

    // 垫款金额
    private BigDecimal amount;

    // 回款时间类型 次日 次周 次月 自定义
    private Integer returnTimeType;

    // 回款任务执行时间
    private String returnTime;

    // '应回款时间'
    private String expectedPaymentTime;

    // '非垫款时间类型' 1.按月（默认）2.按周
    private Integer noAdvanceType;
    //  '非垫款时间'
    private String noAdvanceTime;

    // 附件列表
    private String files;

    //客户联系人
    private String custLiaison;

    // 联系方式
    private String phoneNumber;

    // 审批编号
    private String approvalCode;

    // 审批状态
    private String approvalStatusCode;
    //1.立即生效，2.指定时间
    private Integer effectiveType;

    //  生效时间
    private Date effectiveTime;

    // 生效时间
    private Date startTime;

    // 生效结束时间
    private Date endTime;

    // 垫款状态
    private Integer advancesStatus;

    // 下一次任务执行时间
    private Date nextTaskTime;

    // 回款统计类型
    private Integer collectionType;

    // 主体名称
    private String companyName;

    /**
     * 备注
     */
    private String remark;

}
