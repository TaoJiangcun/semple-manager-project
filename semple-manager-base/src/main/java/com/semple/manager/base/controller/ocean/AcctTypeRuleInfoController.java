package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.ocean.AcctTypeRuleInfo;
import com.semple.manager.base.service.ocean.AcctTypeRuleInfoService;
import com.semple.manager.base.vo.req.AcctTypeRuleCopyReqVo;
import com.semple.manager.base.vo.resp.AcctTypeRuleInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className AcctTypeRuleInfoController
 * @date 2024/7/25
 * @description 账户分类规则
 */

@RestController
@RequestMapping("/acctTypeRule")
public class AcctTypeRuleInfoController {

    @Autowired
    private AcctTypeRuleInfoService acctTypeRuleInfoService;

    @PostMapping
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> insert(@RequestHeader String userId, @RequestBody AcctTypeRuleInfo acctTypeRuleInfo){
        if (!acctTypeRuleInfoService.insert(acctTypeRuleInfo, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @PutMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> update(@RequestHeader String userId, @PathVariable Long id, @RequestBody AcctTypeRuleInfo acctTypeRuleInfo){
        if (!acctTypeRuleInfoService.updateById(id, acctTypeRuleInfo, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> delete(@RequestHeader String userId, @PathVariable Long id){
        if (!acctTypeRuleInfoService.deleteById(id, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @PutMapping("/open/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> open(@RequestHeader String userId, @PathVariable Long id,  @RequestBody AcctTypeRuleInfo acctTypeRuleInfo){
        if (!acctTypeRuleInfoService.openRuleById(id, acctTypeRuleInfo, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @PostMapping("/updateEffectiveStatusById")
    public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id){
        if (!acctTypeRuleInfoService.updateEffectiveStatusById(id)){
            return Result.error();
        }
        return Result.success();
    }

    @PutMapping("/close/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> close(@RequestHeader String userId, @PathVariable Long id){
        if (!acctTypeRuleInfoService.closeRuleById(id, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @PostMapping("/copyRule")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> copyRule(@RequestBody AcctTypeRuleCopyReqVo acctTypeRuleCopyReqVo,
                                   @RequestHeader Long corporateId,
                                   @RequestHeader String userId){
        acctTypeRuleCopyReqVo.setCorporateId(corporateId);
        if (!acctTypeRuleInfoService.copyRule(acctTypeRuleCopyReqVo, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @GetMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<AcctTypeRuleInfoRespVo> findById(@PathVariable Long id){
        return Result.success(acctTypeRuleInfoService.findById(id));
    }

    @GetMapping("/page/find")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Object> findPage(
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "acctTypeId", required = false) Long acctTypeId,
            @RequestParam(value = "effectiveStatusCode", required = false)String effectiveStatusCode){
        return Result.success(acctTypeRuleInfoService.finPage(pageIndex, pageSize, acctTypeId, effectiveStatusCode));
    }

    @GetMapping("/find/select")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<AcctTypeRuleInfoRespVo>> findSelect(
            @RequestParam(value = "acctTypeId", required = false) Long acctTypeId,
            @RequestParam(value = "effectiveStatusCode", required = false)String effectiveStatusCode
    ){
        return Result.success(acctTypeRuleInfoService.finSelect(acctTypeId, effectiveStatusCode));
    }
}
