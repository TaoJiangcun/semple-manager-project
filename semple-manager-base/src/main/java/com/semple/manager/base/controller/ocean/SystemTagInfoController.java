package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.SystemTagInfoService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.QuerySystemTagRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @ClassName PlatformInfoController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 19:28
 * @Version 1.0
 */
@RestController
@RequestMapping("/systemTag")
@Slf4j
public class SystemTagInfoController {

    @Autowired
    private SystemTagInfoService systemTagInfoService;



    @PostMapping
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> add(@RequestHeader String userId,@RequestBody AddSystemTagInfoReqVo systemTagInfo){
        if (!systemTagInfoService.add(systemTagInfo, userId)){
            return Result.error("创建失败，请稍后再试");
        }
        return Result.success();
    }


    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> delete(@PathVariable Long id){
        if (!systemTagInfoService.delete(id)){
            return Result.error("删除失败，请稍后再试");
        }
        return Result.success();
    }


    @GetMapping("/find/page")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Page<QuerySystemTagRespVo>> findPage(
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "systemTagName", required = false) String systemTagName
    ) {
        return Result.success(systemTagInfoService.findPage(pageIndex, pageSize, agentId, systemTagName));
    }

    @GetMapping("/find/all")
    public Result<List<QuerySystemTagRespVo>> findAll(
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "systemTagName", required = false) String systemTagName
    ) {
        return Result.success(systemTagInfoService.findAll(agentId, systemTagName));
    }


}
