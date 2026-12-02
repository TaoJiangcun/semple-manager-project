package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zengzhewen
 * @date 2025/3/18 10:04
 * @description: 小红书收款账户代理商关联表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_recipient_agent")
public class XhsRecipientAgent extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 收款账户id {@link XhsRecipientInfo#getId()}
     */
    private Long recipientId;

    /**
     * 代理商id {@link AgentInfo#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
}
