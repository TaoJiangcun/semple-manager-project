package com.semple.manager.base.vo.req.xhs;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @ClassName SaveXhsGroupMessageReqVo
 * @Author feilong
 * @Date 2026/3/31 09:57
 * @Description 保存小红书群消息请求参数
 */
@Data
public class UpdateXhsGroupMessageReqVo {
    /**
     * 群聊消息id
     */
    @NotNull(message = "群聊消息id不能为空")
    private Long id;
    /**
     * 是否开启
     */
    @NotNull(message = "是否开启不能为空")
    private Integer isOpen;

    /**
     * 内容
     */
    @NotNull(message = "内容不能为空")
    private String content;
}
