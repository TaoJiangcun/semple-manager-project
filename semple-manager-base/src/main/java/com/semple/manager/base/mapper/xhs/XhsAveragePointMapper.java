package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsAveragePoint;
import com.semple.manager.report.vo.resp.XhsAveragePointRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface XhsAveragePointMapper extends BaseMapper<XhsAveragePoint> {

    @DataPermission
    List<XhsAveragePointRespVo> getXhsAveragePointListByDay(@Param("corporateId") Long corporateId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsAveragePointRespVo> getXhsAveragePointListByWeek(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsAveragePointRespVo> getXhsAveragePointListBySingleMonth(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsAveragePointRespVo> getXhsAveragePointListByBiMonth(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsAveragePointRespVo> getXhsAveragePointListByDayPage(Page<?> page,@Param("corporateId") Long corporateId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsAveragePointRespVo> getXhsAveragePointListByWeekPage(Page<?> page,@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsAveragePointRespVo> getXhsAveragePointListBySingleMonthPage(Page<?> page,@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsAveragePointRespVo> getXhsAveragePointListByBiMonthPage(Page<?> page,@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);

}
