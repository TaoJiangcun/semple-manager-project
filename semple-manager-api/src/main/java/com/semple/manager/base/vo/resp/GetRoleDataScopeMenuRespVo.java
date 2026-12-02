package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName GetRoleDataScopeMenuRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/5 14:50
 * @Version 1.0
 */
@Data
public class GetRoleDataScopeMenuRespVo implements Serializable {


    //角色名称
    private String title;

    //角色id
    private Long roleId;

    //菜单列表
    private List<RoleDataScopeMenusRespVo> menusList;
}
