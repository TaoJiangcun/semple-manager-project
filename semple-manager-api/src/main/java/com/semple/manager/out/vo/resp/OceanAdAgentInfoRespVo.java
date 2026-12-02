package com.semple.manager.out.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.out.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className OceanAdAgentInfoRespVo
 * @date 2024/7/23
 * @description 巨量广告代理商信息
 */
@Data
public class OceanAdAgentInfoRespVo implements Serializable {
    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 代理商名称
    private String agentName;

    // 客户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long customerId;

    // 公司id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long companyId;

    // 公司名称
    private String companyName;

    // 账户状态
    private String accountStatus;

    // 注册时间
    private String createTime;
}
