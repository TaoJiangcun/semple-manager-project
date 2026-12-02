package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.xhs.XhsAppConfigInfo;
import com.semple.manager.base.service.ocean.AgentConfigInfoService;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import com.semple.manager.base.vo.resp.xhs.XbotInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsPersonalityConfigRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className AgentConfigInfoController
 * @date 2024/7/29
 * @description 代理商配置信息controller
 */
@RestController
@RequestMapping("/agentConfigInfo")
public class AgentConfigInfoController {
    @Autowired
    private AgentConfigInfoService agentConfigInfoService;
    @GetMapping("/find/page")
    @PreAuthorize(prems = "agentInfo:find:page")
    public Result<Page<AgentConfigInfoRespVo>> findList(
            @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "agentId")Long agentId) {
        return Result.success(agentConfigInfoService.findPage(pageIndex, pageSize, agentId));
    }

    @GetMapping("/find/internal/list")
    public Result<List<AgentConfigInfoRespVo>> findInternalList(
            @RequestParam("agentId")Long agentId,
            @RequestParam("configTypeCode") String configTypeCode
    ) {
        return Result.success(agentConfigInfoService.findList(agentId, configTypeCode));
    }

    @GetMapping("/findBy/list")
    @PreAuthorize(prems = "oneStopAuth:findPage")
    public Result<List<AgentConfigInfoRespVo>> findList(
            @RequestParam("agentId")Long agentId,
            @RequestParam("configTypeCode") String configTypeCode
    ) {
        return Result.success(agentConfigInfoService.findList(agentId, configTypeCode));
    }

    @GetMapping("/getWechatRobotConfigInfo")
    public Result<List<AgentConfigInfoRespVo>> getWechatRobotConfigInfo(
            @RequestParam("ip") String ip,
            @RequestParam("clientId") Integer clientId) {
        return Result.success(agentConfigInfoService.getWechatRobotConfigInfo(ip, clientId));
    }

    @GetMapping("/getRobotConfig")
    public Result<List<XbotInfoRespVo>> getRobotConfig(
            @RequestParam("ip") String ip,
            @RequestParam("clientId") Integer clientId) {
        return Result.success(agentConfigInfoService.getRobotConfig(ip, clientId));
    }

    /**
     * 获取小红书个性化配置
     */
    @GetMapping("/getXhsPersonalityConfig")
    public Result<XhsPersonalityConfigRespVo> getXhsPersonalityConfig(Long agentId) {
        return Result.success(agentConfigInfoService.getXhsPersonalityConfig(agentId));
    }

    /**
     * 小红书app信息（用来判断appId和secret是否填写）
     * @param agentId
     * @param configTypeCode
     * @return
     */
    @GetMapping("/queryXhsAppConfig")
    public Result<XhsAppConfigInfo> queryXhsAppConfig(Long agentId, @RequestParam(required = false) String configTypeCode) {
        return Result.success(agentConfigInfoService.queryXhsAppConfig(agentId, configTypeCode));
    }


    /***
     * 获取公司的代理商配置
     * @param corporateIds
     * @return
     */
    @PostMapping("/getAgentConfigByCorporateId")
    public Result<List<GetCorporateAgentConfigRespVo>> getAgentConfigByCorporateId(@RequestBody List<Long> corporateIds){
        return Result.success(agentConfigInfoService.getAgentConfigByCorporateId(corporateIds));
    }

    @GetMapping("/getAgentConfigByAgentId")
    public Result<List<GetCorporateAgentConfigRespVo>> getAgentConfigByAgentId(@RequestParam("agentId") Long agentId,@RequestParam("acctTypeClassName") String acctTypeClassName){
        return Result.success(agentConfigInfoService.getAgentConfigByAgentId(agentId,acctTypeClassName));
    }
}
