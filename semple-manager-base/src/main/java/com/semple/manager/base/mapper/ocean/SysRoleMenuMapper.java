package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.SysRoleMenu;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName SysRoleMenuMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/15 15:28
 * @Version 1.0
 */
@Repository
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {



    /***
     * 批量添加角色菜单
     * @author aofaming
     * @date 2024/7/15 15:31
       * @param list 
       
     */
    void batchInsert(List<SysRoleMenu> list);



    /***
     * 删除角色权限
     * @author aofaming
     * @date 2024/7/15 15:35
       * @param roleId

     */
    void  deleteRoleMenu(@Param("roleId") Long roleId,@Param("menuId") Long menuId);




    void deleteRoleMenus(@Param("roleId") Long roleId,@Param("menuId") List<Long> menuIds);




    List<Long>  getMenuIdByParentId(@Param("parentId") Long parentId);


    List<Long>  getParentIdByMenuId(@Param("menuId") Long menuId);




    /***
     * 更新角色权限
     * @author aofaming
     * @date 2024/9/5 15:31
       * @param roleId 
 * @param menuId 
       
     */
    void updateRoleMenuDataS(@Param("roleId") Long roleId,@Param("menuId") Long menuId,@Param("dataScope") Integer dataScope);




    int queryByMenuIdAndRoleId(@Param("roleId") Long roleId,@Param("menuId") Long menuId);




    /***
     * 根据roleid获取 菜单
     * @author aofaming
     * @date 2024/7/15 16:14
       * @param roleId
       * @return List<SysRoleMenu>
     */
    List<SysRoleMenu> getMenusByRoleId(@Param("roleId") Long roleId);
}
