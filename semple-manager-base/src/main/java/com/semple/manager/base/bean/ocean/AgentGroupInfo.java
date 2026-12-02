package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerGroupInfo
 * @date 2024/6/28
 * @description TODO
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class AgentGroupInfo extends BaseEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 客户id
    @NotBlank(message = "代理商id不可为空")
    private  Long agentId;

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

    private String wechatUserId;
}
