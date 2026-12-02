package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class XbotChangeSuccessRecordRespVo implements Serializable {


    private Long id;

    private String groupId;

    private String groupName;

    private String bindTime;

    private String custName;
}
