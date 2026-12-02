package com.semple.manager.base.vo.req;

import lombok.Data;

import java.util.List;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className addIndustryClassRuleInfo
 * @date 2024/7/26
 * @description 新增行业分类规则
 */
@Data
public class AddIndustryClassRuleInfo {

    private List<List<Long>> industryClassRuleInfoList;

    // 投放形式id
    private Long distributionModeId;
}
