package com.semple.manager.quartz.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.quartz.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className DeleteSysJobReqVo
 * @date 2024/8/21
 * @description 删除定时任务类
 */
@Data
public class DeleteSysJobReqVo implements Serializable {
    private Long id;

    private String jobId;

    private String jobClass;

    private String jobGroup;
}
