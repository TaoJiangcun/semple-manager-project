package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/5/15 11:19
 * @description: 机器人配置
 */
@Data
public class XbotInfoRespVo {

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

    /**
     * 代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
}
