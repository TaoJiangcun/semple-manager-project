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

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 钱包返点新增审批详细信息表实体类
 *
 * @author ZZW
 * @since 2025-03-05
 */
@Data
@TableName("wallet_rebate_insert_approval_detail")
public class WalletRebateInsertApprovalDetail extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 新增审批id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletRebateInsertApprovalId;

    /**
     * 代理商 {@link AgentInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 所属钱包 {@link WalletAcctInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    /**
     * 对公政策（前）
     */
    private BigDecimal publicPolicy;

    /**
     * 对公政策（后）
     */
    private BigDecimal publicAfter;

    /**
     * 对私政策（前）
     */
    private BigDecimal privatePolicy;

    /**
     * 对私后返（后）
     */
    private BigDecimal privateAfter;

    /**
     * 返点类型 {@link RebateType#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer rebateTypeId;

}
