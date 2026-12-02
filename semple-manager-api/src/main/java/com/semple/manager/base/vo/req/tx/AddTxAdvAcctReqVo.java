package com.semple.manager.base.vo.req.tx;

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
public class AddTxAdvAcctReqVo implements Serializable {

    //所属客户id
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    //账户名称
    @NotEmpty(message = "账户名称不能为空")
    private String advertiserName;

    //广告账户
    @NotNull(message = "账户id不能为空")
    private Long advertiserId;

    //代理商
    @NotNull(message = "代理商不能为空")
    private Long agentId;

    //行业分类
    @NotNull(message = "行业分类不能为空")
    private Long industryClassId;

    //投放方式
    private String distributionMode;

    //一级行业id
    private String firstIndustry;

    //二级行业id
    private String secondIndustry;
}
