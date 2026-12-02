package com.semple.manager.out.controller;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.service.OceanAdApiService;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.out.service.OceanAdJobService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName OceanAdJobController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/7 15:05
 * @Version 1.0
 */


@RestController
@RequestMapping("/oceanad/job")
public class OceanAdJobController {


    @Autowired
    private OceanAdJobService oceanAdJobService;

    @Autowired
    private OceanAdApiService oceanAdApiServiceImpl;


    @GetMapping("/generateAdLog.do")
    public Result generateAdLog() {
        oceanAdJobService.generateAdLog();
        return Result.success();
    }


    @GetMapping("/updateScheduleTime.do")
    public Result updateScheduleTime() {
        oceanAdJobService.updateScheduleTime();
        return Result.success();
    }


    /***
     * 批量刷新 广告用户 access_token
     * @author aofaming
     * @date 2024/3/21 11:05

     * @return Result
     */
    @GetMapping("/batchRefreshToken.do")
    public Result batchRefreshToken() {
        oceanAdApiServiceImpl.batchRefreshToken();
        return Result.success();
    }

//    @ApiOperation("获取转账交易结果")
//    @PostMapping("/queryTransferResult.do")
//    public Result queryTransferResult(){
//        oceanAdTransferService.queryTransferResult(BaseConstant.AGENT_TYPE_SEMPLE,baseConfig.oceanSempleDomainName);
//        return Result.success();
//    }
}
