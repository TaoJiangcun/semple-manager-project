package com.semple.manager.hotmaterialderive.service;


import com.semple.manager.hotmaterialderive.bean.SysMenu;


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
     * 获取用户权限
     * @author aofaming
     * @date 2024/7/18 19:02
       * @param parentId
 * @param userId
 * @param deptId
       * @return List<SysMenu>
     */
    List<SysMenu> getUserMenusFunction(Long parentId, String userId, String deptId);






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





}
