package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AdvertiserAcctRebateInfo;
import com.semple.manager.base.bean.ocean.RebateInfo;
import com.semple.manager.base.mapper.ocean.AdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.ocean.AdvertiserAcctRebateInfoMapper;
import com.semple.manager.base.mapper.ocean.RebateInfoMapper;
import com.semple.manager.base.service.ocean.AdvertiserAcctRebateInfoService;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.utils.util.GlobalConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author feilong
 * @date 2025年06月27日 17:17
 * @description
 */
@Service
public class AdvertiserAcctRebateInfoServiceImpl extends ServiceImpl<AdvertiserAcctRebateInfoMapper, AdvertiserAcctRebateInfo> implements AdvertiserAcctRebateInfoService {

    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;
    @Autowired
    private AdvertiserAcctRebateInfoMapper advertiserAcctRebateInfoMapper;
    @Autowired
    private RebateInfoMapper rebateInfoMapper;
    @Override
    public boolean addAdvertiserAcctRebateInfoByRebateId(Long rebateId) {
        // 找出返点关联的全部广告账户
        RebateInfo rebateInfo = rebateInfoMapper.selectById(rebateId);
        if (rebateInfo == null){
            return false;
        }
        List<GetAdvertiserInfoRespVo> getAdvertiserInfoRespVos = advertiserAcctInfoMapper.queryByRebateInfo(rebateId, Long.valueOf(rebateInfo.getCustId()), rebateInfo.getAgentId(), rebateInfo.getAcctTypeId(), rebateInfo.getSystemTagId());
        if (CollectionUtil.isEmpty(getAdvertiserInfoRespVos)){
            return false;
        }
        for (GetAdvertiserInfoRespVo getAdvertiserInfoRespVo : getAdvertiserInfoRespVos) {
            AdvertiserAcctRebateInfo advertiserAcctRebateInfo = new AdvertiserAcctRebateInfo();
            advertiserAcctRebateInfo.setCustId(getAdvertiserInfoRespVo.getCustId());
            advertiserAcctRebateInfo.setAdvertiserId(Long.valueOf(getAdvertiserInfoRespVo.getAdvertiserId()));
            advertiserAcctRebateInfo.setAdvertiserName(getAdvertiserInfoRespVo.getAdvertiserName());
            advertiserAcctRebateInfo.setAdvertiserSubject(getAdvertiserInfoRespVo.getAdvertiserSubject());
            advertiserAcctRebateInfo.setAgentId(getAdvertiserInfoRespVo.getAgentId());
            advertiserAcctRebateInfo.setAcctTypeId(getAdvertiserInfoRespVo.getAcctTypeId());
            advertiserAcctRebateInfo.setDistributionModeId(getAdvertiserInfoRespVo.getDistributionModeId());
            advertiserAcctRebateInfo.setSystemTagId(getAdvertiserInfoRespVo.getSystemTagId());
            advertiserAcctRebateInfo.setIndustryClassInfoId(getAdvertiserInfoRespVo.getIndustryTypeId());
            advertiserAcctRebateInfo.setFirstIndustryId(getAdvertiserInfoRespVo.getFirstIndustryId());
            advertiserAcctRebateInfo.setSecondIndustryId(getAdvertiserInfoRespVo.getSecondIndustryId());
            advertiserAcctRebateInfo.setRebateId(rebateId);
            advertiserAcctRebateInfo.setAcctTypeRuleId(rebateInfo.getAcctTypeRuleId());
            advertiserAcctRebateInfo.setRebateTypeId(rebateInfo.getRebateTypeId());
            advertiserAcctRebateInfo.setPublicPolicy(rebateInfo.getPublicPolicy());
            advertiserAcctRebateInfo.setPublicAfter(rebateInfo.getPublicAfter());
            advertiserAcctRebateInfo.setPrivatePolicy(rebateInfo.getPrivatePolicy());
            advertiserAcctRebateInfo.setPrivateAfter(rebateInfo.getPrivateAfter());
            advertiserAcctRebateInfo.setAdvAcctId(getAdvertiserInfoRespVo.getId());
            advertiserAcctRebateInfo.setPlaftormId(GlobalConstant.PLATFORM_OCEAN_ID);
            advertiserAcctRebateInfo.setCreateBy("1");
            advertiserAcctRebateInfo.setUpdateBy("1");
            advertiserAcctRebateInfoMapper.insert(advertiserAcctRebateInfo);
        }
        return true;
    }

    @Override
    public boolean updateAdvertiserAcctRebateInfoByAdvertiserAcctInfo(Long acctTypeId) {
        // 获取盖账户分类下生效的返点信息
        LambdaQueryWrapper<RebateInfo> rebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateInfoLambdaQueryWrapper.eq(RebateInfo::getAcctTypeId, acctTypeId)
                .eq(RebateInfo::getEffectiveStatusCode,"IN_EFFECTIVE")
                .eq(RebateInfo::getDeleted,1);
        List<RebateInfo> rebateInfos = rebateInfoMapper.selectList(rebateInfoLambdaQueryWrapper);
        if (CollectionUtil.isEmpty(rebateInfos)){
            return true;
        }
        for (RebateInfo rebateInfo : rebateInfos) {
            // 获取当前返点关联的广告账户
            List<GetAdvertiserInfoRespVo> getAdvertiserInfoRespVos = advertiserAcctInfoMapper.queryByRebateInfo(rebateInfo.getId(), Long.valueOf(rebateInfo.getCustId()), rebateInfo.getAgentId(), acctTypeId, rebateInfo.getSystemTagId());
            List<AdvertiserAcctRebateInfo> advertiserAcctRebateInfos = new ArrayList<>();
            for (GetAdvertiserInfoRespVo getAdvertiserInfoRespVo : getAdvertiserInfoRespVos) {
                AdvertiserAcctRebateInfo advertiserAcctRebateInfo = new AdvertiserAcctRebateInfo();
                advertiserAcctRebateInfo.setCustId(getAdvertiserInfoRespVo.getCustId());
                advertiserAcctRebateInfo.setAdvertiserId(Long.valueOf(getAdvertiserInfoRespVo.getAdvertiserId()));
                advertiserAcctRebateInfo.setAdvertiserName(getAdvertiserInfoRespVo.getAdvertiserName());
                advertiserAcctRebateInfo.setAdvertiserSubject(getAdvertiserInfoRespVo.getAdvertiserSubject());
                advertiserAcctRebateInfo.setAgentId(getAdvertiserInfoRespVo.getAgentId());
                advertiserAcctRebateInfo.setAcctTypeId(getAdvertiserInfoRespVo.getAcctTypeId());
                advertiserAcctRebateInfo.setDistributionModeId(getAdvertiserInfoRespVo.getDistributionModeId());
                advertiserAcctRebateInfo.setSystemTagId(getAdvertiserInfoRespVo.getSystemTagId());
                advertiserAcctRebateInfo.setIndustryClassInfoId(getAdvertiserInfoRespVo.getIndustryTypeId());
                advertiserAcctRebateInfo.setFirstIndustryId(getAdvertiserInfoRespVo.getFirstIndustryId());
                advertiserAcctRebateInfo.setSecondIndustryId(getAdvertiserInfoRespVo.getSecondIndustryId());
                advertiserAcctRebateInfo.setRebateId(rebateInfo.getId());
                advertiserAcctRebateInfo.setAcctTypeRuleId(rebateInfo.getAcctTypeRuleId());
                advertiserAcctRebateInfo.setRebateTypeId(rebateInfo.getRebateTypeId());
                advertiserAcctRebateInfo.setPublicPolicy(rebateInfo.getPublicPolicy());
                advertiserAcctRebateInfo.setPublicAfter(rebateInfo.getPublicAfter());
                advertiserAcctRebateInfo.setPrivatePolicy(rebateInfo.getPrivatePolicy());
                advertiserAcctRebateInfo.setPrivateAfter(rebateInfo.getPrivateAfter());
                advertiserAcctRebateInfo.setAdvAcctId(getAdvertiserInfoRespVo.getId());
                advertiserAcctRebateInfo.setPlaftormId(GlobalConstant.PLATFORM_OCEAN_ID);
                advertiserAcctRebateInfo.setCreateBy("1");
                advertiserAcctRebateInfo.setUpdateBy("1");
                advertiserAcctRebateInfos.add(advertiserAcctRebateInfo);
            }
            this.saveBatch(advertiserAcctRebateInfos);
        }
        return true;
    }
}
