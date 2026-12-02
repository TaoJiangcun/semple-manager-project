package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.AccountViolationDetailIllegalTypeEnum;
import com.semple.manager.base.enums.AccountViolationDetailStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AccountViolationDetailsService;
import com.semple.manager.base.service.ocean.MessageGroupInfoService;
import com.semple.manager.base.service.ocean.OceanConsumeHistoryService;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.utils.FeishuMsgTemplateUtil;
import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryPointsAccountInfoReqVo;
import com.semple.manager.base.vo.resp.AccountViolationDetailCountRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.base.vo.resp.PointsAccountInfo;
import com.semple.manager.feign.out.*;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestHeader;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年06月13日 10:51
 * @description
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountViolationxDetailsServiceImpl extends ServiceImpl<AccountViolationDetailsMapper, AccountViolationDetails> implements AccountViolationDetailsService {
    private final OceanAdToolsFeigenService oceanAdToolsFeigenService;
    private final AccountViolationDetailsMapper accountViolationsMapper;
    private final OceanAdMaterialApiFeignService oceanAdMaterialApiFeignService;
    private final OceanQianChuanMaterialApiFeignService oceanQianChuanMaterialApiFeignService;
    private final OceanAdPromotionFeignService oceanAdPromotionFeignService;
    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;
    private final AgentInfoMapper agentInfoMapper;
    private final CustomerInfoMapper customerInfoMapper;
    private final AcctTypeInfoMapper acctTypeInfoMapper;
    private final AcctTypeClassInfoMapper acctTypeClassInfoMapper;
    private final OneStopAuthInfoService oneStopAuthInfoService;
    private final RedisUtils redisUtils;
    private final FeishuMsgTemplateUtil feishuMsgTemplateUtil;
    private final WechatMsgTemplateUtil wechatMsgTemplateUtil;
    private final MessageGroupInfoService messageGroupInfoService;
    private final CustomerGroupInfoMapper customerGroupInfoMapper;
    private final CorporateMapper corporateMapper;
    private final CorporateConfigMapper corporateConfigMapper;
    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;
    private final OceanIndustryInfoMapper oceanIndustryInfoMapper;
    private final OceanConsumeHistoryService oceanConsumeHistoryService;
    private final SystemTagInfoMapper systemTagInfoMapper;
    private final OceanAdvertiserInfoMapper oceanAdvertiserInfoMapper;
    private final OceanAdFeignService oceanAdFeignService;
    @Async
    @Override
    public void syncAccountViolationDetails() {
        String lockKey = "account_violation:sync:lock";
        String lockValue = UUID.randomUUID().toString();
        if (!redisUtils.lock(lockKey, lockValue, 30 * 60)) {
            log.info("账户违规明细同步任务正在执行，本次跳过");
            return;
        }

        try {
            // 获取所有公司
            LambdaQueryWrapper<Corporate> corporateLambdaQueryWrapper = new LambdaQueryWrapper<>();
            corporateLambdaQueryWrapper.eq(Corporate::getDeleted, 1);
            List<Corporate> corporateList = corporateMapper.selectList(corporateLambdaQueryWrapper);
            if (CollectionUtils.isEmpty(corporateList)) {
                log.error("未获取公司信息");
                return;
            }

            Map<Long, CorporateConfig> corporateConfigCache = new HashMap<>();
            Map<String, MessageGroupInfoRespVo> messageGroupCache = new HashMap<>();
            Map<String, CustomerGroupInfo> customerGroupCache = new HashMap<>();

            for (Corporate corporate : corporateList) {
                // 获取对应公司下所有代理商
                LambdaQueryWrapper<AgentInfo> agentQueryWrapper = new LambdaQueryWrapper<>();
                agentQueryWrapper.eq(AgentInfo::getCorporateId, corporate.getId()).eq(AgentInfo::getDeleted, 1);
                List<AgentInfo> agentInfos = agentInfoMapper.selectList(agentQueryWrapper);
                if (CollectionUtils.isEmpty(agentInfos)) {
                    log.error("未获取代理商信息,公司id:{}", corporate.getId());
                    continue;
                }

                for (AgentInfo agentInfo : agentInfos) {
                    // 获取代理账户分类类型id
                    List<AcctTypeClassInfo> acctTypeClassInfoIds = acctTypeClassInfoMapper.queryIdByPlatformId(agentInfo.getPlatformId());
                    if (CollectionUtils.isEmpty(acctTypeClassInfoIds)) {
                        log.error("未获取账户分类类型,平台{}", agentInfo.getPlatformId());
                        continue;
                    }

                    for (AcctTypeClassInfo acctTypeClassInfo : acctTypeClassInfoIds) {
                        List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = null;
                        String token = "";
                        String businessLine = "";
                        String authTypeCode = "";
                        // 获取一站式授权信息
                        if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
                            oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_AD");
                            if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                                log.error("未获取一站式授权信息,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                                continue;
                            }
                            token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                            businessLine = acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") ? "AD" : "LOCALAD";
                            authTypeCode = "OCEAN_AD";
                        } else if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量千川")) {
                            oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_QIANCHUAN");
                            if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                                log.error("未获取一站式授权信息,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                                continue;
                            }
                            token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                            businessLine = "QIANCHUAN";
                            authTypeCode = "OCEAN_QIANCHUAN";
                        }
                        if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                            log.error("未获取一站式授权信息,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                            continue;
                        }
                        if (StringUtils.isEmpty(token)) {
                            log.error("未获取token,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                            continue;
                        }

                        List<AdvertiserAcctInfo> advertiserAcctInfos = advertiserAcctInfoMapper.findAdvertiserInfosByAgentIdAndacctTypeClassId(agentInfo.getId(), acctTypeClassInfo.getId());
                        if (CollectionUtils.isEmpty(advertiserAcctInfos)) {
                            log.error("未获取广告主id,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                            continue;
                        }

                        // 获取所有广告账户关联的客户信息
                        List<String> customerIds = advertiserAcctInfos.stream()
                                .map(AdvertiserAcctInfo::getCustId)
                                .filter(StringUtils::isNotBlank)
                                .distinct()
                                .collect(Collectors.toList());
                        Map<String, CustomerInfo> customerInfoMap = new HashMap<>();
                        if (CollectionUtil.isNotEmpty(customerIds)) {
                            List<CustomerInfo> customerInfos = customerInfoMapper.selectList(new LambdaQueryWrapper<>(CustomerInfo.class).in(CustomerInfo::getId, customerIds).eq(CustomerInfo::getDeleted, 1));
                            if (CollectionUtil.isNotEmpty(customerInfos)) {
                                customerInfoMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, customerInfo -> customerInfo, (oldValue, newValue) -> oldValue));
                            }
                        }

                        for (AdvertiserAcctInfo advertiserAcctInfo : advertiserAcctInfos) {
                            Result<List<OceanAdScoreTotalRespVo>> scoreTotalList = oceanAdToolsFeigenService.getScoreTotalList(token, advertiserAcctInfo.getAdvertiserId(), businessLine, String.valueOf(LocalDate.now().getYear()));
                            if (scoreTotalList == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(scoreTotalList.getCode())) {
                                sleepOnApiFailure();
                                log.error("账户累计积分获取失败,agentId={},advertiserId={}", agentInfo.getId(), advertiserAcctInfo.getAdvertiserId());
                                continue;
                            }
                            List<OceanAdScoreTotalRespVo> oceanAdScoreTotalRespVos = scoreTotalList.getData();
                            if (CollectionUtils.isEmpty(oceanAdScoreTotalRespVos)) {
                                continue;
                            }
                            boolean hasPositiveScore = oceanAdScoreTotalRespVos.stream()
                                    .anyMatch(item -> item.getScore() != null && item.getScore() > 0);
                            if (!hasPositiveScore) {
                                continue;
                            }

                            LocalDateTime endTime = LocalDateTime.now();
                            LocalDateTime startTime = LocalDate.now().withDayOfYear(1).atStartOfDay();
                            Result<List<OceanScoreViolationEventRespVo>> scoreViolationEvent = oceanAdToolsFeigenService.getScoreViolationEvent(token, advertiserAcctInfo.getAdvertiserId(), businessLine, DateUtils.localDateTimeToStr(startTime, "yyyy-MM-dd HH:mm:ss"), DateUtils.localDateTimeToStr(endTime, "yyyy-MM-dd HH:mm:ss"));
                            if (scoreViolationEvent == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(scoreViolationEvent.getCode())) {
                                sleepOnApiFailure();
                                log.error("账户违规事件获取失败,agentId={},advertiserId={}", agentInfo.getId(), advertiserAcctInfo.getAdvertiserId());
                                continue;
                            }
                            if (CollectionUtils.isEmpty(scoreViolationEvent.getData())) {
                                continue;
                            }
                            List<Long> eventIds = scoreViolationEvent.getData().stream()
                                    .map(OceanScoreViolationEventRespVo::getEventId)
                                    .filter(Objects::nonNull)
                                    .distinct()
                                    .collect(Collectors.toList());
                            if (CollectionUtils.isEmpty(eventIds)) {
                                continue;
                            }
                            LambdaQueryWrapper<AccountViolationDetails> accountViolationDetailsInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                            accountViolationDetailsInfoLambdaQueryWrapper.eq(AccountViolationDetails::getAdvertiserId, advertiserAcctInfo.getAdvertiserId()).in(AccountViolationDetails::getEventId, eventIds).eq(AccountViolationDetails::getDeleted, 1);
                            List<AccountViolationDetails> accountViolationDetails = this.list(accountViolationDetailsInfoLambdaQueryWrapper);
                            Map<Long, AccountViolationDetails> accountViolationDetailsMap = new HashMap<>();
                            for (AccountViolationDetails accountViolationDetail : accountViolationDetails) {
                                accountViolationDetailsMap.put(accountViolationDetail.getEventId(), accountViolationDetail);
                            }
                            // 获取今年开始时间
                            LocalDateTime startOfYear = LocalDate.now().withDayOfYear(1).atStartOfDay();
                            for (OceanScoreViolationEventRespVo oceanScoreViolationEventRespVo : scoreViolationEvent.getData()) {
                                Integer illegalTypeValue = parseIllegalType(oceanScoreViolationEventRespVo.getIllegalType(), oceanScoreViolationEventRespVo.getEventId());
                                Integer statusValue = parseStatus(oceanScoreViolationEventRespVo.getStatus(), oceanScoreViolationEventRespVo.getEventId());
                                if (illegalTypeValue == null || statusValue == null) {
                                    continue;
                                }
                                BigDecimal score = Objects.equals(AccountViolationDetailStatusEnum.APPEAL.getValue(), statusValue)
                                        ? BigDecimal.ZERO
                                        : Optional.ofNullable(oceanScoreViolationEventRespVo.getScore()).orElse(BigDecimal.ZERO);
                                // 保存违规事件明细
                                AccountViolationDetails accountViolationDetail = accountViolationDetailsMap.get(oceanScoreViolationEventRespVo.getEventId());
                                if (accountViolationDetail == null) {
                                    accountViolationDetail = new AccountViolationDetails();
                                    accountViolationDetail.setCorporateId(agentInfo.getCorporateId());
                                    accountViolationDetail.setAgentId(agentInfo.getId());
                                    accountViolationDetail.setAdvertiserId(advertiserAcctInfo.getAdvertiserId());
                                    accountViolationDetail.setEventId(oceanScoreViolationEventRespVo.getEventId());
                                    accountViolationDetail.setAdId(oceanScoreViolationEventRespVo.getAdId());
                                    accountViolationDetail.setMaterialId(oceanScoreViolationEventRespVo.getMaterialId());
                                    accountViolationDetail.setIllegalType(illegalTypeValue);
                                    accountViolationDetail.setReason(oceanScoreViolationEventRespVo.getRejectReason());
                                    accountViolationDetail.setStatus(statusValue);
                                    accountViolationDetail.setViolationEvidenceImg(oceanScoreViolationEventRespVo.getViolationEvidenceImg());
                                    accountViolationDetail.setScore(score);
                                    String illegalType = "严重违规";
                                    if (accountViolationDetail.getIllegalType() == 1) {
                                        illegalType = "一般违规";
                                    }
                                    accountViolationDetail.setPushTime(DateUtils.strToDateTime(oceanScoreViolationEventRespVo.getCreateTime(), DateUtils.DATETIME_FORMAT));
                                    this.getMaterialUrl(token, businessLine, advertiserAcctInfo.getAdvertiserId(), accountViolationDetail);
                                    this.save(accountViolationDetail);
                                    // 判断推送时间是否为今天
                                    if (!DateUtils.isToday(accountViolationDetail.getPushTime())){
                                        continue;
                                    }
                                    // 判断广告账户是否被禁用，禁用折不发送消息
                                    if(this.adAccountIsDisable(agentInfo.getId(),token,authTypeCode,accountViolationDetail.getAdvertiserId())){
                                        continue;
                                    }
                                    // 统计累计积分
                                    BigDecimal totalScore = getTotalScore(agentInfo.getCorporateId(), accountViolationDetail.getAdvertiserId(), accountViolationDetail.getIllegalType(), startOfYear);
                                    // 获取公司配置信息
                                    CorporateConfig corporateConfig = getCorporateConfig(corporateConfigCache, agentInfo.getCorporateId());
                                    if (corporateConfig == null) {
                                        log.error("违规积分推送,未获取公司配置信息，corporateId:{}", agentInfo.getCorporateId());
                                        continue;
                                    }
                                    String resultUrl = String.format(corporateConfig.getConfig(), accountViolationDetail.getAdvertiserId());
                                    CustomerInfo customerInfo = customerInfoMap.get(advertiserAcctInfo.getCustId());
                                    // 为今天，根据事件状态发送飞书消息
                                    if(accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.VALID.getValue())||accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.ONAPPEAL.getValue())){
                                        // 发送积分扣除飞书消息
                                        // 统计广告账户违规事件历史积分
                                        MessageGroupInfoRespVo messageGroupInfoRespVo = getMessageGroup(messageGroupCache, agentInfo.getCorporateId(), "积分扣除提醒");
                                        if (messageGroupInfoRespVo == null) {
                                            log.info("未获取积分扣除提醒群组信息，corporateId:{},发送飞书消息失败", agentInfo.getCorporateId());
                                            continue;
                                        }
                                        feishuMsgTemplateUtil.pointsDeduction(agentInfo.getCorporateId(),agentInfo.getAgentName(), messageGroupInfoRespVo.getGroupId(), advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), accountViolationDetail.getAdId(), accountViolationDetail.getMaterialId(), customerInfo != null ?customerInfo.getCustName():"", accountViolationDetail.getScore(), totalScore, illegalType, accountViolationDetail.getReason(), accountViolationDetail.getEventId(), accountViolationDetail.getMaterialUrl(), resultUrl);
                                        // 获取客户群信息
                                        if (customerInfo != null){
                                            CustomerGroupInfo customerGroupInfo = getCustomerGroup(customerGroupCache, customerInfo);
                                            if (customerGroupInfo != null) {
                                                wechatMsgTemplateUtil.pointsDeduction(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(), advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), customerInfo.getCustName(), accountViolationDetail.getAdId(), accountViolationDetail.getMaterialId(), accountViolationDetail.getScore(), totalScore, illegalType, accountViolationDetail.getReason(), accountViolationDetail.getEventId(), accountViolationDetail.getMaterialUrl());
                                            } else {
                                                log.info("账户违规同步未获取客户群信息,custId={}", customerInfo.getId());
                                            }
                                        }
                                    } else if(accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.APPEAL.getValue())||accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.FAILAPPEAL.getValue())){
                                        // 发送申述状态变更飞书消息
                                        MessageGroupInfoRespVo messageGroupInfoRespVo = getMessageGroup(messageGroupCache, agentInfo.getCorporateId(), "申诉状态变更提醒");
                                        if (messageGroupInfoRespVo == null) {
                                            log.info("未获取申诉状态变更提醒群组信息，corporateId:{},发送飞书消息失败", agentInfo.getCorporateId());
                                            continue;
                                        }
                                        String status = "申诉成功";
                                        if (accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.FAILAPPEAL.getValue())) {
                                            status = "申诉失败";
                                        }
                                        feishuMsgTemplateUtil.appealStatus(agentInfo.getCorporateId(), agentInfo.getAgentName(),messageGroupInfoRespVo.getGroupId(),
                                                advertiserAcctInfo!=null?advertiserAcctInfo.getAdvertiserName():"", advertiserAcctInfo!=null?advertiserAcctInfo.getAdvertiserId():accountViolationDetail.getAdvertiserId(), customerInfo != null ?customerInfo.getCustName():"",
                                                accountViolationDetail.getScore(),totalScore, accountViolationDetail.getAdId(), parseMaterialId(accountViolationDetail.getMaterialId()),
                                                accountViolationDetail.getEventId(), illegalType, status, resultUrl);
                                        if (customerInfo != null){
                                            // 获取客户群信息
                                            CustomerGroupInfo customerGroupInfo = getCustomerGroup(customerGroupCache, customerInfo);
                                            if (customerGroupInfo != null) {
                                                wechatMsgTemplateUtil.appealStatus(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(), agentInfo.getAgentName(), advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), customerInfo.getCustName(),
                                                        accountViolationDetail.getScore(), totalScore, accountViolationDetail.getAdId(), parseMaterialId(accountViolationDetail.getMaterialId()),
                                                        accountViolationDetail.getEventId(), illegalType, status);
                                            } else {
                                                log.info("账户违规同步未获取客户群信息,custId={}", customerInfo.getId());
                                            }
                                        }

                                    }
                                } else {
                                    boolean statusChanged = !Objects.equals(accountViolationDetail.getStatus(), statusValue);
                                    BigDecimal oldScore = accountViolationDetail.getScore();
                                    boolean scoreChanged = oldScore == null || oldScore.compareTo(score) != 0;
                                    if (!statusChanged && !scoreChanged) {
                                        continue;
                                    }
                                    accountViolationDetail.setCorporateId(agentInfo.getCorporateId());
                                    accountViolationDetail.setAgentId(agentInfo.getId());
                                    accountViolationDetail.setAdvertiserId(advertiserAcctInfo.getAdvertiserId());
                                    accountViolationDetail.setEventId(oceanScoreViolationEventRespVo.getEventId());
                                    accountViolationDetail.setAdId(oceanScoreViolationEventRespVo.getAdId());
                                    accountViolationDetail.setMaterialId(oceanScoreViolationEventRespVo.getMaterialId());
                                    accountViolationDetail.setReason(oceanScoreViolationEventRespVo.getRejectReason());
                                    accountViolationDetail.setIllegalType(illegalTypeValue);
                                    accountViolationDetail.setStatus(statusValue);
                                    accountViolationDetail.setScore(score);
                                    accountViolationDetail.setPushTime(DateUtils.strToDateTime(oceanScoreViolationEventRespVo.getCreateTime(), DateUtils.DATETIME_FORMAT));
                                    this.updateById(accountViolationDetail);
                                    if (!statusChanged) {
                                        continue;
                                    }
                                    // 当消息为今天，且状态为申诉成功或失败时推送飞书消息
                                    // 判断推送时间是否为今天
                                    if (!DateUtils.isToday(accountViolationDetail.getPushTime())){
                                        continue;
                                    }
                                    String illegalType = "严重违规";
                                    if (accountViolationDetail.getIllegalType() == 1) {
                                        illegalType = "一般违规";
                                    }
                                    // 判断广告账户是否被禁用，禁用折不发送消息
                                    if(this.adAccountIsDisable(agentInfo.getId(),token,authTypeCode,accountViolationDetail.getAdvertiserId())){
                                        continue;
                                    }
                                    // 统计累计积分
                                    BigDecimal totalScore = getTotalScore(agentInfo.getCorporateId(), accountViolationDetail.getAdvertiserId(), accountViolationDetail.getIllegalType(), startOfYear);
                                    // 获取公司配置信息
                                    CorporateConfig corporateConfig = getCorporateConfig(corporateConfigCache, agentInfo.getCorporateId());
                                    if (corporateConfig == null) {
                                        log.error("违规积分推送,未获取公司配置信息，corporateId:{}", agentInfo.getCorporateId());
                                        continue;
                                    }
                                    String resultUrl = String.format(corporateConfig.getConfig(), accountViolationDetail.getAdvertiserId());
                                    CustomerInfo customerInfo = customerInfoMap.get(advertiserAcctInfo.getCustId());
                                    if(accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.APPEAL.getValue())||accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.FAILAPPEAL.getValue())){
                                        // 发送申述状态变更飞书消息
                                        MessageGroupInfoRespVo messageGroupInfoRespVo = getMessageGroup(messageGroupCache, agentInfo.getCorporateId(), "申诉状态变更提醒");
                                        if (messageGroupInfoRespVo == null) {
                                            log.info("未获取申诉状态变更提醒群组信息，corporateId:{},发送飞书消息失败", agentInfo.getCorporateId());
                                            continue;
                                        }
                                        String status = "申诉成功";
                                        if (accountViolationDetail.getStatus().equals(AccountViolationDetailStatusEnum.FAILAPPEAL.getValue())) {
                                            status = "申诉失败";
                                        }
                                        feishuMsgTemplateUtil.appealStatus(agentInfo.getCorporateId(), agentInfo.getAgentName(),messageGroupInfoRespVo.getGroupId(),
                                                advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), customerInfo != null ?customerInfo.getCustName():"",
                                                accountViolationDetail.getScore(),totalScore, accountViolationDetail.getAdId(), parseMaterialId(accountViolationDetail.getMaterialId()),
                                                accountViolationDetail.getEventId(), illegalType, status,resultUrl);
                                        if (customerInfo != null){
                                            // 获取客户群信息
                                            CustomerGroupInfo customerGroupInfo = getCustomerGroup(customerGroupCache, customerInfo);
                                            if (customerGroupInfo != null) {
                                                wechatMsgTemplateUtil.appealStatus(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(), agentInfo.getAgentName(), advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), customerInfo.getCustName(),
                                                        accountViolationDetail.getScore(), totalScore, accountViolationDetail.getAdId(), parseMaterialId(accountViolationDetail.getMaterialId()),
                                                        accountViolationDetail.getEventId(), illegalType, status);
                                            } else {
                                                log.info("账户违规同步未获取客户群信息,custId={}", customerInfo.getId());
                                            }
                                        }

                                    }
                                }
                            }
                        }
                    }
                }
            }
        } finally {
            redisUtils.unlock(lockKey, lockValue);
        }
    }

    @Override
    public Page<AccountViolationDetails> findPage(Long corporateId,Integer pageIndex, Integer pageSize, Long advertiserId, Integer illegalType, Integer status, Long eventId) {
        LambdaQueryWrapper<AccountViolationDetails> accountViolationDetailsInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (illegalType != null) {
            accountViolationDetailsInfoLambdaQueryWrapper.eq(AccountViolationDetails::getIllegalType, illegalType);
        }
        if (status != null) {
            accountViolationDetailsInfoLambdaQueryWrapper.eq(AccountViolationDetails::getStatus, status);
        }
        if (eventId != null) {
            accountViolationDetailsInfoLambdaQueryWrapper.eq(AccountViolationDetails::getEventId, eventId);
        }
        accountViolationDetailsInfoLambdaQueryWrapper.eq(AccountViolationDetails::getAdvertiserId, advertiserId)
                .eq(AccountViolationDetails::getCorporateId, corporateId)
                .eq(AccountViolationDetails::getDeleted, 1)
                .gt(AccountViolationDetails::getScore, 0).orderByDesc(AccountViolationDetails::getPushTime);
        Page<AccountViolationDetails> accountViolationDetailsPage = this.page(new Page<>(pageIndex, pageSize), accountViolationDetailsInfoLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(accountViolationDetailsPage.getRecords())) {
            return accountViolationDetailsPage;
        }
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(corporateId,advertiserId);
        if (advertiserAcctInfo != null) {
            // 获取账户分类类型信息
            AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.queryByAcctTypeId(advertiserAcctInfo.getAcctTypeId());
            if (acctTypeClassInfo != null) {
                accountViolationDetailsPage.getRecords().forEach(accountViolationDetails -> {
                    if (accountViolationDetails.getMaterialId() == null) {
                        return;
                    }
                    if (accountViolationDetails.getMaterialUrlUpdateTime() != null && accountViolationDetails.getMaterialUrlUpdateTime().after(DateUtils.localDateTimeToDate(LocalDateTime.now().minusMinutes(5)))) {
                        return;
                    }
                    List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = null;
                    String token;
                    String businessLine = "AD";
                    // 获取一站式授权信息
                    if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
                        oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advertiserAcctInfo.getAgentId(), "OCEAN_AD");
                        token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advertiserAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                        if (acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
                            businessLine = "LOCALAD";
                        }
                    } else if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量千川")) {
                        oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advertiserAcctInfo.getAgentId(), "OCEAN_QIANCHUAN");
                        token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, advertiserAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                        businessLine = "QIANCHUAN";
                    } else {
                        token = "";
                    }
                    accountViolationDetails.setBusinessLine(businessLine);
                    if (StringUtils.isEmpty(token)) {
                        log.error("未获取到授权token {}", oneStopAuthInfoRespVoList.get(0).getId());
                        return;
                    }
                    this.getMaterialUrl(token, accountViolationDetails.getBusinessLine(), advertiserId, accountViolationDetails);
                    this.updateById(accountViolationDetails);
                });
            }
        }
        return accountViolationDetailsPage;
    }


    private void getMaterialUrl(String token, String businessLine, Long advertiserId, AccountViolationDetails accountViolationDetails) {
        Long materialId = parseMaterialId(accountViolationDetails.getMaterialId());
        if (materialId == null) {
            log.warn("素材id不是数字,跳过素材链接获取,advertiserId={},materialId={}", advertiserId, accountViolationDetails.getMaterialId());
            return;
        }

        List<Long> materialIds = Collections.singletonList(materialId);
        CompletableFuture<Result<List<OceanAdImageMaterialRespVo>>> imageFuture;
        CompletableFuture<Result<List<OceanAdVideoMaterialRespVo>>> videoFuture;
        boolean qianChuan = "QIANCHUAN".equals(businessLine);

        if ("AD".equals(businessLine) || "LOCALAD".equals(businessLine)) {
            imageFuture = CompletableFuture.supplyAsync(() -> oceanAdMaterialApiFeignService.getImageMaterial(token, advertiserId, materialIds));
            videoFuture = CompletableFuture.supplyAsync(() -> oceanAdMaterialApiFeignService.getVideoMaterial(token, advertiserId, materialIds));
        } else if (qianChuan) {
            imageFuture = CompletableFuture.supplyAsync(() -> oceanQianChuanMaterialApiFeignService.getImageMaterial(token, advertiserId, materialIds));
            videoFuture = CompletableFuture.supplyAsync(() -> oceanQianChuanMaterialApiFeignService.getVideoMaterial(token, advertiserId, materialIds));
        } else {
            return;
        }

        try {
            fillImageMaterial(accountViolationDetails, imageFuture.get(), qianChuan);
            fillVideoMaterial(accountViolationDetails, videoFuture.get(), qianChuan);
        } catch (Exception e) {
            log.warn("获取素材信息异常,advertiserId={},materialId={}", advertiserId, materialId, e);
        }
    }

    private void fillImageMaterial(AccountViolationDetails accountViolationDetails, Result<List<OceanAdImageMaterialRespVo>> result, boolean fillFilename) {
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            return;
        }
        OceanAdImageMaterialRespVo material = result.getData().get(0);
        if (material.getUrl() != null) {
            accountViolationDetails.setMaterialUrl(material.getUrl());
            accountViolationDetails.setMaterialUrlUpdateTime(new Date());
            if (fillFilename) {
                accountViolationDetails.setMaterialFilename(material.getFilename());
            }
        }
    }

    private void fillVideoMaterial(AccountViolationDetails accountViolationDetails, Result<List<OceanAdVideoMaterialRespVo>> result, boolean fillFilename) {
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            return;
        }
        OceanAdVideoMaterialRespVo material = result.getData().get(0);
        if (material.getUrl() != null) {
            accountViolationDetails.setMaterialUrl(material.getUrl());
            accountViolationDetails.setMaterialUrlUpdateTime(new Date());
            if (fillFilename) {
                accountViolationDetails.setMaterialFilename(material.getFilename());
            }
        }
    }

    private void sleepOnApiFailure() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("账户违规同步等待重试窗口时被中断", e);
        }
    }

    private Integer parseIllegalType(String illegalTypeCode, Long eventId) {
        AccountViolationDetailIllegalTypeEnum illegalTypeEnum = AccountViolationDetailIllegalTypeEnum.getByCode(illegalTypeCode);
        if (illegalTypeEnum == null) {
            log.warn("账户违规同步跳过未知违规类型,eventId={},illegalType={}", eventId, illegalTypeCode);
            return null;
        }
        return illegalTypeEnum.getValue();
    }

    private Integer parseStatus(String statusCode, Long eventId) {
        AccountViolationDetailStatusEnum statusEnum = AccountViolationDetailStatusEnum.getByCode(statusCode);
        if (statusEnum == null) {
            log.warn("账户违规同步跳过未知状态,eventId={},status={}", eventId, statusCode);
            return null;
        }
        return statusEnum.getValue();
    }

    private BigDecimal getTotalScore(Long corporateId, Long advertiserId, Integer illegalType, LocalDateTime startOfYear) {
        // 累计积分走聚合SQL，避免每条违规事件重复拉全年明细再在内存求和。
        BigDecimal totalScore = accountViolationsMapper.sumScoreByAdvertiserId(
                corporateId,
                advertiserId,
                illegalType,
                java.sql.Timestamp.valueOf(startOfYear)
        );
        return totalScore == null ? BigDecimal.ZERO : totalScore;
    }

    private CorporateConfig getCorporateConfig(Map<Long, CorporateConfig> cache, Long corporateId) {
        if (!cache.containsKey(corporateId)) {
            cache.put(corporateId, corporateConfigMapper.selectOne(new LambdaQueryWrapper<>(CorporateConfig.class)
                    .eq(CorporateConfig::getCorporateId, corporateId)
                    .eq(CorporateConfig::getDeleted, 1)
                    .eq(CorporateConfig::getCorporateConfigTypeId, 5)));
        }
        return cache.get(corporateId);
    }

    private MessageGroupInfoRespVo getMessageGroup(Map<String, MessageGroupInfoRespVo> cache, Long corporateId, String messageType) {
        String cacheKey = corporateId + ":" + messageType;
        if (!cache.containsKey(cacheKey)) {
            cache.put(cacheKey, messageGroupInfoService.queryMessageInfo(corporateId, messageType));
        }
        return cache.get(cacheKey);
    }

    private CustomerGroupInfo getCustomerGroup(Map<String, CustomerGroupInfo> cache, CustomerInfo customerInfo) {
        if (customerInfo == null || StringUtils.isBlank(customerInfo.getId())) {
            return null;
        }
        if (!cache.containsKey(customerInfo.getId())) {
            cache.put(customerInfo.getId(), customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerGroupInfo.class)
                    .eq(CustomerGroupInfo::getCustId, customerInfo.getId())
                    .eq(CustomerGroupInfo::getDeleted, 1)));
        }
        return cache.get(customerInfo.getId());
    }

    private Long parseMaterialId(String materialId) {
        if (!StringUtils.isNumeric(materialId)) {
            return null;
        }
        return Long.valueOf(materialId);
    }

    @Override
    public Page<PointsAccountInfo> queryPointsAccountInfo(QueryPointsAccountInfoReqVo reqVo) {
        Page<PointsAccountInfo> pointsAccountInfoPage = baseMapper.queryPointsAccountInfo(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        if (CollectionUtils.isEmpty(pointsAccountInfoPage.getRecords())){
            return pointsAccountInfoPage;
        }
        // 获取分页的广告账户信息
        List<Long> advertiserIds = pointsAccountInfoPage.getRecords().stream().map(PointsAccountInfo::getAdvertiserId).distinct().collect(Collectors.toList());
        List<AccountViolationDetails> accountViolationDetails = baseMapper.findList(reqVo.getCorporateId(),advertiserIds, reqVo.getStartTime(), reqVo.getEndTime());
        List<AccountViolationDetails> distinctList = new ArrayList<>(accountViolationDetails.stream()
                .collect(Collectors.toMap(
                        AccountViolationDetails::getAdvertiserId,  // 根据 eventId 去重
                        item -> item,                         // value 为对象本身
                        (existing, replacement) -> existing   // 保留第一个，丢弃重复的
                ))
                .values());
        Map<Long, AccountViolationDetails> accountViolationDetailsMap = distinctList.stream().collect(Collectors.toMap(AccountViolationDetails::getAdvertiserId, accountViolationDetail -> accountViolationDetail));
        List<Long> agentIds = accountViolationDetails.stream().map(AccountViolationDetails::getAgentId).distinct().collect(Collectors.toList());
        List<AgentInfo> agentInfos = agentInfoMapper.selectList(new LambdaQueryWrapper<>(AgentInfo.class).in(AgentInfo::getId, agentIds).eq(AgentInfo::getDeleted, 1));
        Map<Long, AgentInfo> agentInfoMap = agentInfos.stream().collect(Collectors.toMap(AgentInfo::getId, agentInfo -> agentInfo));
        // 获取广告账户信息
        List<AdvertiserAcctInfo> advertiserAcctInfos = advertiserAcctInfoMapper.queryListByAdvertiserIdAndCorporateId( advertiserIds,reqVo.getCorporateId());
        if (CollectionUtils.isNotEmpty(advertiserAcctInfos)){
            Map<Long, AdvertiserAcctInfo> advertiserAcctInfoMap = advertiserAcctInfos.stream().collect(Collectors.toMap(AdvertiserAcctInfo::getAdvertiserId, advertiserAcctInfo -> advertiserAcctInfo));
            // 获取广告账户客户信息
            List<String> custIds = advertiserAcctInfos.stream().map(AdvertiserAcctInfo::getCustId).distinct().collect(Collectors.toList());
            List<CustomerInfo> customerInfos = customerInfoMapper.selectList(new LambdaQueryWrapper<>(CustomerInfo.class).in(CustomerInfo::getId, custIds).eq(CustomerInfo::getDeleted, 1));
            Map<String, CustomerInfo> customerInfoMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, customerInfo -> customerInfo));
            // 获取客户负责人信息
            List<String> responsIds = customerInfos.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
            List<SysUser> sysUsers = sysUserMapper.selectList(new LambdaQueryWrapper<>(SysUser.class).in(SysUser::getId, responsIds).eq(SysUser::getDeleted, 1));
            Map<String, SysUser> sysUserMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, sysUser -> sysUser));
            // 获取客户部门信息
            List<String> deptIds = sysUsers.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
            List<SysDept> sysDepts = sysDeptMapper.selectList(new LambdaQueryWrapper<>(SysDept.class).in(SysDept::getId, deptIds).eq(SysDept::getDeleted, 1));
            Map<String, SysDept> sysDeptMap = sysDepts.stream().collect(Collectors.toMap(SysDept::getId, sysDept -> sysDept));
            // 获取账户分类信息
            List<Long> acctTypeIds = advertiserAcctInfos.stream().map(AdvertiserAcctInfo::getAcctTypeId).distinct().collect(Collectors.toList());
            List<AcctTypeInfo> acctTypeInfos = acctTypeInfoMapper.selectList(new LambdaQueryWrapper<>(AcctTypeInfo.class).in(AcctTypeInfo::getId, acctTypeIds).eq(AcctTypeInfo::getDeleted, 1));
            Map<Long, AcctTypeInfo> acctTypeInfoMap = acctTypeInfos.stream().collect(Collectors.toMap(AcctTypeInfo::getId, acctTypeInfo -> acctTypeInfo));
            // 获取一级行业信息
            List<Long> firstIndustryIds = advertiserAcctInfos.stream().map(AdvertiserAcctInfo::getFirstIndustryId).distinct().collect(Collectors.toList());
            List<OceanIndustryInfo> firstIndustryInfos = oceanIndustryInfoMapper.selectList(new LambdaQueryWrapper<>(OceanIndustryInfo.class).in(OceanIndustryInfo::getId, firstIndustryIds).eq(OceanIndustryInfo::getDeleted, 1));
            Map<Long, OceanIndustryInfo> firstIndustryInfoMap = firstIndustryInfos.stream().collect(Collectors.toMap(OceanIndustryInfo::getId, oceanIndustryInfo -> oceanIndustryInfo));
            // 获取二级行业信息
            List<Long> secondIndustryIds = advertiserAcctInfos.stream().map(AdvertiserAcctInfo::getSecondIndustryId).distinct().collect(Collectors.toList());
            List<OceanIndustryInfo> secondIndustryInfos = oceanIndustryInfoMapper.selectList(new LambdaQueryWrapper<>(OceanIndustryInfo.class).in(OceanIndustryInfo::getId, secondIndustryIds).eq(OceanIndustryInfo::getDeleted, 1));
            Map<Long, OceanIndustryInfo> secondIndustryInfoMap = secondIndustryInfos.stream().collect(Collectors.toMap(OceanIndustryInfo::getId, oceanIndustryInfo -> oceanIndustryInfo));
            // 获取系统标签信息
            List<Long> systemTagIds = advertiserAcctInfos.stream().map(AdvertiserAcctInfo::getSystemTagId).distinct().collect(Collectors.toList());
            List<SystemTagInfo> systemTagInfos = systemTagInfoMapper.selectList(new LambdaQueryWrapper<>(SystemTagInfo.class).in(SystemTagInfo::getId, systemTagIds).eq(SystemTagInfo::getDeleted, 1));
            Map<Long, SystemTagInfo> systemTagInfoMap = systemTagInfos.stream().collect(Collectors.toMap(SystemTagInfo::getId, systemTagInfo -> systemTagInfo));
            if (CollectionUtils.isEmpty(pointsAccountInfoPage.getRecords())){
                return pointsAccountInfoPage;
            }
            pointsAccountInfoPage.getRecords().forEach(pointsAccountInfo -> {
                // 统计获取昨日消耗
                pointsAccountInfo.setYesterdayConsumeCount(oceanConsumeHistoryService.getYesterdayConsumeCount(pointsAccountInfo.getAdvertiserId(), accountViolationDetailsMap.get(pointsAccountInfo.getAdvertiserId()).getAgentId()));
                // 获取除今天外近30天的消耗
                pointsAccountInfo.setTo30DaysConsumeCount(oceanConsumeHistoryService.get30DaysConsumeCount(pointsAccountInfo.getAdvertiserId(),accountViolationDetailsMap.get(pointsAccountInfo.getAdvertiserId()).getAgentId()));
                AccountViolationDetailCountRespVo accountViolationDetailCount = this.getAccountViolationDetailCount(reqVo.getCorporateId(),pointsAccountInfo.getAdvertiserId());
                pointsAccountInfo.setMajorViolation(accountViolationDetailCount.getMajorViolationCount());
                pointsAccountInfo.setMinorViolation(accountViolationDetailCount.getMinorViolationCount());
                if (!advertiserAcctInfoMap.containsKey(pointsAccountInfo.getAdvertiserId())||advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()) == null){
                    return;
                }
                pointsAccountInfo.setAgentName(agentInfoMap.get(accountViolationDetailsMap.get(pointsAccountInfo.getAdvertiserId()).getAgentId()).getAgentName());
                pointsAccountInfo.setAdvertiserName(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getAdvertiserName());
                pointsAccountInfo.setAdvertiserSubject(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getAdvertiserSubject());
                pointsAccountInfo.setAcctTypeId(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getAcctTypeId());
                pointsAccountInfo.setAdvertiserSubject(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getAdvertiserSubject());
                pointsAccountInfo.setCustId(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getCustId());
                pointsAccountInfo.setOceanAdvertiserStatus(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getOceanAdvertiserStatus());
                pointsAccountInfo.setFirstIndustryId(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getFirstIndustryId());
                pointsAccountInfo.setSecondIndustryId(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getSecondIndustryId());
                pointsAccountInfo.setSystemTagId(advertiserAcctInfoMap.get(pointsAccountInfo.getAdvertiserId()).getSystemTagId());
                if (acctTypeInfoMap.containsKey(pointsAccountInfo.getAcctTypeId())){
                    pointsAccountInfo.setAcctTypeName(acctTypeInfoMap.get(pointsAccountInfo.getAcctTypeId()).getAcctTypeName());
                }
                if (customerInfoMap.containsKey(pointsAccountInfo.getCustId())){
                    pointsAccountInfo.setCustName(customerInfoMap.get(pointsAccountInfo.getCustId()).getCustName());
                    pointsAccountInfo.setResponsId(customerInfoMap.get(pointsAccountInfo.getCustId()).getResponsId());
                }
                if (pointsAccountInfo.getResponsId() != null && sysUserMap.containsKey(pointsAccountInfo.getResponsId())){
                    pointsAccountInfo.setResponsName(sysUserMap.get(pointsAccountInfo.getResponsId()).getUserName());
                }
                if (pointsAccountInfo.getResponsId() != null && sysDeptMap.containsKey(sysUserMap.get(pointsAccountInfo.getResponsId()).getDeptId())){
                    pointsAccountInfo.setDeptName(sysDeptMap.get(sysUserMap.get(pointsAccountInfo.getResponsId()).getDeptId()).getDeptName());
                }
                if (firstIndustryInfoMap.containsKey(pointsAccountInfo.getFirstIndustryId())){
                    pointsAccountInfo.setFirstIndustryName(firstIndustryInfoMap.get(pointsAccountInfo.getFirstIndustryId()).getIndustryName());
                }
                if (secondIndustryInfoMap.containsKey(pointsAccountInfo.getSecondIndustryId())){
                    pointsAccountInfo.setSecondIndustryName(secondIndustryInfoMap.get(pointsAccountInfo.getSecondIndustryId()).getIndustryName());
                }
                if (systemTagInfoMap.containsKey(pointsAccountInfo.getSystemTagId())){
                    pointsAccountInfo.setSystemTagName(systemTagInfoMap.get(pointsAccountInfo.getSystemTagId()).getSystemTagName());
                }
            });
        } else{
            pointsAccountInfoPage.getRecords().forEach(pointsAccountInfo -> {
                // 统计获取昨日消耗
                pointsAccountInfo.setYesterdayConsumeCount(oceanConsumeHistoryService.getYesterdayConsumeCount(pointsAccountInfo.getAdvertiserId(),agentInfoMap.get(pointsAccountInfo.getAdvertiserId()).getId()));
                // 获取除今天外近30天的消耗
                pointsAccountInfo.setTo30DaysConsumeCount(oceanConsumeHistoryService.get30DaysConsumeCount(pointsAccountInfo.getAdvertiserId(),agentInfoMap.get(pointsAccountInfo.getAdvertiserId()).getId()));
                AccountViolationDetailCountRespVo accountViolationDetailCount = this.getAccountViolationDetailCount(reqVo.getCorporateId(),pointsAccountInfo.getAdvertiserId());
                pointsAccountInfo.setMajorViolation(accountViolationDetailCount.getMajorViolationCount());
                pointsAccountInfo.setMinorViolation(accountViolationDetailCount.getMinorViolationCount());
                pointsAccountInfo.setAgentName(agentInfoMap.get(accountViolationDetailsMap.get(pointsAccountInfo.getAdvertiserId()).getAgentId()).getAgentName());
            });
        }
        return pointsAccountInfoPage;
    }

    @Override
    public AccountViolationDetailCountRespVo getAccountViolationDetailCount(Long corporateId,Long advertiserId) {
        PointsAccountInfo pointsAccountInfo = baseMapper.getCountByAdvertiserId(corporateId,advertiserId);
        AccountViolationDetailCountRespVo accountViolationDetailCountRespVo = new AccountViolationDetailCountRespVo();
        accountViolationDetailCountRespVo.setAdvertiserId(advertiserId);
        accountViolationDetailCountRespVo.setMinorViolationCount(0);
        accountViolationDetailCountRespVo.setMajorViolationCount(0);
        if (pointsAccountInfo == null) {
            return accountViolationDetailCountRespVo;
        }
        if (pointsAccountInfo.getMinorViolation() != null) {
            accountViolationDetailCountRespVo.setMinorViolationCount(pointsAccountInfo.getMinorViolation());
        }
        if (pointsAccountInfo.getMajorViolation() != null) {
            accountViolationDetailCountRespVo.setMajorViolationCount(pointsAccountInfo.getMajorViolation());
        }
        return accountViolationDetailCountRespVo;
    }

    @Override
    public Boolean disableMaterialStatus(Long corporateId,Long advertiserId, Long promotionId, Long materialId) {
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(advertiserId, corporateId);
        if (advertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未录入");
        }
        // 获取账户分类类型信息
        AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.queryByAcctTypeId(advertiserAcctInfo.getAcctTypeId());
        if (acctTypeClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不存在");
        }
        List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = null;
        String token;
        // 获取一站式授权信息
        if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
            oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advertiserAcctInfo.getAgentId(), "OCEAN_AD");
            token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advertiserAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
        } else {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "仅支持巨量广告禁用素材状态");
        }
        if (StringUtils.isEmpty(token)) {
            log.error("未获取到授权token {}", oneStopAuthInfoRespVoList.get(0).getId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未获取到授权token");
        }
        Result<Long> disable = oceanAdPromotionFeignService.updatePromotionStatus(token, advertiserId, promotionId, "DISABLE");
        if (!disable.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "禁用素材失败");
        }
        return true;
    }

    public Boolean deletedMaterialStatus(Long corporateId, Long advertiserId, Long promotionId, Long materialId) {
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(advertiserId, corporateId);
        if (advertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未录入");
        }
        // 获取账户分类类型信息
        AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.queryByAcctTypeId(advertiserAcctInfo.getAcctTypeId());
        if (acctTypeClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不存在");
        }
        List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = null;
        String token;
        // 获取一站式授权信息
        if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
            oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advertiserAcctInfo.getAgentId(), "OCEAN_AD");
            token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advertiserAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
        } else {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "仅支持巨量广告删除素材状态");
        }
        if (StringUtils.isEmpty(token)) {
            log.error("未获取到授权token {}", oneStopAuthInfoRespVoList.get(0).getId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未获取到授权token");
        }
        Result<Boolean> booleanResult = oceanAdPromotionFeignService.deletePromotionMaterial(token, advertiserId, promotionId, materialId);
        if (!booleanResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "删除素材失败");
        }
        return true;
    }

    @Override
    public List<RiskPromotionListRespVo> getRiskPromotionList(Long corporateId, Long advertiserId, Long promotionId, Long materialId) {
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(advertiserId, corporateId);
        if (advertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未录入");
        }
        // 获取账户分类信息
        AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectById(advertiserAcctInfo.getAcctTypeId());
        if (acctTypeInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不存在");
        }
        // 获取账户分类类型信息
        AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.queryByAcctTypeId(advertiserAcctInfo.getAcctTypeId());
        if (acctTypeClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不存在");
        }
        List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = null;
        String token;
        // 获取一站式授权信息
        if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
            oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advertiserAcctInfo.getAgentId(), "OCEAN_AD");
            token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advertiserAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
        } else {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "仅支持巨量广告获取违规素材信息");
        }
        if (StringUtils.isEmpty(token)) {
            log.error("未获取到授权token {}", oneStopAuthInfoRespVoList.get(0).getId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未获取到授权token");
        }
        List<Long> materialIds = new ArrayList<>();
        materialIds.add(materialId);
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(30);
        Result<List<OceanAdRiskPromotionListRespVo>> riskPromotionList = oceanAdToolsFeigenService.getRiskPromotionList(token, Long.valueOf(acctTypeInfo.getAcctId()), materialIds, "AD", DateUtils.localDateTimeToStr(startTime, DateUtils.DATETIME_FORMAT), DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT));
        if (!riskPromotionList.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取违规素材信息失败");
        }
        if (riskPromotionList.getData() == null) {
            return null;
        }
        List<RiskPromotionListRespVo> riskPromotionListRespVoList = new ArrayList<>();
        for (OceanAdRiskPromotionListRespVo riskPromotionListRespVo : riskPromotionList.getData()) {
            RiskPromotionListRespVo riskPromotionListRespVo1 = new RiskPromotionListRespVo();
            riskPromotionListRespVo1.setAdvertiserId(riskPromotionListRespVo.getAdvertiserId());
            riskPromotionListRespVo1.setPromotionId(riskPromotionListRespVo.getPromotionId());
            JSONArray jsonArray = riskPromotionListRespVo.getMaterialList();
            for (int i = 0; i < jsonArray.length(); i++) {
                List<String> riskContentList = new ArrayList<>();
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                JSONArray riskContent = jsonObject.getJSONArray("risk_content");
                for (int j = 0; j < riskContent.length(); j++) {
                    riskContentList.add(riskContent.getString(j));
                }
                riskPromotionListRespVo1.setRiskContent(String.join(",", riskContentList));
            }
            riskPromotionListRespVoList.add(riskPromotionListRespVo1);
        }
        return riskPromotionListRespVoList;
    }

    @Override
    public Boolean pushAccountViolationDetails(Long agentId, JSONObject accountViolationDetailsPushReqVo) {
        if (!"adv.violation.score".equals(accountViolationDetailsPushReqVo.getString("service_label")) && !"adv.violation.score_qianchuan".equals(accountViolationDetailsPushReqVo.getString("service_label"))) {
            return true;
        }
         // 获取代理商信息
        AgentInfo agentInfo = agentInfoMapper.selectById(agentId);
        if (agentInfo == null) {
            log.error("巨量推送积分扣除事件,代理商信息不存在 {}", agentId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商信息不存在");
        }
        AccountViolationDetails accountViolationDetails = new AccountViolationDetails();
        accountViolationDetails.setPushTime(new Date(accountViolationDetailsPushReqVo.getLong("publish_time")));
        String dataStr = accountViolationDetailsPushReqVo.getString("data");
        JSONObject data = new JSONObject(dataStr);
        String contentStr = data.getString("content");
        JSONObject content = new JSONObject(contentStr);
        accountViolationDetails.setAgentId(agentId);
        accountViolationDetails.setCorporateId(agentInfo.getCorporateId());
        accountViolationDetails.setAdvertiserId(content.getLong("advertiser_id"));
        accountViolationDetails.setEventId(content.getLong("event_id"));
        accountViolationDetails.setAdId(content.getLong("ad_id"));
        accountViolationDetails.setMaterialId(content.optString("material_id"));
        accountViolationDetails.setViolationEvidenceImg(content.optString("violation_evidence_img"));
        AccountViolationDetailIllegalTypeEnum illegalTypeEnum = AccountViolationDetailIllegalTypeEnum.getByCode(content.optString("illegal_type"));
        if (illegalTypeEnum == null) {
            log.warn("巨量推送积分扣除事件,未知违规类型,agentId={},content={}", agentId, content);
            return false;
        }
        AccountViolationDetailStatusEnum statusEnum = AccountViolationDetailStatusEnum.getByCode(content.optString("status"));
        if (statusEnum == null) {
            log.warn("巨量推送积分扣除事件,未知违规状态,agentId={},content={}", agentId, content);
            return false;
        }
        accountViolationDetails.setIllegalType(illegalTypeEnum.getValue());
        accountViolationDetails.setStatus(statusEnum.getValue());
        if (accountViolationDetails.getStatus().equals(AccountViolationDetailStatusEnum.APPEAL.getValue())) {
            accountViolationDetails.setScore(BigDecimal.ZERO);
        } else {
            accountViolationDetails.setScore(content.has("score") && !content.isNull("score") ? content.getBigDecimal("score") : BigDecimal.ZERO);
        }
        accountViolationDetails.setReason(content.optString("reject_reason"));
        List<String> riskContentList = new ArrayList<>();
        String illegalType = "严重违规";
        if (accountViolationDetails.getIllegalType() == 1) {
            illegalType = "一般违规";
        }
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(accountViolationDetails.getAdvertiserId(), agentInfo.getCorporateId());
        if (advertiserAcctInfo == null) {
            log.warn("巨量推送积分扣除事件,未匹配到广告账户,agentId={},corporateId={},advertiserId={},eventId={}",
                    agentId, agentInfo.getCorporateId(), accountViolationDetails.getAdvertiserId(), accountViolationDetails.getEventId());
            return false;
        }
        if (!Objects.equals(advertiserAcctInfo.getAgentId(), agentId)) {
            log.warn("巨量推送积分扣除事件,广告账户不属于当前代理商,pathAgentId={},realAgentId={},advertiserId={},eventId={}",
                    agentId, advertiserAcctInfo.getAgentId(), accountViolationDetails.getAdvertiserId(), accountViolationDetails.getEventId());
            return false;
        }
        String materialId = accountViolationDetails.getMaterialId();
        boolean hasNumericMaterialId = StringUtils.isNumeric(materialId);
        if (advertiserAcctInfo != null) {
            // 获取代理商违规广告信息
            // 获取账户分类信息
            AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectById(advertiserAcctInfo.getAcctTypeId());
            if (acctTypeInfo == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不存在");
            }
            // 获取账户分类类型信息
            AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.queryByAcctTypeId(advertiserAcctInfo.getAcctTypeId());
            if (acctTypeClassInfo == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不存在");
            }
            List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = null;
            String token;
            // 获取一站式授权信息
            if ((acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) && hasNumericMaterialId) {
                oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advertiserAcctInfo.getAgentId(), "OCEAN_AD");
                if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                    log.warn("巨量推送积分扣除事件,未获取一站式授权信息,agentId={},authTypeCode=OCEAN_AD", advertiserAcctInfo.getAgentId());
                    token = null;
                } else {
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advertiserAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                }
                if (!StringUtils.isEmpty(token)) {
                    List<Long> materialIds = new ArrayList<>();
                    materialIds.add(Long.valueOf(materialId));
                    String accessToken = token;
                    LocalDateTime endTime = LocalDateTime.now();
                    LocalDateTime startTime = endTime.minusDays(1);
                    Result<List<OceanAdRiskPromotionListRespVo>> riskPromotionList = oceanAdToolsFeigenService.getRiskPromotionList(accessToken, Long.valueOf(acctTypeInfo.getAcctId()), materialIds, "AD", DateUtils.localDateTimeToStr(startTime, DateUtils.DATETIME_FORMAT), DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT));
                    if (riskPromotionList != null && ResponseExceptionEnum.SUCCESS.getCode().equals(riskPromotionList.getCode()) && riskPromotionList.getData() != null) {
                        for (OceanAdRiskPromotionListRespVo riskPromotionListRespVo : riskPromotionList.getData()) {
                            JSONArray jsonArray = riskPromotionListRespVo.getMaterialList();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                JSONArray riskContent = jsonObject.getJSONArray("risk_content");
                                for (int j = 0; j < riskContent.length(); j++) {
                                    riskContentList.add(riskContent.getString(j));
                                }
                            }
                        }
                    }
                    CompletableFuture<Result<List<OceanAdImageMaterialRespVo>>> future1 = CompletableFuture.supplyAsync(() -> oceanAdMaterialApiFeignService.getImageMaterial(accessToken, accountViolationDetails.getAdvertiserId(), materialIds));
                    CompletableFuture<Result<List<OceanAdVideoMaterialRespVo>>> future2 = CompletableFuture.supplyAsync(() -> oceanAdMaterialApiFeignService.getVideoMaterial(accessToken, accountViolationDetails.getAdvertiserId(), materialIds));
                    Result<List<OceanAdImageMaterialRespVo>> listResult = null;
                    Result<List<OceanAdVideoMaterialRespVo>> listResult1 = null;
                    try {
                        listResult = future1.get();
                        listResult1 = future2.get();
                    } catch (Exception e) {
                        log.warn("巨量推送积分扣除事件,获取素材信息异常,advertiserId={},materialId={}", accountViolationDetails.getAdvertiserId(), materialId, e);
                    }
                    if (listResult != null && listResult.getData() != null && listResult.getData().size() > 0) {
                        List<OceanAdImageMaterialRespVo> data1 = listResult.getData();
                        if (data1.get(0).getUrl() != null) {
                            accountViolationDetails.setMaterialUrl(data1.get(0).getUrl());
                            accountViolationDetails.setMaterialUrlUpdateTime(new Date());
                        }
                    }
                    if (listResult1 != null && listResult1.getData() != null && listResult1.getData().size() > 0) {
                        List<OceanAdVideoMaterialRespVo> data1 = listResult1.getData();
                        if (data1.get(0).getUrl() != null) {
                            accountViolationDetails.setMaterialUrl(data1.get(0).getUrl());
                            accountViolationDetails.setMaterialUrlUpdateTime(new Date());
                        }
                    }
                }
            } else if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量千川") && hasNumericMaterialId) {
                oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advertiserAcctInfo.getAgentId(), "OCEAN_QIANCHUAN");
                if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                    log.warn("巨量推送积分扣除事件,未获取一站式授权信息,agentId={},authTypeCode=OCEAN_QIANCHUAN", advertiserAcctInfo.getAgentId());
                    token = null;
                } else {
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, advertiserAcctInfo.getAgentId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                }
                if (StringUtils.isEmpty(token)) {
                    log.warn("巨量推送积分扣除事件,未获取授权token,agentId={},authTypeCode=OCEAN_QIANCHUAN", advertiserAcctInfo.getAgentId());
                } else {
                    List<Long> materialIds = new ArrayList<>();
                    materialIds.add(Long.valueOf(materialId));
                    String accessToken = token;
                    CompletableFuture<Result<List<OceanAdImageMaterialRespVo>>> future1 = CompletableFuture.supplyAsync(() -> oceanQianChuanMaterialApiFeignService.getImageMaterial(accessToken, accountViolationDetails.getAdvertiserId(), materialIds));
                    CompletableFuture<Result<List<OceanAdVideoMaterialRespVo>>> future2 = CompletableFuture.supplyAsync(() -> oceanQianChuanMaterialApiFeignService.getVideoMaterial(accessToken, accountViolationDetails.getAdvertiserId(), materialIds));
                    Result<List<OceanAdImageMaterialRespVo>> listResult = null;
                    Result<List<OceanAdVideoMaterialRespVo>> listResult1 = null;
                    try {
                        listResult = future1.get();
                        listResult1 = future2.get();
                    } catch (Exception e) {
                        log.warn("巨量推送积分扣除事件,获取千川素材信息异常,advertiserId={},materialId={}", accountViolationDetails.getAdvertiserId(), materialId, e);
                    }
                    if (listResult != null && listResult.getData() != null && listResult.getData().size() > 0) {
                        List<OceanAdImageMaterialRespVo> data1 = listResult.getData();
                        if (data1.get(0).getUrl() != null) {
                            accountViolationDetails.setMaterialUrl(data1.get(0).getUrl());
                            accountViolationDetails.setMaterialUrlUpdateTime(new Date());
                            accountViolationDetails.setMaterialFilename(data1.get(0).getFilename());
                        }
                    }
                    if (listResult1 != null && listResult1.getData() != null && listResult1.getData().size() > 0) {
                        List<OceanAdVideoMaterialRespVo> data1 = listResult1.getData();
                        if (data1.get(0).getUrl() != null) {
                            accountViolationDetails.setMaterialUrl(data1.get(0).getUrl());
                            accountViolationDetails.setMaterialUrlUpdateTime(new Date());
                            accountViolationDetails.setMaterialFilename(data1.get(0).getFilename());
                        }
                    }
                }
            }
        }

        //判断违规事件是否存在，存在则更新，不存在则新建
        LambdaQueryWrapper<AccountViolationDetails> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AccountViolationDetails::getEventId, accountViolationDetails.getEventId()).eq(AccountViolationDetails::getAdvertiserId, accountViolationDetails.getAdvertiserId()).eq(AccountViolationDetails::getCorporateId, accountViolationDetails.getCorporateId()).eq(AccountViolationDetails::getDeleted, 1);
        AccountViolationDetails one = this.getOne(queryWrapper);
        if (one != null) {
            one.setPushTime(accountViolationDetails.getPushTime());
            one.setReason(accountViolationDetails.getReason());
            one.setScore(accountViolationDetails.getScore());
            one.setViolationEvidenceImg(accountViolationDetails.getViolationEvidenceImg());
            one.setIllegalType(accountViolationDetails.getIllegalType());
            one.setStatus(accountViolationDetails.getStatus());
            this.updateById(one);
        } else {
            this.save(accountViolationDetails);
        }
        // 判断广告账户是否被禁用，禁用折不发送消息
        if(this.adAccountIsDisable(agentInfo.getId(),"",null,accountViolationDetails.getAdvertiserId())){
            return true;
        }
        LocalDateTime startYearTime = LocalDate.now().withDayOfYear(1).atStartOfDay();
        // 统计累计积分
        BigDecimal totalScore = accountViolationsMapper.sumScoreByAdvertiserId(
                agentInfo.getCorporateId(),
                accountViolationDetails.getAdvertiserId(),
                accountViolationDetails.getIllegalType(),
                java.sql.Timestamp.valueOf(startYearTime)
        );
        if (totalScore == null) {
            totalScore = BigDecimal.ZERO;
        }
        // 获取广告账户客户信息
        CustomerInfo customerInfo = null;
        if (advertiserAcctInfo != null && advertiserAcctInfo.getCustId() != null){
            customerInfo = customerInfoMapper.selectById(advertiserAcctInfo.getCustId());
        }
        // 获取公司配置信息
        CorporateConfig corporateConfig = corporateConfigMapper.selectOne(new LambdaQueryWrapper<>(CorporateConfig.class).eq(CorporateConfig::getCorporateId, agentInfo.getCorporateId()).eq(CorporateConfig::getDeleted, 1).eq(CorporateConfig::getCorporateConfigTypeId, 5));
        if (corporateConfig == null) {
            log.error("违规积分推送,未获取公司配置信息，corporateId:{}", agentInfo.getCorporateId());
            return false;
        }
        String resultUrl = String.format(corporateConfig.getConfig(), accountViolationDetails.getAdvertiserId());
        Long materialIdLong = hasNumericMaterialId ? Long.valueOf(materialId) : null;
        // 发送飞书消息
        if ("INSERT".equals(data.getString("event"))) {
            // 发送积分扣除飞书消息
            // 统计广告账户违规事件历史积分
            MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(agentInfo.getCorporateId(), "积分扣除提醒");
            if (messageGroupInfoRespVo == null) {
                log.info("未获取积分扣除提醒群组信息，corporateId:{},发送飞书消息失败", agentInfo.getCorporateId());
                return false;
            }
            feishuMsgTemplateUtil.pointsDeduction(agentInfo.getCorporateId(),agentInfo.getAgentName(), messageGroupInfoRespVo.getGroupId(), advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), accountViolationDetails.getAdId(), accountViolationDetails.getMaterialId(), customerInfo != null ?customerInfo.getCustName():"", accountViolationDetails.getScore(), totalScore, illegalType, accountViolationDetails.getReason(), accountViolationDetails.getEventId(), accountViolationDetails.getMaterialUrl(), resultUrl);
            // 获取客户群信息
            if (customerInfo != null){
                CustomerGroupInfo customerGroupInfo = customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerGroupInfo.class).eq(CustomerGroupInfo::getCustId, customerInfo.getId()).eq(CustomerGroupInfo::getDeleted, 1));
                if (customerGroupInfo != null) {
                    wechatMsgTemplateUtil.pointsDeduction(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(), advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), customerInfo.getCustName(), accountViolationDetails.getAdId(), accountViolationDetails.getMaterialId(), accountViolationDetails.getScore(), totalScore, illegalType, accountViolationDetails.getReason(), accountViolationDetails.getEventId(), accountViolationDetails.getMaterialUrl());
                } else {
                    log.info("巨量推送积分扣除事件,未获取客户群信息,custId={}", customerInfo.getId());
                }
            }
        } else {
            // 发送申述状态变更飞书消息
            MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(agentInfo.getCorporateId(), "申诉状态变更提醒");
            if (messageGroupInfoRespVo == null) {
                log.info("未获取申诉状态变更提醒群组信息，corporateId:{},发送飞书消息失败", agentInfo.getCorporateId());
                return false;
            }
            String status = "申诉成功";
            if (accountViolationDetails.getStatus() == 3 || accountViolationDetails.getStatus() == 4) {
                if (accountViolationDetails.getStatus() == 3) {
                    status = "申诉失败";
                }
                feishuMsgTemplateUtil.appealStatus(agentInfo.getCorporateId(), agentInfo.getAgentName(),messageGroupInfoRespVo.getGroupId(),
                        advertiserAcctInfo!=null?advertiserAcctInfo.getAdvertiserName():"", advertiserAcctInfo!=null?advertiserAcctInfo.getAdvertiserId():accountViolationDetails.getAdvertiserId(), customerInfo != null ?customerInfo.getCustName():"",
                        accountViolationDetails.getScore(),totalScore, accountViolationDetails.getAdId(), materialIdLong,
                        accountViolationDetails.getEventId(), illegalType,  status,resultUrl);
                // 获取客户群信息
                if (customerInfo != null){
                    CustomerGroupInfo customerGroupInfo = customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerGroupInfo.class).eq(CustomerGroupInfo::getCustId, customerInfo.getId()).eq(CustomerGroupInfo::getDeleted, 1));
                    if (customerGroupInfo != null) {
                        wechatMsgTemplateUtil.appealStatus(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(), agentInfo.getAgentName(), advertiserAcctInfo.getAdvertiserName(), advertiserAcctInfo.getAdvertiserId(), customerInfo.getCustName(),
                                accountViolationDetails.getScore(), totalScore, accountViolationDetails.getAdId(), materialIdLong,
                                accountViolationDetails.getEventId(), illegalType, status);
                    } else {
                        log.info("巨量推送申诉状态变更事件,未获取客户群信息,custId={}", customerInfo.getId());
                    }
                }
            }
        }
        return true;
    }

    @Override
    public Boolean pushScoreDisposal(Long agentId, JSONObject scoreDisposalPushReqVo) {
        if (!"adv.disposal.score".equals(scoreDisposalPushReqVo.getString("service_label")) && !"adv.disposal.score_qianchuan".equals(scoreDisposalPushReqVo.getString("service_label"))) {
            return true;
        }
        // 获取广告账户代理商公司id
        AgentInfo agentInfo = agentInfoMapper.selectById(agentId);
        if (agentInfo == null){
            log.error("巨量推送违规处置事件，未获取代理商信息，agentId:{}", agentId);
            return false;
        }
        String dataStr = scoreDisposalPushReqVo.getString("data");
        JSONObject data = new JSONObject(dataStr);
        String contentStr = data.getString("content");
        JSONObject content = new JSONObject(contentStr);
        Long adId= content.getLong("advertiser_id");
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(content.getLong("advertiser_id"), agentInfo.getCorporateId());
        if (advertiserAcctInfo == null) {
            log.info("未获取广告账户信息，advertiserId:{}", content.getLong("advertiser_id"));
        }
        // 判断广告账户是否被禁用，禁用折不发送消息
//        if(this.adAccountIsDisable(agentInfo.getId(),"",null,advertiserAcctInfo.getAdvertiserId())){
//            return true;
//        }
        // 获取广告账户客户信息
        CustomerInfo customerInfo =  null;
        if ( advertiserAcctInfo != null && advertiserAcctInfo.getCustId() != null){
                customerInfo = customerInfoMapper.selectById(advertiserAcctInfo.getCustId());
        }
        // 发送申述状态变更飞书消息
        MessageGroupInfoRespVo messageGroupInfoRespVos = messageGroupInfoService.queryMessageInfo(agentInfo.getCorporateId(), "账户封停提醒");
        if (messageGroupInfoRespVos == null) {
            log.info("未获取申诉状态变更提醒群组信息，corporateId:{},发送飞书消息失败", agentInfo.getCorporateId());
            return false;
        } else {
            feishuMsgTemplateUtil.accountSuspension(agentInfo.getCorporateId(),agentInfo.getAgentName(), messageGroupInfoRespVos.getGroupId(), advertiserAcctInfo==null?"":advertiserAcctInfo.getAdvertiserName(),
                    advertiserAcctInfo==null?adId:advertiserAcctInfo.getAdvertiserId(), customerInfo != null ?customerInfo.getCustName():"", content.getString("disposal_term"), content.getString("disposal_start_time"), content.getString("disposal_end_time"),
                    content.optString("disposal_reason"));
        }
        // 获取客户群信息
        if (customerInfo != null){
            CustomerGroupInfo customerGroupInfo = customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerGroupInfo.class).eq(CustomerGroupInfo::getCustId, customerInfo.getId()).eq(CustomerGroupInfo::getDeleted, 1));
            wechatMsgTemplateUtil.accountSuspension(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(), advertiserAcctInfo.getAdvertiserName(),
                    advertiserAcctInfo.getAdvertiserId(), customerInfo.getCustName(), content.getString("disposal_term"), content.getString("disposal_start_time"), content.getString("disposal_end_time"),
                    content.optString("disposal_reason"));
        }

        return true;
    }

    @Override
    public Boolean checkUnAppealViolation() {
        // 获取所有公司
        List<Corporate> corporates = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1));
        if (CollectionUtils.isEmpty(corporates)) {
            return true;
        }
        corporates.forEach(corporate -> {
            // 获取该公司下违规的广告账户
            List<AccountViolationDetails> byCorporateIdAndStatus = accountViolationsMapper.findByCorporateIdAndStatus(corporate.getId(), 1);
            if (CollectionUtils.isEmpty(byCorporateIdAndStatus)) {
                return;
            }
            // 获取未申诉预警提醒消息配置
            MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporate.getId(), "未申诉违规提醒");
            if (messageGroupInfoRespVo == null) {
                return;
            }
            if (StringUtils.isEmpty(messageGroupInfoRespVo.getExtendData())) {
                return;
            }
            JSONArray extendData = new JSONArray(messageGroupInfoRespVo.getExtendData());
            byCorporateIdAndStatus.forEach(accountViolationDetails -> {
                // 获取代理商信息
                AgentInfo agentInfo = agentInfoMapper.selectById(accountViolationDetails.getAgentId());
                boolean hit = false;
                for (int i = 0; i < extendData.length(); i++) {
                    JSONObject jsonObject = extendData.getJSONObject(i);
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime pushTime = DateUtils.dateToLocalDateTime(accountViolationDetails.getPushTime());
                    if (this.isTimeDifferenceMultipleOfHours(pushTime, now, jsonObject.getInt("hour"), 15) && i + 1 < extendData.length()) {
                        hit = true;
                        continue;
                    }
                    if (this.isTimeDifferenceMultipleOfHours(pushTime, now, jsonObject.getInt("hour"), 15) && !hit) {
                        continue;
                    }
                    // 获取广告账户信息
                    LambdaQueryWrapper<AdvertiserAcctInfo> advertiserAcctInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    advertiserAcctInfoLambdaQueryWrapper.eq(AdvertiserAcctInfo::getAdvertiserId, accountViolationDetails.getAdvertiserId()).eq(AdvertiserAcctInfo::getDeleted, 1).orderByDesc(AdvertiserAcctInfo::getCreateTime);
                    AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.selectOne(advertiserAcctInfoLambdaQueryWrapper);
                    if (advertiserAcctInfo == null) {
                        log.error("未申诉预警提醒消息,未获取广告账户信息，advertiserId:{}", accountViolationDetails.getAdvertiserId());
                        return;
                    }
                    // 判断广告账户是否被禁用，禁用折不发送消息
                    if(this.adAccountIsDisable(agentInfo.getId(),"",null,advertiserAcctInfo.getAdvertiserId())){
                        return;
                    }
                    // 获取广告账户客户信息
                    CustomerInfo customerInfo = customerInfoMapper.selectById(advertiserAcctInfo.getCustId());
                    if (customerInfo == null) {
                        log.error("未申诉预警提醒消息,未获取广告账户客户信息，custId:{}", advertiserAcctInfo.getCustId());
                        return;
                    }
                    // 获取账户分类信息
                    AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectById(advertiserAcctInfo.getAcctTypeId());
                    if (acctTypeInfo == null) {
                        log.error("未申诉预警提醒消息,未获取账户分类信息，acctTypeId:{}", advertiserAcctInfo.getAcctTypeId());
                        return;
                    }
                    // 获取账户分类类型信息
                    AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.queryByAcctTypeId(advertiserAcctInfo.getAcctTypeId());
                    if (acctTypeClassInfo == null) {
                        log.error("未申诉预警提醒消息,未获取账户分类类型信息，acctTypeId:{}", advertiserAcctInfo.getAcctTypeId());
                        return;
                    }
                    String buttonUrl = "https://qianchuan.jinritemai.com/tools/account-search-tools/violation-management/violation?&advid=" + advertiserAcctInfo.getAdvertiserId();
                    if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
                        buttonUrl = "https://ad.oceanengine.com/micro/account/disposal-overview?aadvid=" + advertiserAcctInfo.getAdvertiserId() + "&advid=" + advertiserAcctInfo.getAdvertiserId();
                    }
                    LambdaQueryWrapper<AccountViolationDetails> accountViolationDetailsLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    accountViolationDetailsLambdaQueryWrapper.eq(AccountViolationDetails::getAdvertiserId, advertiserAcctInfo.getAdvertiserId()).eq(AccountViolationDetails::getCorporateId, corporate.getId()).eq(AccountViolationDetails::getDeleted, 1).gt(AccountViolationDetails::getScore, 0);
                    List<AccountViolationDetails> accountViolationDetailsList = this.list(accountViolationDetailsLambdaQueryWrapper);
                    BigDecimal totalScore = accountViolationDetailsList.stream().map(AccountViolationDetails::getScore).reduce(BigDecimal.ZERO, BigDecimal::add);
                    // 发送飞书消息
                    feishuMsgTemplateUtil.unappealed(corporate.getId(),agentInfo.getAgentName(), jsonObject.getString("groupId"), advertiserAcctInfo.getAdvertiserName(),
                            advertiserAcctInfo.getAdvertiserId(), customerInfo.getCustName(), accountViolationDetails.getScore(), DateUtils.dateTimeToStr(accountViolationDetails.getPushTime(), DateUtils.DATETIME_FORMAT), totalScore, accountViolationDetails.getEventId(), buttonUrl);
                }
            });
        });
        return true;
    }

    private boolean adAccountIsDisable(Long agentId,String token, String authTypeCode, Long adAccountId){
        // 从数据查询
        OceanAdvertiserInfo oceanAdvertiserInfo = oceanAdvertiserInfoMapper.selectOne(new LambdaQueryWrapper<>(OceanAdvertiserInfo.class).eq(OceanAdvertiserInfo::getAdvertiserId, adAccountId).eq(OceanAdvertiserInfo::getDeleted, 1));
        if (oceanAdvertiserInfo != null && "STATUS_DISABLE".equals(oceanAdvertiserInfo.getAdvertiserStatus())){
            return true;
        }
        // 如果数据库中没有，调用巨量接口查询
        if (oceanAdvertiserInfo == null && StringUtils.isNotEmpty(token)){
            Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, Collections.singletonList(adAccountId));
            // authTypeCode 仅用于记录 token 的真实授权来源，不参与账户禁用状态判断。
            if (isDisableAccountResult(queryAccountInfos, agentId, adAccountId, authTypeCode)) {
                return true;
            }
        }
        if (oceanAdvertiserInfo == null && StringUtils.isEmpty(token)){

            List<OneStopAuthInfoRespVo>  oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, "OCEAN_AD");
            if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                log.warn("判断广告账户禁用状态,未获取一站式授权信息,agentId={},authTypeCode=OCEAN_AD", agentId);
                return false;
            }
            token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
            if (StringUtils.isEmpty( token)){
                oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, "OCEAN_QIANCHUAN");
                if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                    log.warn("判断广告账户禁用状态,未获取一站式授权信息,agentId={},authTypeCode=OCEAN_QIANCHUAN", agentId);
                    return false;
                }
                token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                if (StringUtils.isEmpty(token)){
                    return false;
                }
                Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, Collections.singletonList(adAccountId));
                if (isDisableAccountResult(queryAccountInfos, agentId, adAccountId, "OCEAN_QIANCHUAN")) {
                    return true;
                }
            } else {
                Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, Collections.singletonList(adAccountId));
                if (queryAccountInfos == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(queryAccountInfos.getCode()) || CollectionUtil.isEmpty(queryAccountInfos.getData())) {
                    oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, "OCEAN_QIANCHUAN");
                    if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                        log.warn("判断广告账户禁用状态,未获取一站式授权信息,agentId={},authTypeCode=OCEAN_QIANCHUAN", agentId);
                        return false;
                    }
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                    if (StringUtils.isEmpty(token)){
                        return false;
                    }
                    queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, Collections.singletonList(adAccountId));
                    // 广告授权查询失败后使用千川授权兜底，结果日志必须记录真实授权来源。
                    return isDisableAccountResult(queryAccountInfos, agentId, adAccountId, "OCEAN_QIANCHUAN");
                }
                return isDisableAccountResult(queryAccountInfos, agentId, adAccountId, "OCEAN_AD");
            }
        }
        return  false;
    }

    private boolean isDisableAccountResult(Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos,
                                           Long agentId,
                                           Long adAccountId,
                                           String authTypeCode) {
        if (queryAccountInfos == null) {
            log.warn("判断广告账户禁用状态,查询账户信息返回为空,按未禁用处理,agentId={},adAccountId={},authTypeCode={}",
                    agentId, adAccountId, authTypeCode);
            return false;
        }
        if (!ResponseExceptionEnum.SUCCESS.getCode().equals(queryAccountInfos.getCode())) {
            log.warn("判断广告账户禁用状态,查询账户信息失败,按未禁用处理,agentId={},adAccountId={},authTypeCode={},code={},msg={}",
                    agentId, adAccountId, authTypeCode, queryAccountInfos.getCode(), queryAccountInfos.getMsg());
            return false;
        }
        List<QueryAdvAcctInfoRespVo> data = queryAccountInfos.getData();
        if (CollectionUtil.isEmpty(data) || data.get(0) == null) {
            // 状态不确定时不拦截消息发送，避免第三方空响应导致推送链路异常中断。
            log.warn("判断广告账户禁用状态,未获取到账户信息,按未禁用处理,agentId={},adAccountId={},authTypeCode={}",
                    agentId, adAccountId, authTypeCode);
            return false;
        }
        return "STATUS_DISABLE".equals(data.get(0).getAdvertiserStatus());
    }

    private boolean isTimeDifferenceMultipleOfHours(LocalDateTime start, LocalDateTime end, int hourMultiple, int allowedSecondsTolerance) {
        Duration duration = Duration.between(start, end);
        long totalSeconds = Math.abs(duration.getSeconds());

        long targetSeconds = (long) hourMultiple * 3600L;

        // 计算余数
        long remainder = totalSeconds % targetSeconds;

        // 判断余数是否在允许的误差范围内（例如 ±10秒）
        return remainder <= allowedSecondsTolerance || remainder >= (targetSeconds - allowedSecondsTolerance);
    }
}
