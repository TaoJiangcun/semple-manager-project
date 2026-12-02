package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.SysRoleMenuDataScope;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName SysRoleMenuDataScopeMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/10 16:37
 * @Version 1.0
 */
@Repository
public interface SysRoleMenuDataScopeMapper extends BaseMapper<SysRoleMenuDataScope> {
    /***
     * 批量添加
     * @author aofaming
     * @date 2024/9/10 18:10
       * @param list 
       
     */
    void  batchInsert(List<SysRoleMenuDataScope> list);
    
    
    
    /***
     * 根据角色id删除角色菜单数据权限
     * @author aofaming
     * @date 2024/9/10 18:27
       * @param roleId 
       * @return int 
     */
    int deleteByRoleId(Long roleId);


    /***
     * 根据角色id和菜单id更新数据权限
     * @author aofaming
     * @date 2024/9/20 19:34
       * @param sysRoleMenuDataScope 
       
     */
    void updateByRoleIdAndMenuId(SysRoleMenuDataScope sysRoleMenuDataScope);


    List<SysRoleMenuDataScope> getMenusDataScopeByRoleId(Long roleId);

}
