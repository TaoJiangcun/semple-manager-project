package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * @author feilong
 * @date 2025年08月27日 18:21
 * @description
 */
@Data
public class AccountViolationDetailCountRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;
    // 严重违规数量
    private Integer majorViolationCount;
    // 一般违规数量
    private Integer minorViolationCount;
}
