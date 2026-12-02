package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

@Data
public class UpdateMessageReqVo implements Serializable {


    private String tenantAccessToken;


    private String messageId;


    private String content;
}
