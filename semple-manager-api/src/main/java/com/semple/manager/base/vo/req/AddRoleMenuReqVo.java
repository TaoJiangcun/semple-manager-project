package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AddRoleMenuReqVo
 * @Description 添加角色菜单权限请求vo
 * @Author aofaming
 * @Date 2024/7/15 10:25
 * @Version 1.0
 */
@Data
public class AddRoleMenuReqVo implements Serializable {



    //角色id
    @NotNull(message = "角色id不能为空")
    private Long roleId;


    private Long rootId;


    //角色权限
    private List<RoleMenuReqVo> menuList;
}
