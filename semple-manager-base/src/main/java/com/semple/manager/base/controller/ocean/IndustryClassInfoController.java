package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.service.ocean.IndustryClassInfoService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.QueryIndustryClassRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * @ClassName PlatformInfoController
 * @Description 行业分类信息
 * @Author aofaming
 * @Date 2024/7/8 19:28
 * @Version 1.0
 */
@RestController
@RequestMapping("/industryClass")
@Slf4j
public class IndustryClassInfoController {

    @Autowired
    private IndustryClassInfoService industryClassInfoService;



    @PostMapping
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> add(@RequestHeader String userId, @Valid @RequestBody AddIndustryClassReqVo addReqVo){
        if (!industryClassInfoService.add(addReqVo,userId)){
            return Result.error();
        }
        return Result.success();
    }


    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Integer> delete(@RequestHeader String userId, @PathVariable Long id){
        return Result.success(industryClassInfoService.delete(userId, id));
    }


    @GetMapping("/find/page")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Page<QueryIndustryClassRespVo>> findPage(
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "industryClassName", required = false) String industryClassName,
            @RequestParam(value = "industryClassId", required = false)Long industryClassId,
            @RequestParam(value = "acctTypeRuleId", required = false) Long acctTypeRuleId){
        return Result.success(industryClassInfoService.findPage(pageIndex, pageSize, acctTypeRuleId, industryClassName, industryClassId));
    }

    @GetMapping("/find/all")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<QueryIndustryClassRespVo>> findAll(
            @RequestParam(value = "industryClassName", required = false) String industryClassName,
            @RequestParam(value = "industryClassId", required = false)Long industryClassId,
            @RequestParam(value = "acctTypeRuleId", required = false) Long acctTypeRuleId){
        return Result.success(industryClassInfoService.findAll(acctTypeRuleId, industryClassName, industryClassId));
    }

}
