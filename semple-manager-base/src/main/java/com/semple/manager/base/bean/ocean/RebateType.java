package com.semple.manager.base.bean.ocean;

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
 * @className RebateType
 * @date 2024/8/16
 * @description 返点类型
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RebateType extends BaseEntity implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String rebateTypeName;
}
