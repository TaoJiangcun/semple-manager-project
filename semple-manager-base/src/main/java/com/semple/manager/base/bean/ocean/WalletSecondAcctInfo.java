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
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.NonNull;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 巨量二代钱包实体类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Data
@TableName("wallet_second_acct_info")
public class WalletSecondAcctInfo extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 钱包id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @NotNull(message = "钱包id不能为空")
    private Long walletId;

    /**
     * 钱包名称
     */
    @NotBlank(message = "钱包名称不能为空")
    private String walletName;

    /**
     * 所属客户
     */
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    /**
     * 代理商记录id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @NotNull(message = "代理商不能为空")
    private Long agentId;

    /**
     * 标签（1:品牌 2:白牌）
     */
    @NotNull(message = "标签不能为空")
    private Integer tag;

    /**
     * 账户分类 (1:巨量千川  2:巨量广告  3:巨量本地推)
     */
    @TableField(exist = false)
    @NotNull(message = "账户分类不能为空")
    private List<Integer> acctTypeList;

}
