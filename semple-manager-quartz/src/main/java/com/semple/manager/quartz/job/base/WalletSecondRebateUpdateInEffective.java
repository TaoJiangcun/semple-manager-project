package com.semple.manager.quartz.job.base;

import com.semple.manager.feign.base.WalletSecondRebateInfoFeginService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
/**
 * @author zengzhewen
 * @date 2025/12/15 15:47
 * @description: 巨量二代钱包返点更新审批更新状态
 */
public class WalletSecondRebateUpdateInEffective implements Job {
    @Resource
    private WalletSecondRebateInfoFeginService walletSecondRebateInfoFeginService;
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
            Result<String> result = walletSecondRebateInfoFeginService.updateEffectiveStatusById(Long.valueOf(id));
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
