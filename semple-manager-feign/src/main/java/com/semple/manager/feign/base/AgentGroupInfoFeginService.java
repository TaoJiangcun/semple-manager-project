package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.AddAgentGroupInfoReqVo;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.AgentGroupInfoRespVo;
import com.semple.manager.feign.base.hystrix.AgentGroupInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "agentGroupInfoFeginService", fallback = AgentGroupInfoHystrix.class,path = "/api")
public interface AgentGroupInfoFeginService {


    @PostMapping("/base/agent/group/insert")
    Result<String> insert(@RequestBody AddAgentGroupInfoReqVo addAgentGroupInfoReqVo);



    @GetMapping("/base/agent/group/getByAgentId")
    Result<AgentGroupInfoRespVo> getByAgentId(@RequestParam("agentId") Long agentId,
                                              @RequestParam("messagePlatformCode") String messagePlatformCode);



    @GetMapping("/base/agent/group/selectCountByGroupId")
    Result<Integer> selectCountByGroupId(@RequestParam("groupId") String groupId);
}
