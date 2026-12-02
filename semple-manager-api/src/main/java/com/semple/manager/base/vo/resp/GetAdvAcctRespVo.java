package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

/**
 * @ClassName GetAdvAcctRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/16 14:29
 * @Version 1.0
 */
@Data
public class GetAdvAcctRespVo implements Serializable {



    //广告账户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    //投放形式
    private String distributionModeName;

    //一级分类
    private String firstIndustryName;

    //二级分类
    private String secondIndustryName;

}
