package com.semple.manager.feign.base.hystrix;


import com.semple.manager.base.vo.req.AddAgentGroupInfoReqVo;
import com.semple.manager.base.vo.resp.AgentGroupInfoRespVo;
import com.semple.manager.feign.base.AgentGroupInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

@Component
public class AgentGroupInfoHystrix implements AgentGroupInfoFeginService {


    @Override
    public Result<String> insert(AddAgentGroupInfoReqVo addAgentGroupInfoReqVo) {
        return Result.error();
    }

    @Override
    public Result<AgentGroupInfoRespVo> getByAgentId(Long agentId, String messagePlatformCode) {
        return Result.error();
    }

    @Override
    public Result<Integer> selectCountByGroupId(String groupId) {
        return Result.error();
    }
}
