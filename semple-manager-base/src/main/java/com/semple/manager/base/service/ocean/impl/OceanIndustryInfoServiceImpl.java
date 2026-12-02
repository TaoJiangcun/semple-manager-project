package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.OceanIndustryInfo;
import com.semple.manager.base.bean.ocean.OneStopAuthInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.OceanIndustryInfoMapper;
import com.semple.manager.base.mapper.ocean.OneStopAuthInfoMapper;
import com.semple.manager.base.service.ocean.OceanIndustryInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddOceanIndustryInfo;
import com.semple.manager.base.vo.resp.OceanIndustryInfoRespVo;
import com.semple.manager.feign.out.OceanAdToolsFeigenService;
import com.semple.manager.out.vo.resp.OceanAdToolsIndustryRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className OceanIndustryInfoServiceImpl
 * @date 2024/7/24
 * @description 巨量广告信息
 */
@Slf4j
@Service
public class OceanIndustryInfoServiceImpl extends ServiceImpl<OceanIndustryInfoMapper, OceanIndustryInfo> implements OceanIndustryInfoService {

    @Autowired
    private OceanIndustryInfoMapper oceanIndustryInfoMapper;
    @Autowired
    private OceanAdToolsFeigenService oceanAdToolsFeigenService;
    @Autowired
    private OneStopAuthInfoMapper oneStopAuthInfoMapper;
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Page<OceanIndustryInfoRespVo> findPage(Integer pageIndex, Integer pageSize, Long firstIndustryId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        LambdaQueryWrapper<OceanIndustryInfo> queryMapper = new LambdaQueryWrapper<>();
        if (firstIndustryId != null) {
            queryMapper.eq(OceanIndustryInfo::getPid, firstIndustryId);
        }
        return (Page<OceanIndustryInfoRespVo>) oceanIndustryInfoMapper.selectOceanIndustryInfoRespVoPage(
                new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryMapper);
    }

    @Override
    public List<Map<String, Object>> findAll(Long firstIndustryId) {
        List<Map<String, Object>> rep = new ArrayList<>();
        LambdaQueryWrapper<OceanIndustryInfo> queryWrapper = new LambdaQueryWrapper<>();
        if (firstIndustryId != null) {
            queryWrapper.eq(OceanIndustryInfo::getPid, firstIndustryId);
        } else {
            queryWrapper.eq(OceanIndustryInfo::getPid, 0);
        }
        List<OceanIndustryInfo> oceanIndustryInfos = oceanIndustryInfoMapper.selectList(queryWrapper);
        for (OceanIndustryInfo oceanIndustryInfo : oceanIndustryInfos) {
            Map<String, Object> map = new HashMap<>();
            LambdaQueryWrapper<OceanIndustryInfo> oceanIndustryInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
            oceanIndustryInfoLambdaQueryWrapper.eq(OceanIndustryInfo::getPid, oceanIndustryInfo.getId());
            List<OceanIndustryInfoRespVo> oceanIndustryInfoRespVos = oceanIndustryInfoMapper.selectOceanIndustryInfoRespVoList(oceanIndustryInfoLambdaQueryWrapper);
            map.put("id", oceanIndustryInfo.getId());
            map.put("industryName", oceanIndustryInfo.getIndustryName());
            map.put("children", oceanIndustryInfoRespVos);
            rep.add(map);
        }
        return rep;
    }

    @Override
    public boolean insert(AddOceanIndustryInfo oceanIndustryInfo) {
        // 判断当前分类是否存在
        LambdaQueryWrapper<OceanIndustryInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OceanIndustryInfo::getIndustryName, oceanIndustryInfo.getIndustryName());
        if (oceanIndustryInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前分类已存在");
        }
        OceanIndustryInfo oceanIndustryInfo1 = new OceanIndustryInfo();
        oceanIndustryInfo1.setIndustryName(oceanIndustryInfo.getIndustryName());
        oceanIndustryInfo1.setOpenIndustryId(oceanIndustryInfo.getOpenIndustryId());
        if (oceanIndustryInfo.getPid() != null) {
            oceanIndustryInfo1.setPid(oceanIndustryInfo.getPid());
        }
        return oceanIndustryInfoMapper.insert(oceanIndustryInfo1) == 1;
    }

    @Override
    public void refreshOceanIndustryInfo() {
        // 获取巨量广告授权信息
        LambdaQueryWrapper<OneStopAuthInfo> oneStopAuthInfoQuery = new LambdaQueryWrapper<>();
        oneStopAuthInfoQuery.eq(OneStopAuthInfo::getAuthTypeCode, "OCEAN_AD")
                .eq(OneStopAuthInfo::getAgentId, 1)
                .eq(OneStopAuthInfo::getAuthStatusCode,"AUTHORIZED");
        List<OneStopAuthInfo> oneStopAuthInfos = oneStopAuthInfoMapper.selectList(oneStopAuthInfoQuery);
        if (oneStopAuthInfos.isEmpty()) {
            return;
        }
        OneStopAuthInfo oneStopAuthInfo = oneStopAuthInfos.get(0);
        // 获取代理商
        String accessToken = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, oneStopAuthInfo.getAgentId(), oneStopAuthInfo.getAccountOwner()), "accessToken");
        if (!StringUtils.hasLength(accessToken)) {
            log.error("获取accessToken失败, agentId={},accountOwner={}", oneStopAuthInfo.getAgentId(),oneStopAuthInfo.getAccountOwner());
            return;
        }
        Result<Map<String, List<OceanAdToolsIndustryRespVo>>> industryList = oceanAdToolsFeigenService.getIndustryList(accessToken);
        if (!"000000".equals(industryList.getCode())) {
            log.error("获取巨量行业信息失败,result={}", industryList);
            return;
        }
        if (industryList.getData().isEmpty()) {
            log.error("获取巨量行业信息失败1,result={}", industryList);
            return;
        }
        industryList.getData().get("industryList").forEach(item -> {
            // 判断一级行业是否存在
            LambdaQueryWrapper<OceanIndustryInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(OceanIndustryInfo::getPid, 0)
                    .eq(OceanIndustryInfo::getOpenIndustryId, item.getFirstIndustryId());
            OceanIndustryInfo oceanIndustryInfo = oceanIndustryInfoMapper.selectOne(queryWrapper);
            // 不存在插入
            if (oceanIndustryInfo != null) {
                // 存在更新
                oceanIndustryInfo.setIndustryName(item.getFirstIndustryName());
                oceanIndustryInfoMapper.updateById(oceanIndustryInfo);
            } else {
                oceanIndustryInfo = new OceanIndustryInfo();
                oceanIndustryInfo.setIndustryName(item.getFirstIndustryName());
                oceanIndustryInfo.setOpenIndustryId(item.getFirstIndustryId());
                oceanIndustryInfoMapper.insert(oceanIndustryInfo);
            }
        });
        industryList.getData().get("secondIndustryList").forEach(item -> {
            // 判断一级行业是否存在
            LambdaQueryWrapper<OceanIndustryInfo> firstIndustryQueryWrapper = new LambdaQueryWrapper<>();
            firstIndustryQueryWrapper.eq(OceanIndustryInfo::getOpenIndustryId,item.getFirstIndustryId())
                    .eq(OceanIndustryInfo::getPid, 0);
            OceanIndustryInfo firstIndustry = oceanIndustryInfoMapper.selectOne(firstIndustryQueryWrapper);
            if (firstIndustry == null) {
                log.error("一级行业不存在,result={}", item.getFirstIndustryId());
                return;
            }
            // 判断二级行业是否存在
            LambdaQueryWrapper<OceanIndustryInfo> secondIndustryQueryWrapper = new LambdaQueryWrapper<>();
            secondIndustryQueryWrapper.eq(OceanIndustryInfo::getOpenIndustryId, item.getSecondIndustryId())
                    .eq(OceanIndustryInfo::getPid, firstIndustry.getId());
            OceanIndustryInfo oceanIndustryInfo = oceanIndustryInfoMapper.selectOne(secondIndustryQueryWrapper);
            if (oceanIndustryInfo != null) {
                oceanIndustryInfo.setPid(firstIndustry.getId());
                oceanIndustryInfo.setIndustryName(item.getSecondIndustryName());
                oceanIndustryInfo.setOpenIndustryId(item.getSecondIndustryId());
                oceanIndustryInfoMapper.updateById(oceanIndustryInfo);
            } else {
                oceanIndustryInfo = new OceanIndustryInfo();
                oceanIndustryInfo.setPid(firstIndustry.getId());
                oceanIndustryInfo.setIndustryName(item.getSecondIndustryName());
                oceanIndustryInfo.setOpenIndustryId(item.getSecondIndustryId());
                oceanIndustryInfoMapper.insert(oceanIndustryInfo);
            }
        });
    }

}
