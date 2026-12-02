package com.semple.manager.hotmaterialderive.req.vo;


import lombok.Data;

@Data
public class TaskStatusDataReqVo implements java.io.Serializable {

    private Long account_id;

    private String account_type;

    private TaskStatusContentReqVo content;
}
