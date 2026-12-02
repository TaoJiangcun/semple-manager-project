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

import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

/**
 * 钱包转账交易记录表实体类
 * @author ZZW
 * @since 2025-03-04
 */
@Data
@TableName("wallet_trans_record")
public class WalletTransRecord extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private String id;

    /**
     * 所属客户 {@link CustomerInfo#getId}
     */
    private String custId;

    /**
     * 代理商 {@link AgentInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 账户id {@link AcctTypeInfo#getAcctId}
     */
    private String acctId;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 交易凭证
     */
    private String tranVoucher;
    /**
     * 账户分类名称
     */
    private String acctTypeName;

    /**
     * 账户分类id {@link AcctTypeInfo#getId}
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
     * 返点后实付金额
     */
    private BigDecimal truthAmount;

    /**
     * 剩余金额
     */
    private BigDecimal remainAmount;

    /**
     * 备款账户id {@link CustomerReserveAcct#getId}
     */
    private String customerReserveId;

    /**
     * 转入钱包id {@link WalletAcctInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranInWalletId;

    /**
     * 转入钱包名称
     */
    private String tranInWalletName;

    /**
     * 转出钱包id {@link WalletAcctInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranOutWalletId;

    /**
     * 转出钱包名称
     */
    private String tranOutWalletName;


    /**
     * 发起转账请求幂等id
     */
    private String bizRequestNo;

    /**
     * 交易类型 {@link TransferTypeEnum}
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
     * 失败原因
     */
    private String reason;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;
}
