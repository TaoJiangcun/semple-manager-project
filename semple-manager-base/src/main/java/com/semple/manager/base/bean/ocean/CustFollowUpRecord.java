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
import com.semple.manager.base.enums.CustfollowStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

import java.math.BigDecimal;

/**
 * 客户跟进记录实体类
 *
 * @author zengzhewen
 * @since 2025-09-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cust_follow_up_record")
public class CustFollowUpRecord extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 客户主体
     */
    private String subjectName;

    /**
     * 客户属性 字典：CUST_FOLLOW_UP_ATTRIBUTE
     */
    private Integer attribute;

    /**
     * 负责人
     */
    private String responId;

    /**
     * 客户产品
     */
    private String product;

    /**
     * 联系人
     */
    private String liaison;

    /**
     * 联系方式
     */
    private String liaisonMobile;

    /**
     * 客户职位
     */
    private String position;

    /**
     * 客户行业 字典：CUST_INDUSTRY
     */
    private Integer industry;

    /**
     * 客户需求
     */
    private String demand;

    /**
     * 客户预算
     */
    private BigDecimal budget;

    /**
     * 跟进阶段 {@link CustfollowStatusEnum#getCode()}
     * 字典：CUST_FOLLOW_UP_STATUS
     */
    private Integer followStatus;

    /**
     * 丢单原因 字典：CUST_FOLLOW_UP_LOST
     */
//    private Integer lostType;
    /**
     * 是否公海池（0：是  1：否）
     */
    private Integer isPublic;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 用户id
     */
    @TableField(exist = false)
    private String userId;

    /**
     * 平台列表 字典：CUST_FOLLOW_UP_PLATFORM
     */
    @TableField(exist = false)
    private List<Integer> platformIds;
}
