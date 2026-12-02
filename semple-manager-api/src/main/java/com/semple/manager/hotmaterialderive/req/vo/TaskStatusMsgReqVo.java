package com.semple.manager.hotmaterialderive.req.vo;

import lombok.Data;

@Data
public class TaskStatusMsgReqVo implements java.io.Serializable {

    private String message_id;

    private Long subscribe_task_id;

    private String service_label;

    private Long publish_time;

    private Long timestamp;

    private Long nonce;

    private Long app_id;

    private AccountRelationVo account_relation;

    private TaskStatusDataReqVo data;
}
