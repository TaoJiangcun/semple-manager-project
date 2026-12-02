package com.semple.manager.quartz.job.base;

import com.semple.manager.feign.base.WalletRebateInfoFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.util.StringUtils;


/**
 * @author feilong
 * @date 2025年03月14日 15:03
 * @description
 */
public class WalletRebateInfoUpdateInEffective implements Job {
    @Resource
    private SysJobLogService sysJobLogService;
    @Resource
    private WalletRebateInfoFeginService walletRebateInfoFeginService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
        String id =  jobDataMap.getString("jobId");
        if (!StringUtils.hasLength(id)) {
            sysJobLogService.add(jobExecutionContext, 0, "未获取到jobId", false);
            return;
        }
        try {
            Result<String> result = walletRebateInfoFeginService.updateEffectiveStatusById(Long.valueOf(id));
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
