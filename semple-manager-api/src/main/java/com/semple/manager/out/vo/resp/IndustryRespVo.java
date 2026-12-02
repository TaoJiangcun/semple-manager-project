package com.semple.manager.out.vo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName IndustryRespVo
 * @Description 行业结果实体vo
 * @Author aofaming
 * @Date 2024/1/16 14:27
 * @Version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IndustryRespVo implements Serializable {


    //行业ID
    private Integer industryId;

    private String industryName;

    private Integer level;

    private Integer firstIndustryId;

    private String firstIndustryName;

    private Integer secondIndustryId;

    private String secondIndustryName;

    private String  thirdIndustryId;

    private String  thirdIndustryName;

}
