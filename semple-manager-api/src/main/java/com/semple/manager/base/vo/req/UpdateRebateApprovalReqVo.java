package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className UpdateRebateApprovalReqVo
 * @date 2024/8/17
 * @description TODO
 */
@Data
public class UpdateRebateApprovalReqVo implements Serializable {
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;
    private String applicantId;
    @NotNull(message = "审生效时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;
    @NotNull(message = "对公政策不可为空")
    private BigDecimal updatePublicPolicy;
    @NotNull(message = "对公后返不能为空")
    private BigDecimal updatePublicAfter;
    @NotNull(message = "对私政策不能为空")
    private BigDecimal updatePrivatePolicy;
    @NotNull(message = "对私后返不能为空")
    private BigDecimal updatePrivateAfter;
    @NotEmpty(message = "返点信息不能为空")
    private List<Long> rebateInfoList;
}
