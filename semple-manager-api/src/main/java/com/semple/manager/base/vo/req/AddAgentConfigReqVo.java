package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddAgentConfigReqVo
 * @date 2024/7/29
 * @description TODO
 */
@Data
public class AddAgentConfigReqVo {
    // 配置类型
    private String configTypeCode;

    // 配置内容
    private String config;
}
