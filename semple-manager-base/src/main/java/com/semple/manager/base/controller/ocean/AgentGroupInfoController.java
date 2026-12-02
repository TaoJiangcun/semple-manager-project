package com.semple.manager.base.controller.ocean;


import com.semple.manager.base.service.ocean.AgentGroupInfoService;
import com.semple.manager.base.vo.req.AddAgentGroupInfoReqVo;
import com.semple.manager.base.vo.req.AddCustomerGroupInfoReqVo;
import com.semple.manager.base.vo.resp.AgentGroupInfoRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/agent/group")
public class AgentGroupInfoController {


    @Resource
    private AgentGroupInfoService agentGroupInfoService;


    @PostMapping(value = "/insert")
    public Result<String> add(@Valid @RequestBody AddAgentGroupInfoReqVo addAgentGroupInfoReqVo){
        return agentGroupInfoService.insert(addAgentGroupInfoReqVo) ? Result.success() : Result.error();
    }


    /***
     * 通过代理商id获取群
     * @param agentId
     * @param messagePlatformCode
     * @return
     */
    @GetMapping(value = "/getByAgentId")
    public Result<AgentGroupInfoRespVo> getByAgentId(@RequestParam("agentId") Long agentId,
                                                     @RequestParam("messagePlatformCode") String messagePlatformCode){
        return Result.success(agentGroupInfoService.getByAgentId(agentId,messagePlatformCode));
    }


    /***
     * 判断群id是否是二代代理商绑定群聊
     * @param groupId
     * @return
     */
    @GetMapping("/selectCountByGroupId")
    public Result<Integer> selectCountByGroupId(@RequestParam("groupId") String groupId){
        return Result.success(agentGroupInfoService.selectCountByGroupId(groupId));
    }
}
