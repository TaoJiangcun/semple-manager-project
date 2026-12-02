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
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 后返申请实体类
 *
 * @author zengzhewen
 * @since 2025-08-05
 */
@Data
@TableName("after_point_application")
public class AfterPointApplication extends BaseEntity {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 平台ID
     */
    private String platformId;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 结算开始日期
     */
    private String settlementStartDay;

    /**
     * 结算结束日期
     */
    private String settlementEndDay;

    /**
     * 客户id列表
     */
    private String custIds;
    /**
     * 打款账号id
     */
    @NotNull(message = "打款账号不能为空")
    private Long payAccountId;

    /**
     * 打款账号
     */
    private String payBankNo;

    /**
     * 打款银行名称
     */
    private String payBankName;

    /**
     * 合计消耗
     */
    private BigDecimal totalConsume;

    /**
     * 后返政策
     */
    private BigDecimal afterPolicy;

    /**
     * 后返金额
     */
    private BigDecimal afterAmount;

    /**
     * 凭证
     */
    private String voucher;

    /**
     * 备注
     */
    private String remark;

    /**
     * 结算方式（1：直接打款  2：存入备款）
     */
    private Integer paymentMethod;

    /**
     * 资金账户id
     */
    private String reserveAcctId;

    /**
     * 税点
     */
    private BigDecimal point;

    /**
     * 审核编码
     */
    private String approvalCode;

    /**
     * 审核状态编码 {@link ApprovalStatusEnum}
     */
    private String approvalStatusCode;

    /**
     * 审核时间
     */
    private Date approvalTime;

}
