package com.semple.manager.quartz.job.base;

import com.semple.manager.feign.base.AdvancesApprovalFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.quartz.service.SysJobService;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.util.StringUtils;


/**
 * @author feilong
 * @date 2025年07月24日 17:08
 * @description
 */
public class AdvancesUpdateEffectiveStatus implements Job {
    @Resource
    private SysJobService sysJobService;
    @Resource
    private SysJobLogService sysJobLogService;

    @Resource
    private AdvancesApprovalFeginService advancesApprovalFeginService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext)  {
        JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
        String id =  jobDataMap.getString("jobId");
        if (!StringUtils.hasLength(id)) {
            sysJobLogService.add(jobExecutionContext, 0, "未获取到jobId", false);
            return;
        }
        try {
            Result<Boolean> result = advancesApprovalFeginService.updateEffectiveStatusById(Long.valueOf(id));
            if (!"000000".equals(result.getCode())){
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext,3,"", false);
            }
        } catch (Exception e){
            sysJobLogService.add(jobExecutionContext, 4, e.toString(), true);
        }
    }
}
