package com.semple.manager.quartz.job.base;

import com.semple.manager.feign.base.AdvancesApprovalFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.util.StringUtils;


/**
 * @author longfei
 * @classname CheckAdvancesJob
 * @date 2024-10-25 18:12
 * @description 垫款延期检查
 */
public class CheckAdvancesJob implements Job {

    @Resource
    private SysJobLogService sysJobLogService;
    @Resource
    private AdvancesApprovalFeginService advancesApprovalFeginService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
        String id =  jobDataMap.getString("jobId");
        if (!StringUtils.hasLength(id)) {
            sysJobLogService.add(jobExecutionContext, 4, "未获取到jobId", false);
            return;
        }
        try {
            Result<Boolean> result = advancesApprovalFeginService.scheduledTaskCheck(Long.valueOf(id));
            if (!"000000".equals(result.getCode())){
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), false);
            } else {
                sysJobLogService.add(jobExecutionContext,3,"", false);
            }
        } catch (Exception e){
            sysJobLogService.add(jobExecutionContext, 4, e.toString(), false);
        }
    }
}
