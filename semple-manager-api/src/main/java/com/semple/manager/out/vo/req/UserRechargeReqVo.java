package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UserRechargeReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/24 13:46
 * @Version 1.0
 */
@Data
public class UserRechargeReqVo implements Serializable {


    private String id;


    private String roomConversationId;


    private String clientId;

    private String reserveAccountAmount;

    private String mediumId;

    private String mediumPhone;

    private String mediumEmail;

    private String custResponseId;

    private String custResponsePhone;

    private String custResponseEmail;
}
