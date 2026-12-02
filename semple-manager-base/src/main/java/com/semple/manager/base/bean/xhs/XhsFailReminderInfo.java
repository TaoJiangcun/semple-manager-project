/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 实体类
 * 小红书不达标提醒
 * @author zengzhewen
 * @since 2026-03-23
 */
@Data
@TableName("xhs_fail_reminder_info")
public class XhsFailReminderInfo extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 主体名称列表（多个换行）
     */
    private String subjectNames;

    /**
     * 主体ID列表
     */
    private String subjectIds;

    /**
     * 触发金额（单位w）
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal triggerAmount;

    /**
     * 提醒时间类型（1：每月  2：第2月）
     */
    private Integer reminderTimeType;

    /**
     * 提醒日期列表
     */
    private String reminderDays;

    /**
     * 提醒时间 (11点以后)
     */
    private String reminderTime;

    /**
     * 提醒人员类型（1：客户负责人  2：指定指定人员）
     */
    private String reminderUserTypes;

    /**
     * 指定提醒人员列表
     */
    private String reminderUsers;

    /**
     * 结束时间 (格式：yyyy-MM-dd)
     */
    private String overTime;

    /**
     * 公司ID
     */
    private Long corporateId;

    /**
     * 提醒人员列表
     */
    @TableField(exist = false)
    private List<String> reminderUserList;

    /**
     * 未执行的有效时间 yyyy-MM-dd HH:mm:ss
     */
    @TableField(exist = false)
    private List<String> effectiveTimeList;

}
