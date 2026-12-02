package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.RebateType;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.bean.xhs.XhsRebateSecondInfo;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.RebateTypeMapper;
import com.semple.manager.base.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsRebateSecondInfoMapper;
import com.semple.manager.base.service.xhs.XhsRebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddXhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.UpdateXhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondInfoRespVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName XhsRebateSecondInfoServiceImpl
 * @Author feilong
 * @Date 2026/4/28 12:05
 * @Description
 */
@Service
public class XhsRebateSecondInfoServiceImpl extends ServiceImpl<XhsRebateSecondInfoMapper, XhsRebateSecondInfo> implements XhsRebateSecondInfoService {
    @Autowired
    private RebateTypeMapper rebateTypeMapper;
    @Autowired
    private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

    @Override
    public Long update(UpdateXhsRebateSecondInfoReqVo updateXhsRebateSecondInfoReqVo) {
        if (updateXhsRebateSecondInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            LambdaUpdateWrapper<XhsRebateSecondInfo> xhsRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            xhsRebateInfoLambdaUpdateWrapper.eq(XhsRebateSecondInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(XhsRebateSecondInfo::getAgentId, updateXhsRebateSecondInfoReqVo.getAgentId())
                    .eq(XhsRebateSecondInfo::getAdvertiserAcctInfoId, updateXhsRebateSecondInfoReqVo.getAdvertiserAcctInfoId())
                    .set(XhsRebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(XhsRebateSecondInfo::getUpdateBy, updateXhsRebateSecondInfoReqVo.getUpdateBy())
                    .set(XhsRebateSecondInfo::getEndTime, new Date());
            this.update(null, xhsRebateInfoLambdaUpdateWrapper);
        } else if (updateXhsRebateSecondInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<XhsRebateSecondInfo> xhsRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            xhsRebateInfoLambdaUpdateWrapper.eq(XhsRebateSecondInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(XhsRebateSecondInfo::getAgentId, updateXhsRebateSecondInfoReqVo.getAgentId())
                    .eq(XhsRebateSecondInfo::getAdvertiserAcctInfoId, updateXhsRebateSecondInfoReqVo.getAdvertiserAcctInfoId())
                    .set(XhsRebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(XhsRebateSecondInfo::getUpdateBy, updateXhsRebateSecondInfoReqVo.getUpdateBy())
                    .set(XhsRebateSecondInfo::getEndTime, new Date());
            this.update(null, xhsRebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        XhsRebateSecondInfo xhsRebateSecondInfo = new XhsRebateSecondInfo();
        xhsRebateSecondInfo.setAgentId(updateXhsRebateSecondInfoReqVo.getAgentId());
        xhsRebateSecondInfo.setAdvertiserAcctInfoId(updateXhsRebateSecondInfoReqVo.getAdvertiserAcctInfoId());
        xhsRebateSecondInfo.setRebateType(updateXhsRebateSecondInfoReqVo.getRebateType());
        xhsRebateSecondInfo.setPrivatePolicy(updateXhsRebateSecondInfoReqVo.getPrivatePolicy());
        xhsRebateSecondInfo.setPublicPolicy(updateXhsRebateSecondInfoReqVo.getPublicPolicy());
        xhsRebateSecondInfo.setPrivateAfter(updateXhsRebateSecondInfoReqVo.getPrivateAfter());
        xhsRebateSecondInfo.setPublicAfter(updateXhsRebateSecondInfoReqVo.getPublicAfter());
        xhsRebateSecondInfo.setEffectiveTime(updateXhsRebateSecondInfoReqVo.getEffectiveTime());
        xhsRebateSecondInfo.setEffectiveStatusCode(updateXhsRebateSecondInfoReqVo.getEffectiveStatusCode());
        xhsRebateSecondInfo.setCreateBy(updateXhsRebateSecondInfoReqVo.getUpdateBy());
        xhsRebateSecondInfo.setUpdateBy(updateXhsRebateSecondInfoReqVo.getUpdateBy());
        this.save(xhsRebateSecondInfo);
        return xhsRebateSecondInfo.getId();
    }

    @Override
    public XhsRebateSecondInfo insert(AddXhsRebateSecondInfoReqVo addXhsRebateSecondInfoReqVo) {
        XhsRebateSecondInfo xhsRebateSecondInfo = new XhsRebateSecondInfo();
        BeanUtils.copyProperties(addXhsRebateSecondInfoReqVo, xhsRebateSecondInfo);
        xhsRebateSecondInfo.setCreateBy(addXhsRebateSecondInfoReqVo.getCreatedBy());
        xhsRebateSecondInfo.setUpdateBy(addXhsRebateSecondInfoReqVo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<XhsRebateSecondInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsRebateSecondInfo::getAgentId, xhsRebateSecondInfo.getAgentId())
                .eq(XhsRebateSecondInfo::getAdvertiserAcctInfoId, xhsRebateSecondInfo.getAdvertiserAcctInfoId())
                .eq(XhsRebateSecondInfo::getDeleted, 1)
                .in(XhsRebateSecondInfo::getEffectiveStatusCode,"PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前返点信息已存在，请更新！");
        }
        xhsRebateSecondInfo.setEffectiveStatusCode(xhsRebateSecondInfo.getEffectiveStatusCode());
        if (!this.save(xhsRebateSecondInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return this.getById(xhsRebateSecondInfo.getId());    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long agentId, String rePointId) {
        return baseMapper.findGroupByEffectiveStatusCount(corporateId, agentId, rePointId);
    }

    @Override
    public Page<QueryXhsRebateSecondInfoRespVo> findPage(XhsRebateSecondInfoReqVo reqVo) {
        return baseMapper.findPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo.getCorporateId(), reqVo.getAgentId(), reqVo.getRePointId(), reqVo.getSubAdvertiser(),reqVo.getEffectiveStatus());
    }

    @Override
    public List<QueryXhsRebateSecondInfoRespVo> findList(Long corporateId, Long agentId, String subAdvertiserIds) {
        // 解析广告账户
        String[] advertiserAcctArr = subAdvertiserIds.split("\\r?\\n");
        if (advertiserAcctArr.length == 0){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户不能为空");
        }
        // 广告账户去重
        List<String> subAdvertiserIdList = Arrays.stream(advertiserAcctArr).distinct().collect(Collectors.toList());
        return baseMapper.findList(corporateId, agentId, subAdvertiserIdList);
    }

    @Override
    public Boolean delete(Long id, String userId) {
        LambdaUpdateWrapper<XhsRebateSecondInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(XhsRebateSecondInfo::getId, id)
                .set(XhsRebateSecondInfo::getDeleted, 0)
                .set(XhsRebateSecondInfo::getUpdateBy, userId);
        return this.update(updateWrapper);
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        XhsRebateSecondInfo xhsRebateSecondInfo = this.getById(id);
        if (xhsRebateSecondInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 修改当前生效的返点为失效
        LambdaUpdateWrapper<XhsRebateSecondInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(XhsRebateSecondInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                .eq(XhsRebateSecondInfo::getAgentId, xhsRebateSecondInfo.getAgentId())
                .eq(XhsRebateSecondInfo::getAdvertiserAcctInfoId, xhsRebateSecondInfo.getAdvertiserAcctInfoId())
                .set(XhsRebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                .set(XhsRebateSecondInfo::getUpdateBy, xhsRebateSecondInfo.getUpdateBy())
                .set(XhsRebateSecondInfo::getEndTime, new Date());
        this.update(null, rebateInfoLambdaUpdateWrapper);
        xhsRebateSecondInfo.setUpdateTime(new Date());
        xhsRebateSecondInfo.setEffectiveTime(new Date());
        xhsRebateSecondInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        return this.updateById(xhsRebateSecondInfo);
    }

    @Override
    public List<QueryXhsRebateSecondInfoRespVo> queryBySubAdvertiserIds(Long agentId, String advertiserAcctInfoIds) {
        List<String> advertiserAcctInfoIdList = Arrays.asList(advertiserAcctInfoIds.split(","));

        List<XhsRebateSecondInfo> xhsRebateSecondInfos = baseMapper.selectList(new LambdaQueryWrapper<XhsRebateSecondInfo>()
                .in(XhsRebateSecondInfo::getAdvertiserAcctInfoId, advertiserAcctInfoIdList)
                .eq(XhsRebateSecondInfo::getAgentId, agentId)
                .eq(XhsRebateSecondInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE.getCode()));

        if (CollectionUtil.isEmpty(xhsRebateSecondInfos)) {
            return Collections.EMPTY_LIST;
        }

        List<Integer> rebateTypeIds = xhsRebateSecondInfos.stream().map(XhsRebateSecondInfo::getRebateType).distinct().collect(Collectors.toList());
        Map<Long, String> rebateTypeNameMap = rebateTypeMapper.selectBatchIds(rebateTypeIds).stream().collect(Collectors.toMap(RebateType::getId, RebateType::getRebateTypeName));

        List<Long> ids = xhsRebateSecondInfos.stream().map(XhsRebateSecondInfo::getAdvertiserAcctInfoId).distinct().collect(Collectors.toList());
        Map<Long, XhsAdvertiserAcctInfo> campaignAccountIdMap = xhsAdvertiserAcctInfoMapper.selectBatchIds(ids).stream().collect(Collectors.toMap(XhsAdvertiserAcctInfo::getId, x -> x));

        List<QueryXhsRebateSecondInfoRespVo> queryXhsRebateInfoRespVos = BeanUtil.copyToList(xhsRebateSecondInfos, QueryXhsRebateSecondInfoRespVo.class);
        queryXhsRebateInfoRespVos.forEach(x -> {
            x.setCampaignAccountId(campaignAccountIdMap.get(x.getAdvertiserAcctInfoId()).getCampaignAccountId());
            x.setRebateTypeName(rebateTypeNameMap.get(Long.valueOf(x.getRebateType())));
            x.setSubAdvertiserId(campaignAccountIdMap.get(x.getAdvertiserAcctInfoId()).getSubAdvertiserId());
        });

        return queryXhsRebateInfoRespVos;
    }
}
