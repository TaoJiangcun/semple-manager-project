package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuMessageCardInfo
 * @date 2024/9/18
 * @description 飞书消息模版信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FeishuMessageCardInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    // 飞书消息卡片类型
    @JsonSerialize(using = ToStringSerializer.class)
    private Long feishuMessageCardTypeId;

    //模版id
    private String templateId;
}
