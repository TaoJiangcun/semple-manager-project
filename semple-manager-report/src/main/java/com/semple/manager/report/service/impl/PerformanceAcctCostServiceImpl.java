package com.semple.manager.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.core.constants.enums.PeriodType;
import com.semple.manager.report.bean.PerformanceAcctCost;
import com.semple.manager.report.bean.PerformanceUser;
import com.semple.manager.report.bean.vo.AcctTypeVo;
import com.semple.manager.report.bean.vo.AdvCostVo;
import com.semple.manager.report.bean.vo.UserAdvVo;
import com.semple.manager.report.mapper.PerformanceAcctCostMapper;
import com.semple.manager.report.mapper.PerformanceDataOverviewMapper;
import com.semple.manager.report.mapper.PerformanceUserMapper;
import com.semple.manager.report.mapper.ocean.OceanConsumeReportMapper;
import com.semple.manager.report.mapper.xhs.XhsConsumeReportMapper;
import com.semple.manager.report.service.PerformanceAcctCostService;
import com.semple.manager.report.service.xhs.XhsConsumeReportService;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PerformanceAcctCostServiceImpl implements PerformanceAcctCostService {


    @Autowired
    private PerformanceUserMapper performanceUserMapper;

    @Autowired
    private PerformanceAcctCostMapper performanceAcctCostMapper;


    @Autowired
    private PerformanceDataOverviewMapper performanceDataOverviewMapper;

    @Autowired
    private OceanConsumeReportMapper oceanConsumeReportMapper;

    @Autowired
    private XhsConsumeReportMapper xhsConsumeReportMapper;


    private static final String OCEAN_TABLE_NAME = "ocean_consume_report_";


    private static final String XHS_TABLE_NAME = "xhs_consume_report_";

    @Override
    public void acctCostCountRank(Long corporateId,List<PerformanceUser> userList){
        performanceAcctCostMapper.delete(new LambdaQueryWrapper<PerformanceAcctCost>().eq(PerformanceAcctCost::getDeleted,1)
                .eq(PerformanceAcctCost::getCorporateId, corporateId));
        periodAcctCostCountRank(corporateId, PeriodType.YESTERDAY, userList);
        periodAcctCostCountRank(corporateId, PeriodType.THIS_WEEK,userList);
        periodAcctCostCountRank(corporateId, PeriodType.LAST_WEEK,userList);
        periodAcctCostCountRank(corporateId, PeriodType.THIS_MONTH,userList);
        periodAcctCostCountRank(corporateId, PeriodType.LAST_MONTH,userList);
    }


    public void periodAcctCostCountRank(Long corporateId, PeriodType periodType,List<PerformanceUser> userList){
        PeriodType lastPeriodType;
        PeriodType lastYearPeriodType;
        switch (periodType){
            case YESTERDAY:
                lastPeriodType = PeriodType.BEFORE_YESTERDAY;
                lastYearPeriodType = PeriodType.LAST_YEAR_YESTERDAY;
                break;
            case THIS_WEEK:
                lastPeriodType = PeriodType.LAST_WEEK;
                lastYearPeriodType = PeriodType.LAST_YEAR_THIS_WEEK;
                break;
            case LAST_WEEK:
                lastPeriodType = PeriodType.BEFORE_LAST_WEEK;
                lastYearPeriodType = PeriodType.LAST_YEAR_LAST_WEEK;
                break;
            case THIS_MONTH:
                lastPeriodType = PeriodType.LAST_MONTH;
                lastYearPeriodType = PeriodType.LAST_YEAR_THIS_MONTH;
                break;
            case LAST_MONTH:
                lastPeriodType = PeriodType.BEFORE_LAST_MONTH;
                lastYearPeriodType = PeriodType.LAST_YEAR_LAST_MONTH;
                break;
            default:
                lastPeriodType = PeriodType.BEFORE_YESTERDAY;
                lastYearPeriodType = PeriodType.LAST_YEAR_YESTERDAY;
                break;
        }
        Map<String, Object> periodAcctCostCountMap =  acctCostCount(corporateId, periodType,userList);
        Map<String, Object> lastPeriodAcctCostCountMap = acctCostCount(corporateId, lastPeriodType,userList);
        Map<String, Object> lastYearPeriodAcctCostCountMap = acctCostCount(corporateId, lastYearPeriodType,userList);

        Map<String, BigDecimal>   periodAcctTotalCostTotalMap = (Map<String, BigDecimal>)periodAcctCostCountMap.get("userAcctTotalCostTotalMap");
        Map<String, BigDecimal>   lastPeriodAcctTotalCostTotalMap = (Map<String, BigDecimal>)lastPeriodAcctCostCountMap.get("userAcctTotalCostTotalMap");
        Map<String, BigDecimal>   lastYearPeriodUserAcctTotalCostTotalMap = (Map<String, BigDecimal>)lastYearPeriodAcctCostCountMap.get("userAcctTotalCostTotalMap");

        Map<String, BigDecimal>   periodOceanAcctTotalCostTotalMap = (Map<String, BigDecimal>)periodAcctCostCountMap.get("userOceanAcctTotalCostMap");
        Map<String, BigDecimal>   lastPeriodOceanAcctTotalCostTotalMap = (Map<String, BigDecimal>)lastPeriodAcctCostCountMap.get("userOceanAcctTotalCostMap");
        Map<String, BigDecimal>   lastYearPeriodOceanAcctTotalCostTotalMap = (Map<String, BigDecimal>)lastYearPeriodAcctCostCountMap.get("userOceanAcctTotalCostMap");

        Map<String, BigDecimal>   periodXhsAcctTotalCostTotalMap = (Map<String, BigDecimal>)periodAcctCostCountMap.get("userXhsAcctTotalCostMap");
        Map<String, BigDecimal>   lastPeriodXhsAcctTotalCostTotalMap = (Map<String, BigDecimal>)lastPeriodAcctCostCountMap.get("userXhsAcctTotalCostMap");
        Map<String, BigDecimal>   lastYearPeriodXhsAcctTotalCostTotalMap = (Map<String, BigDecimal>)lastYearPeriodAcctCostCountMap.get("userXhsAcctTotalCostMap");

        Map<String, BigDecimal>   periodOceanAcctTotalCostByAcctTypeMap = (Map<String, BigDecimal>)periodAcctCostCountMap.get("userOceanAcctTotalCostByAcctTypeMap");
        Map<String, BigDecimal>   lastPeriodOceanAcctTotalCostByAcctTypeMap = (Map<String, BigDecimal>)lastPeriodAcctCostCountMap.get("userOceanAcctTotalCostByAcctTypeMap");
        Map<String, BigDecimal>   lastYearPeriodOceanAcctTotalCostByAcctTypeMap = (Map<String, BigDecimal>)lastYearPeriodAcctCostCountMap.get("userOceanAcctTotalCostByAcctTypeMap");
        List<PerformanceAcctCost> userAcctCostCountList = new ArrayList<>();
        for (PerformanceUser user : userList){
            PerformanceAcctCost periodTotalAcctCost = new PerformanceAcctCost();
            periodTotalAcctCost.setAcctTotalCost(periodAcctTotalCostTotalMap.get(user.getUserId()));
            periodTotalAcctCost.setAcctTotalCostMonthonmonth(lastPeriodAcctTotalCostTotalMap.get(user.getUserId()).compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :(periodAcctTotalCostTotalMap.get(user.getUserId()).subtract(lastPeriodAcctTotalCostTotalMap.get(user.getUserId()))
                    .divide(lastPeriodAcctTotalCostTotalMap.get(user.getUserId()),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100))));
            periodTotalAcctCost.setAcctTotalCostYearonyear(lastYearPeriodUserAcctTotalCostTotalMap.get(user.getUserId()).compareTo(BigDecimal.ZERO) == 0? BigDecimal.ZERO : (periodAcctTotalCostTotalMap.get(user.getUserId()).subtract(lastYearPeriodUserAcctTotalCostTotalMap.get(user.getUserId())))
                    .divide(lastYearPeriodUserAcctTotalCostTotalMap.get(user.getUserId()),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            periodTotalAcctCost.setUserId(user.getUserId());
            periodTotalAcctCost.setPeriodType(periodType.getCode());
            periodTotalAcctCost.setCreateBy("1");
            periodTotalAcctCost.setCorporateId(corporateId);
            periodTotalAcctCost.setDeleted(1);
            userAcctCostCountList.add(periodTotalAcctCost);

            PerformanceAcctCost periodOceanTotalAcctCost = new PerformanceAcctCost();
            periodOceanTotalAcctCost.setAcctTotalCost(periodOceanAcctTotalCostTotalMap.get(user.getUserId()));
            periodOceanTotalAcctCost.setAcctTotalCostMonthonmonth(lastPeriodOceanAcctTotalCostTotalMap.get(user.getUserId()).compareTo(BigDecimal.ZERO) == 0? BigDecimal.ZERO : (periodOceanAcctTotalCostTotalMap.get(user.getUserId()).subtract(lastPeriodOceanAcctTotalCostTotalMap.get(user.getUserId())))
                    .divide(lastPeriodOceanAcctTotalCostTotalMap.get(user.getUserId()),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            periodOceanTotalAcctCost.setAcctTotalCostYearonyear(lastYearPeriodOceanAcctTotalCostTotalMap.get(user.getUserId()).compareTo(BigDecimal.ZERO) == 0? BigDecimal.ZERO : (periodOceanAcctTotalCostTotalMap.get(user.getUserId()).subtract(lastYearPeriodOceanAcctTotalCostTotalMap.get(user.getUserId())))
                    .divide(lastYearPeriodOceanAcctTotalCostTotalMap.get(user.getUserId()),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            periodOceanTotalAcctCost.setUserId(user.getUserId());
            periodOceanTotalAcctCost.setPeriodType(periodType.getCode());
            periodOceanTotalAcctCost.setCreateBy("1");
            periodOceanTotalAcctCost.setDeleted(1);
            periodOceanTotalAcctCost.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            periodOceanTotalAcctCost.setCorporateId(corporateId);
            userAcctCostCountList.add(periodOceanTotalAcctCost);


            PerformanceAcctCost periodXhsTotalAcctCost = new PerformanceAcctCost();
            periodXhsTotalAcctCost.setAcctTotalCost(periodXhsAcctTotalCostTotalMap.get(user.getUserId()));
            periodXhsTotalAcctCost.setAcctTotalCostMonthonmonth(lastPeriodXhsAcctTotalCostTotalMap.get(user.getUserId()).compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodXhsAcctTotalCostTotalMap.get(user.getUserId()).subtract(lastPeriodXhsAcctTotalCostTotalMap.get(user.getUserId()))).
                    divide(lastPeriodXhsAcctTotalCostTotalMap.get(user.getUserId()),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            periodXhsTotalAcctCost.setAcctTotalCostYearonyear(lastYearPeriodXhsAcctTotalCostTotalMap.get(user.getUserId()).compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodXhsAcctTotalCostTotalMap.get(user.getUserId()).subtract(lastYearPeriodXhsAcctTotalCostTotalMap.get(user.getUserId()))).
                    divide(lastYearPeriodXhsAcctTotalCostTotalMap.get(user.getUserId()),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            periodXhsTotalAcctCost.setUserId(user.getUserId());
            periodXhsTotalAcctCost.setPeriodType(periodType.getCode());
            periodXhsTotalAcctCost.setCreateBy("1");
            periodXhsTotalAcctCost.setDeleted(1);
            periodXhsTotalAcctCost.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            periodXhsTotalAcctCost.setCorporateId(corporateId);
            userAcctCostCountList.add(periodXhsTotalAcctCost);

            PerformanceAcctCost periodOceanQianchuanTotalAcctCost = new PerformanceAcctCost();
            periodOceanQianchuanTotalAcctCost.setAcctTotalCost(periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan"));
            periodOceanQianchuanTotalAcctCost.setAcctTotalCostMonthonmonth(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan").compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan")
                    .subtract(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan")))
                    .divide(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan"),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            periodOceanQianchuanTotalAcctCost.setAcctTotalCostYearonyear(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan").compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan")
                    .subtract(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan")))
                    .divide(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_qianchuan"),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            periodOceanQianchuanTotalAcctCost.setUserId(user.getUserId());
            periodOceanQianchuanTotalAcctCost.setPeriodType(periodType.getCode());
            periodOceanQianchuanTotalAcctCost.setCreateBy("1");
            periodOceanQianchuanTotalAcctCost.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            periodOceanQianchuanTotalAcctCost.setAcctType("qianchuan");
            periodOceanQianchuanTotalAcctCost.setDeleted(1);
            periodOceanQianchuanTotalAcctCost.setCorporateId(corporateId);
            userAcctCostCountList.add(periodOceanQianchuanTotalAcctCost);

            PerformanceAcctCost periodOceanAdTotalAcctCost = new PerformanceAcctCost();
            periodOceanAdTotalAcctCost.setAcctTotalCost(periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad"));
            periodOceanAdTotalAcctCost.setAcctTotalCostMonthonmonth(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad").compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad")
                    .subtract(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad")))
                    .divide(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad"),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            periodOceanAdTotalAcctCost.setAcctTotalCostYearonyear(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad").compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad")
                    .subtract(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad")))
                    .divide(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad"),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            periodOceanAdTotalAcctCost.setUserId(user.getUserId());
            periodOceanAdTotalAcctCost.setPeriodType(periodType.getCode());
            periodOceanAdTotalAcctCost.setCreateBy("1");
            periodOceanAdTotalAcctCost.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            periodOceanAdTotalAcctCost.setAcctType("ad");
            periodOceanAdTotalAcctCost.setDeleted(1);
            periodOceanAdTotalAcctCost.setCorporateId(corporateId);
            userAcctCostCountList.add(periodOceanAdTotalAcctCost);

            PerformanceAcctCost periodOceanBendituiTotalAcctCost = new PerformanceAcctCost();
            periodOceanBendituiTotalAcctCost.setAcctTotalCost(periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_benditui"));
            periodOceanBendituiTotalAcctCost.setAcctTotalCostMonthonmonth(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad").compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_benditui")
                    .subtract(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_benditui")))
                    .divide(lastPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_ad"),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            periodOceanBendituiTotalAcctCost.setAcctTotalCostYearonyear(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_benditui").compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : (periodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_benditui")
                    .subtract(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_benditui")))
                    .divide(lastYearPeriodOceanAcctTotalCostByAcctTypeMap.get(user.getUserId()+"_benditui"),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            periodOceanBendituiTotalAcctCost.setUserId(user.getUserId());
            periodOceanBendituiTotalAcctCost.setPeriodType(periodType.getCode());
            periodOceanBendituiTotalAcctCost.setCreateBy("1");
            periodOceanBendituiTotalAcctCost.setDeleted(1);
            periodOceanBendituiTotalAcctCost.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            periodOceanBendituiTotalAcctCost.setAcctType("benditui");
            periodOceanBendituiTotalAcctCost.setCorporateId(corporateId);
            userAcctCostCountList.add(periodOceanBendituiTotalAcctCost);
        }
        if (!CollectionUtils.isEmpty(userAcctCostCountList)){
            performanceAcctCostMapper.insert(userAcctCostCountList);
        }
    }
    public Map<String, Object>  acctCostCount(Long corporateId, PeriodType periodType, List<PerformanceUser> userList) {
        List<AcctTypeVo> acctTypeList =   performanceAcctCostMapper.getAcctType(corporateId);
        Map<String,List<AcctTypeVo>> acctTypeMap =  acctTypeList.stream().collect(Collectors.groupingBy(AcctTypeVo::getAcctTypeClassName));
        Map<String,List<String>> acctTypeListMap = new HashMap<>();
        for (Map.Entry<String, List<AcctTypeVo>> entry : acctTypeMap.entrySet()) {
            acctTypeListMap.put(entry.getKey(), entry.getValue().stream().map(AcctTypeVo::getAcctId).collect(Collectors.toList()));
        }
        Map<String, LocalDateTime> range = null;
        switch (periodType) {
            case TODAY:
                range = DateUtils.getTodayRange();
                break;
            case BEFORE_YESTERDAY:
                range = DateUtils.dayBeforeYesterday();
                break;
            case YESTERDAY:
                range = DateUtils.yesterday();
                break;
            case THIS_WEEK:
                range = DateUtils.thisWeek();
                break;
            case LAST_WEEK:
                range = DateUtils.lastWeek();
                break;
            case BEFORE_LAST_WEEK:
                range = DateUtils.twoWeeksAgo();
                break;
            case THIS_MONTH:
                range = DateUtils.thisMonth();
                break;
            case LAST_MONTH:
                range = DateUtils.lastMonth();
                break;
            case BEFORE_LAST_MONTH:
                range = DateUtils.twoMonthsAgo();
                break;
            case LAST_YEAR_THIS_WEEK:
                range = DateUtils.lastYearThisWeek();
                break;
            case LAST_YEAR_LAST_WEEK:
                range = DateUtils.lastYearLastWeek();
                break;
            case LAST_YEAR_THIS_MONTH:
                range = DateUtils.lastYearThisMonth();
                break;
            case LAST_YEAR_LAST_MONTH:
                range = DateUtils.lastYearLastMonth();
                break;
            case LAST_YEAR_YESTERDAY:
                range = DateUtils.lastYearYesterday();
                break;
            case LAST_YEAR_TODAY:
                range = DateUtils.getLastYearTodayRange();
                break;
            default:
                range = DateUtils.yesterday();
                break;
        }
        //统计在名单内成员巨量总消耗
        List<UserAdvVo> oceanUserAdv = performanceDataOverviewMapper.queryOceanUserAdv(corporateId);
        Map<String, BigDecimal> userOceanAcctTotalCostMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(oceanUserAdv)) {
            List<String> oceanTablesNames = getTableNamesByDateRange(range.get("startTime"), range.get("endTime"), OCEAN_TABLE_NAME);
            if (!CollectionUtils.isEmpty(oceanTablesNames)){
                for (String oceanTableName : oceanTablesNames){
                    // 检查表是否存在
                    if (oceanConsumeReportMapper.checkTableExists(oceanTableName) == 0) {
                        String createTableSql = "CREATE TABLE `" + oceanTableName + "` LIKE `ocean_consume_report`"; // 基于模板表创建
                        oceanConsumeReportMapper.createTable(createTableSql);
                    }
                }
            }
            Map<String, List<UserAdvVo>> userAdvertiserIdMap = oceanUserAdv.stream().collect(Collectors.groupingBy(UserAdvVo::getUserId));
            for (PerformanceUser user : userList) {
                BigDecimal userOceanAcctTotalCost = BigDecimal.ZERO;
                if (!CollectionUtils.isEmpty(userAdvertiserIdMap) && userAdvertiserIdMap.containsKey(user.getUserId())&& !CollectionUtils.isEmpty(oceanTablesNames)) {
                    List<Long> userAdvertiserIdList = userAdvertiserIdMap.get(user.getUserId()).stream().map(UserAdvVo::getAdvertiserId).collect(Collectors.toList());
                    userOceanAcctTotalCost = performanceAcctCostMapper.getOceanAcctTotalCost(oceanTablesNames, userAdvertiserIdList, range.get("startTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), range.get("endTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), corporateId);
                }
                userOceanAcctTotalCostMap.put(user.getUserId(), userOceanAcctTotalCost);
            }
        }
        Map<String, BigDecimal> userOceanAcctTotalCostByAcctTypeMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(oceanUserAdv)) {
            List<String> oceanTablesNames = getTableNamesByDateRange(range.get("startTime"), range.get("endTime"), OCEAN_TABLE_NAME);
            Map<String, List<UserAdvVo>> userAdvertiserIdMap = oceanUserAdv.stream().collect(Collectors.groupingBy(UserAdvVo::getUserId));
            for (PerformanceUser user : userList) {
                BigDecimal userOceanQianchuanAcctTotalCost = BigDecimal.ZERO;
                BigDecimal userOceanAdAcctTotalCost = BigDecimal.ZERO;
                BigDecimal userOceanBendituiAcctTotalCost = BigDecimal.ZERO;
                BigDecimal userOceanStarAcctTotalCost = BigDecimal.ZERO;
                if (!CollectionUtils.isEmpty(userAdvertiserIdMap) && userAdvertiserIdMap.containsKey(user.getUserId())) {
                    List<Long> userAdvertiserIdList = userAdvertiserIdMap.get(user.getUserId()).stream().map(UserAdvVo::getAdvertiserId).collect(Collectors.toList());
                    List<AdvCostVo> userAcctTypeCostList = null;
                    if (!CollectionUtils.isEmpty(oceanTablesNames)&& !CollectionUtils.isEmpty(userAdvertiserIdList)) {
                       userAcctTypeCostList = performanceAcctCostMapper.getOceanAcctTotalCostByAdv(oceanTablesNames,
                                userAdvertiserIdList, range.get("startTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                                range.get("endTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), corporateId);
                    }
                    Map<String,List<AdvCostVo>> userAcctTypeCostMap = CollectionUtils.isEmpty(userAcctTypeCostList)?
                            Collections.EMPTY_MAP:userAcctTypeCostList.stream().collect(Collectors.groupingBy(AdvCostVo::getAcctId));
                    for (Map.Entry<String, List<AdvCostVo>> entry : userAcctTypeCostMap.entrySet()){
                        if (acctTypeListMap.get("巨量千川").contains(entry.getKey())){
                            for (AdvCostVo advCostVo : entry.getValue()){
                                userOceanQianchuanAcctTotalCost = userOceanQianchuanAcctTotalCost.add(advCostVo.getCost());
                            }
                        }else if (acctTypeListMap.get("巨量广告").contains(entry.getKey())){
                            for (AdvCostVo advCostVo : entry.getValue()){
                                userOceanAdAcctTotalCost = userOceanAdAcctTotalCost.add(advCostVo.getCost());
                            }
                        }else if (acctTypeListMap.get("本地推").contains(entry.getKey())){
                            for (AdvCostVo advCostVo : entry.getValue()){
                                userOceanBendituiAcctTotalCost = userOceanBendituiAcctTotalCost.add(advCostVo.getCost());
                            }
                        }else if (acctTypeListMap.get("巨量星图").contains(entry.getKey())){
                            for (AdvCostVo advCostVo : entry.getValue()){
                                userOceanStarAcctTotalCost = userOceanStarAcctTotalCost.add(advCostVo.getCost());
                            }
                        }
                    }
                }
                userOceanAcctTotalCostByAcctTypeMap.put(user.getUserId()+"_qianchuan", userOceanQianchuanAcctTotalCost);
                userOceanAcctTotalCostByAcctTypeMap.put(user.getUserId()+"_ad", userOceanAdAcctTotalCost);
                userOceanAcctTotalCostByAcctTypeMap.put(user.getUserId()+"_benditui", userOceanBendituiAcctTotalCost);
            }
        }
        List<UserAdvVo> xhsUserAdv = performanceDataOverviewMapper.queryXhsUserAdv(corporateId);
        Map<String, BigDecimal> userXhsAcctTotalCostMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(xhsUserAdv)) {
            List<String> xhsTablesNames = getTableNamesByDateRange(range.get("startTime"), range.get("endTime"), XHS_TABLE_NAME);
            if (!CollectionUtils.isEmpty(xhsTablesNames)){

                for (String oceanTableName : xhsTablesNames){
                    // 检查表是否存在
                    if (xhsConsumeReportMapper.checkTableExists(oceanTableName) == 0) {
                        String createTableSql = "CREATE TABLE `" + oceanTableName + "` LIKE `xhs_consume_report`"; // 基于模板表创建
                        xhsConsumeReportMapper.createTable(createTableSql);
                    }
                }
            }
            Map<String, List<UserAdvVo>> userAdvertiserIdMap = xhsUserAdv.stream().collect(Collectors.groupingBy(UserAdvVo::getUserId));
            for (PerformanceUser user : userList) {
                BigDecimal userXhsAcctTotalCost = BigDecimal.ZERO;
                if (!CollectionUtils.isEmpty(userAdvertiserIdMap) && userAdvertiserIdMap.containsKey(user.getUserId())) {
                    List<String> userAdvertiserIdList = userAdvertiserIdMap.get(user.getUserId()).stream().map(UserAdvVo::getSubAdvertiserId).collect(Collectors.toList());
                    if (!CollectionUtils.isEmpty(xhsTablesNames)&& !CollectionUtils.isEmpty(userAdvertiserIdList)) {
                        userXhsAcctTotalCost = performanceAcctCostMapper.getXhsAcctTotalCost(xhsTablesNames, userAdvertiserIdList
                                , range.get("startTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), range.get("endTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), corporateId);
                    }

                }
                userXhsAcctTotalCostMap.put(user.getUserId(), userXhsAcctTotalCost);
            }
        }
        Map<String, BigDecimal> userAcctTotalCostTotalMap = new HashMap<>();
        Map<String, BigDecimal> userTxAcctTotalCostMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            BigDecimal userAcctTotalCostTotalSum = BigDecimal.ZERO;
            if (!CollectionUtils.isEmpty(userOceanAcctTotalCostMap) && userOceanAcctTotalCostMap.containsKey(user.getUserId())) {
                userAcctTotalCostTotalSum = userAcctTotalCostTotalSum.add(userOceanAcctTotalCostMap.get(user.getUserId()));
            } else {
                userOceanAcctTotalCostMap.put(user.getUserId(), BigDecimal.ZERO);
            }
            if (!CollectionUtils.isEmpty(userXhsAcctTotalCostMap) && userXhsAcctTotalCostMap.containsKey(user.getUserId())) {
                userAcctTotalCostTotalSum = userAcctTotalCostTotalSum.add(userXhsAcctTotalCostMap.get(user.getUserId()));
            } else {
                userXhsAcctTotalCostMap.put(user.getUserId(), BigDecimal.ZERO);
            }
            userTxAcctTotalCostMap.put(user.getUserId(), BigDecimal.ZERO);
            userAcctTotalCostTotalMap.put(user.getUserId(), userAcctTotalCostTotalSum);
        }
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("userAcctTotalCostTotalMap", userAcctTotalCostTotalMap);
        result.put("userOceanAcctTotalCostMap", userOceanAcctTotalCostMap);
        result.put("userXhsAcctTotalCostMap", userXhsAcctTotalCostMap);
        result.put("userTxAcctTotalCostMap", userTxAcctTotalCostMap);
        result.put("userOceanAcctTotalCostByAcctTypeMap", userOceanAcctTotalCostByAcctTypeMap);
        return result;
    }


    /**
     * 根据时间范围获取需要查询的表名列表
     */
    public List<String> getTableNamesByDateRange(LocalDateTime startTime, LocalDateTime endTime, String tablePrefix) {
        List<String> tableNames = new ArrayList<>();

        // 参数校验
        if (startTime == null || endTime == null || tablePrefix == null) {
            return tableNames;
        }

        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }


        // 设置基准月份（2025年5月）
        YearMonth baselineMonth = YearMonth.of(2025, 5);
        YearMonth startMonth = YearMonth.from(startTime);
        YearMonth endMonth = YearMonth.from(endTime);

        if(endMonth.isBefore(baselineMonth)){
            return tableNames;
        }

        // 如果开始时间在2025年5月之前，则从2025年5月开始
        YearMonth actualStartMonth = startMonth.isBefore(baselineMonth) ? baselineMonth : startMonth;

        // 如果调整后的开始时间晚于结束时间，返回空列表
        if (actualStartMonth.isAfter(endMonth)) {
            return tableNames;
        }

        // 遍历所有涉及的月份
        YearMonth currentMonth = actualStartMonth;
        while (!currentMonth.isAfter(endMonth)) {
            String tableName = tablePrefix + currentMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            tableNames.add(tableName);
            currentMonth = currentMonth.plusMonths(1);
        }

        return tableNames;
    }
}
