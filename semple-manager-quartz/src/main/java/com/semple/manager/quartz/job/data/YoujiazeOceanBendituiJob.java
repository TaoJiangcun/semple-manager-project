package com.semple.manager.quartz.job.data;

import com.semple.manager.feign.data.OceanOptLogJobFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
@Slf4j
public class YoujiazeOceanBendituiJob implements Job {


    @Resource
    private SysJobLogService sysJobLogService;

    @Resource
    private OceanOptLogJobFeignService oceanOptLogJobFeignService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        try {
            Result<String> result = oceanOptLogJobFeignService.generateAdLog("youjiaze","benditui");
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
