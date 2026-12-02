package com.semple.manager.base.vo.req.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年03月20日 15:29
 * @description 提交更新返点审批
 */
@Data
public class SubmitXhsRebateUpdateApproval {
    @NotNull(message = "审批类型不能为空")
    private Long approvalTypeId;
    // 所属客户
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    // 广告账户
    @NotNull(message = "广告账户不能为空")
    private List<Long> rebateInfoIds;

    // 生效时间
    @NotNull(message = "生效时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;

    // 更新的返点类型
    private Integer rebateType;

    private String rebateTypeName;


    // 对公政策
    @NotNull(message = "对公政策不能为空")
    private BigDecimal publicPolicy;

    // 对私人政策
    @NotNull(message = "对私政策不能为空")
    private BigDecimal privatePolicy;

    // 对公后返
    @NotNull(message = "对公后返不能为空")
    private BigDecimal publicAfter;

    // 对私后返
    @NotNull(message = "对私后返不能为空")
    private BigDecimal privateAfter;
}
