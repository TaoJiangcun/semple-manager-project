package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/24 10:05
 * @description: 数据概览查询入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DataOverviewReqVo extends PageReqVo {

    @JsonIgnore
    private Long corporateId;

    /**
     * 代理商
     */
    private Long agentId;

    /**
     * 账户分类ID
     */
    private List<Long> acctIds;

    /**
     * 日期范围 1昨日、2前七日、3本周、4本月,5自定义
     *
     */
    private Integer dateType;

    private String startDay;

    private String endDay;
}
