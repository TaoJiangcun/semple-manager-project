package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.out.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className OceanAdGetAgentInfoReqVo
 * @date 2024/7/23
 * @description 获取巨量代理商信息参数
 */

@Data
public class OceanAdGetAgentInfoReqVo implements Serializable {
    private String agentId;

    private String accessToken;
}
