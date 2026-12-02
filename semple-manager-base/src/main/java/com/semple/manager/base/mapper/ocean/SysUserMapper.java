package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.vo.resp.QuerySysUserRespVo;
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


    QuerySysUserRespVo findOne(@Param(Constants.WRAPPER)Wrapper<SysUser> wrapper);

    IPage<QuerySysUserRespVo> findPage(@Param("page") Page<QuerySysUserRespVo> page, @Param(Constants.WRAPPER) Wrapper<SysUser> wrapper);

    /***
     * 根据部门id获取用户
     * @author aofaming
     * @date 2024/7/22 11:59
       * @param deptId
       * @return SysUser
     */
    List<SysUser> queryByDeptId(@Param("deptId") String deptId);


    List<String> queryByDeptIds(@Param("deptIds") List<String> deptId);

    /**
     * 查询公司全部用户，包含已逻辑删除的数据，供全量同步恢复使用。
     */
    List<SysUser> selectAllByCorporateIdIncludeDeleted(@Param("corporateId") Long corporateId);

    /**
     * 全量同步更新用户，不受逻辑删除条件限制。
     */
    int updateForDirectorySync(SysUser sysUser);

}
