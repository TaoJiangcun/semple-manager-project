package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class WechatUserListRespVo  implements Serializable {


    private String wechatUserId;

    private String wechatName;

    private String wechatAvatar;
}
