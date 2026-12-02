package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.ocean.AcctTypeInfo;
import com.semple.manager.base.service.ocean.AcctTypeInfoService;
import com.semple.manager.base.vo.req.AddAcctTypeFixedAcctReqVo;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoPageRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @ClassName PlatformInfoController
 * @Description 账户分类信息控制器
 * @Author aofaming
 * @Date 2024/7/8 19:28
 * @Version 1.0
 */
@RestController
@RequestMapping("/acctType")
@Slf4j
public class AcctTypeInfoController {

    @Autowired
    private AcctTypeInfoService acctTypeInfoService;



    @PostMapping
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> add(@RequestHeader String userId, @RequestHeader Long corporateId, @Valid @RequestBody List<AcctTypeInfo> acctTypeInfo) {
        if (!acctTypeInfoService.add(acctTypeInfo, userId, corporateId)) {
            return Result.error("添加失败，请稍后再试");
        }
        return Result.success();
    }

    @PostMapping("/fixedAcctEdit")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> addOrUpdate(@RequestHeader String userId,@Valid @RequestBody AddAcctTypeFixedAcctReqVo addReqVo){
        if (!acctTypeInfoService.addOrUpdate(addReqVo, userId)){
            return Result.error("添加失败，请稍后再试");
        }
        return Result.success();
    }


    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Integer> delete(@RequestHeader String userId, @PathVariable("id") Long id){
        return Result.success(acctTypeInfoService.delete(id, userId));
    }


    @GetMapping("find/page")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Page<QueryAcctTypeInfoPageRespVo>> findPage(
            @RequestParam(value = "pageIndex", required = false) Integer pageIndex,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "acctTypeName", required = false) String acctTypeName
    ){
        return Result.success(acctTypeInfoService.findPage(pageIndex, pageSize, agentId, acctTypeName));
    }

    @GetMapping("/find/acctTypeRuleIdIsNull")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<List<QueryAcctTypeInfoRespVo>> findAcctTypeRuleIdIsNull(@RequestParam(value = "agentId", required = false)Long agentId,
                                                                          @Valid @NotNull(message = "flag不能为空") @RequestParam(value = "flag", required = false) Integer flag){
        return Result.success(acctTypeInfoService.findAcctTypeRuleIdIsNull(agentId, flag));
    }

    @GetMapping("/find/all")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<QueryAcctTypeInfoRespVo>> findAll(
            @RequestHeader("corporateId") Long corporateId,
            @RequestParam(value = "agentId", required = false)Long agentId,
            @RequestParam(value = "acctTypeName", required = false)String acctTypeName
    ){
        return Result.success(acctTypeInfoService.findAll(corporateId,agentId, acctTypeName));
    }

    @GetMapping("/listAll")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<QueryAcctTypeInfoRespVo>> listAll(
            @RequestParam(value = "agentId", required = false)Long agentId, @RequestParam(value = "acctTypeName", required = false)String acctTypeName
    ) {
        return Result.success(acctTypeInfoService.findAll(null, agentId, acctTypeName));
    }

    @PostMapping("/queryByIds")
    public Result<List<AcctTypeInfoRespVo>> queryByIds(@RequestBody List<Long> ids){
        return Result.success(acctTypeInfoService.queryByIds(ids));
    }
}
