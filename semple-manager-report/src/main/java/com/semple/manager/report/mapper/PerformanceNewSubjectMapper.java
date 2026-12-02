package com.semple.manager.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.bean.PerformanceNewSubject;
import com.semple.manager.report.bean.vo.PerformanceCountVo;
import com.semple.manager.report.vo.resp.NewSubjectRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface PerformanceNewSubjectMapper extends BaseMapper<PerformanceNewSubject> {



    Page<NewSubjectRespVo> queryRank(Page page, @Param("platformId") String platformId, @Param("periodType") String periodType, @Param("corporateId") Long corporateId);


    void batchInsert(List<PerformanceNewSubject> list);

    List<PerformanceCountVo> getOceanNewSubjectCountByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);


    List<PerformanceCountVo> getXhsNewSubjectCountByUserId(@Param("periodType") String periodType, @Param("corporateId") Long corporateId);
}
