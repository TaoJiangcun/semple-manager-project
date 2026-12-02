package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName MessageCallbackReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/1/2 15:50
 * @Version 1.0
 */
@Data
public class MessageCallbackReqVo  implements Serializable {


    private String guid;

    private Integer notify_type;

    private Object data;
}
