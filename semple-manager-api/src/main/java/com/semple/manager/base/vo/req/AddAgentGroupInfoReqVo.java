package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddCustomerGroupInfoReqVo
 * @date 2024/8/14
 * @description 添加客户群信息
 */
@Data
public class AddAgentGroupInfoReqVo implements Serializable {
    // 客户id
    private Long agentId;

    // 客户消息类型id
    private String messagePlatformCode;

    // 群名称
    private String groupName;

    // 群id
    private String groupId;

    private Integer clientId;

    private String guid;

    private String wechatUserId;
}
