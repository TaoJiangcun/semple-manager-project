package com.semple.manager.report.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.ocean.CustFollowUpDataTallyReqVo;
import com.semple.manager.base.vo.resp.ocean.AdvertiserCostRespVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpDataAllRespVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpDataTallyRespVo;
import com.semple.manager.report.bean.AgentInfo;
import com.semple.manager.report.bean.SysUser;
import com.semple.manager.report.bean.ocean.*;
import com.semple.manager.report.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.report.mapper.AgentInfoMapper;
import com.semple.manager.report.mapper.SysUserMapper;
import com.semple.manager.report.mapper.ocean.*;
import com.semple.manager.report.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.report.service.ocean.CustFollowUpRecordService;
import com.semple.manager.report.service.xhs.impl.XhsConsumeReportServiceImpl;
import com.semple.manager.utils.util.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author zengzhewen
 * @date 2026/1/16 10:36
 * @description:
 */
@Service
@RequiredArgsConstructor
public class CustFollowUpRecordServiceImpl implements CustFollowUpRecordService {

    private final OceanConsumeReportMapper oceanConsumeReportMapper;

    private final CustFollowUpRecordMapper custFollowUpRecordMapper;

    private final CustFollowUpRecordTimesMapper custFollowUpRecordTimesMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    private final TransRecordMapper transRecordMapper;

    private final TransRecordOceanSecondaryMapper transRecordOceanSecondaryMapper;

    private final SysUserMapper sysUserMapper;

    private final WalletOceanAdvertiserRelationMapper walletOceanAdvertiserRelationMapper;

    private final WalletAcctInfoMapper walletAcctInfoMapper;

    private final OceanAdvertiserInfoMapper oceanAdvertiserInfoMapper;

    private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

    private final XhsConsumeReportServiceImpl xhsConsumeReportService;

    @Override
    public List<CustFollowUpDataTallyRespVo> dataTallyByIndicator(CustFollowUpDataTallyReqVo param) {
        //商机列表
        List<CustFollowUpRecord> custFollowUpRecordList = custFollowUpRecordMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecord>().eq(CustFollowUpRecord::getIsPublic, 1));
        custFollowUpRecordList = custFollowUpRecordList.stream().filter(x -> StringUtils.isNotBlank(x.getResponId())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custFollowUpRecordList)) {
            return Collections.EMPTY_LIST;
        }

        //无数据权限就返回空
        if (!hasPermission()) {
            return Collections.EMPTY_LIST;
        }

        //日期范围
        if (param.getDateType() != 5) {
            List<String> dateRangeList = CommonUtils.dateRange(param.getDateType());
            param.setStartTime(dateRangeList.get(0));
            param.setEndTime(dateRangeList.get(1));
        }

        if (StringUtils.isAnyBlank(param.getStartTime(), param.getEndTime())) {
            return Collections.EMPTY_LIST;
        }

        Date startTime = DateUtil.parseDateTime(param.getStartTime() + " 00:00:00");
        Date endTime = DateUtil.parseDateTime(param.getEndTime() + " 23:59:59");

        //负责人
        List<String> userIds = custFollowUpRecordList.stream().map(CustFollowUpRecord::getResponId).sorted().distinct().collect(Collectors.toList());

        //过滤已离职人员
        Map<String, String> userMap = sysUserMapper.selectBatchIds(userIds).stream().filter(x -> ObjectUtil.equal(x.getStatus(), "EMPLOYED")).collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        if (CollectionUtil.isEmpty(userMap)) {
            return Collections.EMPTY_LIST;
        }

        userIds = userMap.keySet().stream().collect(Collectors.toList());

        List<CustFollowUpDataTallyRespVo> retList = new ArrayList<>();

        //负责人对应商机列表
        Map<String, List<Long>> custFollowUpMap = custFollowUpRecordList.stream().collect(Collectors.groupingBy(CustFollowUpRecord::getResponId, Collectors.mapping(CustFollowUpRecord::getId, Collectors.toList())));

        if (param.getQuotaType() == 1) {
            Map<String, Long> creatCountByTimeMap = this.buildCreatCountByTimeMap(userIds, startTime, endTime);
            userIds.forEach(x -> retList.add(new CustFollowUpDataTallyRespVo(userMap.get(x), String.valueOf(creatCountByTimeMap.getOrDefault(x, 0L)))));

        } else if (param.getQuotaType() == 2) {
            //满足开户时间的商机id
            List<Long> openTimeIds = this.getFollowUpIdsByTimeRange(param.getStartTime(), param.getEndTime(), 1);
            userIds.forEach(x -> retList.add(new CustFollowUpDataTallyRespVo(userMap.get(x), String.valueOf(CollectionUtil.intersection(custFollowUpMap.get(x), openTimeIds).size()))));

        } else if (param.getQuotaType() == 3) {
            //满足支付时间的商机id
            List<Long> payTimeIds = this.getFollowUpIdsByTimeRange(param.getStartTime(), param.getEndTime(), 2);
            userIds.forEach(x -> retList.add(new CustFollowUpDataTallyRespVo(userMap.get(x), String.valueOf(CollectionUtil.intersection(custFollowUpMap.get(x), payTimeIds).size()))));

        } else if (param.getQuotaType() == 4) {
            //满足消耗时间的商机id
            List<Long> costTimeIds = this.getFollowUpIdsByTimeRange(param.getStartTime(), param.getEndTime(), 3);
            userIds.forEach(x -> retList.add(new CustFollowUpDataTallyRespVo(userMap.get(x), String.valueOf(CollectionUtil.intersection(custFollowUpMap.get(x), costTimeIds).size()))));

        } else if (param.getQuotaType() == 5 || param.getQuotaType() == 6) {
            List<Long> openTimeIds = this.getFollowUpIdsByTimeRange(param.getStartTime(), param.getEndTime(), 1);

            if (CollectionUtil.isEmpty(openTimeIds)) {
                userIds.forEach(x -> retList.add(new CustFollowUpDataTallyRespVo(userMap.get(x), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP).toPlainString())));
                return retList;
            }

            //查询客户对应广告账户
            Map<String, List<Long>> advertiserMap = this.buildAdvertiserMap(openTimeIds);

            //广告账户id
            List<Long> advertiseIds = CollectionUtil.isNotEmpty(advertiserMap) ? advertiserMap.values().stream().flatMap(List::stream).collect(Collectors.toList()) : Collections.EMPTY_LIST;

            //公司下代理商
            List<Long> agentIds = agentInfoMapper.selectList(null).stream().map(AgentInfo::getId).collect(Collectors.toList());

            //商机id列表
            List<Long> followUpIds = custFollowUpRecordList.stream().map(CustFollowUpRecord::getId).distinct().collect(Collectors.toList());
            //商机id-客户id列表
            Map<Long, List<String>> custMap = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>().in(CustomerInfo::getFollowUpId, followUpIds)).stream().collect(Collectors.groupingBy(CustomerInfo::getFollowUpId, Collectors.mapping(CustomerInfo::getId, Collectors.toList())));

            if (param.getQuotaType() == 5) {
                Map<String, BigDecimal> payMap = this.buildPayMap(advertiseIds, agentIds, startTime, endTime);
                userIds.forEach(x -> retList.add(new CustFollowUpDataTallyRespVo(userMap.get(x), this.sumAmount(this.getUserIds(custFollowUpMap.get(x), custMap), advertiserMap, payMap).setScale(2, RoundingMode.HALF_UP).toPlainString())));

            } else if (param.getQuotaType() == 6) {
                Map<String, BigDecimal> advCostMap = this.queryAdvertiserCostAmount(advertiseIds, param.getCorporateId(), param.getStartTime(), param.getEndTime());
                userIds.forEach(x -> retList.add(new CustFollowUpDataTallyRespVo(userMap.get(x), this.sumAmount(this.getUserIds(custFollowUpMap.get(x), custMap), advertiserMap, advCostMap).setScale(2, RoundingMode.HALF_UP).toPlainString())));

            }
        }

        return retList;
    }

    @Override
    public Page<CustFollowUpDataAllRespVo> dataTallyAll(CustFollowUpDataTallyReqVo param) {

        //商机列表
        List<CustFollowUpRecord> custFollowUpRecordList = custFollowUpRecordMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecord>().eq(CustFollowUpRecord::getIsPublic,1));
        custFollowUpRecordList = custFollowUpRecordList.stream().filter(x -> StringUtils.isNotBlank(x.getResponId())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custFollowUpRecordList)) {
            return new Page<>(param.getPageIndex(), param.getPageSize());
        }

        //无数据权限就返回空
        if (!hasPermission()) {
            return new Page<>(param.getPageIndex(), param.getPageSize());
        }

        //负责人
        List<String> userIds = custFollowUpRecordList.stream().map(CustFollowUpRecord::getResponId).sorted().distinct().collect(Collectors.toList());

        //过滤已离职人员
        Map<String, String> userMap = sysUserMapper.selectBatchIds(userIds).stream().filter(x -> ObjectUtil.equal(x.getStatus(), "EMPLOYED")).collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        if (CollectionUtil.isEmpty(userMap)) {
            return new Page<>(param.getPageIndex(), param.getPageSize());
        }

        userIds = userMap.keySet().stream().collect(Collectors.toList());

        //日期范围
        if (param.getDateType() != 5) {
            List<String> dateRangeList = CommonUtils.dateRange(param.getDateType());
            param.setStartTime(dateRangeList.get(0));
            param.setEndTime(dateRangeList.get(1));
        }

        if (StringUtils.isAnyBlank(param.getStartTime(), param.getEndTime())) {
            return new Page<>(param.getPageIndex(), param.getPageSize());
        }

        //满足开户时间的商机id
        List<Long> openTimeIds = this.getFollowUpIdsByTimeRange(param.getStartTime(), param.getEndTime(), 1);

        //满足支付时间的商机id
        List<Long> payTimeIds = this.getFollowUpIdsByTimeRange(param.getStartTime(), param.getEndTime(), 2);

        //满足消耗时间的商机id
        List<Long> costTimeIds = this.getFollowUpIdsByTimeRange(param.getStartTime(), param.getEndTime(), 3);

        //客户id-广告账户id
        Map<String, List<Long>> advertiserMap = Collections.EMPTY_MAP;
        //广告账户-充值金额
        Map<String, BigDecimal> payMap = Collections.EMPTY_MAP;
        //广告账户-消耗金额
        Map<String, BigDecimal> advCostMap = Collections.EMPTY_MAP;
        Date startTime = DateUtil.parseDateTime(param.getStartTime() + " 00:00:00");
        Date endTime = DateUtil.parseDateTime(param.getEndTime() + " 23:59:59");

        if (CollectionUtil.isNotEmpty(openTimeIds)) {

            //查询客户对应广告账户
            advertiserMap = this.buildAdvertiserMap(openTimeIds);

            //广告账户id
            List<Long> advertiseIds = CollectionUtil.isNotEmpty(advertiserMap) ? advertiserMap.values().stream().flatMap(List::stream).collect(Collectors.toList()) : Collections.EMPTY_LIST;

            //公司下代理商
            List<Long> agentIds = agentInfoMapper.selectList(null).stream().map(AgentInfo::getId).collect(Collectors.toList());

            // 已充值金额
            payMap = this.buildPayMap(advertiseIds, agentIds, startTime, endTime);

            // 已消耗金额
            advCostMap = this.queryAdvertiserCostAmount(advertiseIds, param.getCorporateId(), param.getStartTime(), param.getEndTime());
        }

        //负责人对应商机列表
        Map<String, List<Long>> custFollowUpMap = custFollowUpRecordList.stream().collect(Collectors.groupingBy(CustFollowUpRecord::getResponId, Collectors.mapping(CustFollowUpRecord::getId, Collectors.toList())));

        Page<CustFollowUpDataAllRespVo> retPage = new Page<>(param.getPageIndex(), param.getPageSize(), userIds.size());

        //手动分页
        userIds = CommonUtils.pageByList(userIds, param.getPageIndex(), param.getPageSize());
        if (CollectionUtil.isEmpty(userIds)) {
            return new Page<>(param.getPageIndex(), param.getPageSize(), userIds.size());
        }

        //负责人在统计时间内创建商机数量
        Map<String, Long> creatCountByTimeMap = this.buildCreatCountByTimeMap(userIds, startTime, endTime);

        //负责人创建商机数量
        Map<String, Long> creatCountAllMap = custFollowUpRecordMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecord>().select(CustFollowUpRecord::getId, CustFollowUpRecord::getCreateBy).in(CustFollowUpRecord::getCreateBy, userIds)).stream().collect(Collectors.groupingBy(CustFollowUpRecord::getCreateBy, Collectors.counting()));

        // 负责人对应的巨量、小红消耗
        Map<String, BigDecimal> businessCostAmountMap = this.businessCostAmount(userIds, param.getStartTime(), param.getEndTime(), param.getCorporateId());

        //商机id列表
        List<Long> followUpIds = custFollowUpRecordList.stream().map(CustFollowUpRecord::getId).distinct().collect(Collectors.toList());
        //商机id-客户id列表
        Map<Long, List<String>> custMap = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>().in(CustomerInfo::getFollowUpId, followUpIds)).stream().collect(Collectors.groupingBy(CustomerInfo::getFollowUpId, Collectors.mapping(CustomerInfo::getId, Collectors.toList())));

        //构建返回值
        CustFollowUpDataAllRespVo respVo = null;
        List<CustFollowUpDataAllRespVo> retList = new ArrayList<>();
        for (String userId : userIds) {
            respVo = new CustFollowUpDataAllRespVo();
            respVo.setUserName(userMap.get(userId));
            respVo.setQuota1(creatCountByTimeMap.getOrDefault(userId, 0L).toString());

            respVo.setQuota2(String.valueOf(CollectionUtil.intersection(custFollowUpMap.get(userId), openTimeIds).size()));
            respVo.setQuota3(String.valueOf(CollectionUtil.intersection(custFollowUpMap.get(userId), payTimeIds).size()));
            respVo.setQuota4(String.valueOf(CollectionUtil.intersection(custFollowUpMap.get(userId), costTimeIds).size()));

            //商机负责人-多个商机id  商机-多个客户
            List<String> userIds1 = this.getUserIds(custFollowUpMap.get(userId), custMap);
            respVo.setQuota5(this.sumAmount(userIds1, advertiserMap, payMap).setScale(2, RoundingMode.HALF_UP).toPlainString());
            respVo.setQuota6(this.sumAmount(userIds1, advertiserMap, advCostMap).setScale(2, RoundingMode.HALF_UP).toPlainString());

            respVo.setQuota7(creatCountAllMap.getOrDefault(userId, 0L).toString());
            respVo.setQuota8(businessCostAmountMap.getOrDefault(userId, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP).toPlainString());
            retList.add(respVo);
        }

        retPage.setRecords(retList);
        return retPage;
    }

    /**
     * 返回商机对应的客户列表
     * @param followUpIds 商机列表
     * @param custMap 商机对应的客户列表
     * @return
     */
    private List<String> getUserIds(List<Long> followUpIds, Map<Long, List<String>> custMap) {
        if (CollectionUtil.isEmpty(followUpIds) || CollectionUtil.isEmpty(custMap)) {
            return Collections.EMPTY_LIST;
        }

        return followUpIds.stream()
                .filter(custMap::containsKey)  // 过滤出在map中存在的key
                .map(custMap::get)             // 获取对应的value(List<String>)
                .flatMap(List::stream)         // 将多个List<String>扁平化为单个Stream<String>
                .collect(Collectors.toList()); // 收集为List<String>
    }

    /**
     * 时间范围内 用户创建的商机数
     *
     * @param userIds
     * @param startTime
     * @param endTime
     * @return
     */
    public Map<String, Long> buildCreatCountByTimeMap(List<String> userIds, Date startTime, Date endTime) {
        return custFollowUpRecordMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecord>().select(CustFollowUpRecord::getId, CustFollowUpRecord::getCreateBy).in(CustFollowUpRecord::getCreateBy, userIds).between(CustFollowUpRecord::getCreateTime, startTime, endTime)).stream().collect(Collectors.groupingBy(CustFollowUpRecord::getCreateBy, Collectors.counting()));
    }

    /**
     * 根据时间字段类型获取满足条件的商机ID列表
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param type      查询类型 1：开户时间  2：支付时间  3：消费时间
     * @return 商机ID列表
     */
    private List<Long> getFollowUpIdsByTimeRange(String startTime, String endTime, Integer type) {
        List<CustFollowUpRecordTimes> records;

        switch (type) {
            case 1:
                records = custFollowUpRecordTimesMapper.selectList(
                        new LambdaQueryWrapper<CustFollowUpRecordTimes>()
                                .between(CustFollowUpRecordTimes::getOpenTime, startTime, endTime));
                break;
            case 2:
                records = custFollowUpRecordTimesMapper.selectList(
                        new LambdaQueryWrapper<CustFollowUpRecordTimes>()
                                .between(CustFollowUpRecordTimes::getPayTime, startTime, endTime));
                break;
            case 3:
                records = custFollowUpRecordTimesMapper.selectList(
                        new LambdaQueryWrapper<CustFollowUpRecordTimes>()
                                .between(CustFollowUpRecordTimes::getCostTime, startTime, endTime));
                break;
            default:
                return Collections.emptyList();
        }

        return records.stream()
                .map(CustFollowUpRecordTimes::getFollowUpId)
                .collect(Collectors.toList());
    }

    /**
     * 根据商机id列表，获取对应对应的客户id-广告账户列表
     * @param followUpIds
     * @return
     */
    public Map<String, List<Long>> buildAdvertiserMap(List<Long> followUpIds) {
        //商机id-客户id列表
        Map<Long, List<String>> custMap = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>().in(CustomerInfo::getFollowUpId, followUpIds)).stream().collect(Collectors.groupingBy(CustomerInfo::getFollowUpId, Collectors.mapping(CustomerInfo::getId, Collectors.toList())));
        //客户id列表
        List<String> custIds = CollectionUtil.isNotEmpty(custMap) ? custMap.values().stream().flatMap(List::stream).collect(Collectors.toList()) : Collections.EMPTY_LIST;
        //查询客户对应广告账户
        return this.getCustAdvertiseByCost(custIds);
    }


    /**
     * 查询广告账户对应消费金额（一代+二代）
     * @param advertiseIds
     * @param agentIds
     * @param startTime
     * @param endTime
     * @return
     */
    public Map<String, BigDecimal> buildPayMap(List<Long> advertiseIds, List<Long> agentIds, Date startTime, Date endTime) {
        if (CollectionUtil.isEmpty(advertiseIds)) {
            return Collections.EMPTY_MAP;
        }
        //广告账户+指定代理商+指定日期 = 消耗金额

        //广告账户充值金额
        Map<String, BigDecimal> advPayMap = transRecordMapper.queryAdvertiserPayAmount(advertiseIds, agentIds, startTime, endTime).stream().collect(Collectors.toMap(AdvertiserCostRespVo::getAdvertiserId, AdvertiserCostRespVo::getAmount));
        //二代广告账户充值金额
        Map<String, BigDecimal> advPaySecondaryMap = transRecordOceanSecondaryMapper.queryAdvertiserPayAmount(advertiseIds.stream().map(String::valueOf).collect(Collectors.toList()), agentIds, startTime, endTime).stream().collect(Collectors.toMap(AdvertiserCostRespVo::getAdvertiserId, AdvertiserCostRespVo::getAmount));

        // 使用Stream合并两个map
        return Stream.of(advPayMap, advPaySecondaryMap)
                .flatMap(map -> map.entrySet().stream())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        BigDecimal::add  // 当key重复时，将value相加
                ));
    }

    /**
     * 金额累加
     * @param custIds        客户列表
     * @param advertiserMap 客户对应广告账户
     * @param amountMap     广告账户对应金额
     * @return
     */
    public BigDecimal sumAmount(List<String> custIds, Map<String, List<Long>> advertiserMap, Map<String, BigDecimal> amountMap) {
        if (CollectionUtil.isEmpty(custIds) || CollectionUtil.isEmpty(advertiserMap) || CollectionUtil.isEmpty(amountMap)) {
            return BigDecimal.ZERO;
        }

        // 计算所有客户的所有广告账户的金额总和
        return custIds.stream()
                .map(custId -> advertiserMap.get(custId)) // 获取每个客户对应的所有广告账户ID列表
                .filter(Objects::nonNull) // 过滤掉没有广告账户的客户
                .flatMap(List::stream) // 将多个List<Long>扁平化为Stream<Long>
                .map(advertiserId -> amountMap.get(advertiserId.toString())) // 根据广告账户ID获取金额
                .filter(Objects::nonNull) // 过滤掉null值
                .reduce(BigDecimal.ZERO, BigDecimal::add); // 累加金额
    }

    /**
     * 是否有数据权限
     * @return
     */
    public boolean hasPermission() {
        List<Long> agentList = oceanConsumeReportMapper.agentList();
        return CollectionUtil.isNotEmpty(agentList);
    }

    /**
     * 查询指定代理商+日期下的，广告账户总消耗金额
     *
     * @param advertiserIds
     * @param corporateId
     * @param start
     * @param end
     * @return
     */
    public Map<String, BigDecimal> queryAdvertiserCostAmount(List<Long> advertiserIds, Long corporateId, String start, String end) {
        if (CollectionUtil.isEmpty(advertiserIds)) {
            return Collections.EMPTY_MAP;
        }
        return oceanConsumeReportMapper.queryAdvertiserCostAmount(advertiserIds, corporateId, start, end).stream().collect(Collectors.toMap(AdvertiserCostRespVo::getAdvertiserId, AdvertiserCostRespVo::getAmount));
    }

    /**
     * 查找客户钱包对应的广告账户id
     * @return
     */
    public Map<String, List<Long>> queryAdvertiserIdByCustWallet(List<String> custIds) {
        List<WalletAcctInfo> walletAcctInfos = walletAcctInfoMapper.selectList(new LambdaQueryWrapper<WalletAcctInfo>().in(WalletAcctInfo::getCustId, custIds));
        if (CollectionUtil.isEmpty(walletAcctInfos)) {
            return Collections.EMPTY_MAP;
        }

        //客户————多个钱包id
        Map<String, List<Long>> userWalletMap = walletAcctInfos.stream().collect(Collectors.groupingBy(WalletAcctInfo::getCustId, Collectors.mapping(WalletAcctInfo::getWalletId, Collectors.toList())));

        //钱包id
        List<Long> walletIds = walletAcctInfos.stream().map(WalletAcctInfo::getId).distinct().collect(Collectors.toList());

        //钱包表查询客户对应的广告账户关联表id
        List<WalletOceanAdvertiserRelation> walletOceanAdvertiserRelations = walletOceanAdvertiserRelationMapper.selectList(new LambdaQueryWrapper<WalletOceanAdvertiserRelation>().in(WalletOceanAdvertiserRelation::getWalletAcctInfoId, walletIds));
        if (CollectionUtil.isEmpty(walletOceanAdvertiserRelations)) {
            return Collections.EMPTY_MAP;
        }

        //钱包————多个关联id
        Map<Long, List<Long>> walletRelationMap = walletOceanAdvertiserRelations.stream().collect(Collectors.groupingBy(WalletOceanAdvertiserRelation::getWalletAcctInfoId, Collectors.mapping(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId, Collectors.toList())));

        List<Long> oceanAdvertiserInfoIds = walletOceanAdvertiserRelations.stream().map(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId).distinct().collect(Collectors.toList());
        //广告账户关联id查找广告账户id
        List<OceanAdvertiserInfo> oceanAdvertiserInfos = oceanAdvertiserInfoMapper.selectBatchIds(oceanAdvertiserInfoIds);
        if (CollectionUtil.isEmpty(oceanAdvertiserInfos)) {
            return Collections.EMPTY_MAP;
        }

        //关联id————钱包id
        Map<Long, Long> oceanAdvertiserMap = oceanAdvertiserInfos.stream().collect(Collectors.toMap(OceanAdvertiserInfo::getId, OceanAdvertiserInfo::getAdvertiserId));

        List<Long> advertiserIds = null;
        Map<String, List<Long>> retList = new HashMap<>();
        for (Map.Entry<String, List<Long>> entry : userWalletMap.entrySet()) {
            advertiserIds = entry.getValue().stream()
                    .map(x -> walletRelationMap.get(x))           // 获取关联关系列表
                    .filter(Objects::nonNull)                     // 过滤掉null值（当x在map中不存在时）
                    .flatMap(relationList -> relationList.stream()) // 展开关联关系列表
                    .map(xx -> oceanAdvertiserMap.get(xx))        // 获取广告账户ID
                    .filter(Objects::nonNull)                     // 过滤掉null值（当xx在map中不存在时）
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(advertiserIds)) {
                retList.put(entry.getKey(), advertiserIds);
            }
        }
        return retList;
    }


    /**
     * 查询客户对应广告账户（消耗数据、需要去查钱包客户）
     * @param custIds
     * @return
     */
    public Map<String, List<Long>> getCustAdvertiseByCost(List<String> custIds) {
        if (CollectionUtil.isEmpty(custIds)) {
            return Collections.EMPTY_MAP;
        }
        //客户对应广告账户
        Map<String, List<Long>> advertiserMap = CollectionUtil.isNotEmpty(custIds) ? advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().select(AdvertiserAcctInfo::getCustId, AdvertiserAcctInfo::getAdvertiserId)
                .in(AdvertiserAcctInfo::getCustId, custIds)).stream().collect(Collectors.groupingBy(AdvertiserAcctInfo::getCustId, Collectors.mapping(AdvertiserAcctInfo::getAdvertiserId, Collectors.toList()))) : new HashMap<>();

        //钱包客户对应广告账户
        Map<String, List<Long>> advertiserByWalletMap = this.queryAdvertiserIdByCustWallet(custIds);

        //合并客户对应广告账户
        if (CollectionUtil.isNotEmpty(advertiserByWalletMap)) {
            for (Map.Entry<String, List<Long>> entry : advertiserByWalletMap.entrySet()) {
                String key = entry.getKey();
                List<Long> newList = entry.getValue().stream()
                        .distinct()  // 新列表先去重
                        .collect(Collectors.toList());

                advertiserMap.get(entry.getKey()).addAll(newList);
            }
        }

        for (Map.Entry<String, List<Long>> entry : advertiserMap.entrySet()) {
            entry.setValue(entry.getValue().stream().distinct().collect(Collectors.toList()));
        }

        return advertiserMap;
    }

    /**
     * 查询商务对应的巨量广告消耗金额
     * @param businessIds 员工负责的广告账户的消耗总额
     * @return 负责人-消耗金额
     */
    public Map<String, BigDecimal> businessCostAmount(List<String> businessIds, String start, String end, Long corporateId) {

        //根据商务查询所属客户
        List<CustomerInfo> customerInfos = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>().in(CustomerInfo::getBusinessId, businessIds));
        if (CollectionUtil.isEmpty(customerInfos)) {
            return Collections.EMPTY_MAP;
        }

        //商务对应客户id列表
        Map<String, List<String>> custBusinessMap = customerInfos.stream().collect(Collectors.groupingBy(CustomerInfo::getBusinessId, Collectors.mapping(CustomerInfo::getId, Collectors.toList())));

        //客户id
        List<String> custIdsList = customerInfos.stream().map(CustomerInfo::getId).collect(Collectors.toList());

        //-=-=-=-=-=-=-=
        //客户对应巨量广告账户
        Map<String, List<Long>> advertiserMap = this.getCustAdvertiseByCost(custIdsList);
        //巨量广告账户id
        List<Long> advertiseIds = CollectionUtil.isNotEmpty(advertiserMap) ? advertiserMap.values().stream().flatMap(List::stream).collect(Collectors.toList()) : Collections.EMPTY_LIST;
        //巨量广告账户对应消耗
        CompletableFuture<Map<String, BigDecimal>> futureByOcean = CompletableFuture.supplyAsync(() -> CollectionUtil.isNotEmpty(advertiseIds) ? this.queryAdvertiserCostAmount(advertiseIds, corporateId, start, end) : Collections.EMPTY_MAP);
        //-=-=-=-=-=-=-=
        //todo 异步
        //客户对应小红书广告账户
        Map<String, List<String>> advertiserByXhsMap = CollectionUtil.isNotEmpty(custIdsList) ? xhsAdvertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().in(XhsAdvertiserAcctInfo::getCustId, custIdsList)).stream().collect(Collectors.groupingBy(XhsAdvertiserAcctInfo::getCustId, Collectors.mapping(XhsAdvertiserAcctInfo::getSubAdvertiserId, Collectors.toList()))) : Collections.EMPTY_MAP;
        //小红书广告账户id
        List<String> xhsAdvertiseIds = CollectionUtil.isNotEmpty(advertiserByXhsMap) ? advertiserByXhsMap.values().stream().flatMap(List::stream).collect(Collectors.toList()) : Collections.EMPTY_LIST;
        //小红书广告账户对应消耗
        CompletableFuture<Map<String, BigDecimal>> futureByXhs = CompletableFuture.supplyAsync(() -> CollectionUtil.isNotEmpty(xhsAdvertiseIds) ? xhsConsumeReportService.queryAdvertiserCostAmount(xhsAdvertiseIds, corporateId, start, end) : Collections.EMPTY_MAP);
        //-=-=-=-=-=-=-=
        CompletableFuture.allOf(futureByOcean, futureByXhs);
        Map<String, BigDecimal> advertiseCostMap = futureByOcean.join();
        Map<String, BigDecimal> advertiseCostByXhsMap = futureByXhs.join();

        Map<String, BigDecimal> result = new HashMap<>();
        List<String> custIds = null;
        Set<Long> advertiserIdsByOcean = null;
        Set<String> advertiserIdsByXhs = null;
        for (String businessId : businessIds) {
            // 获取商务对应的客户ID列表
            custIds = custBusinessMap.get(businessId);
            if (CollectionUtil.isEmpty(custIds)) {
                result.put(businessId, BigDecimal.ZERO);
                continue;
            }

            //巨量金额计算
            advertiserIdsByOcean = custIds.stream()
                    .map(advertiserMap::get)
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());

            BigDecimal totalCostByOcean = advertiserIdsByOcean.stream()
                    .map(id -> advertiseCostMap.get(id.toString()))
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            //小红书金额计算
            advertiserIdsByXhs = custIds.stream()
                    .map(advertiserByXhsMap::get)
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());

            BigDecimal totalCostByXhs = advertiserIdsByXhs.stream()
                    .map(id -> advertiseCostByXhsMap.get(id))
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.put(businessId, totalCostByOcean.add(totalCostByXhs));
        }

        return result;
    }
}
