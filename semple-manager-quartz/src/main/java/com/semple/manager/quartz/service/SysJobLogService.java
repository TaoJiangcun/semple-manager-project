package com.semple.manager.quartz.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.quartz.entity.SysJobLog;
import org.quartz.JobExecutionContext;

/**
 * packageName com.semple.manager.quartz.service
 *
 * @author feilong
 * @version JDK 8
 * @className SysJobLogService
 * @date 2024/7/30
 * @description TODO
 */

public interface SysJobLogService extends IService<SysJobLog> {
    boolean add(JobExecutionContext jobExecutionContext, Integer status, String remark, boolean isRepeat);
}
