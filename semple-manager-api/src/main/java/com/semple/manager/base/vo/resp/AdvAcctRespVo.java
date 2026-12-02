package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

/**
 * @ClassName QueryAdvAcctRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/2 15:54
 * @Version 1.0
 */
@Data
public class AdvAcctRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //账户名称
    private String advertiserName;

    //广告账户
    private String advertiserId;

    //账户主体
    private String advertiserSubject;

    //代理商
    private String agentName;
    //代理商ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 代理商类型描述
    private String agentTypeDesc;

    //账户类型名称
    private String acctTypeName;

    //账户类型
    private Long acctTypeId;


    //系统标签
    private String systemTagName;

    //系统标签ID
    private Long systemTagId;

}
