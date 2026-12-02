package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName XhsGroupMessage
 * @Author feilong
 * @Date 2026/3/30 16:01
 * @Description 小红书群聊消息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsGroupMessage extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 群聊消息类型 / 1:群聊消息 2:口令消息
     */
    private Integer groupMessageType;

    /**
     * 是否开启 1.开启 2 关闭
     */
    private Integer isOpen;

    /**
     * 口令
     */
    private String passphrase;

    /**
     * 内容
     */
    private String content;
}
