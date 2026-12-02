package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryIndustryClassRuleInfoRespVo
 * @date 2024/7/30
 * @description 行业规则返回信息
 */
@Data
public class QueryIndustryClassRuleInfoRespVo implements Serializable {


    private List<QueryIndustryClassRuleIndustryInfoRespVo> industryInfoList;
    // 投放形式id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long distributionModeId;
    private String distributionModeName;

    // 是否全选 true 全选 false 未全选
    private Boolean isSelectedAll;
}
