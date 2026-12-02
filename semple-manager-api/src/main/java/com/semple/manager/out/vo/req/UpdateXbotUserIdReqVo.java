package com.semple.manager.out.vo.req;

import lombok.Data;

import java.util.List;

@Data
public class UpdateXbotUserIdReqVo implements java.io.Serializable{


    private List<String> roomConversationIds;


    private String userId;


    private Integer clientId;


    private String guid;

    private String ip;

    private Long id;

    private Long recordId;
}
