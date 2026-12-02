package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.OceanAdvertiserInfoService;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.base.vo.resp.QueryOceanAdvertiserInfoRespVo;
import com.semple.manager.feign.out.OceanAdFeignService;
import com.semple.manager.feign.out.OceanWalletFeigenService;
import com.semple.manager.out.vo.resp.OceanWalletAccountRelationRespVo;
import com.semple.manager.out.vo.resp.QueryAdvAcctInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年06月04日 10:49
 * @description
 */
@Slf4j
@Service
public class OceanAdvertiserInfoServiceImpl extends ServiceImpl<OceanAdvertiserInfoMapper, OceanAdvertiserInfo> implements OceanAdvertiserInfoService {
    @Autowired
    private WalletAcctInfoMapper walletAcctInfoMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;
    @Autowired
    private OneStopAuthInfoService oneStopAuthInfoService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private WalletOceanAdvertiserRelationMapper walletOceanAdvertiserRelationMapper;
    @Autowired
    private OceanAdvertiserInfoMapper oceanAdvertiserInfoMapper;
    @Autowired
    private CorporateMapper corporateMapper;
    @Autowired
    private OceanWalletFeigenService oceanWalletFeigenService;
    @Autowired
    private OceanAdFeignService oceanAdFeignService;

    @Override
    public Boolean syncOceanAdvertiserInfo(Long corporateId) {
        // 获取对应公司下所有代理商
        LambdaQueryWrapper<AgentInfo> agentQueryWrapper = new LambdaQueryWrapper<>();
        agentQueryWrapper.eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getDeleted, 1);
        List<AgentInfo> agentInfos = agentInfoMapper.selectList(agentQueryWrapper);
        if (CollectionUtils.isEmpty(agentInfos)) {
            return true;
        }
        agentInfos.forEach(agentInfo -> {
            // 获取代理商下全部钱包账户信息
            LambdaQueryWrapper<WalletAcctInfo> walletAcctInfoQueryWrapper = new LambdaQueryWrapper<>();
            walletAcctInfoQueryWrapper.eq(WalletAcctInfo::getDeleted, 1).eq(WalletAcctInfo::getAgentId, agentInfo.getId());
            List<WalletAcctInfo> walletAcctInfoList = walletAcctInfoMapper.selectList(walletAcctInfoQueryWrapper);
            if (CollectionUtil.isEmpty(walletAcctInfoList)){
                log.error("当前代理商没有钱包账户{}",agentInfo.getId());
                return;
            }
            // 遍历钱包信息，同步钱包下账户信息
            walletAcctInfoList.forEach(walletAcctInfo -> {
                String token = "";
                int acctType = 1; // 1.ad 2.千川
                //获取巨量token
                List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList  = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_AD");
                if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                }
                if(StringUtils.isEmpty(token)){
                    oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_QIANCHUAN");
                    if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                        token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                        acctType = 2;
                    }
                }
                // 获取代理商token
                if (StringUtils.isEmpty(token)) {
                    log.error("获取巨量授权token失败", walletAcctInfo.getAgentId());
                    return;
                }
                // 获取账户信息
                LambdaQueryWrapper<AcctTypeInfo> acctTypeInfoQueryWrapper = new LambdaQueryWrapper<>();
                acctTypeInfoQueryWrapper.eq(AcctTypeInfo::getDeleted, 1)
                        .eq(AcctTypeInfo::getAgentId, agentInfo.getId());
                if (acctType == 1){
                    acctTypeInfoQueryWrapper.in(AcctTypeInfo::getAcctClassTypeId, 4L,7L);
                } else {
                    acctTypeInfoQueryWrapper.in(AcctTypeInfo::getAcctClassTypeId, 5L);
                }
                List<AcctTypeInfo> acctTypeInfo = acctTypeInfoMapper.selectList(acctTypeInfoQueryWrapper);
                if (CollectionUtils.isEmpty(acctTypeInfo)){
                    log.error("未获取账户信息，代理商{}", agentInfo.getId());
                    return;
                }
                // 同步巨量账户信息
                Result<List<OceanWalletAccountRelationRespVo>> walletAccountRelationList = oceanWalletFeigenService.getWalletAccountRelationList(token, acctTypeInfo.get(0).getAcctId(), "AGENT", walletAcctInfo.getWalletId());
                if (!walletAccountRelationList.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取钱包信息失败");
                }
                List<OceanWalletAccountRelationRespVo> oceanWalletAccountRelationRespVoList = walletAccountRelationList.getData();
                if (CollectionUtils.isEmpty(oceanWalletAccountRelationRespVoList)) {
                    return;
                }
                int batchSize = 50;
                List<QueryAdvAcctInfoRespVo> queryAdvAcctInfoRespVoList = new ArrayList<>();
                for (int i = 0; i < oceanWalletAccountRelationRespVoList.size(); i += batchSize) {
                    int end = Math.min(oceanWalletAccountRelationRespVoList.size(), i + batchSize);
                    Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, oceanWalletAccountRelationRespVoList.subList(i, end).stream().map(OceanWalletAccountRelationRespVo::getAdvId).distinct().collect(Collectors.toList()));
                    if (!queryAccountInfos.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户信息失败");
                    }
                    if (!CollectionUtils.isEmpty(queryAccountInfos.getData())){
                        queryAdvAcctInfoRespVoList.addAll(queryAccountInfos.getData());
                    }
                }
                queryAdvAcctInfoRespVoList.forEach(queryAdvAcctInfoRespVo -> {
                    OceanAdvertiserInfo oceanAdvertiserInfo = new OceanAdvertiserInfo();
                    oceanAdvertiserInfo.setAdvertiserId(queryAdvAcctInfoRespVo.getAdvertiserId());
                    oceanAdvertiserInfo.setAdvertiserName(queryAdvAcctInfoRespVo.getAdvertiserName());
                    oceanAdvertiserInfo.setAdvertiserStatus(queryAdvAcctInfoRespVo.getAdvertiserStatus());
                    oceanAdvertiserInfo.setAdvCompanyId(queryAdvAcctInfoRespVo.getAdvCompanyId());
                    oceanAdvertiserInfo.setAdvCompanyName(queryAdvAcctInfoRespVo.getAdvCompanyName());
                    oceanAdvertiserInfo.setAdCreateTime(queryAdvAcctInfoRespVo.getCreateTime());
                    oceanAdvertiserInfo.setBindTime(queryAdvAcctInfoRespVo.getBindTime());
                    oceanAdvertiserInfo.setCollaborators(queryAdvAcctInfoRespVo.getCollaborators());
                    oceanAdvertiserInfo.setContactName(queryAdvAcctInfoRespVo.getContactName());
                    oceanAdvertiserInfo.setFirstAgentCompanyId(queryAdvAcctInfoRespVo.getFirstAgentCompanyId());
                    oceanAdvertiserInfo.setFirstAgentCompanyName(queryAdvAcctInfoRespVo.getFirstAgentCompanyName());
                    oceanAdvertiserInfo.setFirstAgentId(queryAdvAcctInfoRespVo.getFirstAgentId());
                    oceanAdvertiserInfo.setFirstAgentName(queryAdvAcctInfoRespVo.getFirstAgentName());
                    oceanAdvertiserInfo.setFirstIndustryName(queryAdvAcctInfoRespVo.getFirstIndustryName());
                    oceanAdvertiserInfo.setSecondIndustryName(queryAdvAcctInfoRespVo.getSecondIndustryName());
                    oceanAdvertiserInfo.setSaleId(queryAdvAcctInfoRespVo.getSaleId());
                    oceanAdvertiserInfo.setSaleName(queryAdvAcctInfoRespVo.getSaleName());
                    oceanAdvertiserInfo.setSelfOperationTag(queryAdvAcctInfoRespVo.getSelfOperationTag());
                    oceanAdvertiserInfo.setAuthExpireDate(queryAdvAcctInfoRespVo.getAuthExpireDate());
                    oceanAdvertiserInfo.setCustomerSaleName(queryAdvAcctInfoRespVo.getCustomerSaleName());
                    oceanAdvertiserInfo.setOptimizerId(queryAdvAcctInfoRespVo.getOptimizerId());
                    oceanAdvertiserInfo.setOptimizerName(queryAdvAcctInfoRespVo.getOptimizerName());
                    oceanAdvertiserInfo.setBrandOptimizerId(queryAdvAcctInfoRespVo.getBrandOptimizerId());
                    oceanAdvertiserInfo.setBrandOptimizerName(queryAdvAcctInfoRespVo.getBrandOptimizerName());
                    oceanAdvertiserInfo.setBrandCollaborators(queryAdvAcctInfoRespVo.getBrandCollaborators());
                    OceanAdvertiserInfo existOceanAdvertiserInfo = this.getOne(new LambdaQueryWrapper<>(OceanAdvertiserInfo.class).eq(OceanAdvertiserInfo::getAdvertiserId, queryAdvAcctInfoRespVo.getAdvertiserId()).eq(OceanAdvertiserInfo::getDeleted, 1));
                    if (existOceanAdvertiserInfo != null) {
                        oceanAdvertiserInfo.setId(existOceanAdvertiserInfo.getId());
                    }
                    this.saveOrUpdate(oceanAdvertiserInfo);
                    // 保存钱包和账户关联信息
                    WalletOceanAdvertiserRelation walletOceanAdvertiserRelation = new WalletOceanAdvertiserRelation();
                    walletOceanAdvertiserRelation.setWalletAcctInfoId(walletAcctInfo.getId());
                    walletOceanAdvertiserRelation.setOceanAdvertiserInfoId(oceanAdvertiserInfo.getId());
                    WalletOceanAdvertiserRelation walletOceanAdvertiserRelation1 = walletOceanAdvertiserRelationMapper.selectOne(new LambdaQueryWrapper<>(WalletOceanAdvertiserRelation.class).eq(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId, oceanAdvertiserInfo.getId()).eq(WalletOceanAdvertiserRelation::getDeleted, 1));
                    if (walletOceanAdvertiserRelation1 != null){
                        walletOceanAdvertiserRelation.setId(walletOceanAdvertiserRelation1.getId());
                        walletOceanAdvertiserRelationMapper.updateById(walletOceanAdvertiserRelation);
                    } else {
                        walletOceanAdvertiserRelationMapper.insert(walletOceanAdvertiserRelation);
                    }
                });
            });
        });
        return true;
    }

    @Override
    @Async
    public void syncTask() {
        // 获取所有公司id
        List<Corporate> corporateList = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1));
        corporateList.forEach(corporate -> {
            this.syncOceanAdvertiserInfo(corporate.getId());
        });
    }

    @Override
    public Page<QueryOceanAdvertiserInfoRespVo> findById(Long corporateId,Long walletId, Integer pageIndex, Integer pageSize) {
        if (pageIndex == 1){
            // 获取钱包信息
            WalletAcctInfo walletAcctInfo = walletAcctInfoMapper.selectOne(new LambdaQueryWrapper<>(WalletAcctInfo.class).eq(WalletAcctInfo::getWalletId, walletId).eq(WalletAcctInfo::getDeleted, 1));
            if (walletAcctInfo == null){
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"钱包不存在");
            }
            String token = "";
            int acctType = 1; // 1.ad 2.千川
            //获取巨量token
            List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList  = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(walletAcctInfo.getAgentId(), "OCEAN_AD");
            if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, walletAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
            }
            if(StringUtils.isEmpty(token)){
                oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(walletAcctInfo.getAgentId(), "OCEAN_QIANCHUAN");
                if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, walletAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                    acctType = 2;
                }
            }
            // 获取代理商token
            if (StringUtils.isEmpty(token)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取巨量授权token失败");
            }
            // 获取账户信息
            LambdaQueryWrapper<AcctTypeInfo> acctTypeInfoQueryWrapper = new LambdaQueryWrapper<>();
            acctTypeInfoQueryWrapper.eq(AcctTypeInfo::getDeleted, 1)
                    .eq(AcctTypeInfo::getAgentId, walletAcctInfo.getAgentId());
            if (acctType == 1){
                acctTypeInfoQueryWrapper.in(AcctTypeInfo::getAcctClassTypeId, 4L,7L);
            } else {
                acctTypeInfoQueryWrapper.in(AcctTypeInfo::getAcctClassTypeId, 5L);
            }
            List<AcctTypeInfo> acctTypeInfo = acctTypeInfoMapper.selectList(acctTypeInfoQueryWrapper);
            if (CollectionUtils.isEmpty(acctTypeInfo)){
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"获取账户id失败");
            }
            // 同步巨量账户信息
            Result<List<OceanWalletAccountRelationRespVo>> walletAccountRelationList = oceanWalletFeigenService.getWalletAccountRelationList(token, acctTypeInfo.get(0).getAcctId(), "AGENT", walletAcctInfo.getWalletId());
            if (!walletAccountRelationList.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取钱包信息失败");
            }
            List<OceanWalletAccountRelationRespVo> oceanWalletAccountRelationRespVoList = walletAccountRelationList.getData();
            if (CollectionUtils.isEmpty(oceanWalletAccountRelationRespVoList) && acctType == 1 && walletAcctInfo.getBusinessLines().equals("ECP")) {
                // 获取千川账户信息
                oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(walletAcctInfo.getAgentId(), "OCEAN_QIANCHUAN");
                if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, walletAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                    acctType = 2;
                }
                if (StringUtils.isEmpty(token)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取巨量授权token失败");
                }
                // 获取账户信息
                LambdaQueryWrapper<AcctTypeInfo> acctTypeInfoQueryWrapper1 = new LambdaQueryWrapper<>();
                acctTypeInfoQueryWrapper1.eq(AcctTypeInfo::getDeleted, 1)
                        .eq(AcctTypeInfo::getAgentId, walletAcctInfo.getAgentId())
                        .in(AcctTypeInfo::getAcctClassTypeId, 5L);
                List<AcctTypeInfo> acctTypeInfo1 = acctTypeInfoMapper.selectList(acctTypeInfoQueryWrapper1);
                if (CollectionUtils.isEmpty(acctTypeInfo1)){
                    throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"获取账户id失败");
                }
                // 同步巨量账户信息
                walletAccountRelationList = oceanWalletFeigenService.getWalletAccountRelationList(token, acctTypeInfo1.get(0).getAcctId(), "AGENT", walletAcctInfo.getWalletId());
                if (!walletAccountRelationList.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取钱包信息失败");
                }
                oceanWalletAccountRelationRespVoList = walletAccountRelationList.getData();
                if (CollectionUtils.isEmpty(oceanWalletAccountRelationRespVoList)){
                    return null;
                }
            }
            int batchSize = 50;
            List<QueryAdvAcctInfoRespVo> queryAdvAcctInfoRespVoList = new ArrayList<>();
            for (int i = 0; i < oceanWalletAccountRelationRespVoList.size(); i += batchSize) {
                int end = Math.min(oceanWalletAccountRelationRespVoList.size(), i + batchSize);
                Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, oceanWalletAccountRelationRespVoList.subList(i, end).stream().map(OceanWalletAccountRelationRespVo::getAdvId).distinct().collect(Collectors.toList()));
                if (!queryAccountInfos.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户信息失败");
                }
                if(CollectionUtil.isNotEmpty(queryAccountInfos.getData())){
                    queryAdvAcctInfoRespVoList.addAll(queryAccountInfos.getData());
                }
            }
            // 当兵ad获取不到账户信息，且钱包业务线支持千川时，尝试获取千川的账户信息
            if (acctType == 1 && CollectionUtil.isEmpty(queryAdvAcctInfoRespVoList) && walletAcctInfo.getBusinessLines().contains("ECP")){
                oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(walletAcctInfo.getAgentId(), "OCEAN_QIANCHUAN");
                if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, walletAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                }
                for (int i = 0; i < oceanWalletAccountRelationRespVoList.size(); i += batchSize) {
                    if (StringUtils.isEmpty(token)){
                        break;
                    }
                    int end = Math.min(oceanWalletAccountRelationRespVoList.size(), i + batchSize);
                    Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, oceanWalletAccountRelationRespVoList.subList(i, end).stream().map(OceanWalletAccountRelationRespVo::getAdvId).distinct().collect(Collectors.toList()));
                    if (!queryAccountInfos.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户信息失败");
                    }
                    if(CollectionUtil.isNotEmpty(queryAccountInfos.getData())){
                        queryAdvAcctInfoRespVoList.addAll(queryAccountInfos.getData());
                    }
                }
            }
            queryAdvAcctInfoRespVoList.forEach(queryAdvAcctInfoRespVo -> {
                OceanAdvertiserInfo oceanAdvertiserInfo = new OceanAdvertiserInfo();
                oceanAdvertiserInfo.setAdvertiserId(queryAdvAcctInfoRespVo.getAdvertiserId());
                oceanAdvertiserInfo.setAdvertiserName(queryAdvAcctInfoRespVo.getAdvertiserName());
                oceanAdvertiserInfo.setAdvertiserStatus(queryAdvAcctInfoRespVo.getAdvertiserStatus());
                oceanAdvertiserInfo.setAdvCompanyId(queryAdvAcctInfoRespVo.getAdvCompanyId());
                oceanAdvertiserInfo.setAdvCompanyName(queryAdvAcctInfoRespVo.getAdvCompanyName());
                oceanAdvertiserInfo.setAdCreateTime(queryAdvAcctInfoRespVo.getCreateTime());
                oceanAdvertiserInfo.setBindTime(queryAdvAcctInfoRespVo.getBindTime());
                oceanAdvertiserInfo.setCollaborators(queryAdvAcctInfoRespVo.getCollaborators());
                oceanAdvertiserInfo.setContactName(queryAdvAcctInfoRespVo.getContactName());
                oceanAdvertiserInfo.setFirstAgentCompanyId(queryAdvAcctInfoRespVo.getFirstAgentCompanyId());
                oceanAdvertiserInfo.setFirstAgentCompanyName(queryAdvAcctInfoRespVo.getFirstAgentCompanyName());
                oceanAdvertiserInfo.setFirstAgentId(queryAdvAcctInfoRespVo.getFirstAgentId());
                oceanAdvertiserInfo.setFirstAgentName(queryAdvAcctInfoRespVo.getFirstAgentName());
                oceanAdvertiserInfo.setFirstIndustryName(queryAdvAcctInfoRespVo.getFirstIndustryName());
                oceanAdvertiserInfo.setSecondIndustryName(queryAdvAcctInfoRespVo.getSecondIndustryName());
                oceanAdvertiserInfo.setSaleId(queryAdvAcctInfoRespVo.getSaleId());
                oceanAdvertiserInfo.setSaleName(queryAdvAcctInfoRespVo.getSaleName());
                oceanAdvertiserInfo.setSelfOperationTag(queryAdvAcctInfoRespVo.getSelfOperationTag());
                oceanAdvertiserInfo.setAuthExpireDate(queryAdvAcctInfoRespVo.getAuthExpireDate());
                oceanAdvertiserInfo.setCustomerSaleName(queryAdvAcctInfoRespVo.getCustomerSaleName());
                oceanAdvertiserInfo.setOptimizerId(queryAdvAcctInfoRespVo.getOptimizerId());
                oceanAdvertiserInfo.setOptimizerName(queryAdvAcctInfoRespVo.getOptimizerName());
                oceanAdvertiserInfo.setBrandOptimizerId(queryAdvAcctInfoRespVo.getBrandOptimizerId());
                oceanAdvertiserInfo.setBrandOptimizerName(queryAdvAcctInfoRespVo.getBrandOptimizerName());
                oceanAdvertiserInfo.setBrandCollaborators(queryAdvAcctInfoRespVo.getBrandCollaborators());
                OceanAdvertiserInfo existOceanAdvertiserInfo = this.getOne(new LambdaQueryWrapper<>(OceanAdvertiserInfo.class).eq(OceanAdvertiserInfo::getAdvertiserId, queryAdvAcctInfoRespVo.getAdvertiserId()).eq(OceanAdvertiserInfo::getDeleted, 1));
                if (existOceanAdvertiserInfo != null) {
                    oceanAdvertiserInfo.setId(existOceanAdvertiserInfo.getId());
                }
                this.saveOrUpdate(oceanAdvertiserInfo);
                // 保存钱包和账户关联信息
                WalletOceanAdvertiserRelation walletOceanAdvertiserRelation = new WalletOceanAdvertiserRelation();
                walletOceanAdvertiserRelation.setWalletAcctInfoId(walletAcctInfo.getId());
                walletOceanAdvertiserRelation.setOceanAdvertiserInfoId(oceanAdvertiserInfo.getId());
                WalletOceanAdvertiserRelation walletOceanAdvertiserRelation1 = walletOceanAdvertiserRelationMapper.selectOne(new LambdaQueryWrapper<>(WalletOceanAdvertiserRelation.class).eq(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId, oceanAdvertiserInfo.getId()).eq(WalletOceanAdvertiserRelation::getDeleted, 1));
                if (walletOceanAdvertiserRelation1 != null){
                    walletOceanAdvertiserRelation.setId(walletOceanAdvertiserRelation1.getId());
                    walletOceanAdvertiserRelationMapper.updateById(walletOceanAdvertiserRelation);
                } else {
                    walletOceanAdvertiserRelationMapper.insert(walletOceanAdvertiserRelation);
                }
            });
        }
        return oceanAdvertiserInfoMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, walletId, null);
    }

    @Override
    public Page<QueryOceanAdvertiserInfoRespVo> findPage(Long corporateId, Long walletId, List<Long> walletIds, Integer pageIndex, Integer pageSize) {
        return oceanAdvertiserInfoMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, walletId, walletIds);
    }
}
