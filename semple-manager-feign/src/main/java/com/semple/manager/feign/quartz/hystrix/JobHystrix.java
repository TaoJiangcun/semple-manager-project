package com.semple.manager.feign.quartz.hystrix;

import com.semple.manager.feign.quartz.JobFeignService;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.quartz.vo.req.DeleteSysJobReqVo;
import com.semple.manager.utils.util.Result;

/**
 * @ClassName JobHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/8 18:35
 * @Version 1.0
 */
public class JobHystrix implements JobFeignService {
    @Override
    public Result<String> insertJob(AddSysJobReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<String> deleteJob(DeleteSysJobReqVo reqVO) {
        return Result.error();
    }

    @Override
    public Result<String> updateJob(AddSysJobReqVo sysJob) {
        return Result.error();
    }
}
