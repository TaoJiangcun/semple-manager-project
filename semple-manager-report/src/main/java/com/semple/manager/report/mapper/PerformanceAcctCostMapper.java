package com.semple.manager.report.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.bean.PerformanceAcctCost;
import com.semple.manager.report.bean.vo.AcctTypeVo;
import com.semple.manager.report.bean.vo.AdvCostVo;
import com.semple.manager.report.vo.resp.AcctCostRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface PerformanceAcctCostMapper extends BaseMapper<PerformanceAcctCost> {



    Page<AcctCostRespVo> queryRank(Page page, @Param("platformId") String platformId,
                             @Param("acctType") String acctType,
                             @Param("periodType") String periodType,
                             @Param("corporateId")  Long corporateId);


    void batchInsert(@Param("list") List<PerformanceAcctCost> list);

    List<AcctTypeVo> getAcctType(@Param("corporateId") Long corporateId);



    BigDecimal getOceanAcctTotalCost(@Param("tableNames") List<String> tableNames,@Param("advertiserIds") List<Long> advertiserIds,@Param("startTime") String startTime,@Param("endTime") String endTime, @Param("corporateId") Long corporateId);

    List<AdvCostVo> getOceanAcctTotalCostByAdv(@Param("tableNames") List<String> tableNames, @Param("advertiserIds") List<Long> advertiserIds, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("corporateId") Long corporateId);


    BigDecimal getXhsAcctTotalCost(@Param("tableNames") List<String> tableNames,@Param("advertiserIds") List<String> advertiserIds,@Param("startTime") String startTime,@Param("endTime") String endTime, @Param("corporateId") Long corporateId);

    List<AdvCostVo> getXhsAcctTotalCostByAdv(@Param("tableNames") List<String> tableNames,@Param("advertiserIds") List<String> advertiserIds,@Param("startTime") String startTime,@Param("endTime") String endTime, @Param("corporateId") Long corporateId);

}
