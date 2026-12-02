package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;


@Data
public class QueryWechatXbotRespVo implements Serializable {


    private Long id;

    private String wechatUserId;

    private String wechatName;

    private String wechatAvatar;

    private Integer bindGroupNum;

    private Integer changeNum;

    private String name;

    private String ip;

    private String port;

    private Integer execStatus;

    private String callbackUrl;

    private Integer clientId;

    private String guid;

    private String createBy;

    private String createTime;
}
