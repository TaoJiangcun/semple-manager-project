package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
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
public class AddCustomerGroupInfoReqVo implements Serializable {
    // 客户id
    @NotBlank(message = "客户id不可为空")
    private  String custId;

    // 客户消息类型id
    @NotBlank(message = "消息平台id不可为空")
    private String messagePlatformCode;

    // 群名称
    private String groupName;

    // 群id
    @NotBlank(message = "群id不可为空")
    private String groupId;

    private Integer clientId;

    private String guid;

    private Long agentId;


    private String wechatUserId;
}
