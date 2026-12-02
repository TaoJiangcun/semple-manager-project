package com.semple.manager.data.vo.req;


import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class SquidLogReqVo {


    //同周期类型 day 按照日统计， week 按照周统计 month 按照月统计
    private String periodType;


    private String day;


    private String startDay;


    private String endDay;

    //代理商类型，semple,yuyou,youjiaze,boxin
    private String agentType;

    private String userAccounts;

    List<String> acctounts;

    List<String> serverIps;

    @NotNull(message = "第几页不能为空")
    private Integer pageNum;


    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;
}
