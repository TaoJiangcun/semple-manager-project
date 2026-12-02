package com.semple.manager.out.controller;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.service.OceanQianchuanService;
import com.semple.manager.out.service.OceanQianchuanJobService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName OceanQianchuanJobController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/7 15:05
 * @Version 1.0
 */

@RestController
@RequestMapping("/oceanqianchuan/job")
public class OceanQianchuanJobController {


    @Autowired
    private OceanQianchuanJobService oceanQianchuanJobService;

    @Autowired
    private OceanQianchuanService oceanQianchuanServiceImpl;


    @Autowired
    private BaseConfig baseConfig;


    @GetMapping("/generateAdLog.do")
    public Result generateAdLog() {
        oceanQianchuanJobService.generateAdLog();
        return Result.success();
    }


    @GetMapping("/updateScheduleTime.do")
    public Result updateScheduleTime() {
        oceanQianchuanJobService.updateScheduleTime();
        return Result.success();
    }

    /***
     * 批量刷新 千川用户 access_token
     * @author aofaming
     * @date 2024/3/21 10:57

     * @return Result
     */
    @GetMapping("/batchRefreshToken.do")
    public Result batchRefreshToken(){
        oceanQianchuanServiceImpl.batchRefreshToken();
        return Result.success();
    }


//    @ApiOperation("获取转账交易结果")
//    @PostMapping("/queryTransferResult.do")
//    public Result queryTransferResult(){
//        oceanQianchuanTransferService.queryTransferResult(BaseConstant.AGENT_TYPE_SEMPLE,baseConfig.oceanSempleDomainName);
//        return Result.success();
//    }


}
