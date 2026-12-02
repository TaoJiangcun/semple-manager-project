package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;


import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author feilong
 * @date 2026年02月26日 17:36
 * @description 账户分类规则复制参数
 */
@Data
public class AcctTypeRuleCopyReqVo {
    private Long id;
    // 规则名称
    @NotBlank(message = "规则名称不能为空")
    private String ruleName;
    @NotNull(message = "代理商不能为空")
    private Long agentId;
    @NotNull(message = "账户分类不能为空")
    private Long acctTypeId;
    @NotNull(message = "账户分类规则不能为空")
    private Long acctTypeRuleId;
    // 是否立即生效
    @NotBlank(message = "是否立即生效不能为空")
    private String immediateEffectiveCode;
    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date effectiveTime;
    private Long corporateId;
}
