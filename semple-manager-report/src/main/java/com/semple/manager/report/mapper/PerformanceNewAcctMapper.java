package com.semple.manager.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.bean.PerformanceNewAcct;
import com.semple.manager.report.bean.vo.PerformanceCountVo;
import com.semple.manager.report.vo.resp.NewAcctRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface PerformanceNewAcctMapper extends BaseMapper<PerformanceNewAcct> {


    Page<NewAcctRespVo> queryRank(Page page, @Param("platformId") String platformId, @Param("acctType") String acctType, @Param("periodType") String periodType, @Param("corporateId") Long corporateId);

    List<PerformanceCountVo> getOceanNewAcctCountByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);

    List<PerformanceCountVo> getXhsNewAcctCountByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);
    List<PerformanceCountVo> getTxNewAcctCountByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);

    List<PerformanceCountVo> getOceanNewAcctCountByAcctTypeId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);

    void batchInsert(List<PerformanceNewAcct>  list);
}
