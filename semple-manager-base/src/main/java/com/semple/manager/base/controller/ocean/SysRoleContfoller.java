package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.service.ocean.SysRoleService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.QueryAllRoleRespVo;
import com.semple.manager.base.vo.resp.QueryRoleListRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @ClassName SysRoleContfoller
 * @Description 角色管理
 * @Author aofaming
 * @Date 2024/7/10 16:39
 * @Version 1.0
 */
@RestController
@RequestMapping("/sys/role/")
public class SysRoleContfoller {


    @Autowired
    private SysRoleService sysRoleService;


    /***
     * 跟巨查询所有角色
     * @author aofaming
     * @date 2024/7/15 18:22
       * @param corporateId 
 * @param roleName 
       * @return Result<List<QueryAllRoleRespVo>> 
     */
    @GetMapping("queryAll")
    @PreAuthorize(prems="sys:role:queryAll")
    public Result<List<QueryAllRoleRespVo>> queryAll(@RequestParam("roleName") String roleName) {
        return Result.success(sysRoleService.queryAll(roleName));
    }



    /***
     * 查询所有角色
     * @author aofaming
     * @date 2024/7/15 18:22
     * @param corporateId
     * @param roleName
     * @return Result<List<QueryAllRoleRespVo>>
     */
    @GetMapping("queryList")
    @SelectionScope(prems = "sys:role:queryAll")
    public Result<List<QueryAllRoleRespVo>> queryList() {
        return Result.success(sysRoleService.queryAll(null));
    }


    /***
     * 添加角色
     * @author aofaming
     * @date 2024/7/15 18:22
       * @param reqVo 
       * @return Result 
     */
    @PostMapping("add")
    @PreAuthorize(prems="sys:role:add")
    public Result addRole(@RequestBody @Valid AddSysRoleReqVo reqVo) {
        sysRoleService.addRole(reqVo);
        return Result.success();
    }

    /***
     * 删除角色
     * @author aofaming
     * @date 2024/7/18 17:33
       * @param roleId 
       * @return Result 
     */
    @DeleteMapping("delete/{roleId}")
    @PreAuthorize(prems="sys:role:delete")
    public Result deleteRole(@PathVariable("roleId") Long roleId) {
        sysRoleService.deleteRole(roleId);
        return Result.success();
    }


    /***
     * 查询用户角色列表
     * @author aofaming
     * @date 2024/7/15 18:22
       * @param reqVo 
       * @return Result<Page<QueryRoleListRespVo>> 
     */
    @PostMapping("queryRoleList")
    @PreAuthorize(prems="sys:role:queryRoleList")
    public Result<Page<QueryRoleListRespVo>> queryRoleList(@RequestBody QueryRoleListReqVo reqVo){
        return Result.success(sysRoleService.queryRoleList(reqVo));
    }


    /***
     * 更新用户/部门 角色
     * @author aofaming
     * @date 2024/7/15 19:00
       * @param reqVo 
       * @return Result 
     */
    @PutMapping("updateUserRole/{id}")
    @PreAuthorize(prems="sys:role:updateUserRole")
    public Result updateUserRole(@PathVariable("id") Long id,@RequestBody UpdateUserRoleReqVo reqVo){
        return Result.success(sysRoleService.updateUserRole(id,reqVo));
    }


    /***
     * 更新角色
     * @author aofaming
     * @date 2025/12/18 19:05
       * @param reqVo
       * @return Result
     */
    @PutMapping("updatRole/{id}")
    @PreAuthorize(prems="sys:role:updateRole")
    public Result updateRole(@PathVariable("id") Long id,@RequestBody UpdateRoleReqVo reqVo){
        return Result.success(sysRoleService.updateRole(id,reqVo));
    }

    /***
     * 删除用户/部门 角色
     * @author aofaming
     * @date 2024/7/15 19:20
       * @param reqVo 
       * @return Result 
     */
    @GetMapping("deleteUserRole")
    @PreAuthorize(prems="sys:role:deleteUserRole")
    public Result deleteUserRole(@RequestParam("id") Long id,@RequestParam("roleType") String roleType){
        return Result.success(sysRoleService.deleteUserRole(id,roleType));
    }


    /***
     * 添加用户/部门 角色
     * @author aofaming
     * @date 2024/7/15 19:15
       * @param reqVo 
       * @return Result 
     */
    @PostMapping("addUserRole")
    @PreAuthorize(prems="sys:role:addUserRole")
    public Result addUserRole(@RequestBody AddUserRoleReqVo reqVo){
        return Result.success(sysRoleService.addUserRole(reqVo));
    }


}
