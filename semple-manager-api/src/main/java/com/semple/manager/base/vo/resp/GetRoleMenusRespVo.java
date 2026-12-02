package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName GetRoleMenusRespVo
 * @Description 获取角色菜单
 * @Author aofaming
 * @Date 2024/7/12 10:56
 * @Version 1.0
 */
@Data
public class GetRoleMenusRespVo implements Serializable {

    //角色名称
    private String title;

    //角色id
    private Long roleId;

    //菜单列表
    private List<RoleMenusRespVo> menusList;
}
