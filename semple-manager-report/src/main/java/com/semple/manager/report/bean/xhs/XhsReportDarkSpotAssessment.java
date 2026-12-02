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
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 小红书暗点考核报表实体类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Data
@NoArgsConstructor
@TableName("xhs_report_dark_spot_assessment")
public class XhsReportDarkSpotAssessment {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 日期 (yyyy-MM-dd)
     */
    private String dateStr;

    /**
     * 行业分类ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long industryTypeId;

    /**
     * 行业分类名称
     */
    private String industryTypeName;

    /**
     * 行业属性名称
     */
    private String industryAttributeName;

    /**
     * 双月绑定spu赛道行业竞价消耗
     */
    private BigDecimal data1;

    /**
     * 双月赛道行业竞价消耗
     */
    private BigDecimal data2;

    /**
     * 重点行业业绩（双月≥50万）
     */
    private BigDecimal data3;

    /**
     * 其他行业业绩（双月≥30万）
     */
    private BigDecimal data4;

    /**
     * 上双月且本双月总消耗均≥18万客户数
     */
    private Integer data5;

    /**
     * 上双月总消耗均≥18万客户数
     */
    private Integer data6;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * spu业绩占比（指标完成）=双月绑定spu赛道行业竞价消耗/双月赛道行业竞价消耗*100%
     */
    @TableField(exist = false)
    private String data7;

    /**
     * 有效客户留存率（指标完成）：上双月且本双月总消耗均≥18万客户数/上双月总消耗≥18万客户数*100%
     */
    @TableField(exist = false)
    private String data8;

}
