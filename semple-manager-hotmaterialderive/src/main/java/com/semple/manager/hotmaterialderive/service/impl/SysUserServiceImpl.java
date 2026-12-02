package com.semple.manager.hotmaterialderive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.hotmaterialderive.bean.SysUser;
import com.semple.manager.hotmaterialderive.mapper.SysUserMapper;
import com.semple.manager.hotmaterialderive.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className UserInfoServiceImpl
 * @date 2024/7/9
 * @description 用户信息实现service
 */
@Slf4j
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public List<SysUser> queryByDeptId(String deptId) {
        return sysUserMapper.queryByDeptId(deptId);
    }

    @Override
    public List<String> queryByDeptIds(List<String> deptId) {
        return sysUserMapper.queryByDeptIds(deptId);
    }

    @Override
    public SysUser queryById(String id) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        return sysUserMapper.selectOne(queryWrapper);
    }
}
