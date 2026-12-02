package com.semple.manager.out.vo.resp;

import lombok.Data;

@Data
public class WechatMsgRespVo implements java.io.Serializable{

    // 会话id即群id
    private String  conversationId;

    // 消息id
    private String msgId;


    private String msgType;

    // 消息内容
    private String content;

    //时间戳
    private Long timestamp;

    //发送时间
    private String sendTime;

    private String guid;

    //发送者ip
    private String ip;

    //0 正常 1 撤回
    private String status;
}
