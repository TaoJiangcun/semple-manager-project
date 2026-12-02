package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import com.semple.manager.base.vo.resp.xhs.XbotInfoRespVo;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName AgentConfigInfoHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/14 14:06
 * @Version 1.0
 */
@Component
public class AgentConfigInfoHystrix implements AgentConfigInfoFeignService {

    @Override
    public Result<List<AgentConfigInfoRespVo>> findPage(Long agentId, String configTypeCode) {
        return Result.error();
    }

    @Override
    public Result<List<AgentConfigInfoRespVo>> getWechatRobotConfigInfo(String ip, Integer clientId) {
        return Result.error();
    }

    @Override
    public Result<List<XbotInfoRespVo>> getRobotConfig(String ip, Integer clientId) {
        return Result.error();
    }

    @Override
    public Result<List<GetCorporateAgentConfigRespVo>> getAgentConfigByCorporateId(List<Long> corporateIds) {
        return Result.error();
    }

    @Override
    public Result<List<GetCorporateAgentConfigRespVo>> getAgentConfigByAgentId(Long agentId, String acctTypeClassName) {
        return Result.error();
    }
}
