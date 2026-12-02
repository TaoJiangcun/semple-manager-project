package com.semple.manager.data.vo.resp;

import lombok.Data;

import java.io.Serializable;


@Data
public class OneStopAuthAcctRespVo implements Serializable {


    private Long id;

    private String oneStopAuthAcct;

    private String addTime;
}
