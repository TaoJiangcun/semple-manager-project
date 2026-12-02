package com.semple.manager.data.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserLogCountBean {

    private String userAccount;


    private String latestLoginTime;


    private Integer userLoginTotalNum;


    private BigDecimal totalTraffic;


    private Integer totalViewPageNum;


    private String tableName;
}
