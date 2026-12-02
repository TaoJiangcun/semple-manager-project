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
import com.semple.manager.base.enums.ApprovalStatusEnum;

import java.io.Serializable;
import java.util.Date;

/**
 * 钱包新增返点审批实体类
 *
 * @author ZZW
 * @since 2025-03-05
 */
@Data
@TableName("wallet_rebate_insert_approval")
public class WalletRebateInsertApproval extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 公司id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /**
     * 客户id {@link CustomerInfo#getId}
     */
    private String custId;

    /**
     * 生效状态 1.立即生效，2.指定时间
     */
    private Integer effectiveType;

    /**
     * 生效时间
     */
    private Date effectiveTime;

    /**
     * 审批Code,来源飞书审批
     */
    private String approvalCode;

    /**
     * 申请人
     */
    private String applicantId;

    /**
     * 审批状态 {@link ApprovalStatusEnum}
     */
    private String approvalStatusCode;
}
