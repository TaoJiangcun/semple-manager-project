package com.semple.manager.hotmaterialderive.service.impl;


import com.semple.manager.hotmaterialderive.bean.SysMenu;
import com.semple.manager.hotmaterialderive.mapper.SysMenuMapper;
import com.semple.manager.hotmaterialderive.service.SysMenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ClassName SysMenuServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/12 11:56
 * @Version 1.0
 */
@Service
@Slf4j
public class SysMenuServiceImpl implements SysMenuService {


    @Autowired
    private SysMenuMapper sysMenuMapper;


    @Override
    public List<SysMenu> getUserMenusFunction(Long parentId, String userId, String deptId) {
        return sysMenuMapper.getUserMenusFunction(parentId, userId, deptId);
    }

    @Override
    public Integer queryUserMaxDataScope(String userId, Long menuId, String deptId) {
        return sysMenuMapper.queryUserMaxDataScope(userId, menuId, deptId);
    }
}
