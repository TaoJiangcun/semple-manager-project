package com.semple.manager.quartz.controller;

import com.semple.manager.quartz.service.SysJobService;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.quartz.vo.req.DeleteSysJobReqVo;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/job")
public class JobController {
    @Resource
    private SysJobService sysJobService;
    @PostMapping
    public Result<String> insertJob(@RequestBody AddSysJobReqVo reqVo) {
        if (!sysJobService.insertJob(reqVo)){
            return Result.error();
        }
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<String> deleteJob(@RequestBody DeleteSysJobReqVo reqVO) {
        if (!sysJobService.deleteJob(reqVO)) {
            return Result.error();
        }
        return Result.success();
    }

    @PutMapping
    public Result<String> updateJob(@RequestBody AddSysJobReqVo sysJob) {
        if (!sysJobService.updateJob(sysJob)) {
            return Result.error();
        }
        return Result.success();
    }

}
