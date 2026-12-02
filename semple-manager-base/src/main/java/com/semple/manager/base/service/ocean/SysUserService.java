package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.vo.resp.QuerySysUserRespVo;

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

    boolean insertSysUser(Map<String, Object> params);

    boolean updateSysUser(Map<String, Object> params);

    QuerySysUserRespVo findSysUserById(String id);

    Page<QuerySysUserRespVo> findSysUserPage(Long corporateId,Integer pageIndex, Integer pageSize, String userName);

    List<Map<String, Object>> findSelect(Long corporateId, String status);

    /***
     * @author feilong
     * @description //根据部门id列表获取所有用户
     * @date  2024/8/29 上午11:12
     * @param deptIds
     * @return * @return {@link List< String> }
     **/
    List<String> findUserIdsByDeptIds(List<String> deptIds);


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
