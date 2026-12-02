package com.semple.manager.quartz.job.base;

import com.semple.manager.feign.base.XhsRebateInfoFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.util.StringUtils;


/**
 * packageName com.semple.manager.quartz.job.base
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfoUpdateInEffective
 * @date 2024/8/21
 * @description 返点定时生效
 */

public class XhsRebateInfoUpdateInEffective implements Job {
    @Resource
    private SysJobLogService sysJobLogService;

    @Resource
    private XhsRebateInfoFeginService xhsRebateInfoFeginService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext)  {
        JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
        String id =  jobDataMap.getString("jobId");
        if (!StringUtils.hasLength(id)) {
            sysJobLogService.add(jobExecutionContext, 0, "未获取到jobId", false);
            return;
        }
        try {
            Result<String> result = xhsRebateInfoFeginService.updateEffectiveStatusById(Long.valueOf(id));
            if (!"000000".equals(result.getCode())) {
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext,3,"", false);
            }
        } catch (Exception e){
            sysJobLogService.add(jobExecutionContext, 4, e.toString(), true);
        }
    }
}
