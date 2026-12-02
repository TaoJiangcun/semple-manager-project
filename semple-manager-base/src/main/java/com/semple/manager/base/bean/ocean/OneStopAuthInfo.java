package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className OneStopAuthInfo
 * @date 2024/7/29
 * @description 一站式授权信息
 */
@Data
public class OneStopAuthInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    // 代理商id
    @NotNull(message = "代理商不能为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 授权类型
    @NotBlank(message = "授权类型不能为空")
    private String authTypeCode;

    // 授权账号
    @NotBlank(message = "授权账号不能为空")
    private String authAccount;

    // 授权账号所属人
    @NotBlank(message = "账号所属人不能为空")
    private String accountOwner;

    // 授权状态
    private String authStatusCode;

}
