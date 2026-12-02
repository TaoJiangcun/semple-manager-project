package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName GetAdvAcctInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/15 16:18
 * @Version 1.0
 */
@Data
public class GetAdvAcctInfoRespVo implements Serializable {


    //状态
    private String status;


    private Long accountId;

    //一级行业名称
    private String firstIndustryName;

    //二级行业名称
    private String secondIndustryName;

    //广告账户名
    private String name;

    //公司名
    private String company;

    private Integer code;

    private String message;
}
