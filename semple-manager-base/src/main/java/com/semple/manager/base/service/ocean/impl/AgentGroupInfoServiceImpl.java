package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AgentGroupInfo;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentGroupInfoMapper;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.service.ocean.AgentGroupInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAgentGroupInfoReqVo;
import com.semple.manager.base.vo.resp.AgentGroupInfoRespVo;
import com.semple.manager.base.vo.resp.GetAgentGroupInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;


@Service
public class AgentGroupInfoServiceImpl  extends ServiceImpl<AgentGroupInfoMapper, AgentGroupInfo> implements AgentGroupInfoService {


    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Override
    public boolean insert(AddAgentGroupInfoReqVo addAgentGroupInfoReqVo) {
        // 判断代理商是否存在
        AgentInfo agentInfo = agentInfoMapper.selectById(addAgentGroupInfoReqVo.getAgentId());
        if (agentInfo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "无法绑定,系统未查询到此代理商Id,请检查后再重新发起绑定");
        }
        // 判断代理商是否绑定群
        LambdaQueryWrapper<AgentGroupInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AgentGroupInfo::getMessagePlatformCode, addAgentGroupInfoReqVo.getMessagePlatformCode())
                .eq(AgentGroupInfo::getAgentId, addAgentGroupInfoReqVo.getAgentId())
                .eq(AgentGroupInfo::getDeleted,1);
        AgentGroupInfo agentGroupInfo1 = this.baseMapper.selectOne(queryWrapper);
        if (agentGroupInfo1 != null){
            AgentGroupInfo agentGroupInfo = new AgentGroupInfo();
            agentGroupInfo.setAgentId(addAgentGroupInfoReqVo.getAgentId());
            agentGroupInfo.setMessagePlatformCode(addAgentGroupInfoReqVo.getMessagePlatformCode());
            agentGroupInfo.setGroupId(addAgentGroupInfoReqVo.getGroupId());
            if(!StringUtils.isEmpty(addAgentGroupInfoReqVo.getGroupName())) {
                String groupName = addAgentGroupInfoReqVo.getGroupName().replaceAll("[^\\u0000-\\uFFFF]", "");
                agentGroupInfo.setGroupName(groupName);
            }
            agentGroupInfo.setWechatUserId(addAgentGroupInfoReqVo.getWechatUserId());
            agentGroupInfo.setGuid(addAgentGroupInfoReqVo.getGuid());
            agentGroupInfo.setId(agentGroupInfo1.getId());
            this.baseMapper.delete(new LambdaQueryWrapper<AgentGroupInfo>().eq(AgentGroupInfo::getGroupId, addAgentGroupInfoReqVo.getGroupId())
                    .ne(AgentGroupInfo::getAgentId, addAgentGroupInfoReqVo.getAgentId()));
            return this.baseMapper.updateById(agentGroupInfo) == 1;
        }else{
            AgentGroupInfo agentGroupInfo = new AgentGroupInfo();
            agentGroupInfo.setAgentId(addAgentGroupInfoReqVo.getAgentId());
            agentGroupInfo.setMessagePlatformCode(addAgentGroupInfoReqVo.getMessagePlatformCode());
            agentGroupInfo.setGroupId(addAgentGroupInfoReqVo.getGroupId());
            agentGroupInfo.setGuid(addAgentGroupInfoReqVo.getGuid());
            if(!StringUtils.isEmpty(addAgentGroupInfoReqVo.getGroupName())) {
                String groupName = addAgentGroupInfoReqVo.getGroupName().replaceAll("[^\\u0000-\\uFFFF]", "");
                agentGroupInfo.setGroupName(groupName);
            }
            agentGroupInfo.setWechatUserId(addAgentGroupInfoReqVo.getWechatUserId());
            this.baseMapper.delete(new LambdaQueryWrapper<AgentGroupInfo>().eq(AgentGroupInfo::getGroupId, addAgentGroupInfoReqVo.getGroupId())
                    .ne(AgentGroupInfo::getAgentId, addAgentGroupInfoReqVo.getAgentId()));
            return this.baseMapper.insert(agentGroupInfo) == 1;
        }
    }

    @Override
    public AgentGroupInfoRespVo getByAgentId(Long agentId, String messagePlatformCode) {
        LambdaQueryWrapper<AgentGroupInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AgentGroupInfo::getMessagePlatformCode, messagePlatformCode)
                .eq(AgentGroupInfo::getAgentId, agentId)
                .eq(AgentGroupInfo::getDeleted,1);
        AgentGroupInfo agentGroupInfo = this.baseMapper.selectOne(queryWrapper);
        if (agentGroupInfo != null){
            AgentGroupInfoRespVo agentGroupInfoRespVo = new AgentGroupInfoRespVo();
            agentGroupInfoRespVo.setAgentId(agentGroupInfo.getAgentId());
            agentGroupInfoRespVo.setMessagePlatformCode(agentGroupInfo.getMessagePlatformCode());
            agentGroupInfoRespVo.setGroupId(agentGroupInfo.getGroupId());
            agentGroupInfoRespVo.setGroupName(agentGroupInfo.getGroupName());
            agentGroupInfoRespVo.setWechatUserId(agentGroupInfo.getWechatUserId());
            agentGroupInfoRespVo.setClientId(agentGroupInfo.getClientId());
            agentGroupInfoRespVo.setGuid(agentGroupInfo.getGuid());
            agentGroupInfoRespVo.setId(agentGroupInfo.getId());
            return agentGroupInfoRespVo;
        }
        return null;
    }

    @Override
    public List<GetAgentGroupInfoRespVo> getAgentGroupInfo(Long agentId, String messagePlatformCode) {
        return this.baseMapper.getAgentGroupInfo(agentId, messagePlatformCode);
    }

    @Override
    public Integer selectCountByGroupId(String groupId) {
        return this.baseMapper.selectCountByGroupId(groupId);
    }
}
