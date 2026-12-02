package com.semple.manager.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.core.constants.enums.PeriodType;
import com.semple.manager.report.bean.PerformanceNewAcct;
import com.semple.manager.report.bean.PerformanceUser;
import com.semple.manager.report.bean.vo.AcctTypeVo;
import com.semple.manager.report.bean.vo.PerformanceCountVo;
import com.semple.manager.report.mapper.PerformanceAcctCostMapper;
import com.semple.manager.report.mapper.PerformanceNewAcctMapper;
import com.semple.manager.report.mapper.PerformanceUserMapper;
import com.semple.manager.report.service.PerformanceNewAcctService;
import com.semple.manager.utils.util.GlobalConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PerformanceNewAcctServiceImpl implements PerformanceNewAcctService {


    @Autowired
    private PerformanceNewAcctMapper performanceNewAcctMapper;


    @Autowired
    private PerformanceUserMapper performanceUserMapper;

    @Autowired
    private PerformanceAcctCostMapper performanceAcctCostMapper;


    @Override
    public void newAcctCountRank(Long corporateId,List<PerformanceUser> userList) {

        performanceNewAcctMapper.delete(new LambdaQueryWrapper<PerformanceNewAcct>()
                .eq(PerformanceNewAcct::getCorporateId, corporateId).eq(PerformanceNewAcct::getDeleted,1));
        //统计今天的新开账户数排行
        periodNewAcctCountRank(corporateId, PeriodType.TODAY,userList);
        //统计昨天的新开账户数排行
        periodNewAcctCountRank(corporateId, PeriodType.YESTERDAY,userList);
        //统计昨天的新开账户数排行
        periodNewAcctCountRank(corporateId, PeriodType.THIS_WEEK,userList);
        periodNewAcctCountRank(corporateId, PeriodType.LAST_WEEK,userList);
        periodNewAcctCountRank(corporateId, PeriodType.THIS_MONTH,userList);
        periodNewAcctCountRank(corporateId, PeriodType.LAST_MONTH,userList);
    }


    public void periodNewAcctCountRank(Long corporateId, PeriodType periodType, List<PerformanceUser> userList) {
        PeriodType lastPeriodType;
        PeriodType lastYearPeriodType;
        switch (periodType) {
            case TODAY:
                lastPeriodType = PeriodType.YESTERDAY;
                lastYearPeriodType = PeriodType.LAST_YEAR_TODAY;
                break;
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
                lastPeriodType = PeriodType.YESTERDAY;
                lastYearPeriodType = PeriodType.LAST_YEAR_TODAY;
                break;
        }
        Map<String, Object> periodNewAcctCount = newAcctCount(corporateId, periodType, userList);
        Map<String, Object> lastPeriodNewAcctCount = newAcctCount(corporateId, lastPeriodType, userList);
        Map<String, Object> lastYearPeriodNewAcctCount = newAcctCount(corporateId, lastYearPeriodType, userList);


        Map<String, Integer> userNewAcctCountTotalMap = (Map<String, Integer>) periodNewAcctCount.get("userNewAcctCountTotalMap");
        Map<String, Integer> userOceanNewAcctCountMap = (Map<String, Integer>) periodNewAcctCount.get("userOceanNewAcctCountMap");
        Map<String, Integer> userXhsNewAcctCountMap = (Map<String, Integer>) periodNewAcctCount.get("userXhsNewAcctCountMap");
        Map<String, Integer> userTxNewAcctCountMap = (Map<String, Integer>) periodNewAcctCount.get("userTxNewAcctCountMap");
        Map<String, Integer> userOceanNewAcctCountByAcctTypeIdMap = (Map<String, Integer>) periodNewAcctCount.get("userOceanNewAcctCountByAcctTypeIdMap");


        Map<String, Integer> lastPerioduserNewAcctCountTotalMap = (Map<String, Integer>) lastPeriodNewAcctCount.get("userNewAcctCountTotalMap");
        Map<String, Integer> lastPerioduserOceanNewAcctCountMap = (Map<String, Integer>) lastPeriodNewAcctCount.get("userOceanNewAcctCountMap");
        Map<String, Integer> lastPerioduserXhsNewAcctCountMap = (Map<String, Integer>) lastPeriodNewAcctCount.get("userXhsNewAcctCountMap");
        Map<String, Integer> lastPerioduserTxNewAcctCountMap = (Map<String, Integer>) lastPeriodNewAcctCount.get("userTxNewAcctCountMap");
        Map<String, Integer> lastPerioduserOceanNewAcctCountByAcctTypeIdMap = (Map<String, Integer>) lastPeriodNewAcctCount.get("userOceanNewAcctCountByAcctTypeIdMap");


        Map<String, Integer> lastYearPerioduserNewAcctCountTotalMap = (Map<String, Integer>) lastYearPeriodNewAcctCount.get("userNewAcctCountTotalMap");
        Map<String, Integer> lastYearPerioduserOceanNewAcctCountMap = (Map<String, Integer>) lastYearPeriodNewAcctCount.get("userOceanNewAcctCountMap");
        Map<String, Integer> lastYearPerioduserXhsNewAcctCountMap = (Map<String, Integer>) lastYearPeriodNewAcctCount.get("userXhsNewAcctCountMap");
        Map<String, Integer> lastYearPerioduserTxNewAcctCountMap = (Map<String, Integer>) lastYearPeriodNewAcctCount.get("userTxNewAcctCountMap");
        Map<String, Integer> lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap = (Map<String, Integer>) lastYearPeriodNewAcctCount.get("userOceanNewAcctCountByAcctTypeIdMap");

        List<PerformanceNewAcct> performanceNewAcctList = new ArrayList<>();
        for (PerformanceUser user : userList){
            PerformanceNewAcct performanceNewAcct = new PerformanceNewAcct();
            performanceNewAcct.setNewAcctCount(userNewAcctCountTotalMap.get(user.getUserId()));
            performanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserNewAcctCountTotalMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userNewAcctCountTotalMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPerioduserNewAcctCountTotalMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPerioduserNewAcctCountTotalMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            performanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserNewAcctCountTotalMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO: (BigDecimal.valueOf(userNewAcctCountTotalMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserNewAcctCountTotalMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserNewAcctCountTotalMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            performanceNewAcct.setUserId(user.getUserId());
            performanceNewAcct.setCorporateId(corporateId);
            performanceNewAcct.setPeriodType(periodType.getCode());
            performanceNewAcct.setDeleted(1);
            performanceNewAcct.setCreateBy("1");
            performanceNewAcctList.add(performanceNewAcct);



            PerformanceNewAcct oceanPerformanceNewAcct = new PerformanceNewAcct();
            oceanPerformanceNewAcct.setNewAcctCount(userOceanNewAcctCountMap.get(user.getUserId()));
            oceanPerformanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserOceanNewAcctCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO: (BigDecimal.valueOf(userOceanNewAcctCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanPerformanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserOceanNewAcctCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanPerformanceNewAcct.setUserId(user.getUserId());
            oceanPerformanceNewAcct.setCorporateId(corporateId);
            oceanPerformanceNewAcct.setPeriodType(periodType.getCode());
            oceanPerformanceNewAcct.setCreateBy("1");
            oceanPerformanceNewAcct.setDeleted(1);
            oceanPerformanceNewAcct.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            performanceNewAcctList.add(oceanPerformanceNewAcct);


            PerformanceNewAcct xhsPerformanceNewAcct = new PerformanceNewAcct();
            xhsPerformanceNewAcct.setNewAcctCount(userXhsNewAcctCountMap.get(user.getUserId()));
            xhsPerformanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserXhsNewAcctCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userXhsNewAcctCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPerioduserXhsNewAcctCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPerioduserXhsNewAcctCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            xhsPerformanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserXhsNewAcctCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userXhsNewAcctCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserXhsNewAcctCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserXhsNewAcctCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            xhsPerformanceNewAcct.setUserId(user.getUserId());
            xhsPerformanceNewAcct.setCorporateId(corporateId);
            xhsPerformanceNewAcct.setPeriodType(periodType.getCode());
            xhsPerformanceNewAcct.setCreateBy("1");
            xhsPerformanceNewAcct.setDeleted(1);
            xhsPerformanceNewAcct.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            performanceNewAcctList.add(xhsPerformanceNewAcct);



            PerformanceNewAcct txPerformanceNewAcct = new PerformanceNewAcct();
            txPerformanceNewAcct.setNewAcctCount(userTxNewAcctCountMap.get(user.getUserId()));
            txPerformanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserTxNewAcctCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userTxNewAcctCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPerioduserTxNewAcctCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPerioduserTxNewAcctCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            txPerformanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserTxNewAcctCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userTxNewAcctCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserTxNewAcctCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserTxNewAcctCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            txPerformanceNewAcct.setUserId(user.getUserId());
            txPerformanceNewAcct.setCorporateId(corporateId);
            txPerformanceNewAcct.setPeriodType(periodType.getCode());
            txPerformanceNewAcct.setCreateBy("1");
            txPerformanceNewAcct.setDeleted(1);
            txPerformanceNewAcct.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            performanceNewAcctList.add(txPerformanceNewAcct);



            PerformanceNewAcct oceanQianchuanPerformanceNewAcct = new PerformanceNewAcct();
            oceanQianchuanPerformanceNewAcct.setNewAcctCount(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"));
            oceanQianchuanPerformanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))
                    .subtract(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))))
                    .divide(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanQianchuanPerformanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanQianchuanPerformanceNewAcct.setUserId(user.getUserId());
            oceanQianchuanPerformanceNewAcct.setCorporateId(corporateId);
            oceanQianchuanPerformanceNewAcct.setPeriodType(periodType.getCode());
            oceanQianchuanPerformanceNewAcct.setCreateBy("1");
            oceanQianchuanPerformanceNewAcct.setDeleted(1);
            oceanQianchuanPerformanceNewAcct.setAcctType("qianchuan");
            oceanQianchuanPerformanceNewAcct.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            performanceNewAcctList.add(oceanQianchuanPerformanceNewAcct);



            PerformanceNewAcct oceanAdPerformanceNewAcct = new PerformanceNewAcct();
            oceanAdPerformanceNewAcct.setNewAcctCount(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad"));
            oceanAdPerformanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))
                    .subtract(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))))
                    .divide(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanAdPerformanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_ad")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanAdPerformanceNewAcct.setUserId(user.getUserId());
            oceanAdPerformanceNewAcct.setCorporateId(corporateId);
            oceanAdPerformanceNewAcct.setPeriodType(periodType.getCode());
            oceanAdPerformanceNewAcct.setCreateBy("1");
            oceanAdPerformanceNewAcct.setAcctType("ad");
            oceanAdPerformanceNewAcct.setDeleted(1);
            oceanAdPerformanceNewAcct.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            performanceNewAcctList.add(oceanAdPerformanceNewAcct);



            PerformanceNewAcct oceanBendituiPerformanceNewAcct = new PerformanceNewAcct();
            oceanBendituiPerformanceNewAcct.setNewAcctCount(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"));
            oceanBendituiPerformanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))
                    .subtract(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))))
                    .divide(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanBendituiPerformanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_benditui")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanBendituiPerformanceNewAcct.setUserId(user.getUserId());
            oceanBendituiPerformanceNewAcct.setCorporateId(corporateId);
            oceanBendituiPerformanceNewAcct.setPeriodType(periodType.getCode());
            oceanBendituiPerformanceNewAcct.setCreateBy("1");
            oceanBendituiPerformanceNewAcct.setAcctType("benditui");
            oceanBendituiPerformanceNewAcct.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            oceanBendituiPerformanceNewAcct.setDeleted(1);
            performanceNewAcctList.add(oceanBendituiPerformanceNewAcct);



            PerformanceNewAcct oceanStarPerformanceNewAcct = new PerformanceNewAcct();
            oceanStarPerformanceNewAcct.setNewAcctCount(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star"));
            oceanStarPerformanceNewAcct.setNewAcctCountMonthonmonth(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star"))
                    .subtract(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star"))))
                    .divide(BigDecimal.valueOf(lastPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanStarPerformanceNewAcct.setNewAcctCountYearonyear(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star"))
                    .subtract(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star"))))
                    .divide(BigDecimal.valueOf(lastYearPerioduserOceanNewAcctCountByAcctTypeIdMap.get(user.getUserId()+"_star")),2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            oceanStarPerformanceNewAcct.setUserId(user.getUserId());
            oceanStarPerformanceNewAcct.setCorporateId(corporateId);
            oceanStarPerformanceNewAcct.setPeriodType(periodType.getCode());
            oceanStarPerformanceNewAcct.setCreateBy("1");
            oceanStarPerformanceNewAcct.setAcctType("star");
            oceanStarPerformanceNewAcct.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            oceanStarPerformanceNewAcct.setDeleted(1);
            performanceNewAcctList.add(oceanStarPerformanceNewAcct);
        }
        if (!CollectionUtils.isEmpty(performanceNewAcctList)){
            performanceNewAcctMapper.insert(performanceNewAcctList);
        }
    }


    public Map<String, Object> newAcctCount(Long corporateId, PeriodType periodType, List<PerformanceUser> userList) {

        List<AcctTypeVo> acctTypeList = performanceAcctCostMapper.getAcctType(corporateId);
        Map<String, List<AcctTypeVo>> acctTypeMap = acctTypeList.stream().collect(Collectors.groupingBy(AcctTypeVo::getAcctTypeClassName));
        Map<String, List<Long>> acctTypeListMap = new HashMap<>();
        for (Map.Entry<String, List<AcctTypeVo>> entry : acctTypeMap.entrySet()) {
            acctTypeListMap.put(entry.getKey(), entry.getValue().stream().map(AcctTypeVo::getAcctTypeId).collect(Collectors.toList()));
        }

        List<PerformanceCountVo> oceanNewAcctCountList = performanceNewAcctMapper.getOceanNewAcctCountByUserId(periodType.getCode(), corporateId);

        List<PerformanceCountVo> xhsNewAcctCountList = performanceNewAcctMapper.getXhsNewAcctCountByUserId(periodType.getCode(), corporateId);

        List<PerformanceCountVo> txNewAcctCountList = performanceNewAcctMapper.getTxNewAcctCountByUserId(periodType.getCode(), corporateId);

        List<PerformanceCountVo>  oceanNewAcctByAcctTypeList =performanceNewAcctMapper.getOceanNewAcctCountByAcctTypeId(periodType.getCode(), corporateId);
        Map<String, Integer> oceanNewAcctCountMap = CollectionUtils.isEmpty(oceanNewAcctCountList) ?
                Collections.EMPTY_MAP : oceanNewAcctCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));

        Map<String, Integer> xhsNewAcctCountMap = CollectionUtils.isEmpty(xhsNewAcctCountList) ?
                Collections.EMPTY_MAP : xhsNewAcctCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));

        Map<String, Integer> txNewAcctCountMap = CollectionUtils.isEmpty(txNewAcctCountList) ?
                Collections.EMPTY_MAP : txNewAcctCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));

        Map<String, List<PerformanceCountVo>> oceanNewAcctByAcctTypeCountMap = CollectionUtils.isEmpty(oceanNewAcctByAcctTypeList) ?
                Collections.EMPTY_MAP : oceanNewAcctByAcctTypeList.stream().collect(Collectors.groupingBy(PerformanceCountVo::getUserId));

        Map<String, Integer> userNewAcctCountTotalMap = new HashMap<>();
        Map<String, Integer> userOceanNewAcctCountMap = new HashMap<>();
        Map<String, Integer> userXhsNewAcctCountMap = new HashMap<>();
        Map<String, Integer> userTxNewAcctCountMap = new HashMap<>();

        Map<String, Integer> userOceanNewAcctCountByAcctTypeIdMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            Integer userNewAcctCountTotal = 0;
            if (oceanNewAcctCountMap.containsKey(user.getUserId())) {
                userOceanNewAcctCountMap.put(user.getUserId(), oceanNewAcctCountMap.get(user.getUserId()));
                userNewAcctCountTotal = userNewAcctCountTotal + oceanNewAcctCountMap.get(user.getUserId());
            } else {
                userOceanNewAcctCountMap.put(user.getUserId(), 0);
            }
            if (xhsNewAcctCountMap.containsKey(user.getUserId())) {
                userXhsNewAcctCountMap.put(user.getUserId(), xhsNewAcctCountMap.get(user.getUserId()));
                userNewAcctCountTotal = userNewAcctCountTotal + xhsNewAcctCountMap.get(user.getUserId());
            } else {
                userXhsNewAcctCountMap.put(user.getUserId(), 0);
            }

            if (txNewAcctCountMap.containsKey(user.getUserId())) {
                userTxNewAcctCountMap.put(user.getUserId(), txNewAcctCountMap.get(user.getUserId()));
                userNewAcctCountTotal = userNewAcctCountTotal + txNewAcctCountMap.get(user.getUserId());
            } else {
                userTxNewAcctCountMap.put(user.getUserId(), 0);
            }

            Integer oceanQianchuanNewAcctCount = 0;
            Integer oceanAdNewAcctCount = 0;
            Integer oceanBendituiNewAcctCount = 0;
            Integer oceanStarNewAcctCount = 0;
            if (oceanNewAcctByAcctTypeCountMap.containsKey(user.getUserId())) {
                for (PerformanceCountVo performanceCountVo : oceanNewAcctByAcctTypeCountMap.get(user.getUserId())) {
                    if (acctTypeListMap.get("巨量千川").contains(performanceCountVo.getAcctTypeId())){
                        oceanQianchuanNewAcctCount = oceanQianchuanNewAcctCount + performanceCountVo.getCount();
                    }else if (acctTypeListMap.get("巨量广告").contains(performanceCountVo.getAcctTypeId())){
                        oceanAdNewAcctCount = oceanAdNewAcctCount + performanceCountVo.getCount();
                    }else if (acctTypeListMap.get("本地推").contains(performanceCountVo.getAcctTypeId())){
                        oceanBendituiNewAcctCount = oceanBendituiNewAcctCount + performanceCountVo.getCount();
                    }else if (acctTypeListMap.get("巨量星图").contains(performanceCountVo.getAcctTypeId())){
                        oceanStarNewAcctCount = oceanStarNewAcctCount + performanceCountVo.getCount();
                    }
                }
            }

            userOceanNewAcctCountByAcctTypeIdMap.put(user.getUserId() + "_qianchuan", oceanQianchuanNewAcctCount);
            userOceanNewAcctCountByAcctTypeIdMap.put(user.getUserId() + "_ad", oceanAdNewAcctCount);
            userOceanNewAcctCountByAcctTypeIdMap.put(user.getUserId() + "_benditui", oceanBendituiNewAcctCount);
            userOceanNewAcctCountByAcctTypeIdMap.put(user.getUserId() + "_star", oceanStarNewAcctCount);

            userNewAcctCountTotalMap.put(user.getUserId(), userNewAcctCountTotal);
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("userNewAcctCountTotalMap", userNewAcctCountTotalMap);
        resultMap.put("userOceanNewAcctCountMap", userOceanNewAcctCountMap);
        resultMap.put("userXhsNewAcctCountMap", userXhsNewAcctCountMap);
        resultMap.put("userTxNewAcctCountMap", userTxNewAcctCountMap);
        resultMap.put("userOceanNewAcctCountByAcctTypeIdMap", userOceanNewAcctCountByAcctTypeIdMap);
        return resultMap;
    }
}
