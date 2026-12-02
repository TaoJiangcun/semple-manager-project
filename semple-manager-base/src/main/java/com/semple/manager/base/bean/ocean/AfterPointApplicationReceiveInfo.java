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

import java.math.BigDecimal;

/**
 * 后返申请_收款信息实体类
 *
 * @author zengzhewen
 * @since 2025-08-05
 */
@Data
@TableName("after_point_application_receive_info")
public class AfterPointApplicationReceiveInfo {
    
    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 关联后返申请id
     */
    private Long relationId;
    
    /**
     * 收款人
     */
    private String receiptName;
    
    /**
     * 收款账号
     */
    private String bankCardNum;
    
    /**
     * 开户银行
     */
    private String openingBank;
    
    /**
     * 收款金额
     */
    private BigDecimal amount;
    
    /**
     * 税点
     */
    private BigDecimal point;
    
    /**
     * 发票
     */
    private String invoiceUrl;

}
