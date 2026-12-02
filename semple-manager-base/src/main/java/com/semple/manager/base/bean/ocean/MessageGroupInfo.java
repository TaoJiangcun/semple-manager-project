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
     * 扩展字段
     */
    private String extendData;
}
