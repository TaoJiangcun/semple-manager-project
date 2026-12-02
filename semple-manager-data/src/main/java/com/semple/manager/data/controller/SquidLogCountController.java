package com.semple.manager.data.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.service.SquidLogService;
import com.semple.manager.data.vo.req.SquidLogReqVo;
import com.semple.manager.data.vo.resp.SquidLogRespVo;
import com.semple.manager.data.vo.resp.SquidUserPageRespVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

@RestController
@RequestMapping("/squid/log/")
public class SquidLogCountController {



    @Autowired
    private SquidLogService squidLogService;

    /**
     * 获取用户访问日志
     * @param reqVo
     * @return
     */
    @PostMapping("getUserAccessLog")
    public Result<Page<SquidLogRespVo>> getUserAccessLog(@RequestBody @Valid SquidLogReqVo reqVo){
        return Result.success(squidLogService.getUserAccessLog(reqVo));
    }



    @GetMapping("countUserLog")
    public Result countSquidLog(){
        Date date =new Date();
        squidLogService.countSquidLog(date);
        return Result.success();
    }


    @GetMapping("countYesterDayUserLog")
    public Result countYesterDayUserLog(){
        Date date = DateUtils.getYesterDay();
        squidLogService.countSquidLog(date);
        return Result.success();
    }
    /**
     * 获取用户访问页面
     * @param periodType
     * @param day
     * @param userAccount
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("getUserViewPage")
    public Result<Page<SquidUserPageRespVo>> getUserViewPage(@RequestParam("periodType") String periodType,
                                                             @RequestParam(value = "day",required = false) String day,
                                                             @RequestParam("userAccount") String userAccount,
                                                             @RequestParam("serverIp") String serverIp,
                                                             @NotNull(message = "pageNum当前页不能为空") @RequestParam(value = "pageNum", required = true) Integer pageNum,
                                                             @NotNull(message = "pageSize第几页不能为空") @RequestParam(value = "pageSize",required = true) Integer pageSize){
        return Result.success(squidLogService.getUserViewPage(periodType,day,userAccount,serverIp,pageNum,pageSize));
    }



}
