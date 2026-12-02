package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.service.ocean.SysUserService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.QuerySysUserRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className SysUserController
 * @date 2024/7/12
 * @description TODO
 */
@RestController
@RequestMapping("sysUser")
public class SysUserController {
    @Autowired
    private SysUserService sysUserService;

    @PostMapping
    public Result<String> insert(@RequestBody Map<String, Object> body){
        if (!sysUserService.insertSysUser(body)){
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return Result.success("添加成功");
    }


    @PutMapping
    public Result<String> updateById(@RequestBody Map<String, Object> body){
        if(!sysUserService.updateSysUser(body)){
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    @GetMapping("/info")
    public Result<QuerySysUserRespVo> getSysUserDetail(@RequestHeader String userId){
        QuerySysUserRespVo querySysUserRespVo = sysUserService.findSysUserById(userId);
        if (querySysUserRespVo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        return Result.success(querySysUserRespVo);
    }

    @GetMapping
    public Result<Page<QuerySysUserRespVo>> getSysUserPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "userName", required = false) String userName
    ){
        return Result.success(sysUserService.findSysUserPage(corporateId, pageIndex, pageSize, userName));
    }

    @GetMapping("/find/select")
    public Result<List<Map<String, Object>>> findSelect(@RequestHeader Long corporateId, @RequestParam(required = false) String status) {
        return Result.success(sysUserService.findSelect(corporateId, status));
    }

}
