package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddSysRoleReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/15 15:41
 * @Version 1.0
 */
@Data
public class AddSysRoleReqVo implements Serializable {



    //角色id
    private Long roleId;

    //创建类型
    @NotEmpty(message = "创建类型不能为空")
    private String createType;

    //角色名称
    @NotEmpty(message = "角色名称不能为空")
    private String roleName;
}
