package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UserRefundReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/24 13:52
 * @Version 1.0
 */
@Data
public class UserRefundReqVo implements Serializable {


    private  String id;

    private  String roomConversationId;

    private String clientId;

    private String mediumId;

    private String mediumPhone;

    private String mediumEmail;

    private String custResponseId;

    private String custResponsePhone;

    private String custResponseEmail;
}
