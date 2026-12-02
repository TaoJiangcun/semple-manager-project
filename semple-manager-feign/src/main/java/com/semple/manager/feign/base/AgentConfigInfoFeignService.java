package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import com.semple.manager.base.vo.resp.xhs.XbotInfoRespVo;
import com.semple.manager.feign.base.hystrix.AgentConfigInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @ClassName AgentConfigInfoFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/14 14:05
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "agentConfigInfoFeignService", fallback = AgentConfigInfoHystrix.class,path = "/api")
public interface AgentConfigInfoFeignService {


    @GetMapping("/base/agentConfigInfo/find/internal/list")
    Result<List<AgentConfigInfoRespVo>> findPage(@RequestParam("agentId")Long agentId, @RequestParam("configTypeCode") String configTypeCode);


    @GetMapping("/base/agentConfigInfo/getWechatRobotConfigInfo")
    Result<List<AgentConfigInfoRespVo>> getWechatRobotConfigInfo(@RequestParam("ip") String ip, @RequestParam("clientId") Integer clientId);


    @GetMapping("/base/agentConfigInfo/getRobotConfig")
    Result<List<XbotInfoRespVo>> getRobotConfig(@RequestParam("ip") String ip, @RequestParam("clientId") Integer clientId);



    @PostMapping("/base/agentConfigInfo/getAgentConfigByCorporateId")
    Result<List<GetCorporateAgentConfigRespVo>> getAgentConfigByCorporateId(@RequestBody List<Long> corporateIds);


    @GetMapping("/base/agentConfigInfo/getAgentConfigByAgentId")
    Result<List<GetCorporateAgentConfigRespVo>> getAgentConfigByAgentId(@RequestParam("agentId") Long agentId,@RequestParam("acctTypeClassName") String acctTypeClassName);
}
