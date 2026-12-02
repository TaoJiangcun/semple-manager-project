package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年08月29日 14:52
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
