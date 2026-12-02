package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @ClassName AgentInfo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 17:36
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("agent_info")
public class AgentInfo extends BaseEntity implements Serializable {


    //id
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type= IdType.AUTO)
    private Long id;

    //代理商名称
    private String agentName;

    // 代理商简称
    private String shortName;

    // 代理商类型 {@link AgentType#type}
    private Integer agentType;

    // 公司id
    private Long corporateId;

    //平台id
    private String platformId;

    //代理商负责人
    private String responId;

}
