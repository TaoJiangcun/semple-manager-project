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
 * 客户跟进记录——平台实体类
 *
 * @author zengzhewen
 * @since 2025-09-18
 */
@Data
@TableName("cust_follow_up_record_platform")
public class CustFollowUpRecordPlatform {


    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    
    /**
     * 跟进记录ID {@link CustFollowUpRecord#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followUpId;
    
    /**
     * 平台ID 字典：CUST_FOLLOW_UP_PLATFORM
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer platformId;


}
