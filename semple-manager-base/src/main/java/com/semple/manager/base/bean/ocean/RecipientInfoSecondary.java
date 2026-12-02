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

/**
 * 二代_收款账户实体类
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
@Data
@TableName("recipient_info_secondary")
public class RecipientInfoSecondary extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_CONSUMER对私
     */
    private String businessType;

    /**
     * 账户名称
     */
    private String receiptName;

    /**
     * 银行卡账号
     */
    private String bankNo;

    /**
     * 开户行
     */
    private String bankName;

    /**
     * 代理商ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 公司ID
     */
    private Long corporateId;

}
