package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.service.ocean.SysDeptService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.QuerySysDeptRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className SysDeptController
 * @date 2024/7/12
 * @description TODO
 */
@RestController
@RequestMapping("sysDept")
public class SysDeptController {

    @Autowired
    private SysDeptService sysDeptService;

    @PostMapping
    public Result<String> insert(@RequestBody Map<String,Object> body){
        if (!sysDeptService.insertSysDept(body)){
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return Result.success("添加成功");
    }

    @PutMapping
    public Result<String> update(@RequestBody Map<String, Object> body){
        if (!sysDeptService.updateSysDept(body)){
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("添加成功");
    }

    @GetMapping
    public Result<Page<QuerySysDeptRespVo>> getSysDeptPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10")Integer pageSize,
            @RequestParam(value = "deptName", required = false) String deptName
            ){
        return Result.success(sysDeptService.findSysDeptPage(corporateId, pageIndex, pageSize, deptName));
    }
}
