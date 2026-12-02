package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryOceanAcctApplyReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/1 11:35
 * @Version 1.0
 */
@Data
public class QueryOceanAcctApplyRespVo implements Serializable  {



    //id
    private Integer id;

    //审批状态
    private String approvalStatus;


    private String custId;

    //所属客户
    private String custName;

    //客户负责人
    private String responsName;

    //客户负责人部门
    private String responsDeptName;

    //代理商
    private String agentName;

    private String acctTypeClassName;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    //账户分类名称
    private String acctTypeName;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;
    //系统标签
    private String systemTagName;

    //开户媒介
    private String mediumName;

    //备注
    private String remark;

    //创建人
    private String createBy;

    //创建时间
    private String createTime;
}
