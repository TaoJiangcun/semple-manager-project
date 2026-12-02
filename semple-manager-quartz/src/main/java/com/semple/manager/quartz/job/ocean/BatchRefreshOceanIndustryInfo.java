package com.semple.manager.quartz.job.ocean;

import com.semple.manager.feign.base.OceanIndustryInfoFeignService;

import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.Result;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

import jakarta.annotation.Resource;
/**
 * packageName com.semple.manager.quartz.job.ocean
 *
 * @author feilong
 * @version JDK 8
 * @className BatchRefreshOceanIndustryInfo
 * @date 2024/7/30
 * @description 批量刷星巨量行业信息
 */
public class BatchRefreshOceanIndustryInfo implements Job {
    @Resource
    private OceanIndustryInfoFeignService oceanIndustryInfoFeignService;
    @Resource
    private SysJobLogService sysJobLogService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext){
        try {
            Result<String> result =  oceanIndustryInfoFeignService.refreshOceanIndustryInfo();
            if (!"000000".equals(result.getCode())){
                sysJobLogService.add(jobExecutionContext, 4,result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext,3,"", false);
            }
        } catch (Exception ex) {
            sysJobLogService.add(jobExecutionContext,4, ex.toString(), true);
        }


    }
}
