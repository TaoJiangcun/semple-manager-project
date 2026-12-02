package com.semple.manager.payrecord.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.payrecord.bean.AgentConfigInfo;
import com.semple.manager.payrecord.mapper.AgentConfigInfoMapper;
import com.semple.manager.payrecord.service.AgentConfigInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className AgentConfigInfoServiceImpl
 * @date 2024/7/29
 * @description 代理商配置信息serviceImpl
 */
@Service
public class AgentConfigInfoServiceImpl extends ServiceImpl<AgentConfigInfoMapper, AgentConfigInfo> implements AgentConfigInfoService {
    @Autowired
    private AgentConfigInfoMapper agentConfigInfoMapper;

    @Override
    public List<AgentConfigInfoRespVo> findList(Long agentId, String configTypeCode) {
        QueryWrapper<AgentConfigInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted",1)
                .eq(agentId!=null,"t.agent_id", agentId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(configTypeCode)){
            wrapper.eq("t.config_type_code", configTypeCode);
        }
        return agentConfigInfoMapper.findList(wrapper);
    }
}
