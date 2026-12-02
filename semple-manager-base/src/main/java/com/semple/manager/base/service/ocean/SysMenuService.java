package com.semple.manager.base.service.ocean;

import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.vo.req.AddMenuReqVo;
import com.semple.manager.base.vo.req.AddRoleMenuDataSReqVo;
import com.semple.manager.base.vo.req.AddRoleMenuReqVo;
import com.semple.manager.base.vo.req.MenuPermissionSubmitReqVo;
import com.semple.manager.base.vo.resp.*;

import java.util.List;

/**
 * @ClassName SysMenuService
 * @Description 菜单
 * @Author aofaming
 * @Date 2024/7/12 11:55
 * @Version 1.0
 */
public interface SysMenuService {





    /***
     * 获取菜单id下的所有菜单树
     * @author aofaming
     * @date 2024/7/12 11:53
     * @param roleId
     * @return GetRoleMenusRespVo
     */
    List<GetMenusRespVo> getMenus(Long rootId);
    
    
    
    /***
     * 获取所有数据权限菜单
     * @author aofaming
     * @date 2024/9/5 14:45
       
       * @return List<GetMenusRespVo> 
     */
    List<GetMenusRespVo> getDataScopeMenus(Long rootId);



    /****
     * 查询角色菜单功能权限
     * @author aofaming
     * @date 2024/7/12 16:49
       * @param roleId
       * @return GetRoleMenusRespVo
     */
    GetRoleMenusRespVo getRoleMenu(Long roleId,Long rootId);


    /***
     * 获取角色数据权限菜单
     * @author aofaming
     * @date 2024/9/5 14:53
       * @param roleId 
       * @return GetRoleDataScopeMenuRespVo 
     */
    GetRoleDataScopeMenuRespVo getRoleDataScopeMenus(Long roleId,Long rootId);

    /**
     * 获取菜单树
     * @param parentId
     * @param roleId
     * @return
     */
    List<MenuTreeRespVo> getMenuTree(Long parentId, Long roleId);



    /***
     * 添加角色权限
     * @author aofaming
     * @date 2024/7/15 13:42
       * @param reqVo 
       * @return int 
     */
    int  addRoleMenu(AddRoleMenuReqVo reqVo);



    /***
     * 添加角色菜单数据权限
     * @author aofaming
     * @date 2024/9/5 15:24
       * @param reqVo
       * @return int
     */
    int  addRoleMenuDataScope(AddRoleMenuDataSReqVo reqVo);

    
    /****
     * 获取树形菜单
     * @author aofaming
     * @date 2024/7/16 10:27
       
       * @return List<GetMenuTreeRespVo> 
     */
    List<GetMenuTreeRespVo> getMenuTrees();
    
    
    /***
     * 添加菜单
     * @author aofaming
     * @date 2024/7/16 11:06
       * @param reqVo 
       
     */
    void addMenu(AddMenuReqVo reqVo);



    /***
     * 删除菜单
     * @author aofaming
     * @date 2024/7/16 14:14
       * @param menuId 
       * @return int 
     */
    int deleteMenu(Long menuId);



    /***
     * 获取当前登录用户菜单
     * @author aofaming
     * @date 2024/7/18 13:22
       
       * @return List<UserMenuRespVo> 
     */
    List<UserMenuRespVo> getUserMenu();



    /***
     *
     * @author aofaming
     * @date 2024/7/18 17:25

       * @return List<UserMenuRespVo>
     */
    List<String> getMenuFuntion();





    /***
     * 获取用户权限
     * @author aofaming
     * @date 2024/7/18 19:02
       * @param parentId
 * @param userId
 * @param deptId
       * @return List<SysMenu>
     */
    List<SysMenu> getUserMenusFunction(Long parentId,String userId,String deptId);




    /***
     * 获取用户数据权限
     * @author aofaming
     * @date 2024/9/14 10:41
       * @param parentId
 * @param userId
 * @param deptId
       * @return List<SysMenu>
     */
    List<SysMenu> getUserDataScopeMenusFunction(Long parentId,String userId,String deptId);




    /***
     * 获取当前用户对应菜单的最大数据权限
     * @author aofaming
     * @date 2024/7/22 10:31
       * @param userId
 * @param menuId
 * @param deptId
       * @return String
     */
    Integer queryUserMaxDataScope(String userId,Long menuId,String deptId);

    /**
     * 用户菜单权限（新）
     * @param roleId
     * @param rootId
     * @return
     */
    List<MenuPermissionRespVo> menuPermissionList(Long roleId, Long rootId);

    /**
     * 修改角色菜单权限（新）
     * @param reqVo
     * @return
     */
    Boolean submitMenuPermission(MenuPermissionSubmitReqVo reqVo);

}
