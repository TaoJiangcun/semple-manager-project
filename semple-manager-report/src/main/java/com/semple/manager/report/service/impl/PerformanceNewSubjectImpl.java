package com.semple.manager.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.core.constants.enums.PeriodType;
import com.semple.manager.report.bean.PerformanceNewSubject;
import com.semple.manager.report.bean.PerformanceUser;
import com.semple.manager.report.bean.vo.PerformanceCountVo;
import com.semple.manager.report.mapper.PerformanceNewSubjectMapper;
import com.semple.manager.report.mapper.PerformanceUserMapper;
import com.semple.manager.report.service.PerformanceNewSubjectService;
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
public class PerformanceNewSubjectImpl implements PerformanceNewSubjectService {


    @Autowired
    private PerformanceNewSubjectMapper performanceNewSubjectMapper;

    @Autowired
    private PerformanceUserMapper performanceUserMapper;

    @Override
    public void newSubjectCountRank(Long corporateId,List<PerformanceUser> userList) {

        performanceNewSubjectMapper.delete(new LambdaQueryWrapper<PerformanceNewSubject>().eq(PerformanceNewSubject::getDeleted,1)
                .eq(PerformanceNewSubject::getCorporateId,corporateId));
        periodNewSubjectCountRank(corporateId, PeriodType.TODAY, userList);
        periodNewSubjectCountRank(corporateId, PeriodType.YESTERDAY,userList);
        periodNewSubjectCountRank(corporateId, PeriodType.THIS_WEEK,userList);
        periodNewSubjectCountRank(corporateId, PeriodType.LAST_WEEK,userList);
        periodNewSubjectCountRank(corporateId, PeriodType.THIS_MONTH,userList);
        periodNewSubjectCountRank(corporateId, PeriodType.LAST_MONTH,userList);
    }


    public void periodNewSubjectCountRank(Long corporateId, PeriodType periodType,List<PerformanceUser> userList) {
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
        Map<String, Object> periodNewSubjectCount = newSubjectCount(corporateId, periodType, userList);
        Map<String, Object> lastPeriodNewSubjectCount = newSubjectCount(corporateId, lastPeriodType, userList);
        Map<String, Object> lastYearPeriodNewSubjectCount = newSubjectCount(corporateId, lastYearPeriodType, userList);
        Map<String, Integer> periodNewSubjectCountTotalMap = (Map<String, Integer>) periodNewSubjectCount.get("userNewSubjectTotalMap");
        Map<String, Integer> periodUserOceanNewSubjectCountMap = (Map<String, Integer>) periodNewSubjectCount.get("userOceanNewSubjectMap");
        Map<String, Integer> periodUserXhsNewSubjectCountMap = (Map<String, Integer>) periodNewSubjectCount.get("userXhsNewSubjectMap");
        Map<String, Integer> periodUserTxNewSubjectCountMap = (Map<String, Integer>) periodNewSubjectCount.get("userTxNewSubjectMap");


        Map<String, Integer> lastPeriodNewSubjectCountTotal = (Map<String, Integer>) lastPeriodNewSubjectCount.get("userNewSubjectTotalMap");
        Map<String, Integer> lastPeriodUserOceanNewSubjectCount = (Map<String, Integer>) lastPeriodNewSubjectCount.get("userOceanNewSubjectMap");
        Map<String, Integer> lastPeriodUserXhsNewSubjectCount = (Map<String, Integer>) lastPeriodNewSubjectCount.get("userXhsNewSubjectMap");
        Map<String, Integer> lastPeriodUserTxNewSubjectCount = (Map<String, Integer>) lastPeriodNewSubjectCount.get("userTxNewSubjectMap");


        Map<String, Integer> lastYearPeriodNewSubjectCountTotal = (Map<String, Integer>) lastYearPeriodNewSubjectCount.get("userNewSubjectTotalMap");
        Map<String, Integer> lastYearPeriodUserOceanNewSubjectCount = (Map<String, Integer>) lastYearPeriodNewSubjectCount.get("userOceanNewSubjectMap");
        Map<String, Integer> lastYearPeriodUserXhsNewSubjectCount = (Map<String, Integer>) lastYearPeriodNewSubjectCount.get("userXhsNewSubjectMap");
        Map<String, Integer> lastYearPeriodUserTxNewSubjectCount = (Map<String, Integer>) lastYearPeriodNewSubjectCount.get("userTxNewSubjectMap");


        List<PerformanceNewSubject> performanceNewSubjectList = new ArrayList<>();
        for (PerformanceUser user : userList){

            //统计用户 客户新开主体统计
            PerformanceNewSubject newSubject = new PerformanceNewSubject();
            newSubject.setUserId(user.getUserId());
            newSubject.setNewSubjectCount(periodNewSubjectCountTotalMap.get(user.getUserId()));
            newSubject.setNewSubjectCountMonthonmonth(lastPeriodNewSubjectCountTotal.get(user.getUserId())== 0 ? BigDecimal.ZERO: (BigDecimal.valueOf(periodNewSubjectCountTotalMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastPeriodNewSubjectCountTotal.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastPeriodNewSubjectCountTotal.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            newSubject.setNewSubjectCountYearonyear(lastYearPeriodNewSubjectCountTotal.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(periodNewSubjectCountTotalMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastYearPeriodNewSubjectCountTotal.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastYearPeriodNewSubjectCountTotal.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            newSubject.setPeriodType(periodType.getCode());
            newSubject.setCreateBy("1");
            newSubject.setCorporateId(corporateId);
            newSubject.setDeleted(1);
            performanceNewSubjectList.add(newSubject);


            //统计用户 客户巨量新开主体统计
            PerformanceNewSubject oceanNewSubject = new PerformanceNewSubject();
            oceanNewSubject.setUserId(user.getUserId());
            oceanNewSubject.setNewSubjectCount(periodUserOceanNewSubjectCountMap.get(user.getUserId()));
            oceanNewSubject.setNewSubjectCountMonthonmonth(lastPeriodUserOceanNewSubjectCount.get(user.getUserId()) == 0 ? BigDecimal.ZERO: (BigDecimal.valueOf(periodUserOceanNewSubjectCountMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastPeriodUserOceanNewSubjectCount.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastPeriodUserOceanNewSubjectCount.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            oceanNewSubject.setNewSubjectCountYearonyear(lastYearPeriodUserOceanNewSubjectCount.get(user.getUserId()) == 0 ? BigDecimal.ZERO: (BigDecimal.valueOf(periodUserOceanNewSubjectCountMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastYearPeriodUserOceanNewSubjectCount.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastYearPeriodUserOceanNewSubjectCount.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            oceanNewSubject.setPeriodType(periodType.getCode());
            oceanNewSubject.setCreateBy("1");
            oceanNewSubject.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            oceanNewSubject.setCorporateId(corporateId);
            oceanNewSubject.setDeleted(1);
            performanceNewSubjectList.add(oceanNewSubject);

            //统计用户 客户小红书新开主体统计
            PerformanceNewSubject xhsNewSubject = new PerformanceNewSubject();
            xhsNewSubject.setUserId(user.getUserId());
            xhsNewSubject.setNewSubjectCount(periodUserXhsNewSubjectCountMap.get(user.getUserId()));
            xhsNewSubject.setNewSubjectCountMonthonmonth(lastPeriodUserXhsNewSubjectCount.get(user.getUserId()) == 0 ? BigDecimal.ZERO: (BigDecimal.valueOf(periodUserXhsNewSubjectCountMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastPeriodUserXhsNewSubjectCount.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastPeriodUserXhsNewSubjectCount.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            xhsNewSubject.setNewSubjectCountYearonyear(lastYearPeriodUserXhsNewSubjectCount.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(periodUserXhsNewSubjectCountMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastYearPeriodUserXhsNewSubjectCount.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastYearPeriodUserXhsNewSubjectCount.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            xhsNewSubject.setPeriodType(periodType.getCode());
            xhsNewSubject.setCreateBy("1");
            xhsNewSubject.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            xhsNewSubject.setCorporateId(corporateId);
            xhsNewSubject.setDeleted(1);
            performanceNewSubjectList.add(xhsNewSubject);


            //统计用户 客户腾讯新开主体统计
            PerformanceNewSubject txNewSubject = new PerformanceNewSubject();
            txNewSubject.setUserId(user.getUserId());
            txNewSubject.setNewSubjectCount(periodUserTxNewSubjectCountMap.get(user.getUserId()));
            txNewSubject.setNewSubjectCountMonthonmonth(lastPeriodUserTxNewSubjectCount.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(periodUserTxNewSubjectCountMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastPeriodUserTxNewSubjectCount.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastPeriodUserTxNewSubjectCount.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            txNewSubject.setNewSubjectCountYearonyear(lastYearPeriodUserTxNewSubjectCount.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(periodUserTxNewSubjectCountMap.get(user.getUserId())).
                    subtract(BigDecimal.valueOf(lastYearPeriodUserTxNewSubjectCount.get(user.getUserId())))).
                    divide(BigDecimal.valueOf(lastYearPeriodUserTxNewSubjectCount.get(user.getUserId())),2, RoundingMode.HALF_EVEN).
                    multiply(BigDecimal.valueOf(100)));
            txNewSubject.setPeriodType(periodType.getCode());
            txNewSubject.setCreateBy("1");
            txNewSubject.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            txNewSubject.setDeleted(1);
            txNewSubject.setCorporateId(corporateId);
            performanceNewSubjectList.add(txNewSubject);
        }
        if (!CollectionUtils.isEmpty(performanceNewSubjectList)){
            performanceNewSubjectMapper.insert(performanceNewSubjectList);
        }
    }

    public Map<String, Object> newSubjectCount(Long corporateId, PeriodType periodType, List<PerformanceUser> userList) {
        List<PerformanceCountVo> userOceanNewSubjectCountList = performanceNewSubjectMapper.getOceanNewSubjectCountByUserId(periodType.getCode(), corporateId);
        Map<String, Integer> userOceanNewSubjectCountMap = CollectionUtils.isEmpty(userOceanNewSubjectCountList) ? Collections.EMPTY_MAP :
                userOceanNewSubjectCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));
        List<PerformanceCountVo> userXhsNewSubjectCountList = performanceNewSubjectMapper.getXhsNewSubjectCountByUserId(periodType.getCode(), corporateId);
        Map<String, Integer> userXhsNewSubjectCountMap = CollectionUtils.isEmpty(userXhsNewSubjectCountList) ? Collections.EMPTY_MAP :
                userXhsNewSubjectCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));
        Map<String, Integer> userNewSubjectTotalMap = new HashMap<>();
        Map<String, Integer> userOceanNewSubjectMap = new HashMap<>();
        Map<String, Integer> userXhsNewSubjectMap = new HashMap<>();
        Map<String, Integer> userTxNewSubjectMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            Integer userNewSubjectTotalCount = 0;
            if (userOceanNewSubjectCountMap != null && userOceanNewSubjectCountMap.containsKey(user.getUserId())) {
                userNewSubjectTotalCount = userNewSubjectTotalCount + userOceanNewSubjectCountMap.get(user.getUserId());
                userOceanNewSubjectMap.put(user.getUserId(), userOceanNewSubjectCountMap.get(user.getUserId()));
            } else {
                userOceanNewSubjectMap.put(user.getUserId(), 0);
            }
            if (userXhsNewSubjectCountMap != null && userXhsNewSubjectCountMap.containsKey(user.getUserId())) {
                userNewSubjectTotalCount = userNewSubjectTotalCount + userXhsNewSubjectCountMap.get(user.getUserId());
                userXhsNewSubjectMap.put(user.getUserId(), userXhsNewSubjectCountMap.get(user.getUserId()));
            } else {
                userXhsNewSubjectMap.put(user.getUserId(), 0);
            }
            userTxNewSubjectMap.put(user.getUserId(), 0);
            userNewSubjectTotalMap.put(user.getUserId(), userNewSubjectTotalCount);
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("userNewSubjectTotalMap", userNewSubjectTotalMap);
        resultMap.put("userOceanNewSubjectMap", userOceanNewSubjectMap);
        resultMap.put("userXhsNewSubjectMap", userXhsNewSubjectMap);
        resultMap.put("userTxNewSubjectMap", userTxNewSubjectMap);
        return resultMap;
    }
}
