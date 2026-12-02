package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryIndustryClassRuleIndustryInfoRespVo
 * @date 2024/9/11
 * @description TODO
 */
@Data
public class QueryIndustryClassRuleIndustryInfoRespVo implements Serializable {
    // 第一级行业id
    private Long firstIndustryId;
    private String firstIndustryName;

    // 第二级行业id
    private List<QueryIndustryInfoRespVo> children;
}
