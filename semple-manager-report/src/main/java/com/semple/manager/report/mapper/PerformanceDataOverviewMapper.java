package com.semple.manager.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.report.annotation.DataPermission;
import com.semple.manager.report.bean.PerformanceDataOverview;
import com.semple.manager.report.bean.vo.AdvCostVo;
import com.semple.manager.report.bean.vo.PerformanceCountVo;
import com.semple.manager.report.bean.vo.UserAdvVo;
import com.semple.manager.report.bean.vo.XhsAdvCostVo;
import com.semple.manager.report.vo.resp.PerformDataOverviewRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface PerformanceDataOverviewMapper extends BaseMapper<PerformanceDataOverview> {




    @DataPermission()
    PerformDataOverviewRespVo queryDataOverview(@Param("platformId") String platformId,
                                                @Param("userId") String userId,
                                                @Param("periodType") String periodType,
                                                @Param("corporateId") Long corporateId);


    void batchInsert(List<PerformanceDataOverview> list);

    int getOceanNewSubjectCount(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getOceanNewSubjectCountByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);


    int getXhsNewSubjectCount(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getXhsNewSubjectCountByUserId(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    int getOceanNewAcctCount(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getOceanNewAcctCountByUserId(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    int getXhsNewAcctCount(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getXhsNewAcctCountByUserId(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    int getTxNewAcctCount(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getTxNewAcctCountByUserId(@Param("periodType") String periodType,@Param("corporateId") Long corporateId);


    int getNewBusinessOppCount(@Param("periodType") String periodType,@Param("platformId") Integer platformId,@Param("corporateId") Long corporateId);

    List<PerformanceCountVo> getNewBusinessOppCountByUserId(@Param("periodType") String periodType,@Param("platformId") Integer platformId,@Param("corporateId") Long corporateId);


    int getOceanFirstRechargeSubjectConut(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getOceanFirstRechargeSubjectConutByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);

    int getXhsFirstRechargeSubjectConut(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getXhsFirstRechargeSubjectConutByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);


    BigDecimal getOceanAcctTotalCost(@Param("tableNames") List<String> tableNames,@Param("advertiserIds") List<Long> advertiserIds,@Param("startTime") String startTime,@Param("endTime") String endTime, @Param("corporateId") Long corporateId);

    List<AdvCostVo> getOceanAcctTotalCostByAdv(@Param("tableNames") List<String> tableNames, @Param("advertiserIds") List<Long> advertiserIds, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("corporateId") Long corporateId);


    BigDecimal getXhsAcctTotalCost(@Param("tableNames") List<String> tableNames,@Param("advertiserIds") List<String> advertiserIds,@Param("startTime") String startTime,@Param("endTime") String endTime, @Param("corporateId") Long corporateId);

    List<XhsAdvCostVo> getXhsAcctTotalCostByAdv(@Param("tableNames") List<String> tableNames, @Param("advertiserIds") List<String> advertiserIds, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("corporateId") Long corporateId);



    List<UserAdvVo> queryOceanUserAdv(Long  corporateId);

    List<UserAdvVo> queryXhsUserAdv(Long  corporateId);
}
