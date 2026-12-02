package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;


@Data
public class UpdateXbotRecordReqVo implements Serializable {

    private String ip;

    private Integer clientId;


    private String guid;

    private String wechatUserId;

    private String wechatUserName;

    private String wechatUserAvatar;
}
