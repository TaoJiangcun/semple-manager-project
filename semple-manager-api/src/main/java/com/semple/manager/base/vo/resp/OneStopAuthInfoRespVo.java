package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className OneStopAuthInfoRespVo
 * @date 2024/7/29
 * @description 授权人信息返回值
 */
@Data
public class OneStopAuthInfoRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentName;

    // 授权类型
    private String authTypeCode;

    private String authTypeDesc;

    // 授权账号
    private String authAccount;

    // 授权账号所属人
    private String accountOwner;

    private String accountOwnerId;

    // 授权状态
    private String authStatusCode;

    private String authStatusDesc;

    // 授权人
    private String updateBy;

    /**
     * 小红书appId
     */
    private String appId;

    /**
     * 平台ID
     */
    private String platformId;

    /**
     * 平台名称
     */
    private String platformName;

}
