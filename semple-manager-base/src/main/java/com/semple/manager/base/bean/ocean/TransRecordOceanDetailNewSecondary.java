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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 巨量二代订单详情（新）实体类
 *
 * @author zengzhewen
 * @since 2026-04-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trans_record_ocean_detail_new_secondary")
public class TransRecordOceanDetailNewSecondary extends BaseEntity {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 所属客户
     */
    private String custId;

    /**
     * 广告账户id
     */
    private String advertiserId;

    /**
     * 广告账户名称
     */
    private String advertiserName;

    /**
     * 系统标签
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;

    /**
     * 系统标签
     */
    private String systemTagName;

    /**
     * 账户分类名称
     */
    private String acctTypeName;

    /**
     * 账户分类id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    /**
     * 行业分类ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long industryClassId;

    /**
     * 行业分类名称
     */
    private String industryClassName;

    /**
     * 备款账户
     */
    private String customerReserveName;

    /**
     * 备款账户id
     */
    private String customerReserveId;

    /**
     * 代理商
     */
    private String agentName;

    /**
     * 代理商
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 返点后金额
     */
    private BigDecimal rebateAmount;

    /**
     * 返点政策
     */
    private BigDecimal rebatePolicy;

    /**
     * 后返政策
     */
    private BigDecimal rebateAfterPolicy;

    /***
     * 冻结金额
     */
    private BigDecimal frozenAmount;
    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 代理商返点
     */
    private BigDecimal agentRebatePolicy;

    /**
     * 代理商后返
     */
    private BigDecimal agentRebateAfterPolicy;

    /**
     * 返点类型名称
     */
    private String agentRebateTypeName;

    /**
     * 代理商实付金额
     */
    private BigDecimal agentRebateAmount;

    /**
     * 代理商利润
     */
    private BigDecimal agentProfit;

    /**
     * 关联充值id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranOutId;

    /**
     * 交易id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranId;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易类型 1 充值，2 退款 3 退款
     */
    private Integer tranType;

    /**
     * 对私利润系数
     */
    private BigDecimal profitCoefficient;
}
