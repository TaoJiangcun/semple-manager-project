package com.semple.manager.out.controller;

import com.semple.manager.out.service.XhsService;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zengzhewen
 * @date 2025/5/6 11:50
 * @description: 小红书
 */
@RestController
@RequestMapping("/xhs/")
@Slf4j
public class XhsController {

    @Autowired
    private XhsService xhsService;

    /**
     * 授权回调
     */
    @GetMapping("/authCallBack")
    public Result authCallBack(String auth_code, String state) {
        log.info("接收到code：{}", auth_code);
        xhsService.authCallBack(auth_code, state);
        return Result.success();
    }

    @GetMapping("/getToken")
    public Result<String> getToken(String appId) {
        return Result.success(xhsService.getToken(appId));
    }

}
