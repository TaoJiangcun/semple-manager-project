package com.semple.manager.out.controller;


import com.semple.manager.common.service.OceanBalanceWarnService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ocean/balance/warn")
public class OceanBalanceWarnController {


    @Autowired
    private OceanBalanceWarnService oceanBalanceWarnService;


    /***
     * 巨量代理商账户余额预警
     * @param corporateId
     * @return
     */
    @GetMapping("/agentBalanceWarn")
    public Result agentBalanceWarn(@RequestParam("corporateId") Long corporateId){
        oceanBalanceWarnService.agentBalanceWarn(corporateId);
        return Result.success();
    }
}
