package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.service.ocean.DistributionModeService;
import com.semple.manager.base.vo.req.AddDistributionModeReqVo;
import com.semple.manager.base.vo.resp.QueryDistributionModeRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className DistributionModeController
 * @date 2024/7/24
 * @description 投放形式
 */

@RestController
@RequestMapping("/distributionMode")
public class DistributionModeController {

    @Resource
    private DistributionModeService distributionModeService;

    @PostMapping
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> insert(@RequestHeader("userId")String userId,
                                 @Valid @RequestBody AddDistributionModeReqVo distributionMode){
        if (!distributionModeService.insert(distributionMode, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> delete(@RequestHeader("userId")String userId,
                                 @PathVariable("id") Long id){
        if (!distributionModeService.deleteById(id, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Page<QueryDistributionModeRespVo>> findPage(
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "acctTypeId",required = false) Long acctTypeId,
            @RequestParam(value = "distributionModeName", required = false) String distributionModeName
    ){
        return Result.success(distributionModeService.findPage(pageIndex, pageSize, acctTypeId, distributionModeName));
    }

    @GetMapping("/find/select")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<QueryDistributionModeRespVo>> findSelect(
            @RequestParam(value = "acctTypeId", required = false) Long acctTypeId,
            @RequestParam(value = "distributionModeName", required = false) String distributionModeName
    ){
        return Result.success(distributionModeService.findSelect(acctTypeId, distributionModeName));
    }
}
