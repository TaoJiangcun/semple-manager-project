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
package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 钱包转账交易记录表实体类
 *
 * @author ZZW
 * @since 2025-03-04
 */
@Data
@TableName("tx_wallet_trans_record_detail")
public class TxWalletTransRecordDetail extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属客户 {@link CustomerInfo#getId}
     */
    private String custId;

    /**
     * 钱包账户id {@link TxWalletAcctInfo#getAccountId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    /**
     * 钱包账户名称
     */
    private String walletName;

    /**
     * 备款账户
     */
    private String customerReserveName;

    /**
     * 备款账户id {@link CustomerReserveAcct#getId}
     */
    private String customerReserveId;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 代理商 {@link AgentInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 营销平台
     */
    private String platformName;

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
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 关联充值id {@link TxWalletTransRecord#getId}
     */
    private String tranOutId;

    /**
     * 交易id {@link TxWalletTransRecord#getId}
     */
    private String tranId;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易类型 {@link TransferTypeEnum}
     */
    private Integer tranType;
}
