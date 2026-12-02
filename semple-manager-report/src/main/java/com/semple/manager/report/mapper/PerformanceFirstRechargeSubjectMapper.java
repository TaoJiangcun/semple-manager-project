package com.semple.manager.report.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.bean.PerformanceFirstRechargeSubject;
import com.semple.manager.report.bean.vo.FirstRechargeSubjectVo;
import com.semple.manager.report.vo.resp.FirstRechargeSubjectRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PerformanceFirstRechargeSubjectMapper extends BaseMapper<PerformanceFirstRechargeSubject> {



    Page<FirstRechargeSubjectRespVo> queryRank(Page page,
                                               @Param("platformId") String platformId,
                                               @Param("acctType") String acctType,
                                               @Param("periodType") String periodType,
                                               @Param("corporateId") Long corporateId);

    List<FirstRechargeSubjectVo> getOceanFirstRechargeSubjectConutByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);

    List<FirstRechargeSubjectVo> getOceanFirstRechargeSubjectConutByUserIdAndAcctTypeId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);

    List<FirstRechargeSubjectVo> getXhsFirstRechargeSubjectConutByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);



    void batchInsert(List<PerformanceFirstRechargeSubject> list);
}
