package com.semple.manager.base.service.ocean;

import com.semple.manager.base.vo.req.AddAgentGroupInfoReqVo;
import com.semple.manager.base.vo.req.AddCustomerGroupInfoReqVo;
import com.semple.manager.base.vo.resp.AgentGroupInfoRespVo;
import com.semple.manager.base.vo.resp.GetAgentGroupInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AgentGroupInfoService {


    /***
     * @author feilong
     * @description //客户绑定群
     * @date  2024/7/1 下午2:07
     * @param addAgentGroupInfoReqVo
     * @return * @return {@link boolean }
     **/
    boolean insert(AddAgentGroupInfoReqVo addAgentGroupInfoReqVo);


    AgentGroupInfoRespVo getByAgentId(Long agentId,String messagePlatformCode);


    List<GetAgentGroupInfoRespVo> getAgentGroupInfo(Long agentId,String messagePlatformCode);



    Integer selectCountByGroupId(String groupId);


}
