package com.semple.manager.quartz.job.out;

import com.semple.manager.feign.out.OceanAdFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * @ClassName OceanAdBatchRefreshTokenJob
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/3 15:04
 * @Version 1.0
 */
@Slf4j
public class OceanAdBatchRefreshTokenJob implements Job {



    @Resource
    private OceanAdFeignService oceanAdFeignService;

    @Resource
    private SysJobLogService sysJobLogService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {


        try {
            Result result = oceanAdFeignService.batchRefreshToken();
            log.info("批量刷新巨量ad token 结果：{}", JsonUtils.toJson(result));
            if (!"000000".equals(result.getCode())){
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext,1,"", false);
            }
        } catch (Exception e){
            sysJobLogService.add(jobExecutionContext, 4, e.toString(), true);
        }
    }
}
