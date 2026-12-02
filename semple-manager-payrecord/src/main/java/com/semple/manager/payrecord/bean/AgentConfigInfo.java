package com.semple.manager.payrecord.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className AgentConfigInfo
 * @date 2024/7/29
 * @description 代理商配置信息
 */

@Data
public class AgentConfigInfo extends BaseEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long agentId;

    private String configTypeCode;

    private String config;

}
