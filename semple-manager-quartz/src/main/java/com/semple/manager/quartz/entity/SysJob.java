package com.semple.manager.quartz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.semple.manager.quartz.entity
 *
 * @author feilong
 * @version JDK 8
 * @className ScheduleTrigger
 * @date 2024/7/25
 * @description 任务实体类
 */
@Data
public class SysJob implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    // quartz任务id
    private String jobId;
    // quartz任务名称
    private String jobName;
    // quartz任务组
    private String jobGroup;
    // quartz任务类
    private String jobClass;
    // 任务数据
    private String data;
    // 时间类型
    private Date startTime;
    // cron表达式
    private String cronExpression;

    // 超时是否立即执行(0 否 1是)
    private Integer isImmediate;

    // 控制执行间隔秒
    private Integer second;

    // 控制执行间隔分
    private Integer minute;

    // 控制执行间隔时
    private Integer hour;

    // 状态（0 未启动 1.待执行 2 执行中 3 执行结束）
    private Integer status;

    private Date createTime;

    private Date updateTime;
}
