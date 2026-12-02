package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName GetPayMailReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/8 18:08
 * @Version 1.0
 */
@Data
public class GetPayMailReqVo implements Serializable {

    //邮件账户
    private String mailAcct;

    //邮件密码
    private String mailPassWord;

    //邮件协议
    private String protocol;

    //邮件权限
    private String auth;

    //邮件host
    private String host;
}
