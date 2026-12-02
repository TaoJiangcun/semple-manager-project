package com.semple.manager.quartz.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.quartz.entity.SysJob;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.quartz.vo.req.DeleteSysJobReqVo;

import java.util.List;

/**
 * packageName com.semple.semple.manager.quartz.service
 *
 * @author feilong
 * @version JDK 8
 * @className SysJobService
 * @date 2024/7/26
 * @description TODO
 */

public interface SysJobService extends IService<SysJob> {
    void initJob();

    boolean insertJob(AddSysJobReqVo reqVo);

    // 刷新任务
    boolean refreshJob();

    boolean updateJob(AddSysJobReqVo reqVo);

    boolean updateJobStatusByJobIdAndJobGroupAndJobClass(String jobId, String jobGroup, String jobClass, Integer status);

    boolean deleteJob(DeleteSysJobReqVo reqVO);

    boolean pauseJob(SysJob job);
}
