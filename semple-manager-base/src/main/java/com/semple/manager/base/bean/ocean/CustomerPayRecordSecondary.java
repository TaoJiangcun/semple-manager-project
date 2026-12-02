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
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 二代_对公打款记录实体类
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
@Data
@TableName("customer_pay_record_secondary")
public class CustomerPayRecordSecondary extends BaseEntity {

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

    /***
     * 业务属性  1 表示打款、2 表示退款
     */
    private Integer businessType;

    /**
     * 业务属性（1：客户打款  2：代理商打款）
     */
    private Integer payAttribute;

    /**
     * 代理商ID
     */
    private Long agentId;

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 二代收款账户ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long recipientId;

    /**
     * 二代打款账户名称
     */
    private String payAcctName;

    /**
     * 二打款账号
     */
    private String payAcctNo;

    /**
     * 金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal payAmount;

    /**
     * 资金账户ID
     */
    private String reserveFundId;

    /**
     * 打款时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date receivedTime;

    /**
     * 审批状态 1 审批中 2 已拒绝 3 已同意
     */
    private Integer approvalStatus;

    /**
     * 打款截图
     */
    private String payScreenshot;

    /**
     * 审批编号
     */
    private String approvalCode;

    /**
     * 审批状态 {@link ApprovalStatusEnum#getCode()}
     */
    private String approvalStatusCode;

    /**
     * 审核时间
     */
    private Date approvalTime;

    private String  receiptName;

    private String  bankNo;

}
