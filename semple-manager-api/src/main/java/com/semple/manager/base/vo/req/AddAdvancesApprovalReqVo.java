package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname AddAdvancesApproval
 * @date 2024-10-12 14:54
 * @description 添加垫款审批
 */
@Data
public class AddAdvancesApprovalReqVo implements Serializable {
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;

    // 垫款客户
    @NotBlank(message = "垫款客户不可为空")
    private String custId;

    //备款账户id
    @NotBlank(message = "备款账户不可为空")
        private String reserveAcctId;

    // 垫款类型 金额 时间
    @NotNull(message = "垫款方式不可为空")
    private Integer advancesType;
    @NotNull(message = "审批生效时间不能为空")
    private Integer effectiveType; //1.立即生效，2.指定时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date effectiveTime;

    // 垫款金额
    private BigDecimal amount;

    // 回款时间类型 按日 按周 按月 指定天数
    private Integer returnTimeType;

    // 回款执行时间
    private String returnTime;

    // '应回款时间'
    private String expectedPaymentTime;
    // 1.有值 2.应回款
    private Integer expectedPaymentType;

    // '非垫款时间类型' 1.按月（默认）2.按周
    private Integer noAdvanceType;
    //  '非垫款时间'
    private String noAdvanceTime;

    // 附件列表
//    @NotNull(message = "附件不可为空")
    private AddApprovalFilesReqVo file;

    //客户联系人
    @NotBlank(message = "联系人不可为空")
    private String custLiaison;

    // 联系方式
    @NotBlank(message = "联系方式不可为空")
    private String phoneNumber;
    // 回款统计类型
    private Integer collectionType;

    // 主体名称
    private String companyName;

    /**
     * 备注
     */
    private String remark;
}
