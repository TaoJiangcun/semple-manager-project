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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 小红书二代交易记录表（新）实体类
 *
 * @author zengzhewen
 * @since 2026-04-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_trans_record_new_secondary")
public class XhsTransRecordNewSecondary extends BaseEntity {
  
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
     * 代理商
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 账户id
     */
    private String acctId;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用
     */
    private String tranCapitalType;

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
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 返点政策
     */
    private BigDecimal rebatePolicy;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 返点后金额
     */
    private BigDecimal rebateAmount;

    /**
     * 剩余金额
     */
    private BigDecimal remainAmount;

    /**
     * 备款账户id
     */
    private String customerReserveId;

    /**
     * 代理商实付金额
     */
    private BigDecimal agentRebateAmount;

    /**
     * 代理商利润
     */
    private BigDecimal agentProfit;

    /**
     * 转入账户id
     */
    private String tranInAdvId;

    /**
     * 转入账户名称
     */
    private String tranInAdvName;

    /**
     * 转出账户id
     */
    private String tranOutAdvId;

    /**
     * 转出账户名称
     */
    private String tranOutAdvName;

    /**
     * 交易类型 1 充值，2 退款 3 退款
     */
    private Integer tranType;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易状态 0:待处理 1:交易成功 2:交易失败
     */
    private Integer tranStatus;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    private Integer changeReserve;

    /***
     * 批次ID
     */
    private String batchId;
}
