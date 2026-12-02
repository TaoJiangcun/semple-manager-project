package com.semple.manager.report.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.DataOverviewReqVo;
import com.semple.manager.base.vo.req.PayRecordStatisticsReqVo;
import com.semple.manager.base.vo.resp.DataOverviewRespVo;
import com.semple.manager.base.vo.resp.OceanConsumeReportRespVo;
import com.semple.manager.base.vo.resp.SubjectCostRankRespVo;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.report.bean.AgentInfo;
import com.semple.manager.report.bean.ocean.AdvertiserAcctRebateInfo;
import com.semple.manager.report.bean.ocean.OceanAdvertiserInfo;
import com.semple.manager.report.bean.ocean.WalletOceanAdvertiserRelation;
import com.semple.manager.report.bean.ocean.WalletRebateInfo;
import com.semple.manager.report.exception.ReportServiceException;
import com.semple.manager.report.mapper.AgentInfoMapper;
import com.semple.manager.report.mapper.CustomerPayRecordMapper;
import com.semple.manager.report.mapper.CustomerPrivatePayRecordMapper;
import com.semple.manager.report.mapper.ocean.*;
import com.semple.manager.report.service.DataOverviewService;
import com.semple.manager.report.service.PerformanceService;
import com.semple.manager.report.service.xhs.XhsConsumeReportService;
import com.semple.manager.utils.util.CommonUtils;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ReturnPointUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/9/24 11:07
 * @description: 数据概览
 */
@Service
@RequiredArgsConstructor
public class DataOverviewServiceImpl implements DataOverviewService {

    /** 上一周期key */
    private static final String BEFORE_KEY = "before";
    /** 当前周期key */
    private static final String CURRENT_KEY = "current";
    /** 表名 */
    private static final String TABLE_NAME = "ocean_consume_report";

    /**
     * 可以查看昨日数据的时间（定时任务13点执行，过2分钟后才能看数据）
     */
    private static final String CRON_TIME = "10:02:00";

    /**
     * 空数据，当天13点前查看昨日数据时，因为定时任务还没执行，所以默认昨日数据全为0
     */
    private static List<DataOverviewRespVo> EMPTY_DATA = new ArrayList() {{
        add(new DataOverviewRespVo(1, "0.00", "0.00", "0.00%"));
        add(new DataOverviewRespVo(2, "0.00", "0.00", "0.00%"));
        add(new DataOverviewRespVo(3, "0.00", "0.00", "0.00%"));
        add(new DataOverviewRespVo(4, "0.00", "0.00", "0.00%"));
    }};


    private final OceanConsumeReportMapper oceanConsumeReportMapper;

    private final CustomerPayRecordMapper customerPayRecordMapper;

    private final CustomerPrivatePayRecordMapper customerPrivatePayRecordMapper;

    private final AdvertiserAcctRebateInfoMapper advertiserAcctRebateInfoMapper;

    private final WalletRebateInfoMapper walletRebateInfoMapper;

    private final OceanAdvertiserInfoMapper oceanAdvertiserInfoMapper;

    private final WalletOceanAdvertiserRelationMapper walletOceanAdvertiserRelationMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final PerformanceService performanceService;

    private final XhsConsumeReportService xhsConsumeReportService;

    @Override
    public List<DataOverviewRespVo> dataOverview(DataOverviewReqVo param) {

        //校验表是否存在，没有新建
        performanceService.checkTableExists(PerformanceServiceImpl.OCEAN_TABLE_NAME + "_" + DateUtil.format(new Date(), "yyyy-MM"));
        xhsConsumeReportService.initializeTable(DateUtil.today());

        //无数据权限就返回空
        if (!hasPermission(param.getCorporateId())) {
            return Collections.EMPTY_LIST;
        }
        // 校验自定义时间参数
        this.checkCustomTime(param.getDateType(), param.getStartDay(), param.getEndDay());

        //日期范围
        Map<String, List<String>> dateRangeMap = this.dateRange(param.getDateType(), param.getStartDay(), param.getEndDay());
//        Map<String, List<String>> dateRangeMap = new HashMap<String, List<String>>() {{
//            put(BEFORE_KEY, Arrays.asList("2026-04-15,2026-04-15".split(",")));
//            put(CURRENT_KEY, Arrays.asList("2026-04-16,2026-04-16".split(",")));
//        }};
        //10点之前，昨日数据为空，统计不准,直接返回空
        if (this.checkTimeOne(param.getDateType())) {
            return EMPTY_DATA;
        }

        //上一个周期的消耗数据
        CompletableFuture<List<OceanConsumeReportRespVo>> beforeFuture = CompletableFuture.supplyAsync(() -> param.getDateType().equals(5)? Collections.emptyList():this.getConsumeReportList(param, dateRangeMap.get(BEFORE_KEY)));
        //当前周期的消耗数据
        CompletableFuture<List<OceanConsumeReportRespVo>> currentFuture = CompletableFuture.supplyAsync(() -> this.getConsumeReportList(param, dateRangeMap.get(CURRENT_KEY)));
        CompletableFuture.allOf(beforeFuture, currentFuture);

        List<OceanConsumeReportRespVo> beforeRecordList = beforeFuture.join();
        List<OceanConsumeReportRespVo> currentRecordList = currentFuture.join();


        //账户总消耗
        CompletableFuture<DataOverviewRespVo> future1 = CompletableFuture.supplyAsync(() -> {
            BigDecimal before = beforeRecordList.stream().map(OceanConsumeReportRespVo::getNoGrantCost).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal current = currentRecordList.stream().map(OceanConsumeReportRespVo::getNoGrantCost).reduce(BigDecimal.ZERO, BigDecimal::add);
            return this.buildDataOverviewRespVo(1, before, current, 1, param.getDateType());
        });

        //有消耗主体数
        CompletableFuture<DataOverviewRespVo> future2 = CompletableFuture.supplyAsync(() -> {
            long before = beforeRecordList.stream().filter(x -> x.getNoGrantCost().compareTo(BigDecimal.ZERO) > 0).map(OceanConsumeReportRespVo::getCompanyId).distinct().count();
            long current = currentRecordList.stream().filter(x -> x.getNoGrantCost().compareTo(BigDecimal.ZERO) > 0).map(OceanConsumeReportRespVo::getCompanyId).distinct().count();
            return this.buildDataOverviewRespVo(2, new BigDecimal(before), new BigDecimal(current), 3, param.getDateType());
        });

        //有消耗账户数
        CompletableFuture<DataOverviewRespVo> future3 = CompletableFuture.supplyAsync(() -> {
            long before = beforeRecordList.stream().filter(x -> x.getNoGrantCost().compareTo(BigDecimal.ZERO) > 0).map(OceanConsumeReportRespVo::getAdvertiserId).distinct().count();
            long current = currentRecordList.stream().filter(x -> x.getNoGrantCost().compareTo(BigDecimal.ZERO) > 0).map(OceanConsumeReportRespVo::getAdvertiserId).distinct().count();
            return this.buildDataOverviewRespVo(3, new BigDecimal(before), new BigDecimal(current), 3, param.getDateType());
        });

        //平均点位值
        CompletableFuture<BigDecimal> beforeFuture4 = CompletableFuture.supplyAsync(() ->param.getDateType().equals(5)? BigDecimal.ZERO:this.averagePoint(beforeRecordList, dateRangeMap.get(BEFORE_KEY), param.getCorporateId()));
        CompletableFuture<BigDecimal> currentFuture4 = CompletableFuture.supplyAsync(() -> {
            return this.averagePoint(currentRecordList, dateRangeMap.get(CURRENT_KEY), param.getCorporateId());
//            return BigDecimal.ZERO;
        });

        CompletableFuture.allOf(future1, future2, future3, beforeFuture4, currentFuture4);

        List<DataOverviewRespVo> retList = new ArrayList<>();
        retList.add(future1.join());
        retList.add(future2.join());
        retList.add(future3.join());
        retList.add(this.buildDataOverviewRespVo(4, beforeFuture4.join(), currentFuture4.join(), 2, param.getDateType()));
        return retList;
    }

    /**
     * 校验当前时间是否在当天13:02之前，因为13点才计算昨日数据，13点之前看到的数据就缺失了昨天的
     * @param dateType
     * @return true:时间在13:02:00之前  false:在13:02:00之后
     */
    public boolean checkTimeOne(Integer dateType) {
        if (dateType == 1 && DateUtil.now().compareTo(DateUtil.today() + " " + CRON_TIME) < 0) {
            return true;
        }
        return false;
    }

    /**
     * 校验当前时间是否本周第1天或者本月第1天
     * 本周或本月第1天，当前周期数据为空
     * 本周或本月第2天，13点前也是没数据，因为前一天的数据还没跑
     * @param dateType
     * @param dateList
     * @return
     */
    public boolean checkTimeTwo(Integer dateType, List<String> dateList) {
        //本周或本月第1天，当前周期为空
        if ((dateType == 3 || dateType == 4) && ObjectUtil.equal(DateUtil.today(), dateList.get(0))) {
            return true;
        }
        //本周或本月第2天，13点前也是没数据，因为前一天的数据还没跑
        if ((dateType == 3 || dateType == 4) && ObjectUtil.equal(DateUtil.today(), DateUtil.offsetDay(DateUtil.parseDate(dateList.get(0)), 1)) && DateUtil.now().compareTo(DateUtil.today() + " " + CRON_TIME) < 0) {
            return true;
        }
        return false;
    }

    private void checkCustomTime(Integer dateType,String startDay, String endDay) {
        if (!dateType.equals(5)){
            return;
        }
       // 判断结束时间是否小于今天
        LocalDate now = LocalDate.now();
        if (!now.isAfter(DateUtils.strToLocalDate(endDay,DateUtils.DATE_FORMAT))) {
            throw new ReportServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结束日期不能大于或等于今天");
        }
        // 判断开始时间和结束时间的间隔是否大于90天
        LocalDate startDate = DateUtils.strToLocalDate(startDay, DateUtils.DATE_FORMAT);
        LocalDate endDate = DateUtils.strToLocalDate(endDay, DateUtils.DATE_FORMAT);
        if (ChronoUnit.DAYS.between(startDate, endDate)>90){
            throw new ReportServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "时间间隔不能大于90天");
        }
    }




    /**
     * 构建返回值
     * @param type 统计类型
     * @param before 上一个周期值
     * @param current 当前周期值
     * @param itemShowType 元素项显示类型（只处理before和current） 1:金额千分位处理  2:金额正常保留2位小数  3:整数型
     * @param dateType 筛选时间类型
     * @return
     */
    public DataOverviewRespVo buildDataOverviewRespVo(Integer type, BigDecimal before, BigDecimal current, Integer itemShowType, Integer dateType) {

        //格式化，千分位分隔符
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.CHINA);

        DataOverviewRespVo dataOverviewRespVo = new DataOverviewRespVo();
        dataOverviewRespVo.setType(type);
        if (itemShowType == 1) {
            //金额千分位处理
            dataOverviewRespVo.setBefore(dateType.equals(5)?"-":numberFormat.format(before));
            dataOverviewRespVo.setCurrent(numberFormat.format(current));
        } else if (itemShowType == 2) {
            //金额正常保留2位小数
            dataOverviewRespVo.setBefore(dateType.equals(5)?"-":before.setScale(2, RoundingMode.HALF_UP).toPlainString());
            dataOverviewRespVo.setCurrent(current.setScale(2, RoundingMode.HALF_UP).toPlainString());
        } else if (itemShowType == 3) {
            //整数型
            dataOverviewRespVo.setBefore(dateType.equals(5)?"-":String.valueOf(before.intValue()));
            dataOverviewRespVo.setCurrent(String.valueOf(current.intValue()));
        }
        dataOverviewRespVo.setRatio(dateType.equals(5)?"-":this.calculateRatio(before, current));
        return dataOverviewRespVo;
    }

    /**
     * 获取消耗数据
     * @param param
     * @param dateList
     * @return
     */
    public List<OceanConsumeReportRespVo> getConsumeReportList(DataOverviewReqVo param, List<String> dateList) {

        //本周第1天或者本月第1天时，当前周期数据为空
        if (this.checkTimeTwo(param.getDateType(), dateList)) {
            return Collections.EMPTY_LIST;
        }
        return oceanConsumeReportMapper.queryConsumeReportList(this.getTableNames(dateList.get(0), dateList.get(1)), param, dateList.get(0), dateList.get(1));
    }


    /**
     * 平均点位值
     * @param recordList 记录列表
     * @param dateList
     * @return
     */
    public BigDecimal averagePoint(List<OceanConsumeReportRespVo> recordList, List<String> dateList, Long corporateId) {
        if (CollectionUtil.isEmpty(recordList)) {
            return BigDecimal.ZERO;
        }

        //消耗数据按广告账户、统计日期进行分组
        Map<String, Map<String, List<OceanConsumeReportRespVo>>> consumeReportMap = recordList.stream().collect(Collectors.groupingBy(x -> x.getAgentId() + "_" + x.getAdvertiserId(), Collectors.groupingBy(OceanConsumeReportRespVo::getDateStr)));

        List<Long> advertiserIds = recordList.stream().map(OceanConsumeReportRespVo::getAdvertiserId).distinct().collect(Collectors.toList());

        //广告账户表里存在的广告账户id,找广告账户返点
        List<Long> advertiserIdsByAccount = advertiserAcctRebateInfoMapper.queryAdvertiserIds(advertiserIds, corporateId).stream().map(Long::valueOf).collect(Collectors.toList());
        //广告账户表里不存的广告账户id，去找钱包返点
        advertiserIds.removeAll(advertiserIdsByAccount);

        String startTime = dateList.get(0) + " 00:00:00";
        String endTime = dateList.get(1) + " 23:59:59";

        //获取广告账户当日返点 <广告账户id,返点列表>
        //广告账户里有的就找广告账户返点
        Map<String, List<AdvertiserAcctRebateInfo>> rebateInfoByAccountMap = CollectionUtil.isNotEmpty(advertiserIdsByAccount) ? advertiserAcctRebateInfoMapper.listRecord(advertiserIdsByAccount, startTime, endTime, corporateId).stream().collect(Collectors.groupingBy(x -> x.getAgentId() + "_" + x.getAdvertiserId())) : new HashMap<>();

        //广告账户里没有的就找钱包返点
        if (CollectionUtil.isNotEmpty(advertiserIds)) {

            //广告账户id-钱包里的广告账户关联id
            Map<Long, Long> advertiserIdMap = oceanAdvertiserInfoMapper.selectList(new LambdaQueryWrapper<OceanAdvertiserInfo>().in(OceanAdvertiserInfo::getAdvertiserId, advertiserIds).inSql(OceanAdvertiserInfo::getId, "select r.ocean_advertiser_info_id from wallet_ocean_advertiser_relation r join wallet_acct_info w on w.id = r.wallet_acct_info_id join agent_info a on a.id = w.agent_id where a.corporate_id = " + corporateId.longValue() + " and a.deleted = 1 and w.deleted = 1")).stream().collect(Collectors.toMap(OceanAdvertiserInfo::getAdvertiserId, OceanAdvertiserInfo::getId, (x1, x2) -> x1));
            List<Long> oceanAdvertiserInfoIds = advertiserIdMap.values().stream().distinct().collect(Collectors.toList());
            //钱包里的广告账户关联id-钱包id
            Map<Long, Long> advertiserWalletMap = CollectionUtil.isNotEmpty(oceanAdvertiserInfoIds) ? walletOceanAdvertiserRelationMapper.selectList(new LambdaQueryWrapper<WalletOceanAdvertiserRelation>().in(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId, oceanAdvertiserInfoIds).inSql(WalletOceanAdvertiserRelation::getWalletAcctInfoId, "select w.id from wallet_acct_info w join agent_info a on a.id = w.agent_id where a.corporate_id = " + corporateId.longValue() + " and a.deleted = 1 and w.deleted = 1")).stream().collect(Collectors.toMap(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId, WalletOceanAdvertiserRelation::getWalletAcctInfoId, (x1, x2) -> x1)) : Collections.EMPTY_MAP;
            //钱包id集合
            List<Long> walletIds = advertiserWalletMap.values().stream().distinct().collect(Collectors.toList());

            //查钱包当日返点 <钱包id,<日期,返点>>
            Map<Long, List<WalletRebateInfo>> rebateInfoByWalletMap = CollectionUtil.isNotEmpty(walletIds) ? walletRebateInfoMapper.listRecord(walletIds, startTime, endTime, corporateId).stream().collect(Collectors.groupingBy(WalletRebateInfo::getWalletId)) : Collections.EMPTY_MAP;

            //将钱包-广告账户返点数据填充到广告账户返点里
            List<AdvertiserAcctRebateInfo> rebateInfoList = null;
            for (Long advertiserId : advertiserIds) {
                Long walletId = advertiserWalletMap.get(advertiserIdMap.get(advertiserId));
                if (walletId != null && rebateInfoByWalletMap.containsKey(walletId)) {

                    rebateInfoList = rebateInfoByWalletMap.get(walletId).stream().map(x -> {
                        AdvertiserAcctRebateInfo advertiserAcctRebateInfo = new AdvertiserAcctRebateInfo();
                        advertiserAcctRebateInfo.setAdvertiserId(advertiserId);
                        advertiserAcctRebateInfo.setAgentId(x.getAgentId());
                        advertiserAcctRebateInfo.setRebateTypeId(x.getRebateTypeId());
                        advertiserAcctRebateInfo.setPublicAfter(x.getPublicAfter());
                        advertiserAcctRebateInfo.setPublicPolicy(x.getPublicPolicy());
                        advertiserAcctRebateInfo.setPrivateAfter(x.getPrivateAfter());
                        advertiserAcctRebateInfo.setPrivatePolicy(x.getPrivatePolicy());
                        advertiserAcctRebateInfo.setCreateTime(x.getEffectiveTime());
                        advertiserAcctRebateInfo.setEndTime(x.getEndTime());
                        return advertiserAcctRebateInfo;
                    }).collect(Collectors.toList());

                    rebateInfoByAccountMap.put(rebateInfoList.get(0).getAgentId() + "_" + advertiserId, rebateInfoList);
                }
            }
        }

        //总金额
        BigDecimal totalCost = BigDecimal.ZERO;
        //返点后金额
        BigDecimal afterCost = BigDecimal.ZERO;
        AdvertiserAcctRebateInfo rebateInfo = null;
//        List<List<String>> list = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<OceanConsumeReportRespVo>>> entry : consumeReportMap.entrySet()) {
            for (Map.Entry<String, List<OceanConsumeReportRespVo>> childEntry : entry.getValue().entrySet()) {
                //当天的返点信息
                rebateInfo = this.getRebateInfo(rebateInfoByAccountMap.get(entry.getKey()), DateUtil.parse(childEntry.getKey(), "yyyy-MM-dd"));
                //当天有效返点
                BigDecimal effectivePoint = this.getEffectivePoint(rebateInfo);
                //当天的消耗信息
                BigDecimal cost = childEntry.getValue().stream().map(OceanConsumeReportRespVo::getNoGrantCost).reduce(BigDecimal.ZERO, BigDecimal::add);

                totalCost = totalCost.add(cost);

//                AdvertiserAcctRebateInfo finalRebateInfo = rebateInfo;
//                list.add(new ArrayList<String>() {{
//                    add(childEntry.getKey());//日期
//                    add(childEntry.getValue().get(0).getAdvertiserId().toString());//广告账户ID
//                    add(childEntry.getValue().get(0).getAdvertiserName());//广告账户名称
//                    add(finalRebateInfo.getPublicPolicy().toPlainString());//对公前
//                    add(finalRebateInfo.getPublicAfter().toPlainString());//对公后
//                    add(finalRebateInfo.getPrivatePolicy().toPlainString());//对私前
//                    add(finalRebateInfo.getPrivateAfter().toPlainString());//对私后
//                    add(rebateTypMap.getOrDefault(finalRebateInfo.getRebateTypeId(), "-"));//返点类型
//                    add(cost.toPlainString());//消耗
//                }});

                //计算返点后金额 有返点时计算返后金额，没返点时就是当前消耗金额
                BigDecimal returnAmount = rebateInfo.getRebateTypeId() != null ? ReturnPointUtil.getPostReturnAmount(CommonConstants.REBATE_TYPE_MAP.get(rebateInfo.getRebateTypeId()), effectivePoint, cost) : cost;
                afterCost = afterCost.add(returnAmount);
            }
        }

//        System.out.println("====================================");
//        System.out.println(JSONUtil.toJsonStr(list));

        return ((totalCost.divide(afterCost, 4, RoundingMode.HALF_EVEN)).subtract(BigDecimal.ONE)).multiply(new BigDecimal("100"));
    }


    /**
     * 获取有效返点
     * @return
     */
    public BigDecimal getEffectivePoint(AdvertiserAcctRebateInfo rebateInfo) {
        BigDecimal publicPoint = rebateInfo.getPublicPolicy().add(rebateInfo.getPublicAfter());
        BigDecimal privatePoint = rebateInfo.getPrivatePolicy().add(rebateInfo.getPrivateAfter());
        if (publicPoint.compareTo(BigDecimal.ZERO) == 0 && privatePoint.compareTo(BigDecimal.ZERO) > 0) {
            return privatePoint.subtract(new BigDecimal("2.5"));
        } else {
            return publicPoint;
        }
    }



    /**
     * 获取在指定时间，广告账户对应的是哪个返点规则
     * @param rebateInfoList 按生效时间正序的返点列表
     * @param effectiveTime 目标时间
     * @return
     */
    private AdvertiserAcctRebateInfo getRebateInfo(List<AdvertiserAcctRebateInfo> rebateInfoList, Date effectiveTime) {

        AdvertiserAcctRebateInfo rebateInfo = new AdvertiserAcctRebateInfo();
        rebateInfo.setRebateTypeId(null);
        rebateInfo.setPublicPolicy(BigDecimal.ZERO);
        rebateInfo.setPublicAfter(BigDecimal.ZERO);
        rebateInfo.setPrivatePolicy(BigDecimal.ZERO);
        rebateInfo.setPrivateAfter(BigDecimal.ZERO);

        if (CollectionUtil.isEmpty(rebateInfoList)) {
            return rebateInfo;
        }

        rebateInfoList = rebateInfoList.stream()
                .collect(Collectors.groupingBy(
                        info -> DateUtil.formatDate(info.getCreateTime()),  // 按日期分组
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .max((info1, info2) -> {
                                            // 计算publicPolicy + publicAfter
                                            BigDecimal public1 = info1.getPublicPolicy().add(info1.getPublicAfter());
                                            BigDecimal public2 = info2.getPublicPolicy().add(info2.getPublicAfter());

                                            // 如果public返点不为0，优先比较public返点
                                            if (public1.compareTo(BigDecimal.ZERO) != 0 || public2.compareTo(BigDecimal.ZERO) != 0) {
                                                return public1.compareTo(public2);
                                            }

                                            // 如果public返点都为0，则比较private返点
                                            BigDecimal private1 = info1.getPrivatePolicy().add(info1.getPrivateAfter());
                                            BigDecimal private2 = info2.getPrivatePolicy().add(info2.getPrivateAfter());
                                            return private1.compareTo(private2);
                                        })
                                        .orElse(null)
                        )
                ))
                .values()
                .stream()
                .map(info -> {
                    // 创建新的 AdvertiserAcctRebateInfo 对象
                    AdvertiserAcctRebateInfo newInfo = new AdvertiserAcctRebateInfo();

                    // 复制原有属性
                    newInfo.setAdvertiserId(info.getAdvertiserId());
                    newInfo.setRebateTypeId(info.getRebateTypeId());
                    newInfo.setPublicAfter(info.getPublicAfter());
                    newInfo.setPublicPolicy(info.getPublicPolicy());
                    newInfo.setPrivateAfter(info.getPrivateAfter());
                    newInfo.setPrivatePolicy(info.getPrivatePolicy());
                    newInfo.setEndTime(info.getEndTime());

                    // 将 createTime 的时分秒设置为 00:00:00
                    if (info.getCreateTime() != null) {
                        Date originalDate = info.getCreateTime();
                        LocalDateTime localDateTime = originalDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                        LocalDateTime truncatedDateTime = localDateTime.withHour(0).withMinute(0).withSecond(0).withNano(0);
                        Date truncatedDate = Date.from(truncatedDateTime.atZone(ZoneId.systemDefault()).toInstant());
                        newInfo.setCreateTime(truncatedDate);
                    }

                    return newInfo;
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(AdvertiserAcctRebateInfo::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());

        List<LocalDateTime> effectiveTimeList = rebateInfoList.stream().map(x -> x.getCreateTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()).collect(Collectors.toList());
        LocalDateTime target = effectiveTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        int index = this.findInsertionPoint(effectiveTimeList, target);
        if (index < 0) {
            return rebateInfo;
        }
        return rebateInfoList.get(index);
    }


    /**
     * 二分查找算法
     * @param localDateTimeList
     * @param target
     * @return
     */
    private int findInsertionPoint(List<LocalDateTime> localDateTimeList, LocalDateTime target) {
        int low = 0;
        int high = localDateTimeList.size() - 1;

        while (low <= high) {
            int mid = (low + high) >>> 1; // 防溢出写法
            LocalDateTime midVal = localDateTimeList.get(mid);

            if (midVal.isBefore(target)) {
                low = mid + 1;
            } else if (midVal.isAfter(target)) {
                high = mid - 1;
            } else {
                return mid; // 等于目标时间，直接返回索引
            }
        }
        return low - 1; // 插入点为 low
    }


    @Override
    public List<DataOverviewRespVo> payRecordStatistics(PayRecordStatisticsReqVo param) {

        //无数据权限就返回空
        if (!hasPermission(param.getCorporateId())) {
            return Collections.EMPTY_LIST;
        }
        // 校验自定义时间参数
        this.checkCustomTime(param.getDateType(), param.getStartDay(), param.getEndDay());

        //日期范围
        Map<String, List<String>> dateRangeMap = this.dateRange(param.getDateType(), param.getStartDay(), param.getEndDay());
        for (Map.Entry<String, List<String>> entry : dateRangeMap.entrySet()) {
            if (CollectionUtils.isEmpty(entry.getValue())){
                continue;
            }
            entry.getValue().set(0, entry.getValue().get(0) + " 00:00:00");
            entry.getValue().set(1, entry.getValue().get(1) + " 23:59:59");
        }

        param.setTags(StringUtils.isNotBlank(param.getTags()) ? param.getTags() : null);

        //对公-前一个周期
        CompletableFuture<BigDecimal> publicBeforeFuture = CompletableFuture.supplyAsync(() -> param.getDateType().equals(5)? BigDecimal.ZERO:customerPayRecordMapper.statisticsAmount(param, dateRangeMap.get(BEFORE_KEY).get(0), dateRangeMap.get(BEFORE_KEY).get(1)));
        //对公-当前周期
        CompletableFuture<BigDecimal> publicCurrentFuture = CompletableFuture.supplyAsync(() -> customerPayRecordMapper.statisticsAmount(param, dateRangeMap.get(CURRENT_KEY).get(0), dateRangeMap.get(CURRENT_KEY).get(1)));
        //对私-前一个周期
        CompletableFuture<BigDecimal> privateBeforeFuture = CompletableFuture.supplyAsync(() -> param.getDateType().equals(5)?BigDecimal.ZERO:customerPrivatePayRecordMapper.statisticsAmount(param, dateRangeMap.get(BEFORE_KEY).get(0), dateRangeMap.get(BEFORE_KEY).get(1)));
        //对私-当前周期
        CompletableFuture<BigDecimal> privateCurrentFuture = CompletableFuture.supplyAsync(() -> customerPrivatePayRecordMapper.statisticsAmount(param, dateRangeMap.get(CURRENT_KEY).get(0), dateRangeMap.get(CURRENT_KEY).get(1)));

        CompletableFuture.allOf(publicBeforeFuture, publicCurrentFuture, privateBeforeFuture, privateCurrentFuture);

        BigDecimal publicBeforeAmount = publicBeforeFuture.join();
        BigDecimal publicCurrentAmount = publicCurrentFuture.join();
        BigDecimal privateBeforeAmount = privateBeforeFuture.join();
        BigDecimal privateCurrentAmount = privateCurrentFuture.join();

        publicBeforeAmount = publicBeforeAmount == null ? BigDecimal.ZERO : publicBeforeAmount;
        publicCurrentAmount = publicCurrentAmount == null ? BigDecimal.ZERO : publicCurrentAmount;
        privateBeforeAmount = privateBeforeAmount == null ? BigDecimal.ZERO : privateBeforeAmount;
        privateCurrentAmount = privateCurrentAmount == null ? BigDecimal.ZERO : privateCurrentAmount;

        List<DataOverviewRespVo> retList = new ArrayList<>();
        //对公
        retList.add(this.buildDataOverviewRespVo(1, publicBeforeAmount, publicCurrentAmount, 1, param.getDateType()));
        //对私
        retList.add(this.buildDataOverviewRespVo(2, privateBeforeAmount, privateCurrentAmount, 1, param.getDateType()));
        //实际总值
        retList.add(this.buildDataOverviewRespVo(3, publicBeforeAmount.add(privateBeforeAmount.multiply(new BigDecimal("1.025")).setScale(2, RoundingMode.HALF_UP)), publicCurrentAmount.add(privateCurrentAmount.multiply(new BigDecimal("1.025")).setScale(2, RoundingMode.HALF_UP)), 1, param.getDateType()));

        return retList;
    }

    @Override
    public List<SubjectCostRankRespVo> subjectCostRank(DataOverviewReqVo param, Integer type) {

        //校验表是否存在，没有新建
        performanceService.checkTableExists(PerformanceServiceImpl.OCEAN_TABLE_NAME + "_" + DateUtil.format(new Date(), "yyyy-MM"));
        xhsConsumeReportService.initializeTable(DateUtil.today());

        //无数据权限就返回空
        if (!hasPermission(param.getCorporateId())) {
            return Collections.EMPTY_LIST;
        }
        // 校验自定义时间参数
        this.checkCustomTime(param.getDateType(), param.getStartDay(), param.getEndDay());
        //日期范围
        Map<String, List<String>> dateRangeMap = this.dateRange(param.getDateType(), param.getStartDay(), param.getEndDay());
        List<String> dateList = dateRangeMap.get(CURRENT_KEY);

        if (this.checkTimeOne(param.getDateType()) || this.checkTimeTwo(param.getDateType(), dateList)) {
            return Collections.EMPTY_LIST;
        }

        param.setStartDay(dateRangeMap.get(CURRENT_KEY).get(0));
        param.setEndDay(dateRangeMap.get(CURRENT_KEY).get(1));

        Map<Long, String> agentNameMap = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>().eq(AgentInfo::getCorporateId, param.getCorporateId())).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName));

        List<SubjectCostRankRespVo> rankList = oceanConsumeReportMapper.queryCostRank(this.getTableNames(param.getStartDay(), param.getEndDay()), param, type);
        for (int i = 0; i < rankList.size(); i++) {
            rankList.get(i).setRank(i + 1);
        }

        rankList.forEach(x -> x.setAgentName(agentNameMap.get(x.getAgentId())));
        return rankList;
    }

    /**
     * 计算环比
     * @return
     */
    public String calculateRatio(BigDecimal before, BigDecimal current) {
        return CommonUtils.calculatePercentage(current.subtract(before), before, 2).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";
    }


    @Override
    public List<String> getTableNames(String startDay, String endDay) {
        return this.getMonthList(startDay, endDay).stream().map(x -> "`" + TABLE_NAME + "_" + x + "`").collect(Collectors.toList());
    }

    /**
     * 获取月份列表（查询不同数据库）
     * @param startDay yyyy-mm-dd
     * @param endDay
     * @return
     */
    public List<String> getMonthList(String startDay, String endDay) {
        List<String> monthList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM");

        LocalDate startDate = LocalDate.parse(startDay, formatter);
        LocalDate endDate = LocalDate.parse(endDay, formatter);

        LocalDate current = startDate.withDayOfMonth(1); // 统一从每月第一天开始
        LocalDate endMonth = endDate.withDayOfMonth(1);

        while (!current.isAfter(endMonth)) {
            monthList.add(current.format(outputFormat));
            current = current.plusMonths(1);
        }
        return monthList;
    }

    /**
     * 获取周期的日期范围
     * @param type 今日:0  昨日:1  前七日:2  本周:3  本月:4  自定义:5
     * @return
     */
    public Map<String, List<String>> dateRange(Integer type, String startDay,String endDay) {
        List<String> before = new ArrayList<>();
        List<String> current = new ArrayList<>();
        Date today = new Date();
        switch (type) {
            case 0:
                //昨天
                before.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));
                before.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));

                //今天
                current.add(DateUtil.today());
                current.add(DateUtil.today());
                break;
            case 1:
                //前天
                before.add(DateUtil.formatDate(DateUtil.offsetDay(today, -2)));
                before.add(DateUtil.formatDate(DateUtil.offsetDay(today, -2)));

                //昨天
                current.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));
                current.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));
                break;
            case 2:
                //上一个前七日第1天和最后一天
                before.add(DateUtil.formatDate(DateUtil.offsetDay(today, -14)));
                before.add(DateUtil.formatDate(DateUtil.offsetDay(today, -8)));

                //前七日第1天和最后一天
                current.add(DateUtil.formatDate(DateUtil.offsetDay(today, -7)));
                current.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));
                break;
            case 3:
                // 上周第一天和最后一天
                before.add(DateUtil.formatDate(DateUtil.beginOfWeek(DateUtil.offsetWeek(today, -1))));
                before.add(DateUtil.formatDate(DateUtil.endOfWeek(DateUtil.offsetWeek(today, -1))));

                // 本周第一天和最后一天
                current.add(DateUtil.formatDate(DateUtil.beginOfWeek(today)));
                current.add(DateUtil.formatDate(today));
                break;
            case 4:
                // 上月第一天和最后一天
                before.add(DateUtil.formatDate(DateUtil.beginOfMonth(DateUtil.offsetMonth(today, -1))));
                before.add(DateUtil.formatDate(DateUtil.endOfMonth(DateUtil.offsetMonth(today, -1))));

                // 本月第一天和最后一天
                current.add(DateUtil.formatDate(DateUtil.beginOfMonth(today)));
                current.add(DateUtil.formatDate(today));
                break;
            case 5:
                // 本月第一天和最后一天
                current.add(startDay);
                current.add(endDay);
                break;
            default:
                break;
        }
        Map<String, List<String>> retMap = new HashMap<>();
        retMap.put(BEFORE_KEY, before);
        retMap.put(CURRENT_KEY, current);
        return retMap;
    }


    /**
     * 是否有数据权限
     * @return
     */
    public boolean hasPermission(Long corporateId) {
        if (corporateId == null) {
            return false;
        }
        List<Long> agentList = oceanConsumeReportMapper.agentList();
        if (CollectionUtil.isEmpty(agentList)) {
            return false;
        }
        return agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                .eq(AgentInfo::getCorporateId, corporateId).in(AgentInfo::getId, agentList)).size() > 0;
    }
}
