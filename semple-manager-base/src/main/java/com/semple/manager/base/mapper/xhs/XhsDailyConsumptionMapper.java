package com.semple.manager.base.mapper.xhs;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsDailyConsumption;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月10日 15:18
 * @description
 */
public interface XhsDailyConsumptionMapper extends BaseMapper<XhsDailyConsumption> {
    @DataPermission
    List<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListByDay(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListByWeek(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListBySingleMonth(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    List<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListByBiMonth(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListByDayPage(Page<?>page,@Param("corporateId") Long corporateId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListByWeekPage(Page<?>page,@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListBySingleMonthPage(Page<?>page,@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    Page<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListByBiMonthPage(Page<?>page,@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    @DataPermission
    BigDecimal getXhsDailyConsumptionSumFee(@Param("corporateId") Long corporateId,@Param("startDate") Date startDate, @Param("endDate") Date endDate);

}
