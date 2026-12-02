package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年08月21日 14:21
 * @description
 */
@Data
public class QueryOceanConsumeHistoryDataRespVo {
    /**
     * 广告账户id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;
    /**
     * 赠款消耗
     */
    private BigDecimal grantCost;

    /**
     * 非赠款消耗
     */
    private BigDecimal noGrantCost;
}
