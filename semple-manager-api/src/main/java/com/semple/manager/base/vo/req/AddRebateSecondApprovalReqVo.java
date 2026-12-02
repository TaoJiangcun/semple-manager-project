package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddRebateApprovelReqVo
 * @date 2024/8/16
 * @description 新增返点审批
 */
@Data
public class AddRebateSecondApprovalReqVo implements Serializable {
    private String applicantId;
    @NotNull(message = "代理商不能为空")
    private Long agentId;

    @NotNull(message = "审批生效时间不能为空")
    private Integer effectiveType; //1.立即生效，2.指定时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;
    @NotEmpty(message = "返点信息不能为空")
    @Valid
    private List<AddRebateSecondApprovalInfoReqVo> addRebateSecondApprovalInfoReqVos;
}
