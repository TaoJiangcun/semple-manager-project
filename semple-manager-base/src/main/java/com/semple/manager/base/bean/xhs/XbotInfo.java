package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author zengzhewen
 * @date 2025/5/7 17:52
 * @description: xbot机器人配置
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xbot_info")
public class XbotInfo extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * ip
     */
    private String ip;

    /**
     * clientId
     */
    private String clientId;

    /**
     * 回调地址
     */
    private String callbackUrl;

    /**
     * 代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
}
