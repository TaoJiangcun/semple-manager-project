package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.RebateType;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.bean.xhs.XhsRebateInfo;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.RebateTypeMapper;
import com.semple.manager.base.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsRebateInfoMapper;
import com.semple.manager.base.service.xhs.XhsRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddXhsRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.req.UpdateXhsRebateInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年03月24日 14:35
 * @description
 */
@Service
public class XhsRebateInfoServiceImpl extends ServiceImpl<XhsRebateInfoMapper, XhsRebateInfo> implements XhsRebateInfoService {
   @Autowired
   private XhsRebateInfoMapper xhsRebateInfoMapper;

   @Autowired
   private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

   @Autowired
   private RebateTypeMapper rebateTypeMapper;

    @Override
    public Long update(UpdateXhsRebateInfoReqVo updateXhsRebateInfoReqVo) {
        if (updateXhsRebateInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            LambdaUpdateWrapper<XhsRebateInfo> xhsRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            xhsRebateInfoLambdaUpdateWrapper.eq(XhsRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(XhsRebateInfo::getCustId, updateXhsRebateInfoReqVo.getCustId())
                    .eq(XhsRebateInfo::getAgentId, updateXhsRebateInfoReqVo.getAgentId())
                    .eq(XhsRebateInfo::getAdvertiserAcctInfoId, updateXhsRebateInfoReqVo.getAdvertiserAcctInfoId())
                    .set(XhsRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(XhsRebateInfo::getUpdateBy, updateXhsRebateInfoReqVo.getUpdateBy())
                    .set(XhsRebateInfo::getEndTime, new Date());
            this.update(null, xhsRebateInfoLambdaUpdateWrapper);
        } else if (updateXhsRebateInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<XhsRebateInfo> xhsRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            xhsRebateInfoLambdaUpdateWrapper.eq(XhsRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(XhsRebateInfo::getCustId, updateXhsRebateInfoReqVo.getCustId())
                    .eq(XhsRebateInfo::getAgentId, updateXhsRebateInfoReqVo.getAgentId())
                    .eq(XhsRebateInfo::getAdvertiserAcctInfoId, updateXhsRebateInfoReqVo.getAdvertiserAcctInfoId())
                    .set(XhsRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(XhsRebateInfo::getUpdateBy, updateXhsRebateInfoReqVo.getUpdateBy())
                    .set(XhsRebateInfo::getEndTime, new Date());
            this.update(null, xhsRebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        XhsRebateInfo xhsRebateInfo = new XhsRebateInfo();
        xhsRebateInfo.setAgentId(updateXhsRebateInfoReqVo.getAgentId());
        xhsRebateInfo.setCustId(updateXhsRebateInfoReqVo.getCustId());
        xhsRebateInfo.setAdvertiserAcctInfoId(updateXhsRebateInfoReqVo.getAdvertiserAcctInfoId());
        xhsRebateInfo.setRebateType(updateXhsRebateInfoReqVo.getRebateType());
        xhsRebateInfo.setPrivatePolicy(updateXhsRebateInfoReqVo.getPrivatePolicy());
        xhsRebateInfo.setPublicPolicy(updateXhsRebateInfoReqVo.getPublicPolicy());
        xhsRebateInfo.setPrivateAfter(updateXhsRebateInfoReqVo.getPrivateAfter());
        xhsRebateInfo.setPublicAfter(updateXhsRebateInfoReqVo.getPublicAfter());
        xhsRebateInfo.setEffectiveTime(updateXhsRebateInfoReqVo.getEffectiveTime());
        xhsRebateInfo.setEffectiveStatusCode(updateXhsRebateInfoReqVo.getEffectiveStatusCode());
        xhsRebateInfo.setCreateBy(updateXhsRebateInfoReqVo.getUpdateBy());
        xhsRebateInfo.setUpdateBy(updateXhsRebateInfoReqVo.getUpdateBy());
        this.save(xhsRebateInfo);
        return xhsRebateInfo.getId();
    }

    @Override
    public XhsRebateInfo insert(AddXhsRebateInfoReqVo xhsRebateInfo) {
        XhsRebateInfo rebateInfo = new XhsRebateInfo();
        BeanUtils.copyProperties(xhsRebateInfo, rebateInfo);
        rebateInfo.setCreateBy(xhsRebateInfo.getCreatedBy());
        rebateInfo.setUpdateBy(xhsRebateInfo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<XhsRebateInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsRebateInfo::getCustId, rebateInfo.getCustId())
                .eq(XhsRebateInfo::getAgentId, rebateInfo.getAgentId())
                .eq(XhsRebateInfo::getAdvertiserAcctInfoId, rebateInfo.getAdvertiserAcctInfoId())
                .eq(XhsRebateInfo::getDeleted, 1)
                .in(XhsRebateInfo::getEffectiveStatusCode,"PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前返点信息已存在，请更新！");
        }
        rebateInfo.setEffectiveStatusCode(rebateInfo.getEffectiveStatusCode());
        if (!this.save(rebateInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return this.getById(rebateInfo.getId());
    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long custId, String rePointId) {
        return xhsRebateInfoMapper.findGroupByEffectiveStatusCount(corporateId, custId, rePointId);
    }

    @Override
    public Page<QueryXhsRebateInfoRespVo> findPage(XhsRebateInfoReqVo reqVo) {
        if (reqVo.getPageSize()== null){
            reqVo.setPageSize(10);
        }
        if (reqVo.getPageIndex()== null){
            reqVo.setPageIndex(1);
        }
        return xhsRebateInfoMapper.findPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo.getCorporateId(), reqVo.getCustId(), reqVo.getRePointId(), reqVo.getSubAdvertiser(),reqVo.getEffectiveStatus());
    }

    @Override
    public List<QueryXhsRebateInfoRespVo> findList(Long corporateId, String custId, String subAdvertiserIds) {
        if (StringUtils.isBlank(subAdvertiserIds)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户不能为空");
        }
        // 解析广告账户
        String[] advertiserAcctArr = subAdvertiserIds.split("\\r?\\n");
        if (advertiserAcctArr.length == 0){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户不能为空");
        }
        // 广告账户去重
        List<String> subAdvertiserIdList = Arrays.stream(advertiserAcctArr).distinct().collect(Collectors.toList());
        return xhsRebateInfoMapper.findList(corporateId, custId, subAdvertiserIdList);
    }

    @Override
    public Boolean delete(Long id, String userId) {
        LambdaUpdateWrapper<XhsRebateInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(XhsRebateInfo::getId, id)
                .set(XhsRebateInfo::getDeleted, 0)
                .set(XhsRebateInfo::getUpdateBy, userId);
        return this.update(updateWrapper);
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        XhsRebateInfo xhsRebateInfo = this.getById(id);
        if (xhsRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 修改当前生效的返点为失效
        LambdaUpdateWrapper<XhsRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(XhsRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                .eq(XhsRebateInfo::getCustId, xhsRebateInfo.getCustId())
                .eq(XhsRebateInfo::getAgentId, xhsRebateInfo.getAgentId())
                .eq(XhsRebateInfo::getAdvertiserAcctInfoId, xhsRebateInfo.getAdvertiserAcctInfoId())
                .set(XhsRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                .set(XhsRebateInfo::getUpdateBy, xhsRebateInfo.getUpdateBy())
                .set(XhsRebateInfo::getEndTime, new Date());
        this.update(null, rebateInfoLambdaUpdateWrapper);
        xhsRebateInfo.setUpdateTime(new Date());
        xhsRebateInfo.setEffectiveTime(new Date());
        xhsRebateInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        return this.updateById(xhsRebateInfo);
    }

    @Override
    public List<QueryXhsRebateInfoRespVo> queryBySubAdvertiserIds(String custId, String advertiserAcctInfoIds) {

        List<String> advertiserAcctInfoIdList = Arrays.asList(advertiserAcctInfoIds.split(","));

        List<XhsRebateInfo> xhsRebateInfoList = xhsRebateInfoMapper.selectList(new LambdaQueryWrapper<XhsRebateInfo>()
                .in(XhsRebateInfo::getAdvertiserAcctInfoId, advertiserAcctInfoIdList)
                .eq(XhsRebateInfo::getCustId, custId)
                .eq(XhsRebateInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE.getCode()));

        if (CollectionUtil.isEmpty(xhsRebateInfoList)) {
            return Collections.EMPTY_LIST;
        }

        List<Integer> rebateTypeIds = xhsRebateInfoList.stream().map(XhsRebateInfo::getRebateType).distinct().collect(Collectors.toList());
        Map<Long, String> rebateTypeNameMap = rebateTypeMapper.selectBatchIds(rebateTypeIds).stream().collect(Collectors.toMap(RebateType::getId, RebateType::getRebateTypeName));

        List<Long> ids = xhsRebateInfoList.stream().map(XhsRebateInfo::getAdvertiserAcctInfoId).distinct().collect(Collectors.toList());
        Map<Long, XhsAdvertiserAcctInfo> campaignAccountIdMap = xhsAdvertiserAcctInfoMapper.selectBatchIds(ids).stream().collect(Collectors.toMap(XhsAdvertiserAcctInfo::getId, x -> x));

        List<QueryXhsRebateInfoRespVo> queryXhsRebateInfoRespVos = BeanUtil.copyToList(xhsRebateInfoList, QueryXhsRebateInfoRespVo.class);
        queryXhsRebateInfoRespVos.forEach(x -> {
            x.setCampaignAccountId(campaignAccountIdMap.get(x.getAdvertiserAcctInfoId()).getCampaignAccountId());
            x.setRebateTypeName(rebateTypeNameMap.get(Long.valueOf(x.getRebateType())));
            x.setSubAdvertiserId(campaignAccountIdMap.get(x.getAdvertiserAcctInfoId()).getSubAdvertiserId());
        });

        return queryXhsRebateInfoRespVos;
    }

    @Override
    public Page<QueryHistoryRebateInfoRespVo> queryHistoryRebateInfo(QueryHistoryRebateInfoExportReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);

        if (param.getAdvertiserId() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id必填");
        }

        Page<QueryHistoryRebateInfoRespVo> page = baseMapper.queryHistoryRebateInfo(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }

        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectById(param.getAdvertiserId());
        page.getRecords().forEach(x -> {
            x.setSubAdvertiserId(xhsAdvertiserAcctInfo.getSubAdvertiserId());
            x.setSubAdvertiserName(xhsAdvertiserAcctInfo.getSubAdvertiserName());
            x.setCampaignAccountId(xhsAdvertiserAcctInfo.getCampaignAccountId());
        });

        return page;
    }
}
