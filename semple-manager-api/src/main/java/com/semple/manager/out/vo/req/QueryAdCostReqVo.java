package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @ClassName QueryCostReqVo
 * @Description 查询广告用户消耗vo
 * @Author aofaming
 * @Date 2023/12/22 10:54
 * @Version 1.0
 */
@Data
public class QueryAdCostReqVo {


    /**广告主id**/
    @NotNull(message = "广告主ID不能为空")
    private Long advertiserId;


    /**广告主id**/
    @NotNull(message = "开始时间不能为空")
    private String startDateTime;


    /**广告主id**/
    @NotNull(message = "结束时间不能为空")
    private String endDateTime;


    /**代理商类型**/
    @NotBlank(message = "代理商类型不能为空")
    private String agentType;

}
