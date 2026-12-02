package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @ClassName SendWxMessageVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/1/4 16:50
 * @Version 1.0
 */
@Data
public class SendWxMessageVo implements Serializable {


    @NotNull(message = "消息文本内容不能为空")
    private String textContent;

    @NotNull(message = "群id不能为空")
    private String conversationId;

    @NotNull(message = "消息类型不能为空")
    private String type;

    @NotNull(message = "xbotId不能为空")
    private String wechatUserId;


    private Integer clientId;

    private String guid;

}
