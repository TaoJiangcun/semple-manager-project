package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName DeleteUserRoleReqVo
 * @Description 删除用户角色请求参数
 * @Author aofaming
 * @Date 2024/7/15 19:02
 * @Version 1.0
 */
@Data
public class DeleteUserRoleReqVo implements Serializable {


    // id
    private String id;

    //角色类型  1 用户  2 部门
    private String roleType;

    //角色id
    private Long roleId;
}
