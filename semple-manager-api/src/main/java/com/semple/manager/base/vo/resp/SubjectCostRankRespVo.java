package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/9/24 11:01
 * @description:
 */
@Data
public class SubjectCostRankRespVo {

    /**
     * 排名
     */
    private Integer rank;

    /**
     * 主体|账户 ID
     */
    private String accountId;

    /**
     * 主体|账户 名称
     */
    private String accountName;

    /**
     * 消耗
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal cost;

    /**
     * 代理商ID
     */
    @JsonIgnore
    private Long agentId;

    /**
     * 代理商名称
     */
    private String agentName;

}
