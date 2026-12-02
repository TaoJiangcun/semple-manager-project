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
package com.semple.manager.report.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.report.bean.BaseEntity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

/**
 * 小红书报表-行业分类实体类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_report_industry")
public class XhsReportIndustry extends BaseEntity {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 类型
     */
    @NotNull(message = "类型不能为空")
    private String type;

    /**
     * 行业属性（1:重点行业 2:其他行业）
     */
    @Min(value = 1, message = "行业属性最小值为1")
    @Max(value = 2, message = "行业属性最大值为2")
    @NotNull(message = "行业属性不能为空")
    private Integer industryAttribute;

    /**
     * 小红书行业分类表id（只存二级行业，多个用逗号拼接）
     */
    @NotNull(message = "行业分类不能为空")
    private String industryIds;

    @TableField(exist = false)
    private String userId;
}
