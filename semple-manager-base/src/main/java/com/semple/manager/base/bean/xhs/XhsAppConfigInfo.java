package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.semple.manager.base.enums.XhsAppSceneEnum;

import java.io.Serializable;

/**
 * @author zengzhewen
 * @date 2025/5/7 17:59
 * @description: 小红书应用配置信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_app_config_info")
public class XhsAppConfigInfo extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账号类型 {@link XhsAppSceneEnum}
     */
    private String configTypeCode;

    /**
     * 回调地址
     */
    private String callbackUrl;

    /**
     * appid
     */
    private String appid;

    /**
     * secret
     */
    private String secret;

    /**
     * 代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
}
