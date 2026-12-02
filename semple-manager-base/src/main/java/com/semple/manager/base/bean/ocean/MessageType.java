package com.semple.manager.base.bean.ocean;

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
 * @className MessageType
 * @date 2024/8/26
 * @description 消息类型
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MessageType extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String messageTypeName;

    private Long pid;
}
