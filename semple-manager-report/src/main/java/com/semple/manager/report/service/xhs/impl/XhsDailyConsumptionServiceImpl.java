package com.semple.manager.report.service.xhs.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.report.bean.xhs.XhsDailyConsumption;
import com.semple.manager.report.mapper.xhs.XhsDailyConsumptionMapper;
import com.semple.manager.report.service.xhs.XhsDailyConsumptionService;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.stereotype.Service;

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
}
