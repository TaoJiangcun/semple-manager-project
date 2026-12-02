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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 小红书账户日结余实体类
 *
 * @author zengzhewen
 * @since 2026-01-04
 */
@Data
public class XhsBalanceDayAccount {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 子账户ID
     */
    private String subAdvertiserId;

    /**
     * 子账户名称
     */
    private String subAdvertiserName;

    /**
     * 投放账户ID
     */
    private String campaignAccountId;

    /**
     * 日期
     */
    private String dateStr;

    /**
     * 账户余额
     */
    private BigDecimal balance;

    /**
     * 代理商ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 公司ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /**
     * 创建时间
     */
    private Date createTime;

}
