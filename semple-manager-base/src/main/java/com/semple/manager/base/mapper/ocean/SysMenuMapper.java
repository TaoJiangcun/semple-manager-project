package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.SysRoleMenu;
import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.bean.vo.RoleMenuVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName SysMenuMapper
 * @Description 系统菜单
 * @Author aofaming
 * @Date 2024/7/12 11:58
 * @Version 1.0
 */
@Repository
public interface SysMenuMapper extends BaseMapper<SysMenu> {




    /***
     * 获取角色对应的菜单
     * @author aofaming
     * @date 2024/7/12 14:41
       * @param roleId 
 * @param parentId 
       * @return List<SysMenu> 
     */
    List<RoleMenuVo> getRoleMenus(@Param("roleId") Long roleId, @Param("parentId") Long parentId);




    List<RoleMenuVo> getRoleMenusDataS(@Param("parentId") Long parentId);



    /***
     * 获取超级管理类员的菜单
     * @author aofaming
     * @date 2024/7/26 15:12
       * @param parentId
       * @return List<RoleMenuVo>
     */
    List<RoleMenuVo> getAdminRoleMenus(@Param("parentId") Long parentId);



    /***
     *  获取对应parentId 下所有的菜单
     * @author aofaming
     * @date 2024/7/12 14:53
       * @param parentId
       * @return List<SysMenu>
     */
    List<SysMenu>  getMenus(@Param("parentId") Long parentId);



    /***
     * 
     * @author aofaming
     * @date 2024/7/15 14:25
       * @param pathKey 
       * @return List<SysMenu> 
     */
    SysMenu queryMenuByPathKey(@Param("pathKey") String pathKey);




    /***
     *
     * @author aofaming
     * @date 2024/7/22 17:43
       * @param id
       * @return SysMenu
     */
    SysMenu queryMenuById(@Param("id") Long id);




    /***
     * 查询角色菜单
     * @author aofaming
     * @date 2024/7/15 14:28
       * @param roleId
 * @param parentId
       * @return List<SysRoleMenu>
     */
    SysRoleMenu queryRoleMenu(@Param("roleId") Long roleId,@Param("menuId") Long menuId);
    
    
    
    /***
     * 批量添加菜单
     * @author aofaming
     * @date 2024/7/16 11:31
       
       
     */
    void batchInsert(List<SysMenu> list);




    /****
     * 获取管理员用户菜单
     * @author aofaming
     * @date 2024/7/18 15:48
       * @param parentId
       * @return List<SysMenu>
     */
    List<SysMenu> getAdminUserMenus(@Param("parentId") Long parentId);




    /***
     * 获取管理员用户菜单功能
     * @author aofaming
     * @date 2024/7/18 17:33
       * @param parentId
       * @return List<SysMenu>
     */
    List<String> getAdminUserMenusFunction();



    /***
     * 获取非管理员用户菜单
     * @author aofaming
     * @date 2024/7/18 16:51
       * @param parentId 
       * @return List<SysMenu> 
     */
    List<SysMenu> getUserMenus(@Param("parentId") Long parentId,@Param("userId")String userId,@Param("deptId") String deptId);


    /***
     * 获取非管理员用户菜单功能
     * @author aofaming
     * @date 2024/7/18 17:34
       * @param parentId
     * @param userId
     * @param deptId
       * @return List<SysMenu>
     */
    List<SysMenu> getUserMenusFunction(@Param("parentId") Long parentId,@Param("userId")String userId,@Param("deptId") String deptId);



    /***
     *
     * @author aofaming
     * @date 2024/9/14 10:38
       * @param parentId
 * @param userId
 * @param deptId
       * @return List<SysMenu>
     */
    List<SysMenu> getUserDataScopeMenusFunction(@Param("parentId") Long parentId,@Param("userId")String userId,@Param("deptId") String deptId);




    /***
     * 获取非管理员用户功能
     * @author aofaming
     * @date 2024/7/30 11:07
       * @param userId
 * @param deptId
       * @return List<String>
     */
    List<String> getUserFunction(@Param("userId")String userId,@Param("deptId") String deptId);



    /***
     * 获取当前用户对应菜单最大的数据权限
     * @author aofaming
     * @date 2024/7/22 10:31
       * @param userId
 * @param menuId
 * @param deptId
       * @return String
     */
    Integer   queryUserMaxDataScope(@Param("userId") String userId,@Param("menuId") Long menuId,@Param("deptId") String deptId);
    
    
    
    /***
     * 获取角色菜单数据权限
     * @author aofaming
     * @date 2024/9/7 11:52
       * @param roleId 
 * @param menuId 
       * @return int 
     */
    Integer getRoleMenuDataS(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
