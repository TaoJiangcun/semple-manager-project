package com.semple.manager.base.vo.resp.xhs;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年09月02日 15:42
 * @description
 */
@Data
public class XhsIndustryInfoRespVo {
    // 行业id
    private String taxonomyId;
    // 行业名称
    private String taxonomyName;
    // 行业层级
    private Integer taxonomyLevel;
    // 父级行业id
    private String parentTaxonomyId;
}
