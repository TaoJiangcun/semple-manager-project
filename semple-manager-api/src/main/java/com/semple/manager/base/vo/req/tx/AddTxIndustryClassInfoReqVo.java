package com.semple.manager.base.vo.req.tx;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年08月15日 16:41
 * @description
 */
@Data
public class AddTxIndustryClassInfoReqVo {
    // 代理商id
    @NotNull(message = "代理商不能为空")
    private Long agentId;
    // 行业分类名称
    @NotEmpty(message = "行业分类名称不能为空")
    private List<String> industryClassNames;
}
