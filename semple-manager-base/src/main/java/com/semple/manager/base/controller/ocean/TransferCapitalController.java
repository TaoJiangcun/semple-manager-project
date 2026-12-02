package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.TransferCapitalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName TransferCapitalController
 * @Description 转账资金类型接口
 * @Author aofaming
 * @Date 2024/5/11 12:46
 * @Version 1.0
 */

@RestController
@RequestMapping("/transfer/capital")
@Slf4j
public class TransferCapitalController {


    @Autowired
    private TransferCapitalService transferCapitalService;
}
