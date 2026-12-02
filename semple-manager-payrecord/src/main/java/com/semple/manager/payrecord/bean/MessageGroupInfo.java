package com.semple.manager.payrecord.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className MessageGroupInfo
 * @date 2024/8/26
 * @description TODO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MessageGroupInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long messageTypeId;
    private String groupId;
    private String groupName;
    private Long corporateId;

    /**
     * 平台id（区分巨量、小红书配置）
     */
    private String platformId;

    /**
     * 代理商ID
     */
    private Long agentId;
}
