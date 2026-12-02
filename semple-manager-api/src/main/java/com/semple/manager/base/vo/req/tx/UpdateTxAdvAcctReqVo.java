package com.semple.manager.base.vo.req.tx;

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
public class UpdateTxAdvAcctReqVo implements Serializable {

    @NotNull(message = "记录id不能为空")
    private Long id;

    //所属客户id
    private String custId;

    //行业分类
    private Long industryClassId;

    //投放方式
    private String distributionMode;

    //一级行业id
    private String firstIndustry;

    //二级行业id
    private String secondIndustry;
}
