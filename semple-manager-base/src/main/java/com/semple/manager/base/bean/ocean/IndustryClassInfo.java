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

/**
 * @ClassName IndustryClassInfo
 * @Description 行业分类
 * @Author aofaming
 * @Date 2024/7/8 17:45
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndustryClassInfo extends BaseEntity implements Serializable {

    //id
    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;


    // 行业分类代码
    @NotBlank(message = "行业分类不能为空")
    private String industryClassName;

    // 账户分类规则id
    @NotNull(message = "账户分类规则不能为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeRuleId;

}
