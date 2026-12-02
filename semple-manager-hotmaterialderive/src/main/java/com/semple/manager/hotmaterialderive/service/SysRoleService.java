package com.semple.manager.hotmaterialderive.service;


/**
 * @ClassName SysRoleService
 * @Description 角色管理
 * @Author aofaming
 * @Date 2024/7/10 18:47
 * @Version 1.0
 */
public interface SysRoleService {



    /***
     * 判断是否是超级管理员
     * @author aofaming
     * @date 2024/7/18 14:52
       * @param userId
 * @param deptId
       * @return boolean
     */
    boolean isAdmin(String userId,String deptId);

}
