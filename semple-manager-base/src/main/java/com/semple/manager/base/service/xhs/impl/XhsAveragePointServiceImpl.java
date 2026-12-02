package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.xhs.XhsAveragePoint;
import com.semple.manager.base.mapper.xhs.XhsAveragePointMapper;
import com.semple.manager.base.service.xhs.XhsAveragePointService;
import com.semple.manager.report.vo.resp.XhsAveragePointRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月16日 10:13
 * @description
 */
@Service
public class XhsAveragePointServiceImpl extends ServiceImpl<XhsAveragePointMapper, XhsAveragePoint> implements XhsAveragePointService {
    @Override
    public List<XhsAveragePointRespVo> getXhsAveragePoints(Long corporateId, Date startDate, Date endDate, Integer timeType) {
        List<XhsAveragePointRespVo> respVos = null;
        if (timeType == 1 || timeType == 5){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusDays(30));
            }
            respVos = baseMapper.getXhsAveragePointListByDay(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsAveragePointRespVo respVo : respVos) {
                    String[] sp = respVo.getDateStr().split("-");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                }
            }
        } else if (timeType == 2) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusWeeks(8).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
            }
            respVos = baseMapper.getXhsAveragePointListByWeek(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsAveragePointRespVo respVo : respVos) {
                    respVo.setYear(respVo.getDateStr().substring(0, 4));
                    respVo.setDateStr(respVo.getDateStr().substring(4)+"周");
                    respVo.setAveragePoint(respVo.getAveragePoint().setScale(2, RoundingMode.HALF_EVEN));
                }
            }
        } else if (timeType ==3){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusMonths(8).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsAveragePointListBySingleMonth(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsAveragePointRespVo respVo : respVos) {
                    String[] sp = respVo.getDateStr().split("-");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                    respVo.setAveragePoint(respVo.getAveragePoint().setScale(2, RoundingMode.HALF_EVEN));
                }
            }
        } else if (timeType == 4) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusYears(1).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsAveragePointListByBiMonth(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsAveragePointRespVo respVo : respVos) {
                    String[] sp = respVo.getDateStr().split("年");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                    respVo.setAveragePoint(respVo.getAveragePoint().setScale(2, RoundingMode.HALF_EVEN));
                }
            }
        }
        return respVos;
    }

    @Override
    public Page<XhsAveragePointRespVo> getXhsAveragePointsPage(Long corporateId, Date startDate, Date endDate, Integer timeType, Integer pageIndex, Integer pageSize) {
        Page<XhsAveragePointRespVo> respVos = null;
        if (timeType == 1 || timeType == 5){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusDays(30));
            }
            respVos = baseMapper.getXhsAveragePointListByDayPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
            if (!CollectionUtils.isEmpty(respVos.getRecords())){
                respVos.getRecords().forEach(respVo -> {
                    String[] sp = respVo.getDateStr().split("-");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                });
            }
        } else if (timeType == 2) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusWeeks(8).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
            }
            respVos = baseMapper.getXhsAveragePointListByWeekPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
            if (!CollectionUtils.isEmpty(respVos.getRecords())){
                respVos.getRecords().forEach(respVo -> {
                    respVo.setYear(respVo.getDateStr().substring(0, 4));
                    respVo.setDateStr(respVo.getDateStr().substring(4)+"周");
                    respVo.setAveragePoint(respVo.getAveragePoint().setScale(2, RoundingMode.HALF_EVEN));
                });
            }
        } else if (timeType ==3){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusMonths(8).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsAveragePointListBySingleMonthPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
            if (!CollectionUtils.isEmpty(respVos.getRecords())){
                respVos.getRecords().forEach(respVo -> {
                    String[] sp = respVo.getDateStr().split("-");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                    respVo.setAveragePoint(respVo.getAveragePoint().setScale(2, RoundingMode.HALF_EVEN));
                });
            }
        } else if (timeType == 4) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusYears(1).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsAveragePointListByBiMonthPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
            if (!CollectionUtils.isEmpty(respVos.getRecords())){
                respVos.getRecords().forEach(respVo->{
                    String[] sp = respVo.getDateStr().split("年");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                    respVo.setAveragePoint(respVo.getAveragePoint().setScale(2, RoundingMode.HALF_EVEN));
                });
            }
        }
        return respVos;
    }
}
