package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddAdvAcctReqVo
 * @Description 添加广告账户请求vo
 * @Author aofaming
 * @Date 2024/7/2 14:41
 * @Version 1.0
 */
@Data
public class AddAdvAcctReqVo implements Serializable {


    @NotBlank(message = "运营平台不能为空")
    private String plaftormId;

    //所属客户id
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    //账户名称
    @NotEmpty(message = "账户名称不能为空")
    private String advertiserName;

    //账户主体
    @NotEmpty(message = "账户主体不能为空")
    private String advertiserSubject;

    //广告账户
    @NotNull(message = "账户id不能为空")
    private Long advertiserId;

    //代理商
    @NotNull(message = "代理商不能为空")
    private Long agentId;

    //账户类型
    @NotNull(message = "账户分类不能为空")
    private Long acctTypeId;


    //系统标签
    @NotNull(message = "系统标签不能为空")
    private Long systemTagId;


    //投放方式
    private Long distributionModeId;

    //一级行业id
    private Long firstIndustryId;

    //二级行业id
    private Long secondIndustryId;
}
