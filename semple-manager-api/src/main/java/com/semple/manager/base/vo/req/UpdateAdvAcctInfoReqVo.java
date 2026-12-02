package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UpdateAdvAcctInfoReqVo
 * @Description 更新广告账户信息请求vo
 * @Author aofaming
 * @Date 2024/7/2 17:36
 * @Version 1.0
 */
@Data
public class UpdateAdvAcctInfoReqVo implements Serializable {
    private Long id;

    //所属客户id
    @NotEmpty(message = "所属客户必填")
    private String custId;


    //账户类型
    @NotNull(message = "账户分类不能为空")
    private Long acctTypeId;

    //代理商
    private Long agentId;

    //平台参数
    private String plaftormId;

    //账户主体
    private String advertiserSubject;

    //账户名称
    private String advertiserName;

    //系统标签
    private Long systemTagId;

    //投放方式
    private Long distributionModeId;

    //一级行业id
    private Long firstIndustryId;

    //二级行业id
    private Long secondIndustryId;
}
