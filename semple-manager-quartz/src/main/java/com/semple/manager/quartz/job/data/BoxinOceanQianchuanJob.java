package com.semple.manager.quartz.job.data;

import com.semple.manager.feign.data.OceanOptLogJobFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * @ClassName BoxinOceanAdJob
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/26 17:58
 * @Version 1.0
 */
@Slf4j
public class BoxinOceanQianchuanJob implements Job {

    @Resource
    private SysJobLogService sysJobLogService;

    @Resource
    private OceanOptLogJobFeignService oceanOptLogJobFeignService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        try {
            Result<String> result = oceanOptLogJobFeignService.generateAdLog("boxin","qianchuan");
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
