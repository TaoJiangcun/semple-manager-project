package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName RoleMenuReqVo
 * @Description 添加角色菜单请求vo
 * @Author aofaming
 * @Date 2024/7/15 10:32
 * @Version 1.0
 */
@Data
public class RoleMenuReqVo implements Serializable {


    //目录名称
    private String name;
    //数据权限
    private String isSelect;

    //子菜单
    private List<String> children;
}
