package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.hotmaterialderive.bean.SysMenu;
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
     * 获取非管理员用户菜单功能
     * @author aofaming
     * @date 2024/7/18 17:34
       * @param parentId
     * @param userId
     * @param deptId
       * @return List<SysMenu>
     */
    List<SysMenu> getUserMenusFunction(@Param("parentId") Long parentId, @Param("userId")String userId, @Param("deptId") String deptId);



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

}
