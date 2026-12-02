package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AdvertiserAcctEditRecordDetail;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.OceanIndustryInfo;
import com.semple.manager.base.bean.ocean.SystemTagInfo;
import com.semple.manager.base.mapper.ocean.AdvertiserAcctEditRecordDetailMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.OceanIndustryInfoMapper;
import com.semple.manager.base.mapper.ocean.SystemTagInfoMapper;
import com.semple.manager.base.service.ocean.AdvertiserAcctEditRecordDetailService;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordDetailRespVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author feilong
 * @date 2025年08月07日 10:27
 * @description
 */
@Service
@RequiredArgsConstructor
public class AdvertiserAcctEditRecordDetailServiceImpl extends ServiceImpl<AdvertiserAcctEditRecordDetailMapper, AdvertiserAcctEditRecordDetail> implements AdvertiserAcctEditRecordDetailService {

    private final CustomerInfoMapper customerInfoMapper;

    private final OceanIndustryInfoMapper oceanIndustryInfoMapper;

    private final SystemTagInfoMapper systemTagInfoMapper;


    @Override
    public Page<QueryAdvertiserAcctEditRecordDetailRespVo> findPage(Long advertiserAcctEditRecordId, Integer pageIndex, Integer pageSize) {
        Page<QueryAdvertiserAcctEditRecordDetailRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), advertiserAcctEditRecordId);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }

        //修改前客户id
        List<String> custIds = page.getRecords().stream().map(QueryAdvertiserAcctEditRecordDetailRespVo::getBeforeCustId).distinct().collect(Collectors.toList());
        //修改前行业分类
        List<Long> industryIds = page.getRecords().stream().flatMap(resp -> Stream.of(resp.getBeforeFirstIndustryId(), resp.getBeforeSecondIndustryId())).distinct().collect(Collectors.toList());
        //修改前系统标签
        List<Long> systemTagIds = page.getRecords().stream().map(QueryAdvertiserAcctEditRecordDetailRespVo::getBeforeSystemTagId).distinct().collect(Collectors.toList());

        Map<String, String> customerInfoMap = CollectionUtil.isNotEmpty(custIds) ? customerInfoMapper.selectBatchIds(custIds).stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName)) : Collections.EMPTY_MAP;
        Map<Long, String> industryNameMap = CollectionUtil.isNotEmpty(industryIds) ? oceanIndustryInfoMapper.selectBatchIds(industryIds).stream().collect(Collectors.toMap(OceanIndustryInfo::getId, OceanIndustryInfo::getIndustryName)) : Collections.EMPTY_MAP;
        Map<Long, String> systemTagMap = CollectionUtil.isNotEmpty(systemTagIds) ? systemTagInfoMapper.selectBatchIds(systemTagIds).stream().collect(Collectors.toMap(SystemTagInfo::getId, SystemTagInfo::getSystemTagName)) : Collections.EMPTY_MAP;

        page.getRecords().forEach(x -> {
            x.setCustName(customerInfoMap.get(x.getBeforeCustId()));
            x.setFirstIndustryName(industryNameMap.get(x.getBeforeFirstIndustryId()));
            x.setSecondIndustryName(industryNameMap.get(x.getBeforeSecondIndustryId()));
            x.setSystemTagName(systemTagMap.get(x.getBeforeSystemTagId()));
        });

        return page;
    }
}
