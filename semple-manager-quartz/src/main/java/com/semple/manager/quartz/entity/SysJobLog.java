package com.semple.manager.quartz.entity;

import lombok.Data;

import java.util.Date;

/**
 * packageName com.semple.manager.quartz.entity
 *
 * @author feilong
 * @version JDK 8
 * @className SysJobLog
 * @date 2024/7/30
 * @description 任务日志
 */
@Data
public class SysJobLog {
    private Long id;
    private Long sysJobId;
    private String jobName;
    private String jobGroup;
    private String remark;
    private Date nextFireTime;
    private Integer status;
    private Date createTime;
}
