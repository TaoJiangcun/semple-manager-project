package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.hotmaterialderive.bean.SysUser;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface UserInfoMapper
 * @date 2024/7/9
 * @description 用户信息mapper
 */
@Repository
public interface SysUserMapper extends BaseMapper<SysUser> {


    /***
     * 根据部门id获取用户
     * @author aofaming
     * @date 2024/7/22 11:59
       * @param deptId
       * @return SysUser
     */
    List<SysUser> queryByDeptId(@Param("deptId") String deptId);


    List<String> queryByDeptIds(@Param("deptIds") List<String> deptId);



}
