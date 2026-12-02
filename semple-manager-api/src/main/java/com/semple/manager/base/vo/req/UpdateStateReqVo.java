package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UpdateStateReqVo
 * @Description 更新交易状态请求vo
 * @Author aofaming
 * @Date 2024/5/24 16:52
 * @Version 1.0
 */
@Data
public class UpdateStateReqVo implements Serializable {

    private  String id;

    private String tranStatus;

    private String reason;
}
