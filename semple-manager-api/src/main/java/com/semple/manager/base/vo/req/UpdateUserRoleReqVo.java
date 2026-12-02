package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UpdateUserRoleReqVo
 * @Description 更新用户角色请求参数
 * @Author aofaming
 * @Date 2024/7/15 18:27
 * @Version 1.0
 */
@Data
public class UpdateUserRoleReqVo implements Serializable {


    //角色类型  1 用户  2 部门
    private String roleType;

    //新角色id
    private Long newRoleId;
}
