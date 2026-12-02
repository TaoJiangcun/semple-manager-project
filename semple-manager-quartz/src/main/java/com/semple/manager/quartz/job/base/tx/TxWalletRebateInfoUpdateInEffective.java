package com.semple.manager.quartz.job.base.tx;

import com.semple.manager.feign.base.TxWalletRebateInfoFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
/**
 * @author feilong
 * @date 2025年11月07日 17:36
 * @description
 */
public class TxWalletRebateInfoUpdateInEffective implements Job {
    @Resource
    private TxWalletRebateInfoFeginService txWalletRebateInfoFeginService; ; ;
    @Resource
    private SysJobLogService sysJobLogService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext){
        JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
        String id =  jobDataMap.getString("jobId");
        if (!StringUtils.hasLength(id)) {
            sysJobLogService.add(jobExecutionContext, 0, "未获取到jobId", false);
            return;
        }
        try {
            Result<String> result = txWalletRebateInfoFeginService.updateEffectiveStatusById(Long.valueOf(id));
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
