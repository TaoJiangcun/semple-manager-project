package com.semple.manager.base.bean.ocean;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
public class CorporateConfig extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     *
     * 公司配置类型管理ID
     */
    @NotNull(message = "公司配置类型id不可为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateConfigTypeId;
    /**
     * 关联公司ID
     */
    @NotNull(message = "公司id不可为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;
    /**
     * 配置信息，使用时需要转成JSON
     */
    @NotBlank(message = "配置信息不可为空")
    private String config;

}
