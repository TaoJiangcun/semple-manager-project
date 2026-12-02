package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.annotation.LogExecution;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ExportAdvertiserAcctInfoVo;
import com.semple.manager.base.bean.vo.ExportImportAdvertiserAcctFailRecordVo;
import com.semple.manager.base.bean.vo.ImportAdvertiserAcctRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.CustFollowUpOperationTypeEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.enums.ModifyTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.mapper.tx.TxAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.*;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.out.vo.resp.OceanAdAcctPublicInfoRespVo;
import com.semple.manager.out.vo.resp.QueryAdvAcctInfoRespVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName AdvertiserAcctServiceImpl
 * @Description 广告账户
 * @Author aofaming
 * @Date 2024/7/2 14:19
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AdvertiserAcctInfoServiceImpl extends ServiceImpl<AdvertiserAcctInfoMapper, AdvertiserAcctInfo> implements AdvertiserAcctInfoService {

    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    private final AcctTypeClassInfoMapper acctTypeClassInfoMapper;

    private final AdvertiserAcctRebateInfoMapper advertiserAcctRebateInfoMapper;

    private final AcctTypeInfoMapper acctTypeInfoMapper;

    private final SystemTagInfoMapper systemTagInfoMapper;

    private final DistributionModeMapper distributionModeMapper;

    private final OneStopAuthInfoService oneStopAuthInfoService;

    private final OceanQianchuanFeignService oceanQianchuanFeignService;

    private final OceanAdFeignService oceanAdFeignService;


    private final OceanStarFeignService oceanStarFeignService;

    private final OceanIndustryInfoMapper oceanIndustryInfoMapper;

    private final PlatformInfoService platformInfoService;

    private final RebateInfoMapper rebateInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    @Autowired(required = false)
    private HttpServletRequest request;

    private final OceanAdAcctInfoFeignService oceanAdAcctInfoFeignService;

    private final IndustryClassRuleInfoService industryClassRuleInfoService;

    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;

    private final CustomerInfoService customerInfoService;

    private final BaseConfig baseConfig;

    private final IndustryClassRuleInfoMapper industryClassRuleInfoMapper;

    private final SysDeptMapper sysDeptMapper;

    private final AgentInfoService agentInfoService;

    private final IndustryClassInfoMapper industryClassInfoMapper;

    private final RebateTypeMapper rebateTypeMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final AdvertiserAcctEditRecordMapper advertiserAcctEditRecordMapper;

    private final AdvertiserAcctEditRecordDetailMapper advertiserAcctEditRecordDetailMapper;

    private final RabbitTemplate rabbitTemplate;

    private final AdvertiserAcctTransferRecordMapper advertiserAcctTransferRecordMapper;

    private final CustFollowUpRecordService custFollowUpRecordService;

    private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

    private final TxAdvertiserAcctInfoMapper txAdvertiserAcctInfoMapper;

    @Override
    public Boolean checkAdverSub(Long corporateId, String platformId, String advertiserSubject, Long advertiserId) {
        List<AdvertiserAcctInfo> advertiserAcctInfoList=null;
        if (!StringUtils.isEmpty(advertiserSubject)) {
            advertiserAcctInfoList = advertiserAcctInfoMapper.queryByAdvSub(advertiserSubject, advertiserId, corporateId);
        }
        if (!CollectionUtils.isEmpty(advertiserAcctInfoList)) {
            List<QueryCustomerInfoSelectRespVo> custInfoList = customerInfoService.findCustInfoForXP(corporateId, platformId);
            Map<String, String> custMap = custInfoList.stream().collect(Collectors.toMap(QueryCustomerInfoSelectRespVo::getId, QueryCustomerInfoSelectRespVo::getCustName));
            Set<String> advertisers = new HashSet<>();
            advertiserAcctInfoList.stream().forEach(item -> {
                String custName = custMap.get(item.getCustId());
                if (!StringUtils.isEmpty(custName)) {
                    advertisers.add(custName);
                }
            });

            if (!CollectionUtils.isEmpty(advertisers)) {
                String adverStr = String.join(",", advertisers);
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "当前账户主体已关联客户:" + adverStr + "。是否还需继续添加?");
            }

        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addAdvAcct(AddAdvAcctReqVo advReqVo,Long corporateId) {
        PlatformInfo platformInfo = platformInfoService.queryByName("巨量引擎");
        AdvertiserAcctInfo advertiserAcctInfo = new AdvertiserAcctInfo();
        advertiserAcctInfo.setAdvertiserId(advReqVo.getAdvertiserId());
        if (advReqVo.getSecondIndustryId() == null && advReqVo.getFirstIndustryId() == null && advReqVo.getDistributionModeId() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放形式，一级行业，二级行业请至少填写一项");
        }

        List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(advReqVo.getAcctTypeId(), advReqVo.getFirstIndustryId(), advReqVo.getSecondIndustryId(), advReqVo.getDistributionModeId());
        if (CollectionUtils.isEmpty(industryClassList)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放形式，一级行业，二级行业填写有误，未匹配到行业分类！");
        }

        //验证广告账户id是否存在
        List<Long> advIds = new ArrayList<>(1);
        advIds.add(advReqVo.getAdvertiserId());
        if (advertiserAcctInfoMapper.queryAdvCount(advIds,corporateId) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id已存在");
        }

        //若在其他公司主体下存在广告账户且为已转户状态，则更新此条广告账户数据，并记录一条转户记录
        List<AdvertiserAcctInfo> advertiserAcctInfoList = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().eq(AdvertiserAcctInfo::getAdvertiserId,advReqVo.getAdvertiserId())
                .eq(AdvertiserAcctInfo::getDeleted, 1).eq(AdvertiserAcctInfo::getAcctStatus, GlobalConstant.ACCT_STATUS_TRANSFER));
        if (!CollectionUtils.isEmpty(advertiserAcctInfoList)){
            advertiserAcctInfo = advertiserAcctInfoList.get(0);
            AdvertiserAcctTransferRecord transferRecord = new AdvertiserAcctTransferRecord();
            transferRecord.setAdvertiserId(advReqVo.getAdvertiserId());
            transferRecord.setAgentId(advReqVo.getAgentId());
            transferRecord.setTransferType(BaseConstant.TRANSFER_TYPE_IN);
            transferRecord.setCreateBy(request.getHeader("userId"));
            transferRecord.setCreateTime(new Date());
            advertiserAcctTransferRecordMapper.insert(transferRecord);
        }
        advertiserAcctInfo.setSecondIndustryId(advReqVo.getSecondIndustryId());
        advertiserAcctInfo.setFirstIndustryId(advReqVo.getFirstIndustryId());
        advertiserAcctInfo.setCustId(advReqVo.getCustId());
        advertiserAcctInfo.setAdvertiserName(advReqVo.getAdvertiserName());
        advertiserAcctInfo.setAcctTypeId(advReqVo.getAcctTypeId());
        advertiserAcctInfo.setAgentId(advReqVo.getAgentId());
        advertiserAcctInfo.setSystemTagId(advReqVo.getSystemTagId());
        advertiserAcctInfo.setDistributionModeId(advReqVo.getDistributionModeId());
        advertiserAcctInfo.setPlaftormId(platformInfo.getId());
        advertiserAcctInfo.setCreateBy(request.getHeader("userId"));
        advertiserAcctInfo.setAcctStatus(GlobalConstant.ACCT_STATUS_ENABLE);
        advertiserAcctInfo.setAdvertiserSubject(advReqVo.getAdvertiserSubject());
        List<AdvertiserAcctInfo> advList = new ArrayList<>();
        advList.add(advertiserAcctInfo);
        saveAdvAcct(advList);

        //校验客户绑定商机是否首次开户，同步状态
        CompletableFuture.runAsync(() -> custFollowUpRecordService.syncFirstState(advReqVo.getCustId(), CustFollowUpOperationTypeEnum.OPEN.getType(), new Date()));

        return 1;
    }


    public void saveAdvAcct(List<AdvertiserAcctInfo> list) {
        if (!CollectionUtils.isEmpty(list)) {
            for (AdvertiserAcctInfo item : list) {
                if (item.getId() == null) {
                    this.save(item);
                }else {
                    this.updateById(item);
                }
                this.saveAdvertiserAcctRebateInfo(item);
            }
        }
        //判断广告账户是否匹配到返点，匹配不到则发送飞书消息
        checkRebate(list);
    }

    // 保存广告账户，返点信息
    private boolean saveAdvertiserAcctRebateInfo(AdvertiserAcctInfo adv) {
        // 修改上一条广告账户返点信息为失效
        LambdaUpdateWrapper<AdvertiserAcctRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(AdvertiserAcctRebateInfo::getAdvAcctId, adv.getId()).eq(AdvertiserAcctRebateInfo::getDeleted, 1).isNull(AdvertiserAcctRebateInfo::getEndTime)
                .set(AdvertiserAcctRebateInfo::getEndTime, new Date());
        advertiserAcctRebateInfoMapper.update(null, rebateInfoLambdaUpdateWrapper);
        //查询生效中的返点
        List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(adv.getAcctTypeId(), adv.getFirstIndustryId(), adv.getSecondIndustryId(), adv.getDistributionModeId());
        if (CollectionUtils.isEmpty(industryClassList)) {
            return false;
        }
        QueryIndustryClassRuleInfoListRespVo industryClas = industryClassList.get(0);
        QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
        queryRebateInfoReqVo.setCustId(adv.getCustId());
        queryRebateInfoReqVo.setAcctTypeId(adv.getAcctTypeId());
        queryRebateInfoReqVo.setAgentId(adv.getAgentId());
        queryRebateInfoReqVo.setSystemTagId(adv.getSystemTagId());
        queryRebateInfoReqVo.setIndustryTypeId(industryClas.getIndustryClassId());
        GetRebateInfoRespVo getRebateInfoRespVo = rebateInfoMapper.queryRebateInfo(queryRebateInfoReqVo);
        if (getRebateInfoRespVo == null) {
            return false;
        }
        //增加一条历史返点变更记录
        AdvertiserAcctRebateInfo advertiserAcctRebateInfo = new AdvertiserAcctRebateInfo();
        advertiserAcctRebateInfo.setAdvAcctId(adv.getId());
        advertiserAcctRebateInfo.setCustId(adv.getCustId());
        advertiserAcctRebateInfo.setAdvertiserName(adv.getAdvertiserName());
        advertiserAcctRebateInfo.setAdvertiserSubject(adv.getAdvertiserSubject());
        advertiserAcctRebateInfo.setAdvertiserId(adv.getAdvertiserId());
        advertiserAcctRebateInfo.setPlaftormId(adv.getPlaftormId());
        advertiserAcctRebateInfo.setAgentId(adv.getAgentId());
        advertiserAcctRebateInfo.setAcctTypeId(adv.getAcctTypeId());
        advertiserAcctRebateInfo.setDistributionModeId(adv.getDistributionModeId());
        advertiserAcctRebateInfo.setFirstIndustryId(adv.getFirstIndustryId());
        advertiserAcctRebateInfo.setSecondIndustryId(adv.getSecondIndustryId());
        advertiserAcctRebateInfo.setSystemTagId(adv.getSystemTagId());
        advertiserAcctRebateInfo.setIndustryClassInfoId(industryClas.getIndustryClassId());
        advertiserAcctRebateInfo.setRebateTypeId(getRebateInfoRespVo.getRebateTypeId());
        advertiserAcctRebateInfo.setRebateId(getRebateInfoRespVo.getId());
        advertiserAcctRebateInfo.setAcctTypeRuleId(industryClas.getAcctTypeRuleId());
        advertiserAcctRebateInfo.setPublicPolicy(getRebateInfoRespVo.getPublicPolicy());
        advertiserAcctRebateInfo.setPublicAfter(getRebateInfoRespVo.getPublicAfter());
        advertiserAcctRebateInfo.setPrivatePolicy(getRebateInfoRespVo.getPrivatePolicy());
        advertiserAcctRebateInfo.setPrivateAfter(getRebateInfoRespVo.getPrivateAfter());
        advertiserAcctRebateInfo.setCreateBy(adv.getUpdateBy());
        advertiserAcctRebateInfo.setUpdateBy(adv.getUpdateBy());
        return advertiserAcctRebateInfoMapper.insert(advertiserAcctRebateInfo) == 1;
    }

    private void checkRebate(List<AdvertiserAcctInfo> advList) {
        List<AdvertiserAcctInfo> acctList = new ArrayList<>();
        for (AdvertiserAcctInfo adv : advList) {
            List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(adv.getAcctTypeId(), adv.getFirstIndustryId(), adv.getSecondIndustryId(), adv.getDistributionModeId());
            if (!CollectionUtils.isEmpty(industryClassList)) {
                QueryIndustryClassRuleInfoListRespVo industryClas = industryClassList.get(0);
                //未查收生效中的返点
                QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
                queryRebateInfoReqVo.setCustId(adv.getCustId());
                queryRebateInfoReqVo.setAcctTypeId(adv.getAcctTypeId());
                queryRebateInfoReqVo.setAgentId(adv.getAgentId());
                queryRebateInfoReqVo.setSystemTagId(adv.getSystemTagId());
                queryRebateInfoReqVo.setIndustryTypeId(industryClas.getIndustryClassId());
                if (rebateInfoMapper.queryRebateInfo(queryRebateInfoReqVo) == null) {
                    acctList.add(adv);
                }
            }
        }
        log.info("未查询到返点集合：{}", JsonUtils.toJson(acctList));
        if (!CollectionUtils.isEmpty(acctList)) {
            String custId = acctList.get(0).getCustId();
            //查询客户负责人
            CustomerInfo custInfo = customerInfoMapper.selectById(custId);
            if (custInfo != null) {
                SysUser sysUser = sysUserMapper.selectById(custInfo.getResponsId());
                if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, sysUser.getCorporateId()))) {
                    String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, sysUser.getCorporateId()));
                    String title = "广告账户未匹配到返点";
                    StringBuilder msg = new StringBuilder();
                    for (AdvertiserAcctInfo advInfo : acctList) {
                        msg.append("账户名称：").append(advInfo.getAdvertiserName()).append("\n");
                        msg.append("账户ID：").append(advInfo.getAdvertiserId()).append("\n");
                        msg.append("所属客户：").append(custInfo.getCustName()).append("\n");
                    }
                    msg.append("请及时为账户设置返点，防止客户无法通过小助手进行充值");

                    Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(sysUser.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), title, msg.toString(), false);
                    log.info("广告账户未匹配到返点时发送飞书消息，结果：{}", JsonUtils.toJson(feishuResult));
                } else {
                    log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", sysUser.getCorporateId());
                }
            }
        }
    }


    @Override
    public List<QueryAllAdvAcctReqVo> queryAllAdv(String platformId, Long agentId, String custId) {
        platformId = org.apache.commons.lang3.StringUtils.isNotBlank(platformId) ? platformId : GlobalConstant.PLATFORM_OCEAN_ID;
        List<Long> agentIds = agentId != null ? Arrays.asList(agentId) : agentInfoService.queryAgentIdByCorporateIdAndPlatform(Long.valueOf(request.getHeader("corporateId")), platformId);
        if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
            return advertiserAcctInfoMapper.queryAllAdv(platformId, agentIds, custId);
        } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
            return xhsAdvertiserAcctInfoMapper.queryAllAdv(agentIds, custId);
        } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
            return txAdvertiserAcctInfoMapper.queryAllAdv(agentIds, custId);
        }
        return Collections.EMPTY_LIST;
    }

    @Override
    public Page<QueryAdvAcctRespVo> acctQuery(Long corporateId, String custName, String advertiserName, String advertiserSubject, Integer pageIndex, Integer pageSize) {
        QueryWrapper<AdvertiserAcctInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("ad.deleted", 1).orderByDesc("ad.create_time");
        if (!StringUtils.isEmpty(custName)) {
            queryWrapper.like("c.cust_name", custName);
        }
        if (!StringUtils.isEmpty(advertiserName)) {
            queryWrapper.and(i -> i.like("ad.advertiser_name", advertiserName).or().like("ad.advertiser_id", advertiserName));
        }
        if (!StringUtils.isEmpty(advertiserSubject)) {
            queryWrapper.like("ad.advertiser_subject", advertiserSubject);
        }
        if (corporateId == 100000L || corporateId == 100001L || corporateId == 100002L) {
            queryWrapper.in("agent.corporate_id", 100000, 100001, 100002);
        } else {
            queryWrapper.eq("agent.corporate_id", corporateId);
        }
        Page<QueryAdvAcctRespVo> page = advertiserAcctInfoMapper.acctQuery(new Page<>(pageIndex, pageSize), queryWrapper);
        for (QueryAdvAcctRespVo respVo : page.getRecords()) {
            List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(respVo.getAcctTypeId(), respVo.getFirstIndustryId(), respVo.getSecondIndustryId(), respVo.getDistributionModeId());
            if (!CollectionUtils.isEmpty(industryClassList)) {
                QueryIndustryClassRuleInfoListRespVo industryClas = industryClassList.get(0);
                QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
                queryRebateInfoReqVo.setCustId(respVo.getCustId());
                queryRebateInfoReqVo.setAcctTypeId(respVo.getAcctTypeId());
                queryRebateInfoReqVo.setAgentId(respVo.getAgentId());
                queryRebateInfoReqVo.setSystemTagId(respVo.getSystemTagId());
                queryRebateInfoReqVo.setIndustryTypeId(industryClas.getIndustryClassId());
                GetRebateInfoRespVo rebateInfo = rebateInfoMapper.queryRebateInfo(queryRebateInfoReqVo);
                respVo.setIndustryTypeName(industryClas.getIndustryClassName());
                respVo.setIndustryTypeId(industryClas.getIndustryClassId());
                if (rebateInfo != null) {
                    respVo.setPrivateAfter(rebateInfo.getPrivateAfter());
                    respVo.setPrivatePolicy(rebateInfo.getPrivatePolicy());
                    respVo.setPublicPolicy(rebateInfo.getPublicPolicy());
                    respVo.setPublicAfter(rebateInfo.getPublicAfter());
                    respVo.setRebateTypeName(rebateInfo.getRebateTypeName());
                }
            }
        }
        return page;
    }

    @Override
    public Page<QueryAdvAcctRespVo> queryList(QueryAdvAcctReqVo reqVo) {
        List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(reqVo.getCorporateId(), null);
        reqVo.setAgents(agentIds);
        Page<QueryAdvAcctReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        if (reqVo.getAgentId() != null && !agentIds.contains(reqVo.getAgentId())) {
            return null;
        } else if (reqVo.getAgentId() != null && agentIds.contains(reqVo.getAgentId())) {
            reqVo.setAgents(Collections.singletonList(reqVo.getAgentId()));
        }
        Page<QueryAdvAcctRespVo> resultPage = advertiserAcctInfoMapper.queryList(page, reqVo);
        if (CollectionUtil.isEmpty(resultPage.getRecords())) {
            return resultPage;
        }

        //查询用户名称
        List<String> userIds = resultPage.getRecords().stream()
                .flatMap(respVo -> Stream.of(respVo.getResponsId(), respVo.getCreateId()))
                .distinct().collect(Collectors.toList());
        List<SysUser> userList = sysUserMapper.selectBatchIds(userIds);
        Map<String, String> userNameMap = userList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        //查询部门名称
        Map<String, String> userDeptMap = userList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));
        List<String> deptIds = userDeptMap.values().stream().filter(x -> org.apache.commons.lang3.StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        Map<String, String> deptNameMap = CollectionUtil.isNotEmpty(deptIds) ? sysDeptMapper.selectBatchIds(deptIds).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;
        //查询巨量行业类型
        List<Long> industryIds = resultPage.getRecords().stream()
                .flatMap(respVo -> Stream.of(respVo.getFirstIndustryId(), respVo.getSecondIndustryId()))
                .distinct().collect(Collectors.toList());
        Map<Long, String> industryNameMap = oceanIndustryInfoMapper.selectBatchIds(industryIds).stream().collect(Collectors.toMap(OceanIndustryInfo::getId, OceanIndustryInfo::getIndustryName));

        //全部行业规则
        Map<String, Long> industryMap = industryClassRuleInfoService.getIndustryMap();
        //返点列表
        Map<String, RebateInfo> rebateInfoMap = this.getRebateInfoMap(agentIds);
        RebateInfo rebateInfo = null;

        //行业分类
        Map<Long, String> industryClassInfoMap = industryClassInfoMapper.selectList(null).stream().collect(Collectors.toMap(IndustryClassInfo::getId, IndustryClassInfo::getIndustryClassName));
        //返点类型
        Map<Long, String> rebateTypeMap = rebateTypeMapper.selectList(null).stream().collect(Collectors.toMap(RebateType::getId, RebateType::getRebateTypeName));

        for (QueryAdvAcctRespVo respVo : resultPage.getRecords()) {
            respVo.setResponsName(userNameMap.get(respVo.getResponsId()));
            respVo.setDeptName(deptNameMap.get(userDeptMap.get(respVo.getResponsId())));
            respVo.setCreateBy(userNameMap.get(respVo.getCreateId()));
            respVo.setFirstIndustryName(industryNameMap.get(respVo.getFirstIndustryId()));
            respVo.setSecondIndustryName(industryNameMap.get(respVo.getSecondIndustryId()));

            //行业分类key
            String industryKey = Arrays.asList(respVo.getAcctTypeId(), respVo.getFirstIndustryId(), respVo.getSecondIndustryId(), respVo.getDistributionModeId()).stream().map(String::valueOf).collect(Collectors.joining(","));
            respVo.setIndustryTypeId(industryMap.get(industryKey));
            respVo.setIndustryTypeName(industryClassInfoMap.get(respVo.getIndustryTypeId()));

            //返点信息key
            String rebateInfoKey = Arrays.asList(respVo.getCustId(), respVo.getAcctTypeId(), respVo.getAgentId(), respVo.getSystemTagId(), respVo.getIndustryTypeId()).stream().map(String::valueOf).collect(Collectors.joining(","));
            rebateInfo = rebateInfoMap.get(rebateInfoKey);
            if (rebateInfo == null) {
                continue;
            }
            respVo.setPrivateAfter(rebateInfo.getPrivateAfter());
            respVo.setPrivatePolicy(rebateInfo.getPrivatePolicy());
            respVo.setPublicPolicy(rebateInfo.getPublicPolicy());
            respVo.setPublicAfter(rebateInfo.getPublicAfter());
            respVo.setRebateTypeName(rebateTypeMap.get(rebateInfo.getRebateTypeId()));
        }
        return resultPage;
    }

    @Override
    public Page<QueryAdvAcctRespVo> queryAdvList(Long corporateId, QueryBatchAdvAcctReqVo reqVo) {
        Page<QueryBatchAdvAcctReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        Page<QueryAdvAcctRespVo> queryAdvAcctRespVoPage = baseMapper.queryAdvList(page, corporateId, reqVo);
        if (CollectionUtil.isEmpty(queryAdvAcctRespVoPage.getRecords())) {
            return queryAdvAcctRespVoPage;
        }
        //全部行业规则
        Map<String, Long> industryMap = industryClassRuleInfoService.getIndustryMap();
        //行业分类
        Map<Long, String> industryClassInfoMap = industryClassInfoMapper.selectList(null).stream().collect(Collectors.toMap(IndustryClassInfo::getId, IndustryClassInfo::getIndustryClassName));
        queryAdvAcctRespVoPage.getRecords().forEach(queryAdvAcctRespVo -> {
            String industryKey = Arrays.asList(queryAdvAcctRespVo.getAcctTypeId(), queryAdvAcctRespVo.getFirstIndustryId(), queryAdvAcctRespVo.getSecondIndustryId(), queryAdvAcctRespVo.getDistributionModeId()).stream().map(String::valueOf).collect(Collectors.joining(","));
            queryAdvAcctRespVo.setIndustryTypeId(industryMap.get(industryKey));
            queryAdvAcctRespVo.setIndustryTypeName(industryClassInfoMap.get(queryAdvAcctRespVo.getIndustryTypeId()));
        });
        return queryAdvAcctRespVoPage;
    }

    /**
     * 缓存查询规则信息
     *
     * @param respVo           广告账户信息
     * @param ruleInfoCacheMap 缓存
     * @return
     */
    private QueryIndustryClassRuleInfoListRespVo queryRuleInfoByCache(Map<String, QueryIndustryClassRuleInfoListRespVo> ruleInfoCacheMap, QueryAdvAcctRespVo respVo) {
//        QueryIndustryClassRuleInfoListRespVo ruleInfo = null;
//
//        //规则信息缓存key
//        String ruleCacheKey = Arrays.asList(respVo.getAcctTypeId(), respVo.getFirstIndustryId(), respVo.getSecondIndustryId(), respVo.getDistributionModeId()).stream().map(String::valueOf).collect(Collectors.joining(","));
//        if (ruleInfoCacheMap.containsKey(ruleCacheKey)) {
//            ruleInfo = ruleInfoCacheMap.get(ruleCacheKey);
//        } else {
//            ruleInfo = industryClassRuleInfoMapper.findInEffectiveGroupByClassId(respVo.getAcctTypeId(), respVo.getFirstIndustryId(), respVo.getSecondIndustryId(), respVo.getDistributionModeId());
//            ruleInfoCacheMap.put(ruleCacheKey, ruleInfo);
//        }
        return industryClassRuleInfoMapper.findInEffectiveGroupByClassId(respVo.getAcctTypeId(), respVo.getFirstIndustryId(), respVo.getSecondIndustryId(), respVo.getDistributionModeId());
    }

    /**
     * 广告账户返点<key，返点信息>
     * 如果当天存在2个返点，则用后返政策最高点数的那个政策进行计算
     * key:客户id+账户分类id+代理商Id+系统标签Id+行业分类Id
     *
     * @return
     */
    public Map<String, RebateInfo> getRebateInfoMap(List<Long> agentIdList) {
        List<RebateInfo> rebateInfoList = rebateInfoMapper.selectList(new LambdaQueryWrapper<RebateInfo>()
                .in(RebateInfo::getAgentId, agentIdList)
                .eq(RebateInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE.getCode())
        );
        return rebateInfoList.stream()
                .collect(Collectors.toMap(
                        x -> Arrays.asList(
                                x.getCustId(),
                                x.getAcctTypeId(),
                                x.getAgentId(),
                                x.getSystemTagId(),
                                x.getIndustryTypeId()
                        ).stream().map(String::valueOf).collect(Collectors.joining(",")), x -> {
                            //时间换空间
                            RebateInfo rebateInfo = new RebateInfo();
                            rebateInfo.setRebateTypeId(x.getRebateTypeId());
                            rebateInfo.setPublicPolicy(x.getPublicPolicy());
                            rebateInfo.setPublicAfter(x.getPublicAfter());
                            rebateInfo.setPrivatePolicy(x.getPrivatePolicy());
                            rebateInfo.setPrivateAfter(x.getPrivateAfter());
                            return rebateInfo;
                        }));
    }

    /**
     * 缓存查询返点信息
     *
     * @param rebateInfoCacheMap
     * @param reqVo
     * @return
     */
    private GetRebateInfoRespVo queryRebateInfoByCache(Map<String, GetRebateInfoRespVo> rebateInfoCacheMap, QueryRebateInfoReqVo reqVo) {
        GetRebateInfoRespVo rebateInfo = null;

        String rebateCacheKey = Arrays.asList(reqVo.getCustId(), reqVo.getAcctTypeId(), reqVo.getAgentId(), reqVo.getSystemTagId(), reqVo.getIndustryTypeId()).stream().map(String::valueOf).collect(Collectors.joining(","));
        if (rebateInfoCacheMap.containsKey(rebateCacheKey)) {
            rebateInfo = rebateInfoCacheMap.get(rebateCacheKey);
        } else {
            rebateInfo = rebateInfoMapper.queryRebateInfo(reqVo);
            rebateInfoCacheMap.put(rebateCacheKey, rebateInfo);
        }
        return rebateInfo;
    }


    @Override
    public String exportAdvAcct(QueryAdvAcctReqVo reqVo) {

        reqVo.setPageIndex(1);
        reqVo.setPageSize(-1);
        Page<QueryAdvAcctRespVo> queryAdvAcctRespVoPage = this.queryList(reqVo);

        List<ExportAdvertiserAcctInfoVo> exportCustomerInfoVos = BeanUtil.copyToList(queryAdvAcctRespVoPage.getRecords(), ExportAdvertiserAcctInfoVo.class);
        exportCustomerInfoVos.forEach(x -> x.setAcctStatusStr(x.getAcctStatus() == 1 ? "启用" : "禁用"));
        String savePath = baseConfig.customerDownloadPath + "file/downloadfile/advAcctRecord/";
        File file = new File(savePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        String saveFileName = "广告账户信息_" + System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(savePath + saveFileName);
        FileOutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(exportCustomerInfoVos, ExportAdvertiserAcctInfoVo.class, outputStream);
            // 上传到oss
            String objectKey = "advAcctRecord".concat("/").concat(saveFileName);
            String allPath = savePath + saveFileName;
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
            return baseConfig.tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导入文件异常:", e);
            throw new BaseServiceException(ExceptionEnum.FILE_EXPORT_ERROR);
        }
    }

    @Override
    public int delAdvertiserAcctInfo(Long id) {
        // 将广告账户返点设置为过期
        LambdaUpdateWrapper<AdvertiserAcctRebateInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AdvertiserAcctRebateInfo::getAdvAcctId, id)
                .isNull(AdvertiserAcctRebateInfo::getEndTime)
                .set(AdvertiserAcctRebateInfo::getEndTime, new Date())
                .set(AdvertiserAcctRebateInfo::getUpdateBy, 1);
        advertiserAcctRebateInfoMapper.update(updateWrapper);
        return advertiserAcctInfoMapper.delAdvertiserAcctInfo(id);
    }

    @Override
    @LogExecution(typeEnum = ModifyTypeEnum.ADVACCTINFO)
    public Integer updateById(UpdateAdvAcctInfoReqVo reqVo, String userId) {
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.selectById(reqVo.getId());
        if (advertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户不存在， 更新失败");
        }
        String lockKey = String.format(RedisKeyConstant.OCEAN_AD_ACCOUNT_UPDATE_LOCK_KEY, advertiserAcctInfo.getAdvertiserId());
        if (redisUtils.exists(lockKey)){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"当前广告账户正在更新中，请稍后再试");
        }
        redisUtils.lock(lockKey, "1", 10);
        AdvertiserAcctInfo updateAdvertiserAcctInfo = new AdvertiserAcctInfo();
        BeanUtils.copyProperties(advertiserAcctInfo, updateAdvertiserAcctInfo);
        // 更新数据
        updateAdvertiserAcctInfo.setCustId(reqVo.getCustId());
        updateAdvertiserAcctInfo.setSystemTagId(reqVo.getSystemTagId());
        updateAdvertiserAcctInfo.setUpdateBy(userId);
        updateAdvertiserAcctInfo.setAcctTypeId(reqVo.getAcctTypeId());
        updateAdvertiserAcctInfo.setSecondIndustryId(reqVo.getSecondIndustryId());
        updateAdvertiserAcctInfo.setFirstIndustryId(reqVo.getFirstIndustryId());
        updateAdvertiserAcctInfo.setAdvertiserName(reqVo.getAdvertiserName());
        updateAdvertiserAcctInfo.setAdvertiserSubject(reqVo.getAdvertiserSubject());
        updateAdvertiserAcctInfo.setDistributionModeId(reqVo.getDistributionModeId());
        this.updateById(updateAdvertiserAcctInfo);
        List<AdvertiserAcctInfo> advList = new ArrayList<>();
        advList.add(updateAdvertiserAcctInfo);
        // 判断所属客户，代理商，账户分类，系统标签，投放形式，一级行业，二级行业是否发生变化，如果发生变化，查看返点是否发生变化
        if (!advertiserAcctInfo.getCustId().equals(reqVo.getCustId()) || !advertiserAcctInfo.getAgentId().equals(reqVo.getAgentId()) || !advertiserAcctInfo.getAcctTypeId().equals(reqVo.getAcctTypeId()) || !advertiserAcctInfo.getSystemTagId().equals(reqVo.getSystemTagId()) || !Objects.equals(advertiserAcctInfo.getDistributionModeId(), reqVo.getDistributionModeId()) || !advertiserAcctInfo.getFirstIndustryId().equals(reqVo.getFirstIndustryId()) || !advertiserAcctInfo.getSecondIndustryId().equals(reqVo.getSecondIndustryId())) {
            this.saveAdvertiserAcctRebateInfo(updateAdvertiserAcctInfo);
        }
        //检查返点是否匹配到
        checkRebate(advList);
        redisUtils.delete(lockKey);
        return 1;
    }

    @Override
    public Boolean batchUpdateAdvAcct(Long corporateId, String userId, UpdateBatchAdvAcctInfoReqVo reqVo) {
        if (StringUtils.isEmpty(reqVo.getEditCustId()) && reqVo.getSystemTagId() == null && reqVo.getFirstIndustryId() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "编辑信息不可为空");
        }
        if (reqVo.getFirstIndustryId() != null && reqVo.getSecondIndustryId() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一级行业不为空时，二级行业不能为空");
        }
        AdvertiserAcctEditRecord advertiserAcctEditRecord = new AdvertiserAcctEditRecord();
        advertiserAcctEditRecord.setCustId(reqVo.getCustId());
        advertiserAcctEditRecord.setAgentId(reqVo.getAgentId());
        JSONObject jsonObject = new JSONObject();
        if (reqVo.getEditCustId() != null) {
            CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getEditCustId());
            jsonObject.put("所属客户", customerInfo.getCustName());
        }
        if (reqVo.getSystemTagId() != null) {
            SystemTagInfo systemTagInfo = systemTagInfoMapper.selectById(reqVo.getSystemTagId());
            jsonObject.put("系统标签", systemTagInfo.getSystemTagName());
        }

        if (reqVo.getFirstIndustryId() != null) {
            OceanIndustryInfo oceanIndustryInfo = oceanIndustryInfoMapper.selectById(reqVo.getFirstIndustryId());
            jsonObject.put("一级行业", oceanIndustryInfo.getIndustryName());
            OceanIndustryInfo secondIndustry = oceanIndustryInfoMapper.selectById(reqVo.getSecondIndustryId());
            jsonObject.put("二级行业", secondIndustry.getIndustryName());
        }
        advertiserAcctEditRecord.setEditContent(jsonObject.toString());
        advertiserAcctEditRecord.setCreateBy(userId);
        advertiserAcctEditRecord.setUpdateBy(userId);
        advertiserAcctEditRecordMapper.insert(advertiserAcctEditRecord);
        List<AdvertiserAcctInfo> queryAdvAcctAdvertisetRespVos;
        // 判断要更改的广告账户选项
        if (reqVo.getOption() == 1) {
            // 更新代理商
            queryAdvAcctAdvertisetRespVos = baseMapper.queryAdvertiser(corporateId, reqVo.getAgentId(), reqVo.getCustId(), null);
        } else if (reqVo.getOption() == 2) {
            if (CollectionUtils.isEmpty(reqVo.getIds())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "请选择要批量更新的广告账户");
            }
            queryAdvAcctAdvertisetRespVos = baseMapper.queryAdvertiser(corporateId, null, null, reqVo.getIds());
        } else {
            List<Long> idList = Arrays.stream(reqVo.getIdStr().split("\\r?\\n"))
                    .map(String::trim)
                    .map(Long::valueOf)
                    .filter(x -> x != null)
                    .collect(Collectors.toList());
            if (CollectionUtil.isEmpty(idList)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "请选择要批量更新的广告账户");
            }
            queryAdvAcctAdvertisetRespVos = baseMapper.queryAdvertiser(corporateId, null, null, idList);

            List<AdvertiserAcctInfo> errorInfo = queryAdvAcctAdvertisetRespVos.stream().filter(x -> !ObjectUtil.equal(x.getAgentId(), reqVo.getAgentId())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(errorInfo)) {
                String errorIds = errorInfo.stream().map(x -> String.valueOf(x.getAdvertiserId())).collect(Collectors.joining(","));
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户id:{" + errorIds + "}不属于当前代理商");
            }

            if (org.apache.commons.lang3.StringUtils.isNotBlank(reqVo.getCustId())) {
                errorInfo = queryAdvAcctAdvertisetRespVos.stream().filter(x -> !ObjectUtil.equal(x.getCustId(), reqVo.getCustId())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(errorInfo)) {
                    String errorIds = errorInfo.stream().map(x -> String.valueOf(x.getAdvertiserId())).collect(Collectors.joining(","));
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户id:{" + errorIds + "}不属于当前客户");
                }
            }
        }
        if (CollectionUtils.isEmpty(queryAdvAcctAdvertisetRespVos)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "未查询到广告账户信息");
        }
        CompletableFuture.runAsync(() -> {
            this.batchUpdate(advertiserAcctEditRecord, queryAdvAcctAdvertisetRespVos, reqVo);
        });
        return true;
    }

    private void batchUpdate(AdvertiserAcctEditRecord advertiserAcctEditRecord, List<AdvertiserAcctInfo> queryAdvAcctAdvertisetRespVos, UpdateBatchAdvAcctInfoReqVo reqVo) {
        List<AdvertiserAcctInfo> updateAdvAcctAdvertisetRespVos = new ArrayList<>();
        List<AdvertiserAcctEditRecordDetail> advAcctEditRecordDetails = new ArrayList<>();
        for (AdvertiserAcctInfo adv : queryAdvAcctAdvertisetRespVos) {
            String lockKey = String.format(RedisKeyConstant.OCEAN_AD_ACCOUNT_UPDATE_LOCK_KEY, adv.getAdvertiserId());
            if (!redisUtils.lock(lockKey, "1", 10)){
                continue;
            }
            // 判断批量编辑是否发生修改
            boolean isUpdate = reqVo.getEditCustId() != null && !reqVo.getEditCustId().equals(adv.getCustId());
            if (reqVo.getSystemTagId() != null && !reqVo.getSystemTagId().equals(adv.getSystemTagId())){
                isUpdate =true;
            }
            if (reqVo.getFirstIndustryId() != null && !reqVo.getFirstIndustryId().equals(adv.getFirstIndustryId())){
                isUpdate =true;
            }
            if (reqVo.getSecondIndustryId() != null && !reqVo.getSecondIndustryId().equals(adv.getSecondIndustryId())){
                isUpdate =true;
            }
            if(isUpdate){
                //更新明细
                AdvertiserAcctEditRecordDetail advAcctEditRecordDetail = new AdvertiserAcctEditRecordDetail();
                advAcctEditRecordDetail.setAdvertiserAcctEditRecordId(advertiserAcctEditRecord.getId());
                advAcctEditRecordDetail.setAdvertiserId(adv.getAdvertiserId());
                advAcctEditRecordDetail.setAdvertiserName(adv.getAdvertiserName());
                advAcctEditRecordDetail.setBeforeFirstIndustryId(adv.getFirstIndustryId());
                advAcctEditRecordDetail.setBeforeSecondIndustryId(adv.getSecondIndustryId());
                advAcctEditRecordDetail.setBeforeCustId(adv.getCustId());
                advAcctEditRecordDetail.setBeforeSystemTagId(adv.getSystemTagId());
                adv.setCustId(reqVo.getEditCustId() == null ? adv.getCustId() : reqVo.getEditCustId());
                adv.setSystemTagId(reqVo.getSystemTagId() == null ? adv.getSystemTagId() : reqVo.getSystemTagId());
                adv.setSecondIndustryId(reqVo.getSecondIndustryId() == null ? adv.getSecondIndustryId() : reqVo.getSecondIndustryId());
                adv.setFirstIndustryId(reqVo.getFirstIndustryId() == null ? adv.getFirstIndustryId() : reqVo.getFirstIndustryId());
                adv.setUpdateBy(advertiserAcctEditRecord.getUpdateBy());
                advAcctEditRecordDetails.add(advAcctEditRecordDetail);
                updateAdvAcctAdvertisetRespVos.add(adv);
                this.saveAdvertiserAcctRebateInfo(adv);
            }
            redisUtils.delete(lockKey);
        }
        if (!CollectionUtils.isEmpty(advAcctEditRecordDetails)){
            advertiserAcctEditRecord.setEditTotal(advAcctEditRecordDetails.size());
            advertiserAcctEditRecord.setStatus(2);
            advertiserAcctEditRecordMapper.updateById(advertiserAcctEditRecord);
            advertiserAcctEditRecordDetailMapper.insert(advAcctEditRecordDetails);
            this.updateBatchById(updateAdvAcctAdvertisetRespVos);
        } else {
            // 为空，删除编辑记录
            LambdaUpdateWrapper<AdvertiserAcctEditRecord> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(AdvertiserAcctEditRecord::getId, advertiserAcctEditRecord.getId())
                    .set(AdvertiserAcctEditRecord::getDeleted, 0);
            advertiserAcctEditRecordMapper.update(advertiserAcctEditRecord, updateWrapper);
        }
    }

    @Override
    public Page<GetAdvAcctRespVo> queryApplyAdv(Long pageIndex, Long pageSize, Long id) {
        Page page = new Page(pageIndex, pageSize);
        return advertiserAcctInfoMapper.queryApplyAdv(page, id);
    }


    @Override
    public GetAdvInfoRespVo getAdvInfo(Long advertiserId, Long agentId, Long acctTypeId) {
        if (advertiserId < 1000000000000000L) {
            return null;
        }
        GetAdvInfoRespVo getAdvInfoRespVo = null;
        AcctTypeClassInfo acctTypeClass = acctTypeClassInfoMapper.queryByAcctTypeId(acctTypeId);
        if (acctTypeClass != null) {
            if (acctTypeClass.getAcctTypeClassName().equals("巨量千川")) {
                List<OneStopAuthInfoRespVo> authInfoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN);
                if (!CollectionUtils.isEmpty(authInfoList)) {
                    String accountOwner = authInfoList.get(0).getAccountOwnerId();

                    String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, accountOwner);
                    String accessToken = null;
                    if (redisUtils.exists(accessTokenKey)) {
                        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                    } else {
                        log.error("调用巨量查询广告主信息时，获取巨量千川token失败，key:{}", accessTokenKey);
                        //TODO 发送飞书消息授权
                        throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
                    }
                    Result<GetAdvAcctInfoRespVo> advAcctResult = oceanQianchuanFeignService.getAccountInfo(accessToken, advertiserId);
                    if (advAcctResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        GetAdvAcctInfoRespVo getAdvAcctInfoRespVo = advAcctResult.getData();
                        if (getAdvAcctInfoRespVo.getCode() == 0) {
                            getAdvInfoRespVo = new GetAdvInfoRespVo();
                            getAdvInfoRespVo.setCompany(getAdvAcctInfoRespVo.getCompany());
                            getAdvInfoRespVo.setName(getAdvAcctInfoRespVo.getName());
                            getAdvInfoRespVo.setFirstIndustryName(getAdvAcctInfoRespVo.getFirstIndustryName());
                            getAdvInfoRespVo.setSecondIndustryName(getAdvAcctInfoRespVo.getSecondIndustryName());
                            //获取一二级行业id
                            OceanIndustryInfo firstIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getFirstIndustryName(), 0L);
                            if (firstIndustry != null) {
                                getAdvInfoRespVo.setFirstIndustryId(firstIndustry.getId());
                                OceanIndustryInfo secondIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getSecondIndustryName(), firstIndustry.getId());
                                if (secondIndustry != null) {
                                    getAdvInfoRespVo.setSecondIndustryId(secondIndustry.getId());
                                }
                            }
                            return getAdvInfoRespVo;
                        } else {
                            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), getAdvAcctInfoRespVo.getMessage());
                        }
                    } else {
                        log.error("调用外部服务获取巨量账户信息失败，code:{},msg", advAcctResult.getCode(), advAcctResult.getMsg());
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
                    }
                } else {
                    log.error("未获取到授权人，agenId:{},qianchuan", agentId);
                }

            } else if (acctTypeClass.getAcctTypeClassName().equals("巨量广告") || acctTypeClass.getAcctTypeClassName().equals("信息流") || acctTypeClass.getAcctTypeClassName().equals("本地推")) {
                List<OneStopAuthInfoRespVo> authInfoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, BaseConstant.AGENT_TYPE_OCEAN_AD);
                if (!CollectionUtils.isEmpty(authInfoList)) {
                    String accountOwner = authInfoList.get(0).getAccountOwnerId();
                    String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, accountOwner);
                    String accessToken = null;
                    if (redisUtils.exists(accessTokenKey)) {
                        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                    } else {
                        log.error("调用巨量查询广告主信息时，获取巨量广告token失败，key:{}", accessTokenKey);
                        throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
                    }
                    Result<GetAdvAcctInfoRespVo> advAcctResult = oceanAdFeignService.getAccountInfo(accessToken, advertiserId);
                    if (advAcctResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        GetAdvAcctInfoRespVo getAdvAcctInfoRespVo = advAcctResult.getData();
                        if (getAdvAcctInfoRespVo.getCode() == 0) {
                            getAdvInfoRespVo = new GetAdvInfoRespVo();
                            getAdvInfoRespVo.setCompany(getAdvAcctInfoRespVo.getCompany());
                            getAdvInfoRespVo.setName(getAdvAcctInfoRespVo.getName());
                            getAdvInfoRespVo.setFirstIndustryName(getAdvAcctInfoRespVo.getFirstIndustryName());
                            getAdvInfoRespVo.setSecondIndustryName(getAdvAcctInfoRespVo.getSecondIndustryName());
                            //获取一二级行业id
                            OceanIndustryInfo firstIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getFirstIndustryName(), 0L);
                            if (firstIndustry != null) {
                                getAdvInfoRespVo.setFirstIndustryId(firstIndustry.getId());
                                OceanIndustryInfo secondIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getSecondIndustryName(), firstIndustry.getId());
                                if (secondIndustry != null) {
                                    getAdvInfoRespVo.setSecondIndustryId(secondIndustry.getId());
                                }
                            }
                            return getAdvInfoRespVo;
                        } else {
                            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), getAdvAcctInfoRespVo.getMessage());
                        }
                    } else {
                        log.error("调用外部服务获取巨量账户信息失败，code:{},msg", advAcctResult.getCode(), advAcctResult.getMsg());
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
                    }
                } else {
                    log.error("未获取到授权人，agenId:{},ad", agentId);

                }
            } else if (acctTypeClass.getAcctTypeClassName().equals("巨量星图")) {
                List<OneStopAuthInfoRespVo> authInfoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, BaseConstant.AGENT_TYPE_OCEAN_AD);
                if (!CollectionUtils.isEmpty(authInfoList)) {
                    String accountOwner = authInfoList.get(0).getAccountOwnerId();
                    String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, accountOwner);
                    String accessToken = null;
                    if (redisUtils.exists(accessTokenKey)) {
                        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                    } else {
                        log.error("调用巨量查询广告主信息时，获取巨量广告token失败，key:{}", accessTokenKey);
                        throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
                    }
                    Result<GetAdvAcctInfoRespVo> advAcctResult = oceanStarFeignService.getAccountInfo(accessToken, advertiserId);
                    if (advAcctResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        GetAdvAcctInfoRespVo getAdvAcctInfoRespVo = advAcctResult.getData();
                        if (getAdvAcctInfoRespVo.getCode() == 0) {
                            getAdvInfoRespVo = new GetAdvInfoRespVo();
                            getAdvInfoRespVo.setCompany(getAdvAcctInfoRespVo.getCompany());
                            getAdvInfoRespVo.setName(getAdvAcctInfoRespVo.getName());
                            getAdvInfoRespVo.setFirstIndustryName(getAdvAcctInfoRespVo.getFirstIndustryName());
                            getAdvInfoRespVo.setSecondIndustryName(getAdvAcctInfoRespVo.getSecondIndustryName());
                            //获取一二级行业id
                            OceanIndustryInfo firstIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getFirstIndustryName(), 0L);
                            if (firstIndustry != null) {
                                getAdvInfoRespVo.setFirstIndustryId(firstIndustry.getId());
                                OceanIndustryInfo secondIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getSecondIndustryName(), firstIndustry.getId());
                                if (secondIndustry != null) {
                                    getAdvInfoRespVo.setSecondIndustryId(secondIndustry.getId());
                                }
                            }
                            return getAdvInfoRespVo;
                        } else {
                            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), getAdvAcctInfoRespVo.getMessage());
                        }
                    } else {
                        log.error("调用外部服务获取巨量账户信息失败，code:{},msg", advAcctResult.getCode(), advAcctResult.getMsg());
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
                    }
                } else {
                    log.error("未获取到授权人，agenId:{},ad", agentId);

                }
            }
        } else {
            log.error("未获取到账户类型，id:{}", acctTypeId);
        }
        return getAdvInfoRespVo;
    }


    public int updateAcctDisable(Long id) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.selectOne(queryWrapper);
        if (advertiserAcctInfo != null && advertiserAcctInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_DISABLE) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "状态已为禁用状态");
        }
        AdvertiserAcctInfo adv = new AdvertiserAcctInfo();
        adv.setId(id);
        adv.setAcctStatus(GlobalConstant.ACCT_STATUS_DISABLE);
        adv.setUpdateBy(request.getHeader("userId"));
        return advertiserAcctInfoMapper.updateById(adv);
    }


    public int updateAcctEnable(Long id) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.selectOne(queryWrapper);
        if (advertiserAcctInfo != null && advertiserAcctInfo.getAcctStatus() != GlobalConstant.ACCT_STATUS_DISABLE) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "状态不为禁用状态");
        }
        AdvertiserAcctInfo adv = new AdvertiserAcctInfo();
        adv.setId(id);
        adv.setAcctStatus(GlobalConstant.ACCT_STATUS_ENABLE);
        adv.setUpdateBy(request.getHeader("userId"));
        return advertiserAcctInfoMapper.updateById(adv);
    }

    @Override
    public int queryAdvCount(List<Long> ids,Long corporateId) {
        return advertiserAcctInfoMapper.queryAdvCount(ids,corporateId);
    }

    @Override
    public Map<String, GetAdvertiserInfoRespVo> queryByAdvId(List<Long> advertiserIds,Long corporateId, int tranType) {
        List<GetAdvertiserInfoRespVo> advList = advertiserAcctInfoMapper.queryByAdvId(advertiserIds,corporateId);
        Map<String, GetAdvertiserInfoRespVo> resultMap = new HashMap<>();
        for (GetAdvertiserInfoRespVo adv : advList) {
            if (adv != null && tranType == TransferTypeEnum.REFUND.getType()) {
                List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(adv.getAcctTypeId(), adv.getFirstIndustryId(), adv.getSecondIndustryId(), adv.getDistributionModeId());
                if (!CollectionUtils.isEmpty(industryClassList)) {
                    adv.setIndustryTypeName(industryClassList.get(0).getIndustryClassName());
                    adv.setIndustryTypeId(industryClassList.get(0).getIndustryClassId());
                }
            }
            resultMap.put(adv.getAdvertiserId(), adv);
        }
        return resultMap;
    }

    @Override
    public AdvertiserInfoRespVo getByAdvId(Long advertiserId,Long corporateId) {
        if (advertiserId == null) {
            return null;
        }
        AdvertiserInfoRespVo getAdvertiserInfoRespVo = advertiserAcctInfoMapper.queryByAdvertiserId(advertiserId, corporateId);
        if (getAdvertiserInfoRespVo != null) {
            List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(Long.parseLong(getAdvertiserInfoRespVo.getAcctTypeId()),
                    getAdvertiserInfoRespVo.getFirstIndustryId(), getAdvertiserInfoRespVo.getSecondIndustryId(), getAdvertiserInfoRespVo.getDistributionModeId());
            if (!CollectionUtils.isEmpty(industryClassList)) {
                getAdvertiserInfoRespVo.setIndustryTypeName(industryClassList.get(0).getIndustryClassName());
                getAdvertiserInfoRespVo.setIndustryTypeId(industryClassList.get(0).getIndustryClassId());
            }
        }
        return getAdvertiserInfoRespVo;
    }

    @Override
    public void importExcel(String createUser, Long corporateId, String fileName, Integer agentType) {
        try {
            // 判断文件是否存在
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportAdvertiserAcctRecordVo> importAdvertiserAcctRecordVos = ExcelUtils.readExcel(inputStream, ImportAdvertiserAcctRecordVo.class, 2);
            if (CollectionUtils.isEmpty(importAdvertiserAcctRecordVos)) {
                return;
            }
            if (importAdvertiserAcctRecordVos.size() > 10000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }
            //队列排队处理导入
            Map<String,Object> importMap = new HashMap<>();
            importMap.put("createUser", createUser);
            importMap.put("corporateId", corporateId);
            importMap.put("agentType", agentType);
            importMap.put("fileName", fileName);
            importMap.put("importAdvertiserAcctRecordVos", JsonUtils.toJson(importAdvertiserAcctRecordVos));
            rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_ADV_ACCT_EXCHANGE, RabbitMqConstant.IMPORT_ADV_ACCT_ROUTING_KEY, JsonUtils.toJson(importMap));
        }catch (BaseServiceException e){
            throw e;
        }catch (Exception e){
              log.error("导入账户信息异常", ExceptionUtils.getStackTrace(e));
        }
    }

    @Override
    public void doImportExcel(List<ImportAdvertiserAcctRecordVo> importAdvertiserAcctRecordVos,String createUser, Long corporateId, String fileName, Integer agentType) {
        try {
            List<ExportImportAdvertiserAcctFailRecordVo> exportImportAdvertiserAcctFailRecordVos = new ArrayList<>();
            // 判断同一excel中的账户id不能重复
            List<String> repeatAdvertiserId = importAdvertiserAcctRecordVos.stream().collect(Collectors.groupingBy(ImportAdvertiserAcctRecordVo::getAdvertiserId)).entrySet().stream().filter(m -> m.getValue().size() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
            List<AdvertiserAcctInfo> advertiserAcctInfoArrayList = new ArrayList<>();
            List<AdvertiserAcctTransferRecord> transferRecordList = new ArrayList<>();
            for (ImportAdvertiserAcctRecordVo importAdvertiserAcctRecordVo : importAdvertiserAcctRecordVos) {
                // 判断账户id是否为空
                if (StringUtils.isEmpty(importAdvertiserAcctRecordVo.getAdvertiserId())) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "账户id不可为空"));
                    continue;
                }
                if (repeatAdvertiserId.contains(importAdvertiserAcctRecordVo.getAdvertiserId())) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "exel中存在相同账户id"));
                    continue;
                }
                // 判断账户id是否被添加
                AdvertiserAcctInfo advertiserAcctInfos = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(Long.parseLong(importAdvertiserAcctRecordVo.getAdvertiserId().trim()), corporateId);
                if (advertiserAcctInfos!=null) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "账户id已存在"));
                    continue;
                }
                // 获取代理商信息
                AgentInfo agentInfo = agentInfoService.queryByCorporateIdAgentName(corporateId, GlobalConstant.PLATFORM_OCEAN_ID, importAdvertiserAcctRecordVo.getAgentName());
                if (agentInfo == null) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "未匹配到代理商信息"));
                    continue;
                }
                if (!agentType.equals(agentInfo.getAgentType())) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "代理商类型不匹配"));
                    continue;
                }
                // 获取客户信息
                QueryWrapper<CustomerInfo> customerInfoQueryWrapper = new QueryWrapper<>();
                customerInfoQueryWrapper.eq("t.deleted", 1)
                        .eq("t.cust_name", importAdvertiserAcctRecordVo.getCustName().trim())
                        .eq("t.corporate_id", corporateId);
                List<CustomerInfo> customerInfos = customerInfoMapper.findInternalCustomerInfoList(customerInfoQueryWrapper);
                if (CollectionUtils.isEmpty(customerInfos)) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "未匹配到客户信息"));
                    continue;
                }
                if (customerInfos.size() > 1) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "匹配到" + customerInfos.size() + "个客户"));
                    continue;
                }
                // 获取账户分类
                LambdaQueryWrapper<AcctTypeInfo> acctTypeInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                acctTypeInfoLambdaQueryWrapper.eq(AcctTypeInfo::getDeleted, 1)
                        .eq(AcctTypeInfo::getAgentId, agentInfo.getId())
                        .eq(AcctTypeInfo::getAcctTypeName, importAdvertiserAcctRecordVo.getAcctTypeName().trim());
                AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectOne(acctTypeInfoLambdaQueryWrapper);
                if (acctTypeInfo == null) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "未匹配到账户分类"));
                    continue;
                }
                // 获取系统标签
                LambdaQueryWrapper<SystemTagInfo> systemTagInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                systemTagInfoLambdaQueryWrapper.eq(SystemTagInfo::getDeleted, 1)
                        .eq(SystemTagInfo::getAgentId, agentInfo.getId())
                        .eq(SystemTagInfo::getSystemTagName, importAdvertiserAcctRecordVo.getSystemTagName().trim());
                SystemTagInfo systemTagInfo = systemTagInfoMapper.selectOne(systemTagInfoLambdaQueryWrapper);
                if (systemTagInfo == null) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "未匹配到系统标签"));
                    continue;
                }
                // 获取账户分类类型
                LambdaQueryWrapper<AcctTypeClassInfo> acctTypeClassInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                acctTypeClassInfoLambdaQueryWrapper.eq(AcctTypeClassInfo::getDeleted, 1)
                        .eq(AcctTypeClassInfo::getId, acctTypeInfo.getAcctClassTypeId());
                AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.selectOne(acctTypeClassInfoLambdaQueryWrapper);
                if (acctTypeClassInfo == null) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "未获取到账户分类类型"));
                    continue;
                }
                if (agentInfo.getAgentType() == 1 && (
                        !StringUtils.hasLength(importAdvertiserAcctRecordVo.getAdvertiserName())
                                || !StringUtils.hasLength(importAdvertiserAcctRecordVo.getAdvertiserSubject())
                                || !StringUtils.hasLength(importAdvertiserAcctRecordVo.getFirstIndustryName())
                                || !StringUtils.hasLength(importAdvertiserAcctRecordVo.getSecondIndustryName()))) {
                    // 判断用户是否填写账户名称,主体,一二级行业,如果未填写调用巨量接口获取
                    LambdaQueryWrapper<OneStopAuthInfo> oneStopAuthInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    oneStopAuthInfoLambdaQueryWrapper.eq(OneStopAuthInfo::getDeleted, 1)
                            .eq(OneStopAuthInfo::getAgentId, agentInfo.getId());
                    if (acctTypeClassInfo.getPlatformId().equals(GlobalConstant.PLATFORM_OCEAN_ID) && acctTypeClassInfo.getAcctTypeClassName().equals("巨量千川")) {
                        oneStopAuthInfoLambdaQueryWrapper.eq(OneStopAuthInfo::getAuthTypeCode, "OCEAN_QIANCHUAN");
                    } else if ((acctTypeClassInfo.getPlatformId().equals(GlobalConstant.PLATFORM_OCEAN_ID) && (acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) || acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("巨量星图"))) {
                        oneStopAuthInfoLambdaQueryWrapper.eq(OneStopAuthInfo::getAuthTypeCode, "OCEAN_AD");
                    } else {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "当前账户分类不支持调用巨量接口"));
                        continue;
                    }
                    OneStopAuthInfo oneStopAuthInfo = oneStopAuthInfoService.getOne(oneStopAuthInfoLambdaQueryWrapper);
                    if (oneStopAuthInfo == null) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "未获取到一站式授信息"));
                        continue;
                    }
                    if (!oneStopAuthInfo.getAuthStatusCode().equals("AUTHORIZED")) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "一站式授权信息未授权"));
                        continue;
                    }
                    Result<OceanAdAcctPublicInfoRespVo> result = oceanAdAcctInfoFeignService.getOneOceanAdAcctPublicInfo(acctTypeClassInfo.getAcctTypeClassName(), oneStopAuthInfo.getAgentId(), oneStopAuthInfo.getAccountOwner(), Long.valueOf(importAdvertiserAcctRecordVo.getAdvertiserId().trim()));
                    if (!result.getCode().equals("000000")) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "调用广告账户信息接口失败"));
                        continue;
                    }
                    if (result.getData() == null) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "未获取到账户信息接口失败"));
                        continue;
                    }
                    if (StringUtils.hasLength(importAdvertiserAcctRecordVo.getAdvertiserName())) {
                        importAdvertiserAcctRecordVo.setAdvertiserName(importAdvertiserAcctRecordVo.getAdvertiserName().trim());
                    } else {
                        importAdvertiserAcctRecordVo.setAdvertiserName(result.getData().getName());
                    }
                    if (StringUtils.hasLength(importAdvertiserAcctRecordVo.getAdvertiserSubject())) {
                        importAdvertiserAcctRecordVo.setAdvertiserSubject(importAdvertiserAcctRecordVo.getAdvertiserSubject().trim());
                    } else {
                        importAdvertiserAcctRecordVo.setAdvertiserSubject(result.getData().getCompany());
                    }
                    if (StringUtils.hasLength(importAdvertiserAcctRecordVo.getFirstIndustryName())) {
                        importAdvertiserAcctRecordVo.setFirstIndustryName(importAdvertiserAcctRecordVo.getFirstIndustryName().trim());
                    } else {
                        importAdvertiserAcctRecordVo.setFirstIndustryName(result.getData().getFirstIndustryName());
                    }
                    if (StringUtils.hasLength(importAdvertiserAcctRecordVo.getSecondIndustryName())) {
                        importAdvertiserAcctRecordVo.setSecondIndustryName(importAdvertiserAcctRecordVo.getFirstIndustryName().trim());
                    } else {
                        importAdvertiserAcctRecordVo.setSecondIndustryName(result.getData().getSecondIndustryName());
                    }
                }
                // 当部位
                if (agentInfo.getAgentType() != 1) {
                    // 判断账户主体，账户名称，一级行业，二级行业是否为空
                    if (!StringUtils.hasLength(importAdvertiserAcctRecordVo.getAdvertiserSubject())) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "不为一代时，账户主体不可为空"));
                        continue;
                    }
                    if (!StringUtils.hasLength(importAdvertiserAcctRecordVo.getAdvertiserName())) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "不为一代时，账户名称不可为空"));
                        continue;
                    }
                    if (!StringUtils.hasLength(importAdvertiserAcctRecordVo.getFirstIndustryName())) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "不为一代时，一级行业不可为空"));
                        continue;
                    }
                    if (!StringUtils.hasLength(importAdvertiserAcctRecordVo.getSecondIndustryName())) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "不为一代时，二级行业不可为空"));
                        continue;
                    }
                }
                // 获取一级行业
                LambdaQueryWrapper<OceanIndustryInfo> oceanIndustryInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                oceanIndustryInfoLambdaQueryWrapper.eq(OceanIndustryInfo::getDeleted, 1)
                        .eq(OceanIndustryInfo::getIndustryName, importAdvertiserAcctRecordVo.getFirstIndustryName())
                        .eq(OceanIndustryInfo::getPid, 0);
                OceanIndustryInfo firstIndustryInfo = oceanIndustryInfoMapper.selectOne(oceanIndustryInfoLambdaQueryWrapper);
                if (firstIndustryInfo == null) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "一级行业匹配失败"));
                    continue;
                }
                // 获取二级行业
                LambdaQueryWrapper<OceanIndustryInfo> oceanSecondIndustryInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                oceanSecondIndustryInfoLambdaQueryWrapper.eq(OceanIndustryInfo::getDeleted, 1)
                        .eq(OceanIndustryInfo::getIndustryName, importAdvertiserAcctRecordVo.getSecondIndustryName())
                        .eq(OceanIndustryInfo::getPid, firstIndustryInfo.getId());
                OceanIndustryInfo secondIndustryInfo = oceanIndustryInfoMapper.selectOne(oceanSecondIndustryInfoLambdaQueryWrapper);
                if (secondIndustryInfo == null) {
                    exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "二级行业匹配失败"));
                    continue;
                }
                // 获取投放形式
                DistributionMode distributionMode = null;
                if (StringUtils.hasLength(importAdvertiserAcctRecordVo.getDistributionModeName())) {
                    LambdaQueryWrapper<DistributionMode> distributionModeLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    distributionModeLambdaQueryWrapper.eq(DistributionMode::getDeleted, 1)
                            .eq(DistributionMode::getDistributionModeName, importAdvertiserAcctRecordVo.getDistributionModeName())
                            .eq(DistributionMode::getAcctTypeId, acctTypeInfo.getId());
                    distributionMode = distributionModeMapper.selectOne(distributionModeLambdaQueryWrapper);
                    if (distributionMode == null) {
                        exportImportAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importAdvertiserAcctRecordVo, "投放形式匹配失败"));
                        continue;
                    }
                }

                //若在其他公司主体下存在广告账户且为已转户状态，则更新此条广告账户数据，并记录一条转户记录
                List<AdvertiserAcctInfo> advertiserAcctInfoList = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().eq(AdvertiserAcctInfo::getAdvertiserId,Long.valueOf(importAdvertiserAcctRecordVo.getAdvertiserId().trim()))
                        .eq(AdvertiserAcctInfo::getDeleted, 1).eq(AdvertiserAcctInfo::getAcctStatus, GlobalConstant.ACCT_STATUS_TRANSFER));
                // 保存数据
                AdvertiserAcctInfo advertiserAcctInfo = new AdvertiserAcctInfo();
                if (!CollectionUtils.isEmpty(advertiserAcctInfoList)){
                    advertiserAcctInfo = advertiserAcctInfoList.get(0);
                    AdvertiserAcctTransferRecord transferRecord = new AdvertiserAcctTransferRecord();
                    transferRecord.setAdvertiserId(Long.valueOf(importAdvertiserAcctRecordVo.getAdvertiserId().trim()));
                    transferRecord.setAgentId(agentInfo.getId());
                    transferRecord.setTransferType(BaseConstant.TRANSFER_TYPE_IN);
                    transferRecord.setCreateBy(request.getHeader("userId"));
                    transferRecord.setCreateTime(new Date());
                    transferRecordList.add(transferRecord);
                }
                advertiserAcctInfo.setAdvertiserId(Long.valueOf(importAdvertiserAcctRecordVo.getAdvertiserId().trim()));
                advertiserAcctInfo.setAcctTypeId(acctTypeInfo.getId());
                advertiserAcctInfo.setAdvertiserSubject(importAdvertiserAcctRecordVo.getAdvertiserSubject());
                advertiserAcctInfo.setAgentId(agentInfo.getId());
                if (distributionMode != null) {
                    advertiserAcctInfo.setDistributionModeId(distributionMode.getId());
                }
                advertiserAcctInfo.setCustId(customerInfos.get(0).getId());
                advertiserAcctInfo.setPlaftormId(acctTypeClassInfo.getPlatformId());
                advertiserAcctInfo.setFirstIndustryId(firstIndustryInfo.getId());
                advertiserAcctInfo.setSecondIndustryId(secondIndustryInfo.getId());
                advertiserAcctInfo.setAdvertiserName(importAdvertiserAcctRecordVo.getAdvertiserName().trim());
                advertiserAcctInfo.setSystemTagId(systemTagInfo.getId());
                advertiserAcctInfo.setCreateBy(createUser);
                advertiserAcctInfo.setUpdateBy(createUser);
                advertiserAcctInfoArrayList.add(advertiserAcctInfo);
            }
            if (!advertiserAcctInfoArrayList.isEmpty()) {
                advertiserAcctInfoArrayList.forEach(advertiserAcctInfo -> {
                    if(advertiserAcctInfo.getId()!=null){
                        this.updateById(advertiserAcctInfo);
                    }else {
                        this.save(advertiserAcctInfo);
                    }
                    this.saveAdvertiserAcctRebateInfo(advertiserAcctInfo);
                });

                //校验客户绑定商机是否首次开户，同步状态
                Date today = new Date();
                advertiserAcctInfoArrayList.stream().map(AdvertiserAcctInfo::getCustId).distinct().filter(x -> org.apache.commons.lang3.StringUtils.isNotBlank(x)).forEach(custId -> {
                    CompletableFuture.runAsync(() -> custFollowUpRecordService.syncFirstState(custId, CustFollowUpOperationTypeEnum.OPEN.getType(), today));
                });
            }
            if (!CollectionUtils.isEmpty(transferRecordList)){
                advertiserAcctTransferRecordMapper.batchInsert(transferRecordList);
            }
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/";
            File saveFile = new File(savePath + saveFileName);
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(exportImportAdvertiserAcctFailRecordVos, ExportImportAdvertiserAcctFailRecordVo.class, outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "custPayRecord".concat("/").concat(saveFileName);
            String allPath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/" + saveFileName;
            FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
            // 发送飞书消息
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            if (!StringUtils.hasLength(tenantAccessToken)) {
                log.error("获取租户token失败{}", tenantAccessToken);
                return;
            }
            // 获取飞书消息接收人
            LambdaQueryWrapper<SysUser> sysUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
            sysUserLambdaQueryWrapper.eq(SysUser::getDeleted, 1)
                    .eq(SysUser::getId, createUser);
            SysUser sysUser = sysUserMapper.selectOne(sysUserLambdaQueryWrapper);
            if (sysUser == null) {
                log.error("获取用户信息失败{}", createUser);
                return;
            }
            StringBuilder content = new StringBuilder();
            content.append("文件名称: ").append(saveFileName).append("\n");
            content.append("文件总数量: ").append(importAdvertiserAcctRecordVos.size()).append("\n");
            content.append("上传成功: ").append(importAdvertiserAcctRecordVos.size() - exportImportAdvertiserAcctFailRecordVos.size()).append("\n");
            content.append("上传失败: ").append(exportImportAdvertiserAcctFailRecordVos.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "广告账户导入结果通知", content.toString(), "下载失败明细", tosVideoBucketDomain.concat(objectKey), false);
            log.info("广告账户导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        } catch (IOException e) {
            log.error("导入文件异常:", e);
        }
    }

    @Override
    public String uploadImportExcel(MultipartFile multipartFile) {
        if (multipartFile.isEmpty()) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "参数不可为空");
        }
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String historyFileName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
        String fileName = historyFileName + System.currentTimeMillis() + suffix;
        String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
        try {
            multipartFile.transferTo(new File(path));
        } catch (IOException e) {
            log.error("上传广告账户记录失败{}", e);
            throw new BaseServiceException(ExceptionEnum.FILE_UPLOAD_ERROR);
        }
        return fileName;
    }

    private ExportImportAdvertiserAcctFailRecordVo setImportFailRecord(ImportAdvertiserAcctRecordVo importAdvertiserAcctRecordVo, String desc) {
        ExportImportAdvertiserAcctFailRecordVo exportImportAdvertiserAcctFailRecordVo = new ExportImportAdvertiserAcctFailRecordVo();
        exportImportAdvertiserAcctFailRecordVo.setCustName(importAdvertiserAcctRecordVo.getCustName());
        exportImportAdvertiserAcctFailRecordVo.setAgentName(importAdvertiserAcctRecordVo.getAgentName());
        exportImportAdvertiserAcctFailRecordVo.setAcctTypeName(importAdvertiserAcctRecordVo.getAcctTypeName());
        exportImportAdvertiserAcctFailRecordVo.setAdvertiserSubject(importAdvertiserAcctRecordVo.getAdvertiserSubject());
        exportImportAdvertiserAcctFailRecordVo.setAdvertiserId(importAdvertiserAcctRecordVo.getAdvertiserId());
        exportImportAdvertiserAcctFailRecordVo.setAdvertiserName(importAdvertiserAcctRecordVo.getAdvertiserName());
        exportImportAdvertiserAcctFailRecordVo.setFirstIndustryName(importAdvertiserAcctRecordVo.getFirstIndustryName());
        exportImportAdvertiserAcctFailRecordVo.setSecondIndustryName(importAdvertiserAcctRecordVo.getSecondIndustryName());
        exportImportAdvertiserAcctFailRecordVo.setSystemTagName(importAdvertiserAcctRecordVo.getSystemTagName());
        exportImportAdvertiserAcctFailRecordVo.setDistributionModeName(importAdvertiserAcctRecordVo.getDistributionModeName());
        exportImportAdvertiserAcctFailRecordVo.setDesc(desc);
        return exportImportAdvertiserAcctFailRecordVo;
    }


    @Override
    public List<AdvAcctRespVo> queryAdvAcct(Long acctTypeId, Long systemTagId, Long agentId, String filterParam, String custId) {
        List<AdvAcctRespVo> resultPage = advertiserAcctInfoMapper.queryAdvAcct(acctTypeId, systemTagId, agentId, filterParam, custId);
        return resultPage;
    }

    @Override
    public List<AdvAcctRespVo> queryCustAcct(Long acctTypeId, Long systemTagId, Long agentId, String filterParam, String custId) {
        CustomerInfo  customerInfo = customerInfoMapper.selectById(custId);
        if(customerInfo==null){
            return Collections.emptyList();
        }
        List<String> stringTags = Optional.ofNullable(customerInfo.getTags())
                .map(tags -> new JSONArray(tags).toList())
                .orElse(Collections.emptyList())
                .stream()
                .map(Object::toString)
                .collect(Collectors.toList());
        if (stringTags.isEmpty()) {
            return Collections.emptyList();
        }
        List<AdvAcctRespVo> resultPage = advertiserAcctInfoMapper.queryCustAcct(acctTypeId, systemTagId, agentId, filterParam, custId,stringTags);
        return resultPage;
    }

    @Async
    @Override
    public void syncOceanAdvertiserStatus() {
        // 获取所有的代理商
        LambdaQueryWrapper<AgentInfo> agentQueryWrapper = new LambdaQueryWrapper<>();
        agentQueryWrapper.eq(AgentInfo::getDeleted, 1);
        List<AgentInfo> agentInfos = agentInfoMapper.selectList(agentQueryWrapper);
        if (CollectionUtils.isEmpty(agentInfos)) {
            log.error("未获取代理商信息");
            return;
        }
        agentInfos.forEach(agentInfo -> {
            // 获取代理账户分类类型id
            List<AcctTypeClassInfo> acctTypeClassInfoIds = acctTypeClassInfoMapper.queryIdByPlatformId(agentInfo.getPlatformId());
            if (CollectionUtils.isEmpty(acctTypeClassInfoIds)) {
                log.error("未获取账户分类类型,平台{}", agentInfo.getPlatformId());
                return;
            }
            for (AcctTypeClassInfo acctTypeClassInfo : acctTypeClassInfoIds) {
                List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = null;
                String token = "";
                // 获取一站式授权信息
                if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量广告") || acctTypeClassInfo.getAcctTypeClassName().equals("本地推")) {
                    oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_AD");
                    if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                        log.error("未获取一站式授权信息,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                        continue;
                    }
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                } else if (acctTypeClassInfo.getAcctTypeClassName().equals("巨量千川")) {
                    oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_QIANCHUAN");
                    if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                        log.error("未获取一站式授权信息,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                        continue;
                    }
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                }
                if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                    log.error("未获取一站式授权信息,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                    continue;
                }
                if (org.apache.commons.lang3.StringUtils.isEmpty(token)) {
                    log.error("未获取token,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                    continue;
                }
                List<AdvertiserAcctInfo> advertiserAcctInfos1 = advertiserAcctInfoMapper.findAdvertiserInfosByAgentIdAndacctTypeClassId(agentInfo.getId(), acctTypeClassInfo.getId());
                if (CollectionUtils.isEmpty(advertiserAcctInfos1)) {
                    log.error("未获取广告主id,代理商id:{},账户分类id:{}", agentInfo.getId(), acctTypeClassInfo.getId());
                    continue;
                }
                int batchSize = 50;
                for (int i = 0; i < advertiserAcctInfos1.size(); i += batchSize) {
                    int end = Math.min(advertiserAcctInfos1.size(), i + batchSize);
                    List<Long> subAdvertiserIds = advertiserAcctInfos1.subList(i, end).stream().map(AdvertiserAcctInfo::getAdvertiserId).distinct().collect(Collectors.toList());
                    Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfos = oceanAdFeignService.queryAccountInfo(token, subAdvertiserIds);
                    if (!queryAccountInfos.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户信息失败");
                    }
                    if (CollectionUtil.isNotEmpty(queryAccountInfos.getData())) {
                        Map<Long, String> advertiserIdAndStatus = queryAccountInfos.getData().stream().collect(Collectors.toMap(QueryAdvAcctInfoRespVo::getAdvertiserId, QueryAdvAcctInfoRespVo::getAdvertiserStatus));
                        LambdaQueryWrapper<AdvertiserAcctInfo> queryWrapper = new LambdaQueryWrapper<>();
                        queryWrapper.in(AdvertiserAcctInfo::getAdvertiserId, queryAccountInfos.getData().stream().map(QueryAdvAcctInfoRespVo::getAdvertiserId).collect(Collectors.toList())).eq(AdvertiserAcctInfo::getDeleted, 1);
                        List<AdvertiserAcctInfo> advertiserAcctInfos = this.list(queryWrapper);
                        advertiserAcctInfos.forEach(advertiserAcctInfo -> {
                            advertiserAcctInfo.setOceanAdvertiserStatus(advertiserIdAndStatus.get(advertiserAcctInfo.getAdvertiserId()));
                        });
                        this.saveOrUpdateBatch(advertiserAcctInfos);
                    }
                }
            }
        });
    }

    @Override
    public QueryAdvAcctRespVo queryById(Long advertiserId, Long corporateId) {
        QueryAdvAcctRespVo respVo = baseMapper.queryById(advertiserId,corporateId);
        if (respVo == null) {
            return null;
        }
        List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(respVo.getAcctTypeId(), respVo.getFirstIndustryId(), respVo.getSecondIndustryId(), respVo.getDistributionModeId());
        if (!CollectionUtils.isEmpty(industryClassList)) {
            QueryIndustryClassRuleInfoListRespVo industryClas = industryClassList.get(0);
            QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
            queryRebateInfoReqVo.setCustId(respVo.getCustId());
            queryRebateInfoReqVo.setAcctTypeId(respVo.getAcctTypeId());
            queryRebateInfoReqVo.setAgentId(respVo.getAgentId());
            queryRebateInfoReqVo.setSystemTagId(respVo.getSystemTagId());
            queryRebateInfoReqVo.setIndustryTypeId(industryClas.getIndustryClassId());
            GetRebateInfoRespVo rebateInfo = rebateInfoMapper.queryRebateInfo(queryRebateInfoReqVo);
            respVo.setIndustryTypeName(industryClas.getIndustryClassName());
            respVo.setIndustryTypeId(industryClas.getIndustryClassId());
            if (rebateInfo != null) {
                respVo.setPrivateAfter(rebateInfo.getPrivateAfter());
                respVo.setPrivatePolicy(rebateInfo.getPrivatePolicy());
                respVo.setPublicPolicy(rebateInfo.getPublicPolicy());
                respVo.setPublicAfter(rebateInfo.getPublicAfter());
                respVo.setRebateTypeName(rebateInfo.getRebateTypeName());
            }
        }
        return respVo;
    }


    @Async
    @Override
    public void updateAdvIndustryClassInfo() {
        log.info("更新广告账户行业分类信息开始");
        // 获取全部代理商
        List<AgentInfo> agentInfos = agentInfoMapper.selectList(new LambdaQueryWrapper<>(AgentInfo.class).eq(AgentInfo::getDeleted, 1));
        if (CollectionUtils.isEmpty(agentInfos)){
            return;
        }
        agentInfos.forEach(agentInfo -> {
            // 获取代理商下全部管告账户
            List<AdvertiserAcctInfo> advertiserAcctInfos = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<>(AdvertiserAcctInfo.class).eq(AdvertiserAcctInfo::getAgentId, agentInfo.getId()).eq(AdvertiserAcctInfo::getDeleted, 1));
            if (CollectionUtils.isEmpty(advertiserAcctInfos)){
                return;
            }
            advertiserAcctInfos.forEach(advertiserAcctInfo -> {
                // 获取广告账户信息
                try {
                    GetAdvInfoRespVo advInfo = this.getAdvInfo(advertiserAcctInfo.getAdvertiserId(), agentInfo.getId(), advertiserAcctInfo.getAcctTypeId());
                    if (advInfo ==  null) {
                        return;
                    }
                    // 修改广告账户一二级行业xinx
                    UpdateAdvAcctInfoReqVo  updateAdvAcctInfoReqVo = new UpdateAdvAcctInfoReqVo();
                    updateAdvAcctInfoReqVo.setId(advertiserAcctInfo.getId());
                    updateAdvAcctInfoReqVo.setPlaftormId(advertiserAcctInfo.getPlaftormId());
                    updateAdvAcctInfoReqVo.setAdvertiserName(advertiserAcctInfo.getAdvertiserName());
                    updateAdvAcctInfoReqVo.setAdvertiserSubject(advertiserAcctInfo.getAdvertiserSubject());
                    updateAdvAcctInfoReqVo.setFirstIndustryId(advInfo.getFirstIndustryId());
                    updateAdvAcctInfoReqVo.setSecondIndustryId(advInfo.getSecondIndustryId());
                    updateAdvAcctInfoReqVo.setCustId(advertiserAcctInfo.getCustId());
                    updateAdvAcctInfoReqVo.setAcctTypeId(advertiserAcctInfo.getAcctTypeId());
                    updateAdvAcctInfoReqVo.setAgentId(advertiserAcctInfo.getAgentId());
                    updateAdvAcctInfoReqVo.setSystemTagId(advertiserAcctInfo.getSystemTagId());
                    updateAdvAcctInfoReqVo.setDistributionModeId(advertiserAcctInfo.getDistributionModeId());
                    this.updateById(updateAdvAcctInfoReqVo,"1");
                } catch (Exception e){
                    log.error("获取广告账户信息异常:{}", e.getMessage());
                }
            });
        });
        log.info("更新广告账户行业分类信息结束");
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAgent(AdvAcctUpdateAgentReqVo reqVo,Long corporateId) {
        AdvertiserAcctInfo  updateAcctInfo = new AdvertiserAcctInfo();
        updateAcctInfo.setId(reqVo.getId());
        AdvertiserAcctInfo advertiserAcctInfo =  this.baseMapper.selectById(reqVo.getId());
        if (advertiserAcctInfo == null){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未获取到广告账户信息");
        }
        if(advertiserAcctInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_DISABLE){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "禁用状态下不可转户");
        }
        if(reqVo.getAgentId()!=null){
            if(advertiserAcctInfo.getAgentId()==null){
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户代理商为空");
            }
            if(reqVo.getAgentId().longValue()== advertiserAcctInfo.getAgentId().longValue()){
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "不能选择当前所属的代理商");
            }
            if (reqVo.getAcctTypeId()==null){
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户分类不能为空");
            }
            AgentInfo agentInfo =  agentInfoMapper.selectById(reqVo.getAgentId());
            if (agentInfo== null){
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不存在");
            }
            if (reqVo.getSecondIndustryId() == null && reqVo.getFirstIndustryId() == null && reqVo.getDistributionModeId() == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放形式，一级行业，二级行业请至少填写一项");
            }
            List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(reqVo.getAcctTypeId(), reqVo.getFirstIndustryId(), reqVo.getSecondIndustryId(), reqVo.getDistributionModeId());
            if (CollectionUtils.isEmpty(industryClassList)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放形式，一级行业，二级行业填写有误，未匹配到行业分类！");
            }
            updateAcctInfo.setAgentId(reqVo.getAgentId());
            updateAcctInfo.setCustId(reqVo.getCustId());
            updateAcctInfo.setAcctTypeId(reqVo.getAcctTypeId());
            updateAcctInfo.setAdvertiserName(reqVo.getAdvertiserName());
            updateAcctInfo.setAdvertiserSubject(reqVo.getAdvertiserSubject());
            updateAcctInfo.setSystemTagId(reqVo.getSystemTagId());
            updateAcctInfo.setDistributionModeId(reqVo.getDistributionModeId());
            updateAcctInfo.setFirstIndustryId(reqVo.getFirstIndustryId());
            updateAcctInfo.setSecondIndustryId(reqVo.getSecondIndustryId());
            List<AdvertiserAcctInfo> advList = new ArrayList<>();
            advList.add(updateAcctInfo);
            checkRebate(advList);
        }else{
            updateAcctInfo.setAcctStatus(GlobalConstant.ACCT_STATUS_TRANSFER);
        }
        this.baseMapper.updateById(updateAcctInfo);
        this.saveAdvertiserAcctRebateInfo(updateAcctInfo);
        AdvertiserAcctTransferRecord transferRecord = new AdvertiserAcctTransferRecord();
        transferRecord.setAdvertiserId(reqVo.getAdvertiserId());
        transferRecord.setAgentId(advertiserAcctInfo.getAgentId());
        transferRecord.setTransferType(BaseConstant.TRANSFER_TYPE_OUT);
        transferRecord.setCreateBy(request.getHeader("userId"));
        transferRecord.setCreateTime(new Date());
        advertiserAcctTransferRecordMapper.insert(transferRecord);
    }


    @Override
    public void batchUpdateAgent(BatchUpdateAdvAgentReqVo reqVo, Long corporateId) {
        if (StringUtils.isEmpty(reqVo.getAccts().trim())){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户必填");
        }
        String accts = reqVo.getAccts().trim().replaceAll("\n", ",");
        List<String> list = new ArrayList<>(Arrays.asList(accts.split(",")));
        List<Long> advertiserIds = list.stream().map(Long::parseLong).collect(Collectors.toList());
        List<AdvertiserAcctInfo> advList =this.baseMapper.queryListByAdvertiserIdAndCorporateId(advertiserIds, corporateId);
        if (CollectionUtils.isEmpty(advList)){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "系统未查询到广告账户，输入广告账户有误！");
        }
        Set<Long> existingIds = advList.stream()
                .map(AdvertiserAcctInfo::getAdvertiserId)
                .collect(Collectors.toSet());
         // 找出不存在的 ID
        List<Long> notExistIds = advertiserIds.stream()
                .filter(id -> !existingIds.contains(id))
                .collect(Collectors.toList());
        if (!notExistIds.isEmpty()) {
            String notExistStr = notExistIds.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            throw new BaseServiceException(
                    ExceptionEnum.SYSTEM_ERROR.getCode(),
                    "账户:(" + notExistStr + ")不存在，请编辑后再保存"
            );
        }
        //若是存在禁用状态的账户，则不能进行转户
        String advertiserIdsWithDisable = advList.stream()
                .filter(adv -> adv.getAcctStatus() != null && adv.getAcctStatus() == GlobalConstant.ACCT_STATUS_DISABLE)
                .map(AdvertiserAcctInfo::getAdvertiserId)
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        if (!StringUtils.isEmpty(advertiserIdsWithDisable)) {
            throw new BaseServiceException(
                    ExceptionEnum.SYSTEM_ERROR.getCode(),
                    "账户:(" + advertiserIdsWithDisable + ")账户状态为禁用，不可转"
            );
        }
        List<AdvertiserAcctInfo> advInfoList = new ArrayList<>();
        List<AdvertiserAcctTransferRecord> transferRecordList = new ArrayList<>();
        if (reqVo.getAgentId()!=null){
            for (AdvertiserAcctInfo advInfo : advList){
                if (advInfo.getAgentId().longValue()== reqVo.getAgentId().longValue()){
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户:"+advInfo.getAdvertiserId()+"所属代理商与选择代理商一致");
                }
            }
            AgentInfo agentInfo =  agentInfoMapper.selectById(reqVo.getAgentId());
            if (agentInfo== null){
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不存在");
            }
            if(agentInfo.getAgentType() == 2){
                if(reqVo.getSystemTagId() == null){
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "系统标签必填");
                }
                if (reqVo.getSecondIndustryId() == null && reqVo.getFirstIndustryId() == null && reqVo.getDistributionModeId() == null) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放形式，一级行业，二级行业请至少填写一项");
                }
                List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(reqVo.getAcctTypeId(), reqVo.getFirstIndustryId(), reqVo.getSecondIndustryId(), reqVo.getDistributionModeId());
                if (CollectionUtils.isEmpty(industryClassList)) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放形式，一级行业，二级行业填写有误，未匹配到行业分类！");
                }
                for (AdvertiserAcctInfo adv : advList){
                    adv.setAgentId(reqVo.getAgentId());
                    adv.setAcctTypeId(reqVo.getAcctTypeId());
                    adv.setSystemTagId(reqVo.getSystemTagId());
                    adv.setDistributionModeId(reqVo.getDistributionModeId());
                    adv.setFirstIndustryId(reqVo.getFirstIndustryId());
                    adv.setSecondIndustryId(reqVo.getSecondIndustryId());
                    adv.setUpdateBy(request.getHeader("userId"));
                    adv.setUpdateTime(new Date());
                    advInfoList.add(adv);
                    AdvertiserAcctTransferRecord transferRecord = new AdvertiserAcctTransferRecord();
                    transferRecord.setAdvertiserId(adv.getAdvertiserId());
                    transferRecord.setAgentId(adv.getAgentId());
                    transferRecord.setTransferType(BaseConstant.TRANSFER_TYPE_OUT);
                    transferRecord.setCreateBy(request.getHeader("userId"));
                    transferRecord.setCreateTime(new Date());
                    transferRecordList.add(transferRecord);
                }
            }else if (agentInfo.getAgentType() == 1){
                for (AdvertiserAcctInfo adv : advList){
                    GetAdvInfoRespVo getAdvInfoRespVo = getAdvInfo(adv.getAdvertiserId(),reqVo.getAgentId(), adv.getAcctTypeId());
                    List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(reqVo.getAcctTypeId(), getAdvInfoRespVo.getFirstIndustryId(), getAdvInfoRespVo.getSecondIndustryId(), reqVo.getDistributionModeId());
                    if (CollectionUtils.isEmpty(industryClassList)) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户："+adv.getAdvertiserId()+" 投放形式，填写有误，未匹配到行业分类！");
                    }
                    adv.setAgentId(reqVo.getAgentId());
                    adv.setAcctTypeId(reqVo.getAcctTypeId());
                    adv.setSystemTagId(reqVo.getSystemTagId());
                    adv.setDistributionModeId(reqVo.getDistributionModeId());
                    adv.setFirstIndustryId(getAdvInfoRespVo.getFirstIndustryId());
                    adv.setSecondIndustryId(getAdvInfoRespVo.getSecondIndustryId());
                    adv.setUpdateBy(request.getHeader("userId"));
                    adv.setUpdateTime(new Date());
                    advInfoList.add(adv);
                    AdvertiserAcctTransferRecord transferRecord = new AdvertiserAcctTransferRecord();
                    transferRecord.setAdvertiserId(adv.getAdvertiserId());
                    transferRecord.setAgentId(adv.getAgentId());
                    transferRecord.setTransferType(BaseConstant.TRANSFER_TYPE_OUT);
                    transferRecord.setCreateBy(request.getHeader("userId"));
                    transferRecord.setCreateTime(new Date());
                    transferRecordList.add(transferRecord);
                }
            }
        }else{
            for (AdvertiserAcctInfo adv : advList){
                adv.setAcctTypeId(reqVo.getAcctTypeId());
                adv.setSystemTagId(reqVo.getSystemTagId());
                adv.setDistributionModeId(reqVo.getDistributionModeId());
                adv.setFirstIndustryId(reqVo.getFirstIndustryId());
                adv.setSecondIndustryId(reqVo.getSecondIndustryId());
                adv.setAcctStatus(GlobalConstant.ACCT_STATUS_TRANSFER);
                adv.setUpdateBy(request.getHeader("userId"));
                adv.setUpdateTime(new Date());
                advInfoList.add(adv);
                AdvertiserAcctTransferRecord transferRecord = new AdvertiserAcctTransferRecord();
                transferRecord.setAdvertiserId(adv.getAdvertiserId());
                transferRecord.setAgentId(adv.getAgentId());
                transferRecord.setTransferType(BaseConstant.TRANSFER_TYPE_OUT);
                transferRecord.setCreateBy(request.getHeader("userId"));
                transferRecord.setCreateTime(new Date());
                transferRecordList.add(transferRecord);
            }
        }
        for (AdvertiserAcctInfo adv : advInfoList){
            this.saveAdvertiserAcctRebateInfo(adv);
        }
        checkRebate(advInfoList);
        this.baseMapper.batchUpdate(advInfoList);
        this.advertiserAcctTransferRecordMapper.batchInsert(transferRecordList);
    }


    @Override
    public List<QueryAllAdvAcctReqVo> queryAdvByCustResponsId(String userId, Long acctTypeId, String advertiserId) {
        return this.baseMapper.queryAdvByCustResponsId(userId,acctTypeId,advertiserId);
    }
    @Override
    public java.util.List<String> findExistingAccountIds(java.util.List<String> advertiserIds, Long corporateId) {
        if (corporateId == null || advertiserIds == null || advertiserIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return baseMapper.findExistingAccountIds(advertiserIds, corporateId);
    }
}
