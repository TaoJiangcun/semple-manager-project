package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;


@Data
public class QueryXbotInfoRespVo implements Serializable {

    private String groupId;

    private String ip;

    private Integer  clientId;


    private String guid;
}
