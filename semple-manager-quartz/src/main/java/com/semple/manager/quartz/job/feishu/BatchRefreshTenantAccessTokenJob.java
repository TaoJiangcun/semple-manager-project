package com.semple.manager.quartz.job.feishu;

import com.semple.manager.feign.out.FeiShuAuthFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

import jakarta.annotation.Resource;
/**
 * packageName com.semple.manager.quartz.job.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className BatchRefreshTenantAccessToken
 * @date 2024/8/6
 * @description 批量刷新飞书租户accessToken
 */

public class BatchRefreshTenantAccessTokenJob implements Job {

    @Resource
    private FeiShuAuthFeignService feiShuAuthFeignService;
    @Resource
    private SysJobLogService sysJobLogService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext){
        try {
            Result<String> result = feiShuAuthFeignService.batchRefreshTenantAccessToken();
            if (!"000000".equals(result.getCode())){
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext,3,"", false);
            }
        } catch (Exception e){
            sysJobLogService.add(jobExecutionContext, 4,e.toString(), true);
        }
    }
}
