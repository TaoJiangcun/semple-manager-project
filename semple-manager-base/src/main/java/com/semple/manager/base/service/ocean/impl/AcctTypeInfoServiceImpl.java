package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.*;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AcctTypeInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAcctTypeFixedAcctReqVo;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoPageRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoRespVo;
import com.semple.manager.feign.out.OceanAdAgentAccountAdminFeigenService;
import com.semple.manager.out.vo.req.OceanAdGetAgentInfoReqVo;
import com.semple.manager.out.vo.resp.OceanAdAgentInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName AcctTypeInfoServiceImpl
 * @Description 账户分类业务实现类
 * @Author aofaming
 * @Date 2024/7/8 18:10
 * @Version 1.0
 */
@Slf4j
@Service
public class AcctTypeInfoServiceImpl implements AcctTypeInfoService {

    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;

    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    @Autowired
    private AcctTypeRuleInfoMapper acctTypeRuleInfoMapper;

    @Autowired
    private AcctTypeClassInfoMapper acctTypeClassInfoMapper;

    @Autowired
    private IndustryClassInfoMapper industryClassInfoMapper;
    @Autowired
    private IndustryClassRuleInfoMapper industryClassRuleInfoMapper;

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    @Autowired
    private OneStopAuthInfoMapper oneStopAuthInfoMapper;

    @Autowired
    private DistributionModeMapper distributionModeMapper;

    @Autowired
    private OceanAdAgentAccountAdminFeigenService oceanAdAgentAccountAdminFeigenService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private AgentInfoServiceImpl agentInfoService;

    @Override
    public boolean add(List<AcctTypeInfo> acctTypeInfos, String createBy, Long corporateId) {
        // 判断当前提交账户分类名称是否重复
        Set<String> acctTypeNameSet = acctTypeInfos.stream().map(AcctTypeInfo::getAcctTypeName).collect(Collectors.toSet());
        if (acctTypeNameSet.size() != acctTypeInfos.size()) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前提交账户分类名称重复");
        }

        // 判断代理商所属平台，
        AgentInfo agentInfo = agentInfoMapper.selectById(acctTypeInfos.get(0).getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到代理商信息");
        }

        //公司下代理商id
        List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, null);

        // 判断同企业下，账户分类id名称重复
        acctTypeInfos.forEach(
                acctTypeInfo -> {
                    LambdaQueryWrapper<AcctTypeInfo> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.in(AcctTypeInfo::getAgentId, agentIds)
                            .and(i -> i.eq(AcctTypeInfo::getAcctId, acctTypeInfo.getAcctId())
                                    .or().eq(AcctTypeInfo::getAcctTypeName, acctTypeInfo.getAcctTypeName()));
                    if (acctTypeInfoMapper.selectCount(queryWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一企业下，存在相同的账户分类名称和id");
                    }

                    if (agentInfo.getPlatformId().equals(GlobalConstant.PLATFORM_OCEAN_ID) && agentInfo.getAgentType() == 1) {
                        // 调用巨量接口判断账户分类名称和id是否正确
                        // 判断账户分类类型
                        AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.selectById(acctTypeInfo.getAcctClassTypeId());
                        if (acctTypeClassInfo == null) {
                            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "账户分类类型不存在");
                        }

                        String authTypeCode = null;
                        String redisKey = null;
                        if (acctTypeClassInfo.getAcctTypeClassName().contains("巨量广告")
                                || acctTypeClassInfo.getAcctTypeClassName().contains("本地推")
                                || acctTypeClassInfo.getAcctTypeClassName().contains("巨量星图")
                        ) {
                            authTypeCode = "OCEAN_AD";
                            redisKey = RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY;

                        } else if (acctTypeClassInfo.getAcctTypeClassName().contains("巨量千川")) {
                            authTypeCode = "OCEAN_QIANCHUAN";
                            redisKey = RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY;
                        } else {
                            log.error("巨量accessToken为空0");
                            throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_NOT_EXIST);
                        }

                        LambdaQueryWrapper<OneStopAuthInfo> oneStopAuthInfoWrapper = new LambdaQueryWrapper<>();
                        oneStopAuthInfoWrapper.eq(OneStopAuthInfo::getAgentId, acctTypeInfo.getAgentId())
                                .eq(OneStopAuthInfo::getAuthTypeCode, authTypeCode);
                        OneStopAuthInfo ocean = oneStopAuthInfoMapper.selectOne(oneStopAuthInfoWrapper);
                        if (ocean == null) {
                            throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_NOT_EXIST.getCode(), "未获取到一站式授权信息");
                        }

                        String accessToken = redisUtils.hget(String.format(redisKey, ocean.getAgentId(), ocean.getAccountOwner()), "accessToken");
                        if (!StringUtils.hasLength(accessToken)) {
                            log.error("巨量accessToken为空");
                            throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_NOT_EXIST);
                        }
                        OceanAdGetAgentInfoReqVo oceanAdGetAgentInfoReqVo = new OceanAdGetAgentInfoReqVo();
                        oceanAdGetAgentInfoReqVo.setAgentId(acctTypeInfo.getAcctId());
                        oceanAdGetAgentInfoReqVo.setAccessToken(accessToken);
                        Result<OceanAdAgentInfoRespVo> oceanAgentInfo = oceanAdAgentAccountAdminFeigenService.getAgentInfo(oceanAdGetAgentInfoReqVo);
                        if (!"000000".equals(oceanAgentInfo.getCode())) {
                            log.error("获取巨量代理商信息错误{}", oceanAgentInfo);
                            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取代理商信息失败");
                        }
                        OceanAdAgentInfoRespVo oceanAdAgentInfoRespVo = oceanAgentInfo.getData();
                        if (oceanAdAgentInfoRespVo == null) {
                            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到代理商信息");
                        }
                        if (!oceanAdAgentInfoRespVo.getAgentName().equals(acctTypeInfo.getAcctTypeName())
                                || !oceanAdAgentInfoRespVo.getAgentId().equals(Long.parseLong(acctTypeInfo.getAcctId()))) {
                            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "巨量账户分类信息与巨量平台信息不一致");
                        }
                    }
                    acctTypeInfo.setCreateBy(createBy);
                }
        );
        return acctTypeInfoMapper.insert(acctTypeInfos).size() == 1;
    }

    @Override
    public boolean addOrUpdate(AddAcctTypeFixedAcctReqVo addReqVo, String updateBy) {
        AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectById(addReqVo.getId());
        if (acctTypeInfo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "账户分类不存在， 添加或更新失败");
        }
        acctTypeInfo.setFixedAcctId(addReqVo.getFixedAcctId());
        acctTypeInfo.setFixedAcctName(addReqVo.getFixedAcctName());
        return acctTypeInfoMapper.updateById(acctTypeInfo)==1;
    }

    @Override
    @Transactional
    public Integer delete(Long id, String updateBy) {
        // 获取账户分类信息
        AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectById(id);
        if (acctTypeInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "账户分类不存在， 删除失败");
        }
        // 判断账户分类是否有关联的广告账户
        LambdaQueryWrapper<AdvertiserAcctInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdvertiserAcctInfo::getAcctTypeId, acctTypeInfo.getId()).eq(AdvertiserAcctInfo::getDeleted, 1);
        if (advertiserAcctInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "账户分类下存在关联的广告账户，不能删除");
        }
        // 删除账户分类下，所有的账户分类规则
        LambdaQueryWrapper<AcctTypeRuleInfo> acctTypeRuleInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        acctTypeRuleInfoLambdaQueryWrapper.eq(AcctTypeRuleInfo::getAcctTypeId, acctTypeInfo.getId());
        List<AcctTypeRuleInfo> acctTypeRuleInfos = acctTypeRuleInfoMapper.selectList(acctTypeRuleInfoLambdaQueryWrapper);
        if (!acctTypeRuleInfos.isEmpty()){
            List<Long> acctTypeRuleIds = acctTypeRuleInfos.stream().map(AcctTypeRuleInfo::getId).collect(Collectors.toList());
            log.info("删除账户分类规则ids{}", acctTypeRuleIds);
            LambdaUpdateWrapper<AcctTypeRuleInfo> acctTypeRuleInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            acctTypeRuleInfoLambdaUpdateWrapper.in(AcctTypeRuleInfo::getId, acctTypeRuleIds)
                    .set(AcctTypeRuleInfo::getDeleted, 0)
                    .set(AcctTypeRuleInfo::getUpdateBy, updateBy)
                    .set(AcctTypeRuleInfo::getUpdateTime, new Date());
            acctTypeRuleInfoMapper.update(acctTypeRuleInfoLambdaUpdateWrapper);
            // 删除账户分类规则下的行业分类
            LambdaQueryWrapper<IndustryClassInfo> industryClassInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
            industryClassInfoLambdaQueryWrapper.in(IndustryClassInfo::getAcctTypeRuleId, acctTypeRuleIds);
            List<IndustryClassInfo> industryClassInfos = industryClassInfoMapper.selectList(industryClassInfoLambdaQueryWrapper);
            if (!industryClassInfos.isEmpty()){
                List<Long> industryClassIds = industryClassInfos.stream().map(IndustryClassInfo::getId).collect(Collectors.toList());
                LambdaUpdateWrapper<IndustryClassInfo> industryClassInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                industryClassInfoLambdaUpdateWrapper.in(IndustryClassInfo::getId, industryClassIds)
                        .set(IndustryClassInfo::getDeleted, 0)
                        .set(IndustryClassInfo::getUpdateBy, updateBy)
                        .set(IndustryClassInfo::getUpdateTime, new Date());
                industryClassInfoMapper.update(industryClassInfoLambdaUpdateWrapper);
                // 删除行业分类下的规则
                LambdaUpdateWrapper<IndustryClassRuleInfo> industryClassRuleInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                industryClassRuleInfoLambdaUpdateWrapper.in(IndustryClassRuleInfo::getIndustryClassId, industryClassIds)
                        .set(IndustryClassRuleInfo::getDeleted, 0)
                        .set(IndustryClassRuleInfo::getUpdateBy, updateBy)
                        .set(IndustryClassRuleInfo::getUpdateTime, new Date());
                industryClassRuleInfoMapper.update(industryClassRuleInfoLambdaUpdateWrapper);
            }

        }
        // 删除账户分类下的投放规则
        LambdaUpdateWrapper<DistributionMode> distributionModeLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        distributionModeLambdaUpdateWrapper.eq(DistributionMode::getAcctTypeId, acctTypeInfo.getId())
                .set(DistributionMode::getDeleted, 0)
                .set(DistributionMode::getUpdateBy, updateBy)
                .set(DistributionMode::getUpdateTime, new Date());
        distributionModeMapper.update(distributionModeLambdaUpdateWrapper);
        LambdaUpdateWrapper<AcctTypeInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AcctTypeInfo::getId, id)
                .set(AcctTypeInfo::getDeleted, 0)
                .set(AcctTypeInfo::getUpdateBy, updateBy);
        return acctTypeInfoMapper.update(updateWrapper);
    }

    @Override
    public Page<QueryAcctTypeInfoPageRespVo> findPage(Integer pageIndex, Integer pageSize, Long agentId, String acctTypeName) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<AcctTypeInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted",1)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(acctTypeName)){
            queryWrapper.like("t.acct_type_name", acctTypeName);
        }
        if (agentId != null && agentId > 0L){
            queryWrapper.eq("t.agent_id", agentId);
        }
        return (Page<QueryAcctTypeInfoPageRespVo>) acctTypeInfoMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()),queryWrapper);
    }

    @Override
    public List<QueryAcctTypeInfoRespVo> findAcctTypeRuleIdIsNull(Long agentId, Integer flag) {
        if (flag.equals(1)){
            return acctTypeInfoMapper.findAcctTypeRuleIdIsNotNull(agentId);
        } else {
         return acctTypeInfoMapper.findDistributionModeIsNotNull(agentId);
        }
    }

    @Override
    public List<QueryAcctTypeInfoRespVo> findAll(Long corporateId, Long agentId, String acctTypeName) {
        QueryWrapper<AcctTypeInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .eq(corporateId != null, "agent_info.corporate_id", corporateId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(acctTypeName)) {
            queryWrapper.like("t.acct_type_name", acctTypeName);
        }
        if (agentId != null && agentId > 0L) {
            queryWrapper.eq("t.agent_id", agentId);
        }
        return acctTypeInfoMapper.findList(queryWrapper);
    }


    @Override
    public List<AcctTypeInfoRespVo> queryByIds(List<Long> ids) {
        return acctTypeInfoMapper.queryByIds(ids);
    }
}

