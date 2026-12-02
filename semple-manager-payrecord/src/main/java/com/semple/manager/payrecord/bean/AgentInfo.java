package com.semple.manager.payrecord.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AgentInfo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 17:36
 * @Version 1.0
 */
@Data
public class AgentInfo extends BaseEntity implements Serializable {


    //id
    @TableId(type= IdType.AUTO)
    private Long id;

    //代理商名称
    private String agentName;

    // 公司id
    private Long corporateId;

    //平台id
    private String platformId;

    //代理商负责人
    private String responId;

}
