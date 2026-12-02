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
package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 实体类
 *
 * @author zengzhewen
 * @since 2025-06-17
 */
@Data
public class OceanConsumeReport {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 广告账户id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    /**
     * 广告账户名称
     */
    private String advertiserName;

    /**
     * 日期
     */
    private String dateStr;

    /**
     * 公司ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 一级行业
     */
    private String firstIndustry;

    /**
     * 二级行业
     */
    private String secondIndustry;

    /**
     * 总消耗
     */
    private BigDecimal cost;

    /**
     * 赠款消耗
     */
    private BigDecimal grantCost;

    /**
     * 非赠款消耗
     */
    private BigDecimal noGrantCost;


    /**
     * 完整json数据
     */
    private String dataJson;

    /**
     * 公司id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /**
     * 代理商Id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 账户分类ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctId;

    /**
     * 系统标签名称
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;

    /**
     * 客户ID
     */
    @TableField(exist = false)
    private String custId;

    /**
     * 表名
     */
    @TableField(exist = false)
    private String tableName;

}
