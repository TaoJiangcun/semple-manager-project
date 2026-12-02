package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsDailyConsumptionSubject;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionSubjectRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface XhsDailyConsumptionSubjectMapper extends BaseMapper<XhsDailyConsumptionSubject> {
    @DataPermission
    List<XhsDailyConsumptionSubjectRespVo> getActiveSubjectNumber(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsDailyConsumptionSubjectRespVo> getDailySales3kActiveSubjectNumber(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsDailyConsumptionSubjectRespVo> getDailySales1wActiveSubjectNumber(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsDailyConsumptionSubjectRespVo> getActiveSubjectNumberPage(Page<?> page,@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsDailyConsumptionSubjectRespVo> getDailySales3kActiveSubjectNumberPage(Page<?> page,@Param("corporateId") Long corporateId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsDailyConsumptionSubjectRespVo> getDailySales1wActiveSubjectNumberPage(Page<?> page,@Param("corporateId") Long corporateId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

}
