package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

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
public class AddRebateApprovalReqVo implements Serializable {
    private String applicantId;
    @NotBlank(message = "客户不能为空")
    private String custId;

    @NotNull(message = "审批生效时间不能为空")
    private Integer effectiveType; //1.立即生效，2.指定时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;
    @NotEmpty(message = "返点信息不能为空")
    @Valid
    private List<AddRebateApprovalInfoReqVo> rebateApprovalInfoList;
}
