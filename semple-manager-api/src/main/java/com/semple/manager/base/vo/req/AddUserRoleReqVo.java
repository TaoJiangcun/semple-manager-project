package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddUserRoleReqVo
 * @Description 添加用户角色请求参数
 * @Author aofaming
 * @Date 2024/7/15 19:09
 * @Version 1.0
 */
@Data
public class AddUserRoleReqVo implements Serializable {


    //  user id
    private String userId;

    // 部门id
    private String deptId;

    //角色类型  1 用户  2 部门
    private String roleType;

    //角色id
    private Long roleId;

}
