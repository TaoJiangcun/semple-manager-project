package com.semple.manager.feign.quartz;

import com.semple.manager.feign.out.hystrix.WechatHystrix;
import com.semple.manager.feign.quartz.hystrix.JobHystrix;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.quartz.vo.req.DeleteSysJobReqVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @ClassName JobFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/8 18:35
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "jobFeignService",fallback = JobHystrix.class,path = "/api")
public interface JobFeignService {



    @PostMapping("/quartz/job")
    Result<String> insertJob(@RequestBody AddSysJobReqVo reqVo);

    @PostMapping("/quartz/job/delete")
    Result<String> deleteJob(@RequestBody DeleteSysJobReqVo reqVO);


    @PutMapping("/quartz/job")
    Result<String> updateJob(@RequestBody AddSysJobReqVo sysJob);
}
