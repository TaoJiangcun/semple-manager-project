package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.SysRoleMenu;
import com.semple.manager.base.bean.ocean.SysRoleMenuDataScope;
import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.bean.system.SysRole;
import com.semple.manager.base.bean.system.SysRoleDept;
import com.semple.manager.base.bean.system.SysUserRole;
import com.semple.manager.base.bean.vo.RoleListVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.SysRoleService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.QueryAllRoleRespVo;
import com.semple.manager.base.vo.resp.QueryRoleListRespVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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


    @Autowired
    private SysMenuMapper sysMenuMapper;


    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;


    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private SysRoleDeptMapper sysRoleDeptMapper;


    @Autowired
    private SysRoleMenuDataScopeMapper sysRoleMenuDataScopeMapper;


    @Autowired(required = true)
    private HttpServletRequest request;


    @Override
    public List<QueryAllRoleRespVo> queryAll(String roleName) {
        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        Map<String, Object> param = new HashMap<>();
        param.put("corporateId", corporateId);
        param.put("roleName", roleName);
        return sysRoleMapper.queryAll(param);
    }

    @Override
    public void addRole(AddSysRoleReqVo reqVo) {
        String createType = reqVo.getCreateType();
        Long roleId = reqVo.getRoleId();
        String roleName = reqVo.getRoleName();
        int count = sysRoleMapper.queryByRoleName(roleName, Long.parseLong(request.getHeader("corporateId")));
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "角色名称已存在!");
        }
        SysRole sysRole = new SysRole();
        sysRole.setRoleName(roleName);
        sysRole.setCorporateId(Long.parseLong(request.getHeader("corporateId")));
        sysRole.setCreateBy(request.getHeader("userId"));
        //添加角色
        if(roleId!=null) {
            SysRole sr = sysRoleMapper.queryById(roleId);
            if (sr!= null && !StringUtils.isEmpty(sr.getRoleKey()) && sr.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
                sysRole.setRoleKey(BaseConstant.ADMIN_ROLE_ROLE_KEY);
                //添加角色
                sysRoleMapper.add(sysRole);
                return;
            }
        }
        //添加角色
        sysRoleMapper.add(sysRole);


        if (createType.equals("2")) {
            if (roleId == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR);
            } else {
                List<SysRoleMenu> roleMenuList = sysRoleMenuMapper.getMenusByRoleId(roleId);
                List<SysRoleMenu> insertList = new ArrayList<>();
                for (SysRoleMenu m : roleMenuList) {
                    SysRoleMenu sysRoleMenu = new SysRoleMenu();
                    sysRoleMenu.setRoleId(sysRole.getRoleId());
                    sysRoleMenu.setMenuId(m.getMenuId());
                    sysRoleMenu.setCreateBy(request.getHeader("userId"));
                    insertList.add(sysRoleMenu);
                }
                if (!CollectionUtils.isEmpty(insertList)) {
                    //添加角色菜单权限
                    sysRoleMenuMapper.batchInsert(insertList);
                }

                List<SysRoleMenuDataScope> roleMenuDataScopesList = sysRoleMenuDataScopeMapper.getMenusDataScopeByRoleId(roleId);
                List<SysRoleMenuDataScope> insertDataScopeList = new ArrayList<>();
                for (SysRoleMenuDataScope m : roleMenuDataScopesList) {
                    SysRoleMenuDataScope sysRoleMenuDataScope = new SysRoleMenuDataScope();
                    sysRoleMenuDataScope.setRoleId(sysRole.getRoleId());
                    sysRoleMenuDataScope.setMenuId(m.getMenuId());
                    sysRoleMenuDataScope.setDataScope(m.getDataScope());
                    sysRoleMenuDataScope.setUpdateBy(request.getHeader("userId"));
                    insertDataScopeList.add(sysRoleMenuDataScope);
                }
                if (!CollectionUtils.isEmpty(insertDataScopeList)) {
                    //添加角色菜单权限
                    sysRoleMenuDataScopeMapper.batchInsert(insertDataScopeList);
                }
            }
        } else {
            List<SysRoleMenuDataScope> roleMenuDataScopeList = new ArrayList<>();
            List<SysRoleMenuDataScope> batchInserList = getAllDataScopeMenu(BaseConstant.MENU_ROOT_ID, sysRole.getRoleId(), roleMenuDataScopeList);
            if (!CollectionUtils.isEmpty(batchInserList)) {
                sysRoleMenuDataScopeMapper.batchInsert(batchInserList);
            }
        }
    }


    public List<SysRoleMenuDataScope> getAllDataScopeMenu(Long parentId, Long roleId, List<SysRoleMenuDataScope> roleMenuDataScopeList) {
        List<SysMenu> menus = sysMenuMapper.getAdminUserMenus(parentId);

        for (SysMenu sysMenu : menus) {
            SysRoleMenuDataScope sysRoleMenuDataScope = new SysRoleMenuDataScope();
            sysRoleMenuDataScope.setRoleId(roleId);
            sysRoleMenuDataScope.setMenuId(sysMenu.getMenuId());
            //收款账户  平台参数  模版设置 默认数据权限全部
            if(sysMenu.getPathKey().equals("/layout/collection")||sysMenu.getPathKey().equals("/layout/platform")||sysMenu.getPathKey().equals("/layout/template")){
                sysRoleMenuDataScope.setDataScope(BaseConstant.DATASCOPE_ALL);
            }else{
                sysRoleMenuDataScope.setDataScope(BaseConstant.DATASCOPE_NO_AUTH);
            }
            roleMenuDataScopeList.add(sysRoleMenuDataScope);
            getAllDataScopeMenu(sysMenu.getMenuId(), roleId, roleMenuDataScopeList);
        }
        return roleMenuDataScopeList;
    }

    @Override
    public Page<QueryRoleListRespVo> queryRoleList(QueryRoleListReqVo reqVo) {
        Page<QueryRoleListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        RoleListVo roleListVo = new RoleListVo();
        roleListVo.setCorporateId(Long.parseLong(request.getHeader("corporateId")));
        roleListVo.setRoleId(reqVo.getRoleId());
        roleListVo.setUserName(reqVo.getUserName());
        return sysRoleMapper.queryRoleList(page, roleListVo);
    }

    @Override
    public int updateUserRole(Long id, UpdateUserRoleReqVo reqVo) {
        String roleType = reqVo.getRoleType();
        if (roleType.equals("1")) {
            SysUserRole sysUserRole = new SysUserRole();
            sysUserRole.setId(id);
            sysUserRole.setRoleId(reqVo.getNewRoleId());
            sysUserRole.setUpdateBy(request.getHeader("userId"));
            return sysUserRoleMapper.updateById(sysUserRole);
        } else {
            SysRoleDept sysRoleDept = new SysRoleDept();
            sysRoleDept.setId(id);
            sysRoleDept.setRoleId(reqVo.getNewRoleId());
            sysRoleDept.setUpdateBy(request.getHeader("userId"));
            return sysRoleDeptMapper.updateById(sysRoleDept);
        }
    }

    @Override
    public int updateRole(Long id, UpdateRoleReqVo reqVo) {
        if(sysRoleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleName, reqVo.getRoleName())
                .eq(SysRole::getCorporateId, Long.parseLong(request.getHeader("corporateId"))).eq(SysRole::getDeleted,1))>0){
            throw new BaseServiceException(ExceptionEnum.ROLE_NAME_EXISTS_ERROR);
        }else {
            SysRole sysRole = new SysRole();
            sysRole.setRoleId(id);
            sysRole.setRoleName(reqVo.getRoleName());
            sysRole.setUpdateBy(request.getHeader("userId"));
            sysRole.setUpdateTime(new Date());
            return sysRoleMapper.updateById(sysRole);
        }
    }

    @Override
    public int deleteUserRole(Long id, String roleType) {
        if (roleType.equals("1")) {
//            QueryWrapper queryWrapper= new QueryWrapper();
//            queryWrapper.eq("id",id);
//            SysUserRole su = sysUserRoleMapper.selectOne(queryWrapper);
//            if(su.getRoleId() == BaseConstant.ADMIN_ROLE_ID){
//                throw new BaseServiceException(ExceptionEnum.ADMIN_ROLE_DELETE_ERROR);
//            }
            SysUserRole sysUserRole = new SysUserRole();
            sysUserRole.setId(id);
            return sysUserRoleMapper.deleteById(sysUserRole);
        } else {
//            QueryWrapper queryWrapper= new QueryWrapper();
//            queryWrapper.eq("id",id);
//            SysRoleDept rd = sysRoleDeptMapper.selectOne(queryWrapper);
//            if(rd.getRoleId() == BaseConstant.ADMIN_ROLE_ID){
//                throw new BaseServiceException(ExceptionEnum.ADMIN_ROLE_DELETE_ERROR);
//            }
            SysRoleDept sysRoleDept = new SysRoleDept();
            sysRoleDept.setId(id);
            return sysRoleDeptMapper.deleteById(sysRoleDept);
        }
    }

    @Override
    public int addUserRole(AddUserRoleReqVo reqVo) {
        String userId = reqVo.getUserId();
        String deptId = reqVo.getDeptId();
        String roleType = reqVo.getRoleType();
        Long roleId = reqVo.getRoleId();
        if (roleType.equals("1")) {
            SysUserRole sysUserRole = new SysUserRole();
            if (StringUtils.isEmpty(userId) || StringUtils.isEmpty(roleId)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR);
            }
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("role_id", roleId);
            if (sysUserRoleMapper.selectOne(queryWrapper) != null) {
                throw new BaseServiceException(ExceptionEnum.USER_ROLE_UPDATE_ERROR);
            }
            sysUserRole.setRoleId(roleId);
            sysUserRole.setUserId(userId);
            sysUserRole.setCreateBy(request.getHeader("userId"));
            return sysUserRoleMapper.insert(sysUserRole);
        } else {
            if (StringUtils.isEmpty(deptId) || StringUtils.isEmpty(roleId)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR);
            }
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("dept_id", userId);
            queryWrapper.eq("role_id", roleId);
            if (sysRoleDeptMapper.selectOne(queryWrapper) != null) {
                throw new BaseServiceException(ExceptionEnum.DEPT_ROLE_UPDATE_ERROR);
            }
            SysRoleDept sysRoleDept = new SysRoleDept();
            sysRoleDept.setDeptId(deptId);
            sysRoleDept.setRoleId(roleId);
            sysRoleDept.setCreateBy(request.getHeader("userId"));
            return sysRoleDeptMapper.insert(sysRoleDept);
        }
    }

    @Override
    public List<SysRole> getUserRoles(String userId) {
        return sysRoleMapper.getUserRoles(userId);
    }

    @Override
    public List<SysRole> getDeptRoles(String deptId) {
        return sysRoleMapper.getDeptRoles(deptId);
    }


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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roldId) {
        SysRole sr = sysRoleMapper.queryById(roldId);
        if (!StringUtils.isEmpty(sr.getRoleKey()) && sr.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
            throw new BaseServiceException(ExceptionEnum.ADMIN_ROLE_UPDATE_ERROR);
        }
        SysRole sysRole = new SysRole();
        sysRole.setRoleId(roldId);

        try {
            sysRoleMapper.deleteUserRole(roldId);
            sysRoleMapper.deleteDeptRole(roldId);
            sysRoleMapper.deleteById(sysRole);
            sysRoleMenuDataScopeMapper.deleteByRoleId(roldId);
        } catch (Exception e) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}
