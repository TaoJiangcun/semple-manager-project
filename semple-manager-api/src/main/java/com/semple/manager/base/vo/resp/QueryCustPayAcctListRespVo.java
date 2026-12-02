package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

/**
 * @ClassName QueryCustPayAcctListRespVo
 * @Description 查询打款账户返回vo
 * @Author aofaming
 * @Date 2024/7/26 14:52
 * @Version 1.0
 */
@Data
public class QueryCustPayAcctListRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    //所属客户id
    private String custId;

    //所属客户名称
    private String custName;

    //客户负责人部门id
    private String deptId;

    //客户负责人部门名称
    private String deptName;

    //客户负责人
    private String responsId;

    //客户负责人名称
    private String responsName;

    //客户备款账户id
    private String reserveFundId;

    //客户备款账户名称
    private String reserveFundName;

    //账号类型
    private String businessType;

    //账号类型名称
    private String businessName;

    //打款账户名称
    private String name;

    //打款账户银行账号
    private String bankNo;

    //打款账户开户行
    private String bankName;

    //打款账户开户行行号
    private String bankCode;

    //创建人
    private String createBy;

    //创建时间
    private String  createTime;
}
