package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.SysMenuService;
import com.semple.manager.base.vo.req.AddMenuReqVo;
import com.semple.manager.base.vo.req.AddRoleMenuDataSReqVo;
import com.semple.manager.base.vo.req.AddRoleMenuReqVo;
import com.semple.manager.base.vo.req.MenuPermissionSubmitReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @ClassName SysMenuController
 * @Description 菜单管理
 * @Author aofaming
 * @Date 2024/7/15 9:51
 * @Version 1.0
 */
@RestController
@RequestMapping("/sys/menu/")
public class SysMenuController {


    @Autowired
    private SysMenuService sysMenuService;


    /**
     * 获取所有菜单
     *
     * @return Result<GetRoleMenusRespVo>
     * @author aofaming
     * @date 2024/7/15 10:10
     */
    @GetMapping("getMenus")
    public Result<List<GetMenusRespVo>> getMenus(@RequestParam("rootId") Long rootId) {
        // todo
        return Result.success(sysMenuService.getMenus(rootId));
    }


    /***
     * 获取数据权限权限所有菜单
     * @author aofaming
     * @date 2024/9/5 14:26
       
       * @return Result<List<GetMenusRespVo>> 
     */
    @GetMapping("getDataScopeMenus")
    public Result<List<GetMenusRespVo>> getDataScopeMenus(@RequestParam("rootId") Long rootId) {
        // todo
        return Result.success(sysMenuService.getDataScopeMenus(rootId));
    }

    /***
     * 查询角色菜单功能权限
     * @author aofaming
     * @date 2024/7/15 10:11
     * @param roleId
     * @return Result<GetRoleMenusRespVo>
     */
    @GetMapping("getRoleMenus/{roleId}")
    public Result<GetRoleMenusRespVo> getRoleMenus(@PathVariable("roleId") Long roleId,@RequestParam("rootId") Long rootId) {
        // todo
        return Result.success(sysMenuService.getRoleMenu(roleId, rootId));
    }


    /**
     * 查询角色菜单数据权限
     * @param roleId
     * @param rootId
     * @return
     */
    @GetMapping("getRoleDataScopeMenus/{roleId}")
    public Result<GetRoleDataScopeMenuRespVo> getRoleDataScopeMenus(@PathVariable("roleId") Long roleId,@RequestParam("rootId") Long rootId) {
        // todo
        return Result.success(sysMenuService.getRoleDataScopeMenus(roleId,rootId));
    }


    /***
     * 添加角色菜单权限
     * @author aofaming
     * @date 2024/7/15 13:32
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("addRoleMenu")
    public Result<Integer> addRoleMenu(@RequestBody @Valid AddRoleMenuReqVo reqVo) {
        // TODO
        return Result.success(sysMenuService.addRoleMenu(reqVo));
    }


    /***
     * 添加角色数据权限
     * @author aofaming
     * @date 2024/9/5 15:24
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("addRoleMenuDataScope")
    public Result<Integer> addRoleMenuDataScope(@RequestBody @Valid AddRoleMenuDataSReqVo reqVo) {
        // TODO
        return Result.success(sysMenuService.addRoleMenuDataScope(reqVo));
    }

    /**
     * 角色菜单权限（新）
     * @param roleId
     * @param rootId
     * @return
     */
    @GetMapping("/menuPermissionList/{roleId}")
    public Result<List<MenuPermissionRespVo>> menuPermissionList(@PathVariable("roleId") Long roleId, @RequestParam("rootId") Long rootId) {
        return Result.success(sysMenuService.menuPermissionList(roleId, rootId));
    }


    /**
     * 修改角色菜单权限（新）
     * @param reqVo
     * @return
     */
    @PostMapping("/submitMenuPermission")
    public Result<Boolean> submitMenuPermission(@Valid @RequestBody MenuPermissionSubmitReqVo reqVo, @RequestHeader String userId) {
        reqVo.setUserId(userId);
        return Result.success(sysMenuService.submitMenuPermission(reqVo));
    }


    /****
     * 获取树形菜单
     * @author aofaming
     * @date 2024/7/16 10:47

     * @return Result<List < GetMenuTreeRespVo>>
     */
    @GetMapping("getMenuTree")
    public Result<List<GetMenuTreeRespVo>> getMenuTree() {
        return Result.success(sysMenuService.getMenuTrees());
    }


    /***
     * 添加菜单
     * @author aofaming
     * @date 2024/7/16 11:50
     * @param reqVo
     * @return Result
     */
    @PostMapping("addMenu")
    public Result addMenus(@RequestBody AddMenuReqVo reqVo) {
        sysMenuService.addMenu(reqVo);
        return Result.success(null);
    }


    /***
     * 删除菜单
     * @author aofaming
     * @date 2024/7/16 15:14
       * @param menuId 
       * @return Result<Integer> 
     */
    @DeleteMapping("deleteMenu/{menuId}")
    public Result<Integer> deleteMenu(@PathVariable("menuId") Long menuId) {
        return Result.success(sysMenuService.deleteMenu(menuId));
    }

    /***
     * 获取用户菜单目录
     * @author aofaming
     * @date 2024/7/18 17:01
       
       * @return Result<List<UserMenuRespVo>> 
     */
    @GetMapping("getUserMenu")
    public Result<List<UserMenuRespVo>> getUserMenu(){
        return Result.success(sysMenuService.getUserMenu());
    }


    /***
     * 获取用户菜单目录下功能
     * @author aofaming
     * @date 2024/7/18 17:39
       * @param menuId
       * @return Result<List<UserMenuRespVo>>
     */
    @GetMapping("getMenuFuntion")
    public Result<List<String>> getMenuFuntion(){
        return Result.success(sysMenuService.getMenuFuntion());
    }



}
