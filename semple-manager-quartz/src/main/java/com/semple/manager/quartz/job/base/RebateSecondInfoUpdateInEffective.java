package com.semple.manager.quartz.job.base;

import com.semple.manager.feign.base.RebateSecondInfoFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

/**
 * @ClassName RebateSecondInfoUpdateInEffective
 * @Author feilong
 * @Date 2026/5/7 18:14
 * @Description
 */
public class RebateSecondInfoUpdateInEffective implements Job {
    @Autowired
    private SysJobLogService sysJobLogService;

    @Autowired
    private RebateSecondInfoFeginService rebateSecondInfoFeginService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext)  {
        JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
        String id =  jobDataMap.getString("jobId");
        if (!StringUtils.hasLength(id)) {
            sysJobLogService.add(jobExecutionContext, 0, "未获取到jobId", false);
            return;
        }
        try {
            Result<String> result = rebateSecondInfoFeginService.updateEffectiveStatusById(Long.valueOf(id));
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
