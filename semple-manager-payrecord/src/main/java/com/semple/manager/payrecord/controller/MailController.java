package com.semple.manager.payrecord.controller;

import com.semple.manager.base.vo.req.GetPayMailReqVo;
import com.semple.manager.payrecord.service.MailService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName MailController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/8 11:43
 * @Version 1.0
 */
@RestController
@RequestMapping("customer/paymail/")
public class MailController {


    @Autowired
    private MailService mailService;


    @PostMapping("getPayMail")
    public Result getPayMail(@RequestBody GetPayMailReqVo getPayMailReqVo) {
        mailService.getPayMail(getPayMailReqVo);
        return Result.success();
    }


}
