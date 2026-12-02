package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

@Data
public class QueryOceanIndustryInfoFirstIndustryCount implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long firstIndustryId;
    private Long total;
}
