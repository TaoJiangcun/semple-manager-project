package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className DeliveryForma
 * @date 2024/7/22
 * @description 投放形式
 */
@Data
public class DeliveryFormat extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //代理商id
    private String agentId;

    // 账户类型id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    // 投放形式名称
    private String deliveryFormatName;
}
