package com.semple.manager.base.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @ClassName AddRecipientReceivedNotificationReqVo
 * @Author feilong
 * @Date 2026/5/13 14:02
 * @Description
 */
@Data
public class AddRecipientReceivedNotificationReqVo {
    private Long id;

    /**
     * 收款通知接收人
     */
    @NotBlank(message = "接收人不能为空")
    private String messageRecipient;

    /**
     * 消息接收内容类型
     */
    @NotBlank(message = "消息内容类型不能为空")
    private String messageRecipientContentType;
}
