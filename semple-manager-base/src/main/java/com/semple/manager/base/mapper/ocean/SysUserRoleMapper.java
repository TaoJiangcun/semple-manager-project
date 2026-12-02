package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.system.SysUserRole;
import com.semple.manager.base.vo.req.DeleteUserRoleReqVo;
import com.semple.manager.base.vo.req.UpdateUserRoleReqVo;
import org.springframework.stereotype.Repository;

/**
 * @ClassName SysUserRoleMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/15 18:38
 * @Version 1.0
 */
@Repository
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
    
    
    /***
     * 更新用户角色
     * @author aofaming
     * @date 2024/7/15 18:49
       * @param reqVo 
       * @return int 
     */
    int updateUserRole(UpdateUserRoleReqVo reqVo);



    /***
     * 删除用户角色
     * @author aofaming
     * @date 2024/7/15 19:06
       * @param reqVo
       * @return int
     */
    int deleteUserRole(DeleteUserRoleReqVo reqVo);
}
