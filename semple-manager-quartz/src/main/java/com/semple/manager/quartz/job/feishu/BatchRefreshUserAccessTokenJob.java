package com.semple.manager.quartz.job.feishu;

import com.semple.manager.feign.out.FeiShuAuthFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

import jakarta.annotation.Resource;
/**
 * packageName com.semple.manager.quartz.job.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className BatchRefreshUserAccessTokenJob
 * @date 2024/7/29
 * @description 批量刷新飞书用户accessToken
 */
@Slf4j
public class BatchRefreshUserAccessTokenJob implements Job {

    @Resource
    private FeiShuAuthFeignService feiShuAuthFeignService;
    @Resource
    private SysJobLogService sysJobLogService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) {
        try {
            Result<String> result = feiShuAuthFeignService.batchRefreshUserAccessToken();
            if (!"000000".equals(result.getCode())){
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext,3,"", false);
            }
        } catch (Exception e){
            sysJobLogService.add(jobExecutionContext, 4, e.toString(),true);
        }

    }
}
