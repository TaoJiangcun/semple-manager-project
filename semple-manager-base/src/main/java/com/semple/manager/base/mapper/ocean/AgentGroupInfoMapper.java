package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.AgentGroupInfo;
import com.semple.manager.base.vo.resp.GetAgentGroupInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AgentGroupInfoMapper extends BaseMapper<AgentGroupInfo> {




    List<GetAgentGroupInfoRespVo> getAgentGroupInfo(@Param("agentId") Long agentId,@Param("messagePlatformCode") String messagePlatformCode);



    Integer selectCountByGroupId(String groupId);
}
