package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class CorporateConfigType extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 配置类型名称
     */
    @NotBlank(message = "配置名称不可为空")
    private  String corporateConfigName;
    @Version
    private Integer version;

}
