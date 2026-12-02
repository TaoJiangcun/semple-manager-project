package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.Corporate;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.bean.xhs.XhsIndustryInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.CorporateMapper;
import com.semple.manager.base.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsIndustryInfoMapper;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.service.xhs.XhsIndustryInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.feign.out.XhsToolFeignService;
import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月02日 15:35
 * @description
 */
@Slf4j
@Service
public class XhsIndustryInfoServiceImpl extends ServiceImpl<XhsIndustryInfoMapper, XhsIndustryInfo> implements XhsIndustryInfoService {
    @Autowired
    private CorporateMapper corporateMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private OneStopAuthInfoService oneStopAuthInfoService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private XhsToolFeignService xhsToolFeignService;
    @Autowired
    private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;


    @Override
    public List<XhsIndustryInfoRespVo> getIndustryInfoList(Integer taxonomylevel) {
        if (taxonomylevel == null){
            taxonomylevel = 0;
        }
        return baseMapper.getIndustryInfoList(taxonomylevel);
    }

    @Override
    public void syncIndustryInfo() {
        // 获取公司信息
        List<Corporate> corporateList = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1).orderByAsc(Corporate::getId));
        if (CollectionUtils.isEmpty(corporateList)){
            return;
        }
        // 获取未一代的小红书代理商
        for (Corporate corporate : corporateList) {
            List<AgentInfo> agentInfos = agentInfoMapper.selectList(new LambdaQueryWrapper<>(AgentInfo.class).eq(AgentInfo::getCorporateId, corporate.getId()).eq(AgentInfo::getDeleted, 1).eq(AgentInfo::getAgentType, 1).orderByAsc(AgentInfo::getId));
            if (CollectionUtils.isEmpty(agentInfos)) {
               continue;
            }
            for (AgentInfo agentInfo : agentInfos) {
                // 获取代理商配置信息
                List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVos = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), GlobalConstant.AGENT_TYPE_XHS_SPOTLIGHT);
                if (CollectionUtils.isEmpty(oneStopAuthInfoRespVos)){
                    continue;
                }
                // 获取小红书token
                String token = redisUtils.get(String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, oneStopAuthInfoRespVos.get(0).getAppId()));
                if (StringUtils.isEmpty(token)){
                    continue;
                }
                // 获取dang前代理商下，广告账户
                XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<>(XhsAdvertiserAcctInfo.class).eq(XhsAdvertiserAcctInfo::getAgentId, agentInfo.getId()).eq(XhsAdvertiserAcctInfo::getDeleted, 1).orderByDesc(XhsAdvertiserAcctInfo::getId).last("LIMIT 1"));
                if (xhsAdvertiserAcctInfo == null){
                    continue;
                }
                //调用接口，获取小红书行业信息，
                Result<List<XhsIndustryInfoRespVo>> xhsIndustryInfos = xhsToolFeignService.getXhsIndustryInfos(token, Long.valueOf(xhsAdvertiserAcctInfo.getCampaignAccountId()));
                if (!xhsIndustryInfos.getCode().equals("000000") || CollectionUtils.isEmpty(xhsIndustryInfos.getData())) {
                    log.error("获取小红书行业分类信息失败，Token={},campaignAccountId={}", token, xhsAdvertiserAcctInfo.getCampaignAccountId());
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取小红书行业分类信息失败");
                }
                // 遍历入库
                List<XhsIndustryInfo> xhsIndustryInfoArrayList = new ArrayList<>();
                for (XhsIndustryInfoRespVo xhsIndustryInfoRespVo : xhsIndustryInfos.getData()){
                    XhsIndustryInfo xhsIndustryInfo = new XhsIndustryInfo();
                    xhsIndustryInfo.setTaxonomyId(xhsIndustryInfoRespVo.getTaxonomyId());
                    xhsIndustryInfo.setTaxonomyName(xhsIndustryInfoRespVo.getTaxonomyName());
                    xhsIndustryInfo.setTaxonomyLevel(xhsIndustryInfoRespVo.getTaxonomyLevel());
                    xhsIndustryInfo.setParentTaxonomyId(xhsIndustryInfoRespVo.getParentTaxonomyId());
                    xhsIndustryInfoArrayList.add(xhsIndustryInfo);
                }
                this.saveBatch(xhsIndustryInfoArrayList);
            }
        }
    }
}
