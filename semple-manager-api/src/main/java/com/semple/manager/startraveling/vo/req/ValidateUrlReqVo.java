package com.semple.manager.startraveling.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ValidateUrlReqVo
 * @Description 验证地址url请求vo
 * @Author aofaming
 * @Date 2024/1/25 11:52
 * @Version 1.0
 */
@Data
public class ValidateUrlReqVo implements Serializable {

    private String event;

    private String client_key;

    private String from_user_id;

    private Object content;

    private String logId;
}
