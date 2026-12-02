package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/3/24 11:04
 * @description:
 */
@Data
public class XhsFailReminderInfoPageRespVo {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 规则名称
     */
    private String ruleName;


    @JsonIgnore
    private String subjectNames;

    /**
     * 主体ID列表
     */
    private String subjectIds;

    /**
     * 主体名称列表
     */
    private List<String> subjectNameList;

    @JsonIgnore
    private BigDecimal triggerAmount;

    /**
     * 触发条件描述
     */
    private String triggerAmountStr;

    /**
     * 提醒时间类型（1：每月  2：第2月）
     */
    @JsonIgnore
    private Integer reminderTimeType;
    @JsonIgnore
    private String reminderDays;
    @JsonIgnore
    private String reminderTime;

    /**
     * 提醒时间描述
     */
    private String reminderTimeStr;


    @JsonIgnore
    private String reminderUserTypes;
    @JsonIgnore
    private String reminderUsers;


    /**
     * 提醒人员描述
     */
    private String reminderUserStr;


    @JsonIgnore
    private String overTime;
    @JsonIgnore
    private String createBy;

    /**
     * 状态（1：未开始  2：进行中  3：已结束）
     */
    private Integer status;

    /**
     * 创建人
     */
    private String createName;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;
}
