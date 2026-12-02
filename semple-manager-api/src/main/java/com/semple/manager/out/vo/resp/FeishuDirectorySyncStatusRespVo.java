package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * 飞书通讯录全量同步任务状态。
 */
@Data
public class FeishuDirectorySyncStatusRespVo implements Serializable {

    private String taskId;
    private Long corporateId;
    private String status;
    private String message;
    private Integer departmentTotal = 0;
    private Integer departmentCreated = 0;
    private Integer departmentUpdated = 0;
    private Integer userTotal = 0;
    private Integer userCreated = 0;
    private Integer userUpdated = 0;
    private Integer failedCount = 0;
    private String startTime;
    private String finishTime;
}
