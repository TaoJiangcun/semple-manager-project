package com.semple.manager.base.vo.req.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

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
public class AddTxRebateSecondApprovalReqVo implements Serializable {

    @NotNull(message = "审批生效时间不能为空")
    private Integer effectiveType; //1.立即生效，2.指定时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveTime;
    @NotNull(message = "代理商不能为空")
    private Long agentId;
    @NotNull(message = "返点类型不能为空")
    private Long rebateTypeId;
    @NotNull(message = "行业分类不能为空")
    private Long industryClassId;
    @NotNull(message = "对公政策不可为空")
    private BigDecimal publicPolicy;
    @NotNull(message = "对公后返不能为空")
    private BigDecimal publicAfter;
    @NotNull(message = "对私政策不能为空")
    private BigDecimal privatePolicy;
    @NotNull(message = "对私后返不能为空")
    private BigDecimal privateAfter;

}
