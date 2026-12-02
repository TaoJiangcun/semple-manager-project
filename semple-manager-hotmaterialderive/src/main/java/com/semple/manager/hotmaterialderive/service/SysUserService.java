package com.semple.manager.hotmaterialderive.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.vo.resp.QuerySysUserRespVo;
import com.semple.manager.hotmaterialderive.bean.SysUser;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface UserInfoService
 * @date 2024/7/9
 * @description 用户信息service
 */

public interface SysUserService extends IService<SysUser> {



    /***
     * 根据部门id获取用户
     * @author aofaming
     * @date 2024/7/22 12:00
       * @param deptId
       * @return SysUser
     */
    List<SysUser> queryByDeptId(String deptId);


    List<String> queryByDeptIds(List<String> deptId);


    SysUser queryById(String id);
}
