package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

@Data
public class UpdateWechatXbotReqVo implements Serializable {


    private String newWechatUserId;

    private String newWechatUserName;
    
    private String newWechatUserAvatar;
}
