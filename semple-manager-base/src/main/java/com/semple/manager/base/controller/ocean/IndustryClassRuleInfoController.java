package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.service.ocean.IndustryClassRuleInfoService;
import com.semple.manager.base.vo.req.AddIndustryClassRuleInfo;
import com.semple.manager.base.vo.resp.QueryIndustryClassRuleInfoListRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className IndustryClassRuleInfoController
 * @date 2024/7/30
 * @description 行业分类规则
 */

@RestController
@RequestMapping("/industryClassRule")
public class IndustryClassRuleInfoController {
    @Autowired
    private IndustryClassRuleInfoService industryClassRuleInfoService;

    @PutMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> update(@PathVariable Long id,
                         @Valid @RequestBody List<AddIndustryClassRuleInfo> industryClassRuleInfo,
                         @RequestHeader String userId) {
        if (!industryClassRuleInfoService.update(id, industryClassRuleInfo, userId, 1)){
            return Result.error();
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> delete(
            @PathVariable Long id,
            @RequestBody List<AddIndustryClassRuleInfo> industryClassRuleInfo,
            @RequestHeader String userId) {
        if (!industryClassRuleInfoService.update(id,  industryClassRuleInfo, userId, 2)){
            return Result.error();
        }
        return Result.success();
    }
    @GetMapping("/find/page")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Page<QueryIndustryClassRuleInfoListRespVo>> findPage(
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "industryClassId", required = false) Long industryClassId) {
        return Result.success(industryClassRuleInfoService.findPage(pageIndex, pageSize, industryClassId));
    }

    @GetMapping("/find/list")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<QueryIndustryClassRuleInfoListRespVo>> findList(
            @RequestParam(value = "acctTypeId", required = false) Long acctTypeId,
            @RequestParam(value = "firstIndustryId", required = false) Long firstIndustryId,
            @RequestParam(value = "secondIndustryId", required = false) Long secondIndustryId,
            @RequestParam(value = "distributionModeId", required = false)Long distributionModeId) {
        return Result.success(industryClassRuleInfoService.findList(acctTypeId, firstIndustryId, secondIndustryId, distributionModeId));
    }
}
