package com.semple.manager.quartz.job.base;

import com.semple.manager.feign.base.AccountViolationDetailsFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import org.quartz.Job;
import org.quartz.JobExecutionContext;


/**
 * @author feilong
 * @date 2025年06月19日 17:32
 * @description
 */
public class AccountViolationDetailsCheckJob implements Job {
    @Resource
    private AccountViolationDetailsFeginService accountViolationDetailsFeginService;
    @Resource
    private SysJobLogService sysJobLogService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext){
        try {
            Result<Boolean> result = accountViolationDetailsFeginService.checkUnAppealViolation();
            if (!"000000".equals(result.getCode())){
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext,3,"", false);
            }
        } catch (Exception ex) {
            sysJobLogService.add(jobExecutionContext, 4, ex.toString(), true);
        }

    }
}
