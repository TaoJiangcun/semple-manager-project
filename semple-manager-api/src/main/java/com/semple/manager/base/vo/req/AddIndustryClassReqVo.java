package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AddIndustryClassReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 19:33
 * @Version 1.0
 */
@Data
public class AddIndustryClassReqVo  implements Serializable {
    //行业分类代码
    @NotNull(message = "行业分类不能为空")
    private String industryClassName;
    // 账户分类规则
    @NotNull(message = "账户分类规则不能为空")
    private Long acctTypeRuleId;

    private List<AddIndustryClassRuleInfo> addIndustryClassRuleInfos;
}
