package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName RecipientContentType
 * @Author feilong
 * @Date 2026/5/13 16:14
 * @Description 收款提醒内容类型
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RecipientContentType extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;
}
