package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AgentConfigInfo;
import com.semple.manager.base.bean.xhs.XbotInfo;
import com.semple.manager.base.bean.xhs.XhsAcctTypeInfo;
import com.semple.manager.base.bean.xhs.XhsAppConfigInfo;
import com.semple.manager.base.mapper.ocean.AgentConfigInfoMapper;
import com.semple.manager.base.mapper.xhs.XbotInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsAcctTypeInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsAppConfigInfoMapper;
import com.semple.manager.base.service.ocean.AgentConfigInfoService;
import com.semple.manager.base.vo.req.xhs.XbotInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAcctTypeInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAppConfigInfoReqVo;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import com.semple.manager.base.vo.resp.xhs.XbotInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsPersonalityConfigRespVo;
import com.semple.manager.utils.util.DataMaskingUtil;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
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

    @Autowired
    private XbotInfoMapper xbotInfoMapper;

    @Autowired
    private XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;

    @Autowired
    private XhsAppConfigInfoMapper xhsAppConfigInfoMapper;

    @Override
    public Page<AgentConfigInfoRespVo> findPage(Integer pageIndex, Integer pageSize, Long agentId) {
        QueryWrapper<AgentConfigInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted", 1)
                .orderByDesc("t.create_time");
        if (agentId != null) {
            wrapper.eq("t.agent_id", agentId);
        }
        Page<AgentConfigInfoRespVo> page = agentConfigInfoMapper.findPage(new Page<>(pageIndex, pageSize), wrapper);
        if (!CollectionUtil.isEmpty(page.getRecords())) {
            page.getRecords().forEach(item -> {
                // 将巨量config中的secret加盐处理
                if ((item.getConfigTypeCode().equals("OCEAN_AD") || item.getConfigTypeCode().equals("OCEAN_QIANCHUAN")|| item.getConfigTypeCode().equals("APP_INFO")) && StringUtils.hasLength(item.getConfig())) {
                    // 将json字符串中secret加盐处理
                    JSONObject jsonObject = new JSONObject(item.getConfig());
                    if (!jsonObject.has("secret")){
                        return;
                    }
                    String secret = jsonObject.getString("secret");
                    jsonObject.put("secret", DataMaskingUtil.mask(secret, 3, 4));
                    item.setConfig(jsonObject.toString());
                }
            });
        }
        return page;
    }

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

    @Override
    public List<AgentConfigInfoRespVo> getWechatRobotConfigInfo(String ip, Integer clientId) {
        QueryWrapper<AgentConfigInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted",1)
                .eq("t.config_type_code", "WECHAT_ROBOT")
                .apply("JSON_EXTRACT(t.config,'$.ip')={0} AND JSON_EXTRACT(t.config,'$.clientId')={1}", ip, clientId.toString());
        return agentConfigInfoMapper.findList(wrapper);
    }

    @Override
    public List<XbotInfoRespVo> getRobotConfig(String ip, Integer clientId) {
        List<XbotInfo> xbotInfoList = xbotInfoMapper.selectList(new LambdaQueryWrapper<XbotInfo>().eq(XbotInfo::getIp, ip).eq(XbotInfo::getClientId, clientId));
        if (CollectionUtil.isEmpty(xbotInfoList)) {
            return Collections.EMPTY_LIST;
        }
        return BeanUtil.copyToList(xbotInfoList, XbotInfoRespVo.class);
    }

    @Override
    public XhsPersonalityConfigRespVo getXhsPersonalityConfig(Long agentId) {
        List<XbotInfo> xbotInfoList = xbotInfoMapper.selectList(new LambdaQueryWrapper<XbotInfo>().eq(XbotInfo::getAgentId, agentId));

        List<XhsAcctTypeInfo> xhsAcctTypeInfoList = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<XhsAcctTypeInfo>().eq(XhsAcctTypeInfo::getAgentId, agentId));

        List<XhsAppConfigInfo> xhsAppConfigInfoList = xhsAppConfigInfoMapper.selectList(new LambdaQueryWrapper<XhsAppConfigInfo>().eq(XhsAppConfigInfo::getAgentId, agentId));

        XhsPersonalityConfigRespVo xhsPersonalityConfigRespVo = new XhsPersonalityConfigRespVo();
        xhsPersonalityConfigRespVo.setXbotInfoReqVoList(CollectionUtil.isNotEmpty(xbotInfoList) ? BeanUtil.copyToList(xbotInfoList, XbotInfoReqVo.class) : Collections.EMPTY_LIST);
        xhsPersonalityConfigRespVo.setXhsAcctTypeInfoReqVoList(CollectionUtil.isNotEmpty(xhsAcctTypeInfoList) ? BeanUtil.copyToList(xhsAcctTypeInfoList, XhsAcctTypeInfoReqVo.class) : Collections.EMPTY_LIST);
        // 对小红书secret加盐处理
        if (CollectionUtil.isNotEmpty(xhsAppConfigInfoList)){
            xhsAppConfigInfoList.forEach(item -> {
                if (!StringUtils.hasLength(item.getSecret())) {
                    return;
                }
                item.setSecret(DataMaskingUtil.mask(item.getSecret(), 3, 4));
            });
        }
        xhsPersonalityConfigRespVo.setXhsAppConfigInfoReqVoList(CollectionUtil.isNotEmpty(xhsAppConfigInfoList) ? BeanUtil.copyToList(xhsAppConfigInfoList, XhsAppConfigInfoReqVo.class) : Collections.EMPTY_LIST);
        return xhsPersonalityConfigRespVo;
    }

    @Override
    public XhsAppConfigInfo queryXhsAppConfig(Long agentId, String configTypeCode) {
        List<XhsAppConfigInfo> xhsAppConfigInfoList = xhsAppConfigInfoMapper.selectList(new LambdaQueryWrapper<XhsAppConfigInfo>()
                .eq(XhsAppConfigInfo::getAgentId, agentId)
                .eq(org.apache.commons.lang3.StringUtils.isNotBlank(configTypeCode), XhsAppConfigInfo::getConfigTypeCode, configTypeCode)
        );
        return CollectionUtil.isNotEmpty(xhsAppConfigInfoList) ? xhsAppConfigInfoList.get(0) : null;
    }

    @Override
    public AgentConfigInfo queryConfigInfo(Long agentId, String configTypeCode) {
         return this.getOne(new LambdaQueryWrapper<AgentConfigInfo>()
                .eq(AgentConfigInfo::getAgentId, agentId)
                .eq(AgentConfigInfo::getConfigTypeCode, configTypeCode)
        );
    }

    @Override
    public List<GetCorporateAgentConfigRespVo> getAgentConfigByCorporateId(List<Long> corporateIds) {
        return agentConfigInfoMapper.getAgentConfigByCorporateId(corporateIds);
    }

    public List<GetCorporateAgentConfigRespVo> getAgentConfigByAgentId(Long agentId,String acctTypeClassName) {
        return agentConfigInfoMapper.getAgentConfigByAgentId(agentId,acctTypeClassName);
    }
}
