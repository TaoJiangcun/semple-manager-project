package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.QueryAgentInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @ClassName AgentInfoController
 * @Description 代理商信息
 * @Author aofaming
 * @Date 2024/7/8 19:28
 * @Version 1.0
 */
@RestController
@RequestMapping("/agentInfo")
@Slf4j
public class AgentInfoController {

    @Autowired
    private AgentInfoService agentInfoService;

    @Autowired
    private RedisUtils redisUtils;


    @PostMapping
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> add(
            @RequestHeader String userId,
            @RequestHeader Long corporateId,
            @RequestBody AddAgentInfoReqVo addReqVo){
        if (!agentInfoService.add(addReqVo, corporateId, userId)){
            return Result.error();
        }

        redisUtils.delete(String.format(RedisKeyConstant.CORPORATE_AGENTS_KEY, corporateId));

        return Result.success();
    }

    @GetMapping("/{id}")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<QueryAgentInfoRespVo> getById(@PathVariable Long id){
        return Result.success(agentInfoService.findById(id));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Page<QueryAgentInfoRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "agentName", required = false) String agentName,
            @RequestParam(value = "platformId", required = false)String platformId,
            @RequestParam(value = "agentId", required = false) Long agentId
    ){
        return Result.success(agentInfoService.findPage(corporateId,pageIndex, pageSize, platformId, agentName, agentId));
    }


    @GetMapping("/find/all")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<QueryAgentInfoRespVo>> findAll(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentName", required = false) String agentName,
            @RequestParam(value = "platformId", required = false)String platformId,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "agentType", required = false) Integer agentType
    ){
        return Result.success(agentInfoService.findList(corporateId,platformId, agentName,agentId, agentType));
    }

    @GetMapping("/listAll")
    @SelectionScope(prems = "agentInfo:find:page")
    public Result<List<QueryAgentInfoRespVo>> listAll(
            @RequestParam(value = "agentName", required = false) String agentName,
            @RequestParam(value = "platformId", required = false) String platformId,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "agentType", required = false) Integer agentType
    ) {
        return Result.success(agentInfoService.findList(null, platformId, agentName, agentId, agentType));
    }


    @PutMapping("{id}")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<String> update(
            @RequestHeader String userId,
            @RequestHeader Long corporateId,
            @PathVariable Long id,
            @RequestBody AddAgentInfoReqVo reqVo){
        if (!agentInfoService.updateById(id, reqVo, corporateId, userId)){
            return Result.error();
        }

        redisUtils.delete(String.format(RedisKeyConstant.CORPORATE_AGENTS_KEY, corporateId));

        return Result.success();
    }


    @GetMapping("/getEarliestAgentId")
    public Result<Long>  getEarliestAgentId(
            @RequestHeader Long corporateId
    ){
        return Result.success(agentInfoService.getEarliestAgentId(corporateId));
    }

    /**
     * @Param platformId
     * @Param agentType
     * @Return com.semple.manager.utils.util.Result<java.util.List<com.semple.manager.base.bean.ocean.AgentInfo>>
     * @Author feilong
     * @Date 2026/4/10 16:43
     * @Description 获取平台下的代理商列表, 内部刷新token任务调用
     */
    @GetMapping("/queryByPlatformIdAndAgentType")
    public Result<List<Long>> queryByPlatformIdAndAgentType(@RequestParam("platformId") String platformId, @RequestParam("agentType") Integer agentType){
        return Result.success(agentInfoService.queryByPlatformIdAndAgentType(platformId, agentType));
    }
}
