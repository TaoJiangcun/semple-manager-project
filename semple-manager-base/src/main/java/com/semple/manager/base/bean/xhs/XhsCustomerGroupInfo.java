package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author zengzhewen
 * @date 2025/3/12 17:42
 * @description: 小红书客户群信息
 */

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_customer_group_info")
public class XhsCustomerGroupInfo extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 客户id {@link XhsCustomerInfo#getId()}
     */
    @NotBlank(message = "客户id不可为空")
    private String custId;

    /**
     * 客户消息类型id
     */
    @NotBlank(message = "消息平台id不可为空")
    private String messagePlatformCode;

    /**
     * 群名称
     */
    private String groupName;

    /**
     * 群id
     */
    @NotBlank(message = "群id不可为空")
    private String groupId;

    private Integer clientId;


    private String  wechatUserId;
}
