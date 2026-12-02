package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName GetAdvInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/16 15:52
 * @Version 1.0
 */
@Data
public class GetAdvInfoRespVo implements Serializable {


    private String name;

    private String company;

    //一级分类
    private String firstIndustryName;

    //一级行业id
    //@JsonSerialize(using = ToStringSerializer.class)
    private Long firstIndustryId;

    //二级分类
    private String secondIndustryName;

    //二级行业id
    //@JsonSerialize(using = ToStringSerializer.class)
    private Long secondIndustryId;
}
