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
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 小红书_不达标提醒明细实体类
 *
 * @author zengzhewen
 * @since 2026-03-24
 */
@Data
@TableName("xhs_fail_reminder_detail_info")
public class XhsFailReminderDetailInfo {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 不达标提醒ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long reminderId;

    /**
     * 触发时间
     */
    private Date triggerTime;

    /**
     * 主体名称
     */
    private String subjectName;

    /**
     * 所属客户列表
     */
    private String custIds;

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

    /**
     * 创建时间
     */
    private Date createTime;

}
