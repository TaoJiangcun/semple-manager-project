package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.system.SysRole;
import com.semple.manager.base.bean.vo.RoleListVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryRoleListReqVo;
import com.semple.manager.base.vo.resp.QueryAllRoleRespVo;
import com.semple.manager.base.vo.resp.QueryRoleListRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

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
     * 查询公司下角色
     * @author aofaming
     * @date 2024/7/11 16:59
       * @param corporateId 
 * @param roleName 
       * @return QueryAllRoleRespVo 
     */
    @DataPermission(alias = "s",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryAllRoleRespVo> queryAll(Map<String,Object> param);



    /***
     * 根据角色id 查询角色
     * @author aofaming
     * @date 2024/7/12 17:12
       * @param roleId 
       * @return SysRole 
     */
    SysRole queryById(Long roleId);



    /***
     *
     * @author aofaming
     * @date 2024/7/15 16:35
       * @param sysRole
       * @return Long
     */
    Long add(SysRole sysRole);




    /***
     * 查询角色列表
     * @author aofaming
     * @date 2024/7/15 18:14
       * @param page
 * @param roleListVo
       * @return Page<QueryRoleListRespVo>
     */
    @DataPermission(alias = "A",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryRoleListRespVo> queryRoleList(Page<QueryRoleListReqVo> page, @Param("roleListVo") RoleListVo roleListVo);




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


    /***
     * 根据角色id删除用户角色
     * @author aofaming
     * @date 2024/7/30 15:54
       * @param roleId

     */
    void deleteUserRole(@Param("roleId") Long roleId);


    /***
     * 根据角色iD删除部门角色
     * @author aofaming
     * @date 2024/7/30 15:54
     * @param roleId

     */
    void deleteDeptRole(@Param("roleId") Long roleId);
    
    
    
    /***
     * 判断角色名称是否存在
     * @author aofaming
     * @date 2024/8/12 17:23
       * @param roleName 
       * @return int 
     */
    int queryByRoleName(@Param("roleName") String roleName,@Param("corporateId") Long corporateId);

}
