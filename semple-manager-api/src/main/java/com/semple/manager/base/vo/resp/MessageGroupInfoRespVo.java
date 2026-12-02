package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class MessageGroupInfoRespVo implements Serializable {


    private Long id;

    private Long messageTypeId;
    private String groupId;
    private String groupName;
    private Long corporateId;
    private String extendData;
}
