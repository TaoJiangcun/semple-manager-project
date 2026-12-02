package com.semple.manager.out.controller;

import com.semple.manager.common.service.TransferService;
import com.semple.manager.out.vo.resp.RpaCallbackReqVo;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName TransferController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/24 13:39
 * @Version 1.0
 */

@RestController
@RequestMapping("/trans/")
@Slf4j
public class TransferController {


    @Autowired
    private TransferService transferService;


    @PostMapping("/rpa/callback")
    public Result callback(@RequestBody RpaCallbackReqVo reqVo) {
        log.info("callback reqVo:{}", JsonUtils.toJson(reqVo));
        transferService.callback(reqVo);
        return Result.success();
    }
}
