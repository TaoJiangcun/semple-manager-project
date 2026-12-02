package com.semple.manager.base.aop;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.service.ocean.SysDeptService;
import com.semple.manager.base.service.ocean.SysMenuService;
import com.semple.manager.base.service.ocean.SysRoleService;
import com.semple.manager.base.service.ocean.SysUserService;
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
 * @ClassName SelectionScopeAspect
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/9 15:20
 * @Version 1.0
 */
@Aspect
@Order(1)
@Slf4j
@Component
public class SelectionScopeAspect {

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private SysDeptService sysDeptService;

    @Autowired
    private SysUserService sysUserService;


    public static final TransmittableThreadLocal<Map<String,Object>> DATA_AUTH_THREAD_LOCAL = new TransmittableThreadLocal();


    @Pointcut(value = "@annotation(com.semple.manager.base.annotation.SelectionScope)")
    public void pointCut() {
    }


    @Before("pointCut()&&@annotation(auth)")
    public void before(JoinPoint point, SelectionScope auth) {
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
        if (!isAdmin) {
            List<SysMenu> menus = sysMenuService.getUserDataScopeMenusFunction(null, userId, deptId);
            Map<String,Long> permissionMap = new HashMap<>();
            for (SysMenu m : menus) {
                permissionMap.put(m.getPerms(),m.getMenuId());
            }
            Long menuId = null;
            Integer datascope = null;
            if (!permissionMap.containsKey(auth.prems())) {
                datascope = 0;
            }else{
                menuId = permissionMap.get(auth.prems());
                datascope = sysMenuService.queryUserMaxDataScope(userId,menuId,deptId);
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
