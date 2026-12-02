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
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 二代交易记录实体类
 *
 * @author zengzhewen
 * @since 2025-07-18
 */
@Data
public class TransRecordSecondary extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 公司ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /**
     * 平台ID
     */
    private String platformId;

    /**
     * 交易类型（1：充值  2：退款）
     */
    private Integer tranType;

    /**
     * 代理商ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 资金账户ID
     */
    private String customerReserveId;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易金额（正数）
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal tranAmount;

    /**
     * 返点类型
     */
    private String rebateTypeName;

    /**
     * 返点政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebatePolicy;

    /**
     * 返后金额（充值为负，退款为正）
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebateAmount;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    private Integer changeReserve;

    /**
     * 备注
     */
    private String remark;

    /**
     * 账户分类名称（巨量、快手）
     */
    private String acctTypeName;

    /**
     * 行业分类名称（巨量、腾讯）
     */
    private String industryClassName;

    /**
     * 行业平台名称（腾讯）
     */
    private String industryPlatformName;

    /**
     * 系统标签名称（巨量）
     */
    private String systemTagName;

}
