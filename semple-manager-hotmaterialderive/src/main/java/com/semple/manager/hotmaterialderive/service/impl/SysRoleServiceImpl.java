package com.semple.manager.hotmaterialderive.service.impl;

import com.semple.common.core.constants.BaseConstant;

import com.semple.manager.hotmaterialderive.bean.SysRole;
import com.semple.manager.hotmaterialderive.mapper.SysRoleMapper;
import com.semple.manager.hotmaterialderive.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @ClassName SysRoleServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/10 18:49
 * @Version 1.0
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {


    @Autowired
    private SysRoleMapper sysRoleMapper;




    @Override
    public boolean isAdmin(String userId, String deptId) {
        if (!StringUtils.isEmpty(userId)) {
            List<SysRole> userRoles = sysRoleMapper.getUserRoles(userId);
            for (SysRole item : userRoles) {
                if (!StringUtils.isEmpty(item.getRoleKey()) && item.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
                    return Boolean.TRUE;
                }
            }
        }
        if (!StringUtils.isEmpty(deptId)) {
            List<SysRole> deptRoles = sysRoleMapper.getDeptRoles(deptId);
            for (SysRole item : deptRoles) {
                if (!StringUtils.isEmpty(item.getRoleKey()) && item.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
                    return Boolean.TRUE;
                }
            }
        }
        return Boolean.FALSE;
    }

}
