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

/**
 * 巨量二代钱包返点更新申请详细信息表实体类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Data
@TableName("wallet_second_rebate_update_approval_detail")
public class WalletSecondRebateUpdateApprovalDetail extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 更新钱包返点审批id {@link WalletSecondRebateUpdateApproval#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletRebateUpdateApprovalId;

    /**
     * 更新钱包的返点信息 {@link WalletSecondRebateInfo#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletRebateInfoId;


}
