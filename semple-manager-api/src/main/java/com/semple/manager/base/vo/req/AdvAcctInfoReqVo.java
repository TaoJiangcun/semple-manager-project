package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AdvAcctInfoReqVo
 * @Description 广告账户信息请求vo
 * @Author aofaming
 * @Date 2024/8/15 18:52
 * @Version 1.0
 */
@Data
public class AdvAcctInfoReqVo implements Serializable {



    //广告账户id
    private Long advertiserId;


    //投放形式
    private Long distributionModeId;


    //一级分类
    private String firstIndustryName;

    //二级分类
    private String secondIndustryName;


    //广告账户名称
    private String name;

    private String company;

}
