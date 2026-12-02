package com.semple.manager.data.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class SquidLogRespVo implements Serializable {

    private String  countTime;


    private String userAccount;


    private String latestLoginTime;


    private Integer userLoginTotalNum;


    private String status;


    private BigDecimal totalTraffic;


    private Integer viewPageNum;


    private String serverIp;
}
