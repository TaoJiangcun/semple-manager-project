package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.semple.manager.base.bean.xhs.XhsDailyConsumption;
import com.semple.manager.base.mapper.xhs.XhsDailyConsumptionMapper;
import com.semple.manager.base.service.xhs.XhsDailyConsumptionService;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月10日 15:22
 * @description
 */
@Service
public class XhsDailyConsumptionServiceImpl extends ServiceImpl<XhsDailyConsumptionMapper, XhsDailyConsumption> implements XhsDailyConsumptionService {
    @Override
    public List<XhsDailyConsumptionRespVo> getXhsDailyConsumptionList(Long corporateId,Date startDate, Date endDate, Integer timeType) {
        List<XhsDailyConsumptionRespVo> respVos = null;
        if (timeType == 1 || timeType == 5){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusDays(30));
            }
            respVos = baseMapper.getXhsDailyConsumptionListByDay(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsDailyConsumptionRespVo respVo : respVos) {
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
            respVos = baseMapper.getXhsDailyConsumptionListByWeek(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsDailyConsumptionRespVo respVo : respVos) {
                    respVo.setYear(respVo.getDateStr().substring(0, 4));
                    respVo.setDateStr(respVo.getDateStr().substring(4)+"周");
                }
            }
        } else if (timeType ==3){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusMonths(8).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsDailyConsumptionListBySingleMonth(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsDailyConsumptionRespVo respVo : respVos) {
                    String[] sp = respVo.getDateStr().split("-");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                }
            }
        } else if (timeType == 4) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusYears(1).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsDailyConsumptionListByBiMonth(corporateId,startDate, endDate);
            if (respVos != null){
                for (XhsDailyConsumptionRespVo respVo : respVos) {
                    String[] sp = respVo.getDateStr().split("年");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                }
            }
        }
        return respVos;
    }

    @Override
    public Page<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListPage(Long corporateId, Date startDate, Date endDate, Integer timeType, Integer pageIndex, Integer pageSize) {
        Page<XhsDailyConsumptionRespVo> respVos = null;
        if (timeType == 1 || timeType == 5){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusDays(30));
            }
            respVos = baseMapper.getXhsDailyConsumptionListByDayPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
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
            respVos = baseMapper.getXhsDailyConsumptionListByWeekPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
            if (!CollectionUtils.isEmpty(respVos.getRecords())){
                respVos.getRecords().forEach(respVo -> {
                    respVo.setYear(respVo.getDateStr().substring(0, 4));
                    respVo.setDateStr(respVo.getDateStr().substring(4)+"周");
                });
            }
        } else if (timeType ==3){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusMonths(8).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsDailyConsumptionListBySingleMonthPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
            if (!CollectionUtils.isEmpty(respVos.getRecords())){
                respVos.getRecords().forEach(respVo -> {
                    String[] sp = respVo.getDateStr().split("-");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                });
            }
        } else if (timeType == 4) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusYears(1).with(TemporalAdjusters.firstDayOfMonth()));
            }
            respVos = baseMapper.getXhsDailyConsumptionListByBiMonthPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
            if (!CollectionUtils.isEmpty(respVos.getRecords())){
                respVos.getRecords().forEach(respVo -> {
                    String[] sp = respVo.getDateStr().split("年");
                    respVo.setYear(sp[0]);
                    respVo.setDateStr(sp[1]);
                });
            }
        }
        return respVos;
    }

    @Override
    public BigDecimal getXhsDailyConsumptionSumFee(Long corporateId,Date startDate, Date endDate, Integer timeType) {
        if (timeType == 1 || timeType == 5){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusDays(30));
            }
        } else if (timeType == 2) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusWeeks(8).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
            }
        } else if (timeType ==3){
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusMonths(8).with(TemporalAdjusters.firstDayOfMonth()));
            }
        } else if (timeType == 4) {
            if (startDate == null){
                LocalDate yesterday = LocalDate.now().minusDays(1);
                endDate = DateUtils.localDateToDate(yesterday);
                startDate = DateUtils.localDateToDate(yesterday.minusYears(1).with(TemporalAdjusters.firstDayOfMonth()));
            }
        }
        return baseMapper.getXhsDailyConsumptionSumFee( corporateId,startDate, endDate);
    }
}
