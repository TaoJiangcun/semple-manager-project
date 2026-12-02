package com.semple.manager.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.core.constants.enums.PeriodType;
import com.semple.manager.report.bean.PerformanceFirstRechargeSubject;
import com.semple.manager.report.bean.PerformanceUser;
import com.semple.manager.report.bean.vo.AcctTypeVo;
import com.semple.manager.report.bean.vo.FirstRechargeSubjectVo;
import com.semple.manager.report.mapper.PerformanceAcctCostMapper;
import com.semple.manager.report.mapper.PerformanceFirstRechargeSubjectMapper;
import com.semple.manager.report.mapper.PerformanceUserMapper;
import com.semple.manager.report.service.PerformanceFirstRechargeSubjectService;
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
public class PerformanceFirstRechargeSubjectServiceImpl implements PerformanceFirstRechargeSubjectService {

    @Autowired
    private PerformanceFirstRechargeSubjectMapper performanceFirstRechargeSubjectMapper;

    @Autowired
    private PerformanceUserMapper performanceUserMapper;

    @Autowired
    private PerformanceAcctCostMapper performanceAcctCostMapper;


    @Override
    public void firstRechargeSubjectCountRank(Long corporateId, List<PerformanceUser> userList) {

        performanceFirstRechargeSubjectMapper.delete(new LambdaQueryWrapper<PerformanceFirstRechargeSubject>().eq(PerformanceFirstRechargeSubject::getDeleted,1)
                .eq(PerformanceFirstRechargeSubject::getCorporateId, corporateId));
        periodFirstRechargeSubjectCountRank(corporateId, PeriodType.TODAY,userList);
        periodFirstRechargeSubjectCountRank(corporateId, PeriodType.YESTERDAY,userList);
        periodFirstRechargeSubjectCountRank(corporateId, PeriodType.THIS_WEEK,userList);
        periodFirstRechargeSubjectCountRank(corporateId, PeriodType.LAST_WEEK,userList);
        periodFirstRechargeSubjectCountRank(corporateId, PeriodType.THIS_MONTH,userList);
        periodFirstRechargeSubjectCountRank(corporateId, PeriodType.LAST_MONTH,userList);
    }


    public void periodFirstRechargeSubjectCountRank(Long corporateId, PeriodType periodType, List<PerformanceUser> userList) {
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

        Map<String, Object> firstRechargeSubjectCount = firstRechargeSubjectCount(corporateId, periodType, userList);
        Map<String, Object> lastPeriodFirstRechargeSubjectCount = firstRechargeSubjectCount(corporateId, lastPeriodType, userList);
        Map<String, Object> lastYearPeriodFirstRechargeSubjectCount = firstRechargeSubjectCount(corporateId, lastYearPeriodType, userList);


        Map<String, Integer> firstRechargeSubjectTotalCountMap = (Map<String, Integer>) firstRechargeSubjectCount.get("userFirstRechargeSubjectTotalCountMap");
        Map<String, Integer> oceanFirstRechargeSubjectCountMap = (Map<String, Integer>) firstRechargeSubjectCount.get("userOceanFirstRechargeSubjectCountMap");
        Map<String, Integer> xhsFirstRechargeSubjectCountMap = (Map<String, Integer>) firstRechargeSubjectCount.get("userXhsFirstRechargeSubjectCountMap");
        Map<String, Integer> txFirstRechargeSubjectCountMap = (Map<String, Integer>) firstRechargeSubjectCount.get("userTxFirstRechargeSubjectCountMap");
        Map<String, Integer> oceanFirstRechargeSubjectCountByAcctTypeIdMap = (Map<String, Integer>) firstRechargeSubjectCount.get("userOceanFirstRechargeSubjectCountByAcctTypeIdMap");


        Map<String, Integer> lastPeriodFirstRechargeSubjectTotalCountMap = (Map<String, Integer>) lastPeriodFirstRechargeSubjectCount.get("userFirstRechargeSubjectTotalCountMap");
        Map<String, Integer> lastPeriodOceanFirstRechargeSubjectCountMap = (Map<String, Integer>) lastPeriodFirstRechargeSubjectCount.get("userOceanFirstRechargeSubjectCountMap");
        Map<String, Integer> lastPeriodXhsFirstRechargeSubjectCountMap = (Map<String, Integer>) lastPeriodFirstRechargeSubjectCount.get("userXhsFirstRechargeSubjectCountMap");
        Map<String, Integer> lastPeriodTxFirstRechargeSubjectCountMap = (Map<String, Integer>) lastPeriodFirstRechargeSubjectCount.get("userTxFirstRechargeSubjectCountMap");
        Map<String, Integer> lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap = (Map<String, Integer>) lastPeriodFirstRechargeSubjectCount.get("userOceanFirstRechargeSubjectCountByAcctTypeIdMap");


        Map<String, Integer> lastYearPeriodFirstRechargeSubjectTotalCountMap = (Map<String, Integer>) lastYearPeriodFirstRechargeSubjectCount.get("userFirstRechargeSubjectTotalCountMap");
        Map<String, Integer> lastYearPeriodOceanFirstRechargeSubjectCountMap = (Map<String, Integer>) lastYearPeriodFirstRechargeSubjectCount.get("userOceanFirstRechargeSubjectCountMap");
        Map<String, Integer> lastYearPeriodXhsFirstRechargeSubjectCountMap = (Map<String, Integer>) lastYearPeriodFirstRechargeSubjectCount.get("userXhsFirstRechargeSubjectCountMap");
        Map<String, Integer> lastYearPeriodTxFirstRechargeSubjectCountMap = (Map<String, Integer>) lastYearPeriodFirstRechargeSubjectCount.get("userTxFirstRechargeSubjectCountMap");
        Map<String, Integer> lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap = (Map<String, Integer>) lastYearPeriodFirstRechargeSubjectCount.get("userOceanFirstRechargeSubjectCountByAcctTypeIdMap");


        List<PerformanceFirstRechargeSubject> firstRechargeSubjectsCountTotalList = new ArrayList<>();
        for (PerformanceUser user : userList){
            PerformanceFirstRechargeSubject firstRechargeSubject = new PerformanceFirstRechargeSubject();
            firstRechargeSubject.setUserId(user.getUserId());
            firstRechargeSubject.setFirtRechargeSubjectCount(firstRechargeSubjectTotalCountMap.get(user.getUserId()));
            firstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodFirstRechargeSubjectTotalCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(firstRechargeSubjectTotalCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPeriodFirstRechargeSubjectTotalCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPeriodFirstRechargeSubjectTotalCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            firstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodFirstRechargeSubjectTotalCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(firstRechargeSubjectTotalCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPeriodFirstRechargeSubjectTotalCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPeriodFirstRechargeSubjectTotalCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            firstRechargeSubject.setPeriodType(periodType.getCode());
            firstRechargeSubject.setCreateBy("1");
            firstRechargeSubject.setCorporateId(corporateId);
            firstRechargeSubject.setDeleted(1);
            firstRechargeSubjectsCountTotalList.add(firstRechargeSubject);



            PerformanceFirstRechargeSubject oceanFirstRechargeSubject = new PerformanceFirstRechargeSubject();
            oceanFirstRechargeSubject.setUserId(user.getUserId());
            oceanFirstRechargeSubject.setFirtRechargeSubjectCount(oceanFirstRechargeSubjectCountMap.get(user.getUserId()));
            oceanFirstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodOceanFirstRechargeSubjectCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanFirstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodOceanFirstRechargeSubjectCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanFirstRechargeSubject.setPeriodType(periodType.getCode());
            oceanFirstRechargeSubject.setCreateBy("1");
            oceanFirstRechargeSubject.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            oceanFirstRechargeSubject.setDeleted(1);
            oceanFirstRechargeSubject.setCorporateId(corporateId);
            firstRechargeSubjectsCountTotalList.add(oceanFirstRechargeSubject);



            PerformanceFirstRechargeSubject xhsFirstRechargeSubject = new PerformanceFirstRechargeSubject();
            xhsFirstRechargeSubject.setUserId(user.getUserId());
            xhsFirstRechargeSubject.setFirtRechargeSubjectCount(xhsFirstRechargeSubjectCountMap.get(user.getUserId()));
            xhsFirstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodXhsFirstRechargeSubjectCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(xhsFirstRechargeSubjectCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPeriodXhsFirstRechargeSubjectCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPeriodXhsFirstRechargeSubjectCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            xhsFirstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodXhsFirstRechargeSubjectCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(xhsFirstRechargeSubjectCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPeriodXhsFirstRechargeSubjectCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPeriodXhsFirstRechargeSubjectCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            xhsFirstRechargeSubject.setPeriodType(periodType.getCode());
            xhsFirstRechargeSubject.setCreateBy("1");
            xhsFirstRechargeSubject.setDeleted(1);
            xhsFirstRechargeSubject.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            xhsFirstRechargeSubject.setCorporateId(corporateId);
            firstRechargeSubjectsCountTotalList.add(xhsFirstRechargeSubject);



            PerformanceFirstRechargeSubject txFirstRechargeSubject = new PerformanceFirstRechargeSubject();
            txFirstRechargeSubject.setUserId(user.getUserId());
            txFirstRechargeSubject.setFirtRechargeSubjectCount(txFirstRechargeSubjectCountMap.get(user.getUserId()));
            txFirstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodTxFirstRechargeSubjectCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(txFirstRechargeSubjectCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastPeriodTxFirstRechargeSubjectCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastPeriodTxFirstRechargeSubjectCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            txFirstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodTxFirstRechargeSubjectCountMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(txFirstRechargeSubjectCountMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(lastYearPeriodTxFirstRechargeSubjectCountMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(lastYearPeriodTxFirstRechargeSubjectCountMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            txFirstRechargeSubject.setPeriodType(periodType.getCode());
            txFirstRechargeSubject.setCreateBy("1");
            txFirstRechargeSubject.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            txFirstRechargeSubject.setCorporateId(corporateId);
            txFirstRechargeSubject.setDeleted(1);
            firstRechargeSubjectsCountTotalList.add(txFirstRechargeSubject);



            PerformanceFirstRechargeSubject oceanQianchuanFirstRechargeSubject = new PerformanceFirstRechargeSubject();
            oceanQianchuanFirstRechargeSubject.setUserId(user.getUserId());
            oceanQianchuanFirstRechargeSubject.setFirtRechargeSubjectCount(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"));
            oceanQianchuanFirstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))
                    .subtract(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))))
                    .divide(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanQianchuanFirstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))
                    .subtract(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan"))))
                    .divide(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_qianchuan")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanQianchuanFirstRechargeSubject.setPeriodType(periodType.getCode());
            oceanQianchuanFirstRechargeSubject.setCreateBy("1");
            oceanQianchuanFirstRechargeSubject.setAcctType("qianchuan");
            oceanQianchuanFirstRechargeSubject.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            oceanQianchuanFirstRechargeSubject.setCorporateId(corporateId);
            oceanQianchuanFirstRechargeSubject.setDeleted(1);
            firstRechargeSubjectsCountTotalList.add(oceanQianchuanFirstRechargeSubject);


            PerformanceFirstRechargeSubject oceanAdFirstRechargeSubject = new PerformanceFirstRechargeSubject();
            oceanAdFirstRechargeSubject.setUserId(user.getUserId());
            oceanAdFirstRechargeSubject.setFirtRechargeSubjectCount(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad"));
            oceanAdFirstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))
                    .subtract(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))))
                    .divide(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanAdFirstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))
                    .subtract(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad"))))
                    .divide(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_ad")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanAdFirstRechargeSubject.setPeriodType(periodType.getCode());
            oceanAdFirstRechargeSubject.setCreateBy("1");
            oceanAdFirstRechargeSubject.setAcctType("ad");
            oceanAdFirstRechargeSubject.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            oceanAdFirstRechargeSubject.setCorporateId(corporateId);
            oceanAdFirstRechargeSubject.setDeleted(1);
            firstRechargeSubjectsCountTotalList.add(oceanAdFirstRechargeSubject);



            PerformanceFirstRechargeSubject oceanbendituiFirstRechargeSubject = new PerformanceFirstRechargeSubject();
            oceanbendituiFirstRechargeSubject.setUserId(user.getUserId());
            oceanbendituiFirstRechargeSubject.setFirtRechargeSubjectCount(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"));
            oceanbendituiFirstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))
                    .subtract(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))))
                    .divide(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanbendituiFirstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))
                    .subtract(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui"))))
                    .divide(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_benditui")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanbendituiFirstRechargeSubject.setPeriodType(periodType.getCode());
            oceanbendituiFirstRechargeSubject.setCreateBy("1");
            oceanbendituiFirstRechargeSubject.setAcctType("benditui");
            oceanbendituiFirstRechargeSubject.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            oceanbendituiFirstRechargeSubject.setDeleted(1);
            oceanbendituiFirstRechargeSubject.setCorporateId(corporateId);
            firstRechargeSubjectsCountTotalList.add(oceanbendituiFirstRechargeSubject);



            PerformanceFirstRechargeSubject oceanStarFirstRechargeSubject = new PerformanceFirstRechargeSubject();
            oceanStarFirstRechargeSubject.setUserId(user.getUserId());
            oceanStarFirstRechargeSubject.setFirtRechargeSubjectCount(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star"));
            oceanStarFirstRechargeSubject.setFirtRechargeSubjectCountMonthonmonth(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star"))
                    .subtract(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star"))))
                    .divide(BigDecimal.valueOf(lastPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanStarFirstRechargeSubject.setFirtRechargeSubjectCountYearonyear(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star"))
                    .subtract(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star"))))
                    .divide(BigDecimal.valueOf(lastYearPeriodOceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId()+"_star")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            oceanStarFirstRechargeSubject.setPeriodType(periodType.getCode());
            oceanStarFirstRechargeSubject.setCreateBy("1");
            oceanStarFirstRechargeSubject.setAcctType("star");
            oceanStarFirstRechargeSubject.setDeleted(1);
            oceanStarFirstRechargeSubject.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            oceanStarFirstRechargeSubject.setCorporateId(corporateId);
            firstRechargeSubjectsCountTotalList.add(oceanStarFirstRechargeSubject);
        }
        if (!CollectionUtils.isEmpty(firstRechargeSubjectsCountTotalList)){
            performanceFirstRechargeSubjectMapper.insert(firstRechargeSubjectsCountTotalList);
        }
    }

    public Map<String, Object> firstRechargeSubjectCount(Long corporateId, PeriodType periodType, List<PerformanceUser> userList) {

        List<AcctTypeVo> acctTypeList = performanceAcctCostMapper.getAcctType(corporateId);
        Map<String, List<AcctTypeVo>> acctTypeMap = acctTypeList.stream().collect(Collectors.groupingBy(AcctTypeVo::getAcctTypeClassName));
        Map<String, List<Long>> acctTypeListMap = new HashMap<>();
        for (Map.Entry<String, List<AcctTypeVo>> entry : acctTypeMap.entrySet()) {
            acctTypeListMap.put(entry.getKey(), entry.getValue().stream().map(AcctTypeVo::getAcctTypeId).collect(Collectors.toList()));
        }
        List<FirstRechargeSubjectVo> oceanFirstRechargeSubjectCountList = performanceFirstRechargeSubjectMapper.getOceanFirstRechargeSubjectConutByUserId(periodType.getCode(), corporateId);
        Map<String, Integer> oceanFirstRechargeSubjectCountMap = CollectionUtils.isEmpty(oceanFirstRechargeSubjectCountList) ? Collections.EMPTY_MAP : oceanFirstRechargeSubjectCountList.stream().collect(Collectors.toMap(FirstRechargeSubjectVo::getUserId, FirstRechargeSubjectVo::getCount));


        List<FirstRechargeSubjectVo> xhsFirstRechargeSubjectCountList = performanceFirstRechargeSubjectMapper.getXhsFirstRechargeSubjectConutByUserId(periodType.getCode(), corporateId);
        Map<String, Integer> xhsFirstRechargeSubjectCountMap = CollectionUtils.isEmpty(xhsFirstRechargeSubjectCountList) ? Collections.EMPTY_MAP : xhsFirstRechargeSubjectCountList.stream().collect(Collectors.toMap(FirstRechargeSubjectVo::getUserId, FirstRechargeSubjectVo::getCount));


        List<FirstRechargeSubjectVo> oceanFirstRechargeSubjectCountByUserIdAnAcctTypeIdList = performanceFirstRechargeSubjectMapper.getOceanFirstRechargeSubjectConutByUserIdAndAcctTypeId(periodType.getCode(), corporateId);
        Map<String, List<FirstRechargeSubjectVo>> oceanFirstRechargeSubjectCountByAcctTypeIdMap = CollectionUtils.isEmpty(oceanFirstRechargeSubjectCountByUserIdAnAcctTypeIdList) ? Collections.EMPTY_MAP : oceanFirstRechargeSubjectCountByUserIdAnAcctTypeIdList.stream().collect(Collectors.groupingBy(FirstRechargeSubjectVo::getUserId));

        Map<String, Integer> userFirstRechargeSubjectTotalCountMap = new HashMap<>();
        Map<String, Integer> userOceanFirstRechargeSubjectCountMap = new HashMap<>();
        Map<String, Integer> userXhsFirstRechargeSubjectCountMap = new HashMap<>();
        Map<String, Integer> userTxFirstRechargeSubjectCountMap = new HashMap<>();
        Map<String, Integer> userOceanFirstRechargeSubjectCountByAcctTypeIdMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            Integer userFirstRechargeSubjectTotalCount = 0;
            if (oceanFirstRechargeSubjectCountMap.containsKey(user.getUserId())) {
                userOceanFirstRechargeSubjectCountMap.put(user.getUserId(), oceanFirstRechargeSubjectCountMap.get(user.getUserId()));
                userFirstRechargeSubjectTotalCount = userFirstRechargeSubjectTotalCount + oceanFirstRechargeSubjectCountMap.get(user.getUserId());
            } else {
                userOceanFirstRechargeSubjectCountMap.put(user.getUserId(), 0);
            }
            if (xhsFirstRechargeSubjectCountMap.containsKey(user.getUserId())) {
                userXhsFirstRechargeSubjectCountMap.put(user.getUserId(), xhsFirstRechargeSubjectCountMap.get(user.getUserId()));
                userFirstRechargeSubjectTotalCount = userFirstRechargeSubjectTotalCount + xhsFirstRechargeSubjectCountMap.get(user.getUserId());
            } else {
                userXhsFirstRechargeSubjectCountMap.put(user.getUserId(), 0);
            }
            Integer userOceanQianchuanCount = 0;
            Integer userOceanAdCount = 0;
            Integer userOceanBendituiCount = 0;
            Integer userOceanStarCount = 0;
            if (oceanFirstRechargeSubjectCountByAcctTypeIdMap.containsKey(user.getUserId())) {
                for (FirstRechargeSubjectVo firstRechargeSubjectVo : oceanFirstRechargeSubjectCountByAcctTypeIdMap.get(user.getUserId())) {
                    if (acctTypeListMap.get("巨量千川").contains(firstRechargeSubjectVo.getAcctTypeId())) {
                        userOceanQianchuanCount = userOceanQianchuanCount + firstRechargeSubjectVo.getCount();
                    } else if (acctTypeListMap.get("巨量广告").contains(firstRechargeSubjectVo.getAcctTypeId())) {
                        userOceanAdCount = userOceanAdCount + firstRechargeSubjectVo.getCount();
                    } else if (acctTypeListMap.get("本地推").contains(firstRechargeSubjectVo.getAcctTypeId())) {
                        userOceanBendituiCount = userOceanBendituiCount + firstRechargeSubjectVo.getCount();
                    } else if (acctTypeListMap.get("巨量星图").contains(firstRechargeSubjectVo.getAcctTypeId())) {
                        userOceanStarCount = userOceanStarCount + firstRechargeSubjectVo.getCount();
                    }
                }
            }
            userOceanFirstRechargeSubjectCountByAcctTypeIdMap.put(user.getUserId() + "_qianchuan", userOceanQianchuanCount);
            userOceanFirstRechargeSubjectCountByAcctTypeIdMap.put(user.getUserId() + "_ad", userOceanAdCount);
            userOceanFirstRechargeSubjectCountByAcctTypeIdMap.put(user.getUserId() + "_benditui", userOceanBendituiCount);
            userOceanFirstRechargeSubjectCountByAcctTypeIdMap.put(user.getUserId() + "_star", userOceanStarCount);
            userTxFirstRechargeSubjectCountMap.put(user.getUserId(), 0);
            userFirstRechargeSubjectTotalCountMap.put(user.getUserId(), userFirstRechargeSubjectTotalCount);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("userFirstRechargeSubjectTotalCountMap", userFirstRechargeSubjectTotalCountMap);
        result.put("userOceanFirstRechargeSubjectCountMap", userOceanFirstRechargeSubjectCountMap);
        result.put("userXhsFirstRechargeSubjectCountMap", userXhsFirstRechargeSubjectCountMap);
        result.put("userTxFirstRechargeSubjectCountMap", userTxFirstRechargeSubjectCountMap);
        result.put("userOceanFirstRechargeSubjectCountByAcctTypeIdMap", userOceanFirstRechargeSubjectCountByAcctTypeIdMap);
        return result;
    }
}
