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
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 巨量二代钱包新增返点审批实体类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Data
@TableName("wallet_second_rebate_insert_approval")
public class WalletSecondRebateInsertApproval extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 公司id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 钱包ID {@link WalletSecondAcctInfo#getWalletId()}
     */
    private Long walletId;

    /**
     * 1.立即生效，2.指定时间
     */
    private Integer effectiveType;

    /**
     * 生效时间
     */
    private Date effectiveTime;

    /**
     * 对公政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicPolicy;

    /**
     * 对公后返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicAfter;

    /**
     * 对私政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privatePolicy;

    /**
     * 对私后返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privateAfter;

    /**
     * 返点类型 {@link RebateType#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer rebateTypeId;

    /**
     * 审批Code,来源飞书审批
     */
    private String approvalCode;

    /**
     * 申请人
     */
    private String applicantId;

    /**
     * 审批状态 {@link ApprovalStatusEnum#getCode()}
     */
    private String approvalStatusCode;

}
