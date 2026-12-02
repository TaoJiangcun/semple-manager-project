package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.system.SysRole;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.GetRoleMenusRespVo;
import com.semple.manager.base.vo.resp.QueryAllRoleRespVo;
import com.semple.manager.base.vo.resp.QueryRoleListRespVo;

import java.util.List;

/**
 * @ClassName SysRoleService
 * @Description 角色管理
 * @Author aofaming
 * @Date 2024/7/10 18:47
 * @Version 1.0
 */
public interface SysRoleService {


    /***
     * 查询公司下所有角色
     * @author aofaming
     * @date 2024/7/10 18:50
       * @param corporateId
 * @param roleName
       * @return QueryAllRoleRespVo
     */
    List<QueryAllRoleRespVo> queryAll(String roleName);



    /***
     * 添加角色
     * @author aofaming
     * @date 2024/7/15 16:00
       * @param reqVo 
       
     */
    void addRole(AddSysRoleReqVo reqVo);


    /***
     * 删除角色
     * @author aofaming
     * @date 2024/7/18 17:06
       * @param roldId

     */
    void deleteRole(Long roldId);

    
    
    /***
     * 查询角色列表
     * @author aofaming
     * @date 2024/7/15 17:41
       * @param reqVo 
       * @return Page<QueryRoleListRespVo> 
     */
     Page<QueryRoleListRespVo> queryRoleList(QueryRoleListReqVo reqVo);
     
     
     
     /***
      * 更新用户/部门 角色
      * @author aofaming
      * @date 2024/7/15 18:39
        * @param reqVo 
        * @return int 
      */
     int updateUserRole(Long id,UpdateUserRoleReqVo reqVo);


    /***
     * 更新角色
     * @param id
     * @param reqVo
     * @return
     */
     int updateRole(Long id, UpdateRoleReqVo reqVo);



     /***
      * 删除用户/部门 角色
      * @author aofaming
      * @date 2024/7/15 19:03
        
        * @return int 
      */
     int deleteUserRole(Long id, String roleType);



     /***
      * 添加用户角色
      * @author aofaming
      * @date 2024/7/15 19:13
        * @param reqVo
        * @return int
      */
     int addUserRole(AddUserRoleReqVo reqVo);




     /***
      * 获取用户角色
      * @author aofaming
      * @date 2024/7/18 13:25
        * @param userId
        * @return List<SysRole>
      */
     List<SysRole> getUserRoles(String userId);


    /***
     * 获取部门角色
     * @author aofaming
     * @date 2024/7/18 13:25
     * @param userId
     * @return List<SysRole>
     */
    List<SysRole> getDeptRoles(String deptId);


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
