package com.semple.manager.base.vo.req.xhs;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * @author zengzhewen
 * @date 2025/5/7 17:52
 * @description: xbot机器人配置
 */
@Data
public class XbotInfoReqVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * ip
     */
    private String ip;

    /**
     * clientId
     */
    private String clientId;

    /**
     * 回调地址
     */
    private String callbackUrl;
}
