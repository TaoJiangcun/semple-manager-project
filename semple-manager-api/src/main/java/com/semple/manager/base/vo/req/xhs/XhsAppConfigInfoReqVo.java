package com.semple.manager.base.vo.req.xhs;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * @author zengzhewen
 * @date 2025/5/7 17:59
 * @description: 小红书应用配置信息
 */
@Data
public class XhsAppConfigInfoReqVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 账号类型 {link XhsAppSceneEnum}
     */
    private String configTypeCode;

    /**
     * 回调地址
     */
    private String callbackUrl;

    /**
     * appid
     */
    private String appid;

    /**
     * secret
     */
    private String secret;
}
