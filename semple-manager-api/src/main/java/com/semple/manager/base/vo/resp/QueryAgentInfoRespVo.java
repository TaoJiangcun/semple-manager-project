package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryPlatformInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:40
 * @Version 1.0
 */
@Data
public class QueryAgentInfoRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //代理商名称
    private String agentName;

    // 代理商简称
    private String shortName;

    //代理商类型
    private Integer agentType;
    // 代理商类型描述
    private String agentTypeDesc;
    private Integer acctTypeNum;
    private Integer systemTagNum;
    private Integer txIndustryClassInfoNum;
    private String platformId;
    //平台名称
    private String platformName;

    private String responId;

    //平台负责人
    private String responName;

    //创建人
    private String createBy;

    //创建时间
    private String createTime;

    private Integer isBind;
}
