package com.semple.manager.quartz.job.out;

import com.semple.manager.feign.out.OceanQianchuanFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
/**
 * @ClassName OceanQianchuanBatchRefreshToken
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/3 15:07
 * @Version 1.0
 */
@Slf4j
public class OceanQianchuanBatchRefreshToken implements Job {


    @Resource
    private OceanQianchuanFeignService oceanQianchuanFeignService;

    @Resource
    private SysJobLogService sysJobLogService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        try {
            Result result = oceanQianchuanFeignService.batchRefreshToken();
            log.info("批量刷新巨量千川 token 结果：{}", JsonUtils.toJson(result));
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
