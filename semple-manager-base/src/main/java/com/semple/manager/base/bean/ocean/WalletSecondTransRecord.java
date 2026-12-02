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
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 巨量二代钱包转账交易记录表实体类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Data
@TableName("wallet_second_trans_record")
public class WalletSecondTransRecord extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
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
     * 交易金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal amount;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 返点政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebatePolicy;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 返点后金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebateAmount;

    /**
     * 实付金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal truthAmount;

    /**
     * 剩余金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal remainAmount;

    /**
     * 备款账户id
     */
    private String customerReserveId;

    /**
     * 钱包id {@link WalletSecondAcctInfo#getWalletId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranWalletId;

    /**
     * 钱包名称
     */
    private String tranWalletName;

    /**
     * 交易类型 1 充值，2 退款 3 转账
     */
    private Integer tranType;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败
     */
    private Integer tranStatus;

    /**
     * 交易来源 1 自动交易，2 手动补录
     */
    private Integer sourceType;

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


}
