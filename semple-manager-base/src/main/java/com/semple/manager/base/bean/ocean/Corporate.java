package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;


@Data
public class Corporate extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不可为空")
    private String corporateName;
    /**
     * 公司简称
     */
    private String corporateAbbreviation;
    @Version
    private Integer version;
}


