package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
/**
 * @author longfei
 * @classname AddAdvancesDelayApprovalReqVo
 * @date 2024-10-15 14:03
 * @description 新增垫款延时审批
 */
@Data
public class AddAdvancesDelayApprovalReqVo implements Serializable {
    private Long approvalType;

    private Long advancesId;

    @NotBlank(message = "垫款客户不可为空")
    private String custId;

    @NotBlank(message = "备款账户不可为空")
    private String reserveAcctId;

    private BigDecimal addAmount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime delayReturnTime;

    private String desc;

    private String approvalStatusCode;
}
