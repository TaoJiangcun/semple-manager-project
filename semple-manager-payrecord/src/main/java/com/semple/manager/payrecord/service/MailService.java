package com.semple.manager.payrecord.service;

import com.semple.manager.base.vo.req.GetPayMailReqVo;

/**
 * @ClassName PayMailService
 * @Description 打款邮件service
 * @Author aofaming
 * @Date 2024/3/22 10:57
 * @Version 1.0
 */
public interface MailService {


    /***
     * 获取打款邮件
     * @author aofaming
     * @date 2024/3/22 11:20


     */
    void getPayMail(GetPayMailReqVo getPayMailReqVo);
}
