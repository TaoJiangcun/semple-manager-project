package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.hotmaterialderive.bean.SysRole;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName SysRoleMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/10 18:50
 * @Version 1.0
 */
@Repository
public interface SysRoleMapper extends BaseMapper<SysRole> {
    /***
     * 获取用户角色
     * @author aofaming
     * @date 2024/7/18 13:59
       * @param userId 
       * @return List<SysRole> 
     */
    List<SysRole> getUserRoles(@Param("userId")String userId);
    
    
    
    /***
     * 获取部门角色
     * @author aofaming
     * @date 2024/7/18 14:00
       * @param deptId 
       * @return List<SysRole> 
     */
    List<SysRole> getDeptRoles(@Param("deptId")String deptId);

}
