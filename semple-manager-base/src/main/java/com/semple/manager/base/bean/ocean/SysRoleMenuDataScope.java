package com.semple.manager.base.bean.ocean;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName SysRoleMenu
 * @Description 角色菜单表
 * @Author aofaming
 * @Date 2024/7/15 14:24
 * @Version 1.0
 */
@Data
public class SysRoleMenuDataScope extends BaseEntity implements Serializable  {

    //角色id
    private Long roleId;

    //菜单id
    private Long menuId;

    //数据权限
    private Integer dataScope;
}
