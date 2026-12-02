package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * @ClassName RecipientReceivedNotificationRespVo
 * @Author feilong
 * @Date 2026/5/13 14:27
 * @Description
 */
@Data
public class RecipientReceivedNotificationRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long recipientInfoId;

    /**
     * 收款通知接收人
     */
    private Map<String, String> messageRecipient;

    /**
     * 消息接收内容类型
     */
    private Map<Integer, String> messageRecipientContentType;
}
