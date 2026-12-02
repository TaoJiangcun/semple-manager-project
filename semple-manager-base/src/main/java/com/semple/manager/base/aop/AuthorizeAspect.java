package com.semple.manager.base.aop;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.SysMenuMapper;
import com.semple.manager.base.service.ocean.SysDeptService;
import com.semple.manager.base.service.ocean.SysMenuService;
import com.semple.manager.base.service.ocean.SysRoleService;
import com.semple.manager.base.service.ocean.SysUserService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.utils.util.JsonUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName AuthorizeAspect
 * @Description 权限切面类
 * @Author aofaming
 * @Date 2024/7/18 18:27
 * @Version 1.0
 */
@Aspect
@Order(2)
@Slf4j
@Component
public class AuthorizeAspect {


    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private SysDeptService sysDeptService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysMenuMapper sysMenuMapper;


    public static final TransmittableThreadLocal<Map<String,Object>> DATA_AUTH_THREAD_LOCAL = new TransmittableThreadLocal();


    @Pointcut(value = "@annotation(com.semple.manager.base.annotation.PreAuthorize)")
    public void pointCut() {
    }


    @Before("pointCut()&&@annotation(auth)")
    public void before(JoinPoint point, PreAuthorize auth) {
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        // 从请求头中获取账号id
        String userId = request.getHeader("userId");
        SysUser sysUser = sysUserService.queryById(userId);
        String deptId =null;
        if(sysUser!=null) {
            deptId =sysUser.getDeptId();
        }
        //判断是否是管理员
        boolean isAdmin = sysRoleService.isAdmin(userId, deptId);
        Map<String,Object> menuMap = new HashMap<>();
        menuMap.put("isAdmin",isAdmin);
        log.info("是否是超级管理员：{}，userId:{},deptId:{}", isAdmin,userId,deptId);
        if (!isAdmin) {
            List<SysMenu> menus = sysMenuService.getUserMenusFunction(null, userId, deptId);
            log.info("用户权限菜单：{}", JsonUtils.toJson(menus));

            Map<String,Long> permissionMap = new HashMap<>();
            for (SysMenu m : menus) {
                permissionMap.put(m.getPerms(),m.getMenuId());
            }
            Long menuId = null;
            log.info("用户拥有权限：{}", JsonUtils.toJson(permissionMap));
            log.info("菜单权限：{}", auth.prems());
            log.info("用户权限包含权限：{}", permissionMap.containsKey(auth.prems()));
            if (!permissionMap.containsKey(auth.prems())) {
                throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
            }else{
                menuId = permissionMap.get(auth.prems());
            }

            SysMenu sysMenu = sysMenuMapper.selectById(menuId);
            Integer datascope = sysMenuService.queryUserMaxDataScope(userId, menuId, deptId);
            if (datascope == null && (sysMenu.getMenuName().indexOf("导出") != -1 && sysMenu.getPathKey().toLowerCase().indexOf("export") != -1)) {
                //导出是没有数据权限的，但是查询又需要数据权限
                //如果数据权限未配置，并且是导出菜单，默认就是导出功能，此时的数据权限取父级数据权限
                datascope = sysMenuService.queryUserMaxDataScope(userId, sysMenu.getParentId(), deptId);
            }
            if (datascope == null) {
                datascope = 0;
            }
            List<String> userIdList =  getSubordinate(userId,deptId);
            menuMap.put("useId",userId);
            menuMap.put("dataScope",datascope);
            menuMap.put("deptId",deptId);
            menuMap.put("userIdList",userIdList);
        }
        DATA_AUTH_THREAD_LOCAL.set(menuMap);
    }


    @After("pointCut()&&@annotation(auth)")
    public void doAfter(PreAuthorize auth) throws Throwable {
        //清空数据权限拼接SQL
        DATA_AUTH_THREAD_LOCAL.remove();
    }


    public List<String>  getSubordinate(String userId,String deptId) {
        if(StringUtils.isEmpty(deptId)){
            List<String> userIdList = new ArrayList<>();
            List<SysUser> userList = sysUserService.queryByDeptId(deptId);
            for (SysUser user : userList) {
                userIdList.add(user.getId());
            }
            return userIdList;
        }else{
            List<SysDept> deptList = sysDeptService.getNextlevelDept(deptId);

            List<String> deptIdList = new ArrayList();
            for(SysDept dep: deptList){
                deptIdList.add(dep.getId());
            }
            return sysUserService.queryByDeptIds(deptIdList);
        }
    }

}