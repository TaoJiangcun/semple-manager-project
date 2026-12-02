package com.semple.manager.data.bean;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


/**
 * @description: squid用户每日统计数据
 * @author: afaming
 * @date: 2025-12-26 16:05:05
 */
@Data
public class SquidLogUserCount {

    private Long id;

    //用户名
    private String userAccount;

    //最新登录时间
    private String latestLoginTime;

    //登录总次数
    private Integer userLoginTotalNum;

    //总流量
    private Long totalTraffic;

    //累计访问页面数
    private Integer viewPageNum;

    //统计日期
    private Date day;


    private String serverIp;
}
