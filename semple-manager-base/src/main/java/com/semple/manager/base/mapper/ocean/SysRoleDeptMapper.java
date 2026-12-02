package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.system.SysRoleDept;
import com.semple.manager.base.vo.req.DeleteUserRoleReqVo;
import com.semple.manager.base.vo.req.UpdateUserRoleReqVo;
import org.springframework.stereotype.Repository;

/**
 * @ClassName SysRoleDeptMapper
 * @Description 部门角色表
 * @Author aofaming
 * @Date 2024/7/15 18:52
 * @Version 1.0
 */
@Repository
public interface SysRoleDeptMapper extends BaseMapper<SysRoleDept> {



    /***
     * 更新部门角色
     * @author aofaming
     * @date 2024/7/15 18:57
       * @param reqVo
       * @return int
     */
    int  updateDeptRole(UpdateUserRoleReqVo reqVo);


    /***
     * 删除部门角色
     * @author aofaming
     * @date 2024/7/15 19:07

       * @return int
     */
    int deleteDeptRole(DeleteUserRoleReqVo reqVo);
}
