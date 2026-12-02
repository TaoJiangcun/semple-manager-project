package com.semple.manager.base.vo.resp;


import lombok.Data;

import java.io.Serializable;

@Data
public class AgentGroupInfoRespVo implements Serializable {

    private Long id;

    // 客户id
    private  Long agentId;

    // 客户消息类型id
    private String messagePlatformCode;

    // 群名称
    private String groupName;

    // 群id
    private String groupId;

    private Integer clientId;

    private String guid;

    private String wechatUserId;
}
