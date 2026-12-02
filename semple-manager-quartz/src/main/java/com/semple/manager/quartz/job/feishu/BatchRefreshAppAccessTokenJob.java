package com.semple.manager.quartz.job.feishu;

import com.semple.manager.feign.out.FeiShuAuthFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

import jakarta.annotation.Resource;

/**
 * packageName com.semple.manager.quartz.job
 *
 * @author feilong
 * @version JDK 8
 * @className BatchRefreshAppAccessTokenJob
 * @date 2024/7/29
 * @description 批量刷新飞书appAccessToken
 */
@Slf4j
public class BatchRefreshAppAccessTokenJob implements Job {
    @Resource
    private FeiShuAuthFeignService feiShuAuthFeignService;
    @Resource
    private SysJobLogService sysJobLogService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext){
        try {
            Result<String> result = feiShuAuthFeignService.batchRefreshAppAccessToken();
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
