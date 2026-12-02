package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/3/24 11:04
 * @description:
 */
@Data
public class XhsFailReminderInfoDetailPageRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 触发时间
     */
    @JsonIgnore
    private Date triggerTime;
    private String triggerTimeStr;

    /**
     * 主体名称
     */
    private String subjectName;

    @JsonIgnore
    private String custIds;
    /**
     * 所属客户-负责人列表，/隔开
     */
    private List<String> custAndResponseList;

    /**
     * 累计消耗
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal totalCost;

    /**
     * 日均消耗
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal averageCost;
}
