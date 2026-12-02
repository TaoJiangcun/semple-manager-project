package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

@Data
public class SendTextMsgReqVo implements Serializable {

    private String textContent;

    private String conversationId;

    private String  ip;

    private String  guid;

    private String senderName;
}
