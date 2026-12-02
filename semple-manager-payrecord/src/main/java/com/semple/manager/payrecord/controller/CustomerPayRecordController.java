package com.semple.manager.payrecord.controller;


import com.semple.manager.payrecord.service.CustomerPayRecordService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName CustomerPayRecordController
 * @Description 客户对公打款记录
 * @Author aofaming
 * @Date 2024/8/5 14:32
 * @Version 1.0
 */
@RestController
@RequestMapping("customer/payRecord/")
public class CustomerPayRecordController {


    @Autowired
    private CustomerPayRecordService customerPayRecordService;


    /**
     * 同步旭银通对公打款记录
     * @return
     */
    @PostMapping("syncPayRecordByXYT")
    public Result<Boolean> syncPayRecordByXYT(){
        return Result.success(customerPayRecordService.syncPayRecordByXYT());
    }




}
