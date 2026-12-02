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
 * @className QueryIndustryClassRuleVRespList
 * @date 2024/9/10
 * @description TODO
 */
@Data
public class QueryIndustryClassRuleVRespList implements Serializable {
    private List<List<Long>> industryClassRuleInfoList;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long distributionModeId;
}
