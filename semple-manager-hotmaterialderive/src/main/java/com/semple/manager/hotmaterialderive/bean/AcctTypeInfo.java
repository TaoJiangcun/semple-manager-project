package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @ClassName AcctTypeInfo
 * @Description 账户分类
 * @Author aofaming
 * @Date 2024/7/8 17:42
 * @Version 1.0
 */
@Data
public class AcctTypeInfo extends BaseEntity implements Serializable {


    //id
    @TableId(type= IdType.AUTO)
    private Long id;


    // 账户分类名称
    @NotBlank(message = "账户分类名称不能为空")
    private String acctTypeName;

    // 账户id
    @NotBlank(message = "账户id不能为空")
    private String acctId;

    // 账户分类类型Id
    @NotBlank(message = "账户分类类型不能为空")
    private Long acctClassTypeId;

    // 代理商id
    @NotNull(message = "代理商不能为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    // 铆钉账户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long fixedAcctId;
    // 铆钉账户名称
    private String fixedAcctName;

}
