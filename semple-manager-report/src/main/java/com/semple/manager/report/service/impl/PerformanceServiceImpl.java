package com.semple.manager.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.core.constants.enums.PeriodType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.report.bean.PerformanceDataOverview;
import com.semple.manager.report.bean.PerformanceUser;
import com.semple.manager.report.bean.vo.AdvCostVo;
import com.semple.manager.report.bean.vo.PerformanceCountVo;
import com.semple.manager.report.bean.vo.UserAdvVo;
import com.semple.manager.report.bean.vo.XhsAdvCostVo;
import com.semple.manager.report.mapper.PerformanceAcctCostMapper;
import com.semple.manager.report.mapper.PerformanceDataOverviewMapper;
import com.semple.manager.report.mapper.PerformanceFirstRechargeSubjectMapper;
import com.semple.manager.report.mapper.PerformanceNewAcctMapper;
import com.semple.manager.report.mapper.PerformanceNewSubjectMapper;
import com.semple.manager.report.mapper.PerformanceUserMapper;
import com.semple.manager.report.mapper.ocean.OceanConsumeReportMapper;
import com.semple.manager.report.service.PerformanceAcctCostService;
import com.semple.manager.report.service.PerformanceFirstRechargeSubjectService;
import com.semple.manager.report.service.PerformanceNewAcctService;
import com.semple.manager.report.service.PerformanceNewSubjectService;
import com.semple.manager.report.service.PerformanceService;
import com.semple.manager.report.service.xhs.XhsConsumeReportService;
import com.semple.manager.report.vo.resp.AcctCostRespVo;
import com.semple.manager.report.vo.resp.DataOverviewRespVo;
import com.semple.manager.report.vo.resp.FirstRechargeSubjectRespVo;
import com.semple.manager.report.vo.resp.NewAcctRespVo;
import com.semple.manager.report.vo.resp.NewSubjectRespVo;
import com.semple.manager.report.vo.resp.PerformDataOverviewRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PerformanceServiceImpl implements PerformanceService {


    @Autowired
    private PerformanceAcctCostMapper performanceAcctCostMapper;

    @Autowired
    private PerformanceNewAcctMapper performanceNewAcctMapper;

    @Autowired
    private PerformanceFirstRechargeSubjectMapper performanceFirstRechargeSubjectMapper;

    @Autowired
    private PerformanceNewSubjectMapper performanceNewSubjectMapper;

    @Autowired
    private PerformanceDataOverviewMapper performanceDataOverviewMapper;

    @Autowired
    private PerformanceUserMapper performanceUserMapper;

    @Autowired
    private OceanConsumeReportMapper oceanConsumeReportMapper;

    @Autowired
    private PerformanceNewAcctService performanceNewAcctService;

    @Autowired
    private PerformanceNewSubjectService performanceNewSubjectService;

    @Autowired
    private PerformanceFirstRechargeSubjectService performanceFirstRechargeSubjectService;

    @Autowired
    private PerformanceAcctCostService performanceAcctCostService;


    public static final String OCEAN_TABLE_NAME = "ocean_consume_report";


    private static final String XHS_TABLE_NAME = "xhs_consume_report";


    @Autowired
    private RedisUtils redisUtils;

    @Override
    public List<DataOverviewRespVo> dataOverview(String platformId, String userId, String periodType, Long corporateId) {
        if (StringUtils.isEmpty(periodType)){
            periodType = PeriodType.TODAY.getCode();
        }
        PerformDataOverviewRespVo performDataOverviewRespVo = performanceDataOverviewMapper.queryDataOverview(platformId, userId, periodType, corporateId);
        List<DataOverviewRespVo>  dataOverviewList = new ArrayList<>();
        DataOverviewRespVo data1 = new DataOverviewRespVo();
        data1.setType(1);
        data1.setCurrent(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getNewSubjectCount()));
        data1.setBefore(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getLastPeriodNewSubjectCount()));
        data1.setRatio(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getNewSubjectCountMonthonMonth()));
        dataOverviewList.add(data1);

        DataOverviewRespVo data2 = new DataOverviewRespVo();
        data2.setType(2);
        data2.setCurrent(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getNewAcctCount()));
        data2.setBefore(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getLastPeriodNewAcctCount()));
        data2.setRatio(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getNewAcctCountMonthonMonth()));
        dataOverviewList.add(data2);

        DataOverviewRespVo data3 = new DataOverviewRespVo();
        data3.setType(3);
        data3.setCurrent(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getNewBusinessOppCount()));
        data3.setBefore(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getLastPeriodNewBusinessOppCount()));
        data3.setRatio(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getNewBusinessOppCountMonthonMonth()));
        dataOverviewList.add(data3);


        DataOverviewRespVo data4 = new DataOverviewRespVo();
        data4.setType(4);
        data4.setCurrent(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getFirtRechargeSubjectCount()));
        data4.setBefore(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getLastPeriodfirtRechargeSubjectCount()));
        data4.setRatio(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getFirtRechargeSubjectCountMonthonMonth()));
        dataOverviewList.add(data4);



        DataOverviewRespVo data6 = new DataOverviewRespVo();
        data6.setType(5);
        data6.setCurrent(performDataOverviewRespVo== null ? "0" :String.format("%,.2f", performDataOverviewRespVo.getAcctTotalCost()));
        data6.setBefore(performDataOverviewRespVo== null ? "0" :String.format("%,.2f", performDataOverviewRespVo.getLastPeriodAcctTotalCost()));
        data6.setRatio(performDataOverviewRespVo== null ? "0" :String.valueOf(performDataOverviewRespVo.getAcctTotalCostMonthonMonth()));
        dataOverviewList.add(data6);
        return dataOverviewList;
    }

    @Override
    public Page<AcctCostRespVo> acctCostRank(String platformId, String acctType, String periodType, Integer pageNum, Integer pageSize, Long corporateId) {
        if (StringUtils.isEmpty(periodType)){
            periodType = PeriodType.YESTERDAY.getCode();
        }
        Page page = new Page(pageNum, pageSize);
        //导出功能在base上，下面sql在base上copy了一份，修改sql需要同步修改base
        return performanceAcctCostMapper.queryRank(page, platformId, acctType, periodType, corporateId);
    }

    @Override
    public Page<FirstRechargeSubjectRespVo> firstRechargeSubjectRank(String platformId, String acctType, String periodType, Integer pageNum, Integer pageSize, Long corporateId) {
        if (StringUtils.isEmpty(periodType)){
            periodType = PeriodType.TODAY.getCode();
        }
        Page page = new Page(pageNum, pageSize);
        //导出功能在base上，下面sql在base上copy了一份，修改sql需要同步修改base
        return performanceFirstRechargeSubjectMapper.queryRank(page, platformId, acctType, periodType, corporateId);
    }

    @Override
    public Page<NewSubjectRespVo> newSubjectRank(String platformId, String periodType, Integer pageNum, Integer pageSize, Long corporateId) {
        if (StringUtils.isEmpty(periodType)){
            periodType = PeriodType.TODAY.getCode();
        }
        Page page = new Page(pageNum, pageSize);
        //导出功能在base上，下面sql在base上copy了一份，修改sql需要同步修改base
        return performanceNewSubjectMapper.queryRank(page, platformId, periodType, corporateId);
    }

    @Override
    public Page<NewAcctRespVo> newAcctRank(String platformId, String acctType, String periodType, Integer pageNum, Integer pageSize, Long corporateId) {
        if (StringUtils.isEmpty(periodType)){
            periodType = PeriodType.TODAY.getCode();
        }
        Page page = new Page(pageNum, pageSize);
        //导出功能在base上，下面sql在base上copy了一份，修改sql需要同步修改base
        return performanceNewAcctMapper.queryRank(page, platformId, acctType, periodType, corporateId);
    }


    @Override
    public String count(Long corporateId) {
        //获取名单内成员
        List<PerformanceUser> userList = performanceUserMapper.selectList(new LambdaQueryWrapper<PerformanceUser>().eq(PerformanceUser::getCorporateId, corporateId).eq(PerformanceUser::getDeleted, 1));

        if(redisUtils.ttl(RedisKeyConstant.PERFORMANCE_REPORT_SYN_TIME_KEY)>=0 && redisUtils.exists(String.format(RedisKeyConstant.PERFORMANCE_REPORT_SYN_KEY,corporateId))&& redisUtils.get(String.format(RedisKeyConstant.PERFORMANCE_REPORT_SYN_KEY,corporateId)).equals("0")){
            return "success";
        }else if(redisUtils.exists(String.format(RedisKeyConstant.PERFORMANCE_REPORT_SYN_KEY,corporateId))&& redisUtils.get(String.format(RedisKeyConstant.PERFORMANCE_REPORT_SYN_KEY,corporateId)).equals("1")){
            return "pending";
        }
        ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
        executor.execute(() -> {
            try {
                redisUtils.set(String.format(RedisKeyConstant.PERFORMANCE_REPORT_SYN_KEY,corporateId),"1");
                redisUtils.set(RedisKeyConstant.PERFORMANCE_REPORT_SYN_TIME_KEY,"1",120);
                dataOverviewCount(corporateId, userList);
                //新开账户排行榜
                performanceNewAcctService.newAcctCountRank(corporateId, userList);
                //新开主体排行榜
                performanceNewSubjectService.newSubjectCountRank(corporateId, userList);
                //首充客户排行榜
                performanceFirstRechargeSubjectService.firstRechargeSubjectCountRank(corporateId, userList);
                //账户消耗排行榜
                performanceAcctCostService.acctCostCountRank(corporateId, userList);

                String date = DateUtils.dateTimeToStr(new Date());
                redisUtils.set(String.format(RedisKeyConstant.PERFORMANCE_REPORT_TIME_KEY, corporateId), date);
            }catch (Exception e){
                log.error("业绩数据统计异常：{}", ExceptionUtils.getStackTrace(e));
            }finally {
                redisUtils.set(String.format(RedisKeyConstant.PERFORMANCE_REPORT_SYN_KEY, corporateId), "0");
            }
            log.info("业绩数据统计完成!");
        });
        return "submit_success";
    }

    @Override
    public String getSynTime(Long corporateId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.PERFORMANCE_REPORT_TIME_KEY,corporateId))){
            return redisUtils.get(String.format(RedisKeyConstant.PERFORMANCE_REPORT_TIME_KEY,corporateId));
        }
        return null;
    }

    public void dataOverviewCount(Long corporateId, List<PerformanceUser> userList) {

        //统计今天的 业绩数据
        periodDataOverviewCount(corporateId, PeriodType.TODAY, userList);
        //统计昨天的 业绩数据
        periodDataOverviewCount(corporateId, PeriodType.YESTERDAY,userList);
        //统计本周的 业绩数据
        periodDataOverviewCount(corporateId, PeriodType.THIS_WEEK, userList);
        //统计本月的 业绩数据
        periodDataOverviewCount(corporateId, PeriodType.THIS_MONTH,userList);
    }


    public void periodDataOverviewCount(Long corporateId, PeriodType periodType,List<PerformanceUser> userList) {
        //获取上一周期的
        PeriodType lastPeriodType;
        switch (periodType) {
            case TODAY:
                lastPeriodType = PeriodType.YESTERDAY;
                break;
            case YESTERDAY:
                lastPeriodType = PeriodType.BEFORE_YESTERDAY;
                break;
            case THIS_WEEK:
                lastPeriodType = PeriodType.LAST_WEEK;
                break;
            case THIS_MONTH:
                lastPeriodType = PeriodType.LAST_MONTH;
                break;
            default:
                lastPeriodType = PeriodType.YESTERDAY;
                break;
        }
        Map<String, Object> platformCount = getPerformanceDataOverview(periodType, corporateId, userList);
        //获取的统计数据
        Map<String, Object> lastPeriodPlatformCount = getPerformanceDataOverview(lastPeriodType, corporateId, userList);
        log.info("统计数据：{}", JsonUtils.toJson(platformCount));
        log.info("上一期统计数据：{}", JsonUtils.toJson(lastPeriodPlatformCount));

        //统计今天的汇总统计数据
        //删除今天汇总统计数据
        performanceDataOverviewMapper.delete(new LambdaQueryWrapper<PerformanceDataOverview>().isNull(PerformanceDataOverview::getPlatformId)
                .isNull(PerformanceDataOverview::getUserId).eq(PerformanceDataOverview::getPeriodType, periodType.getCode()).eq(PerformanceDataOverview::getCorporateId, corporateId)
                .eq(PerformanceDataOverview::getDeleted,1));
        PerformanceDataOverview todayTotalDataOverview = new PerformanceDataOverview();
        //统计新开主体数
        todayTotalDataOverview.setNewSubjectCount((Integer) platformCount.get("totalNewSubjectCount"));
        todayTotalDataOverview.setLastPeriodNewSubjectCount((Integer) lastPeriodPlatformCount.get("totalNewSubjectCount"));
        todayTotalDataOverview.setNewSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("totalNewSubjectCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("totalNewSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalNewSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalNewSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新开账户数
        todayTotalDataOverview.setNewAcctCount((Integer) platformCount.get("totalNewAcctCount"));
        todayTotalDataOverview.setLastPeriodNewAcctCount((Integer) lastPeriodPlatformCount.get("totalNewAcctCount"));
        todayTotalDataOverview.setNewAcctCountMonthonmonth((Integer) lastPeriodPlatformCount.get("totalNewAcctCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("totalNewAcctCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalNewAcctCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalNewAcctCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新增商机数
        todayTotalDataOverview.setNewBusinessOppCount((Integer) platformCount.get("totalNewBusinessOppCount"));
        todayTotalDataOverview.setLastPeriodNewBusinessOppCount((Integer) lastPeriodPlatformCount.get("totalNewBusinessOppCount"));
        todayTotalDataOverview.setNewBusinessOppCountMonthonmonth((Integer) lastPeriodPlatformCount.get("totalNewBusinessOppCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("totalNewBusinessOppCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalNewBusinessOppCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalNewBusinessOppCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));


        //统计首充主体数
        todayTotalDataOverview.setFirtRechargeSubjectCount((Integer) platformCount.get("totalFirstRechargeSubjectCount"));
        todayTotalDataOverview.setLastPeriodFirtRechargeSubjectCount((Integer) lastPeriodPlatformCount.get("totalFirstRechargeSubjectCount"));
        todayTotalDataOverview.setFirtRechargeSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("totalFirstRechargeSubjectCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("totalFirstRechargeSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalFirstRechargeSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("totalFirstRechargeSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计账户总消耗
        BigDecimal todayTotalAcctTotalCost = (BigDecimal) platformCount.get("totalAcctTotalCost");
        BigDecimal yesterdayTotalAcctTotalCost = (BigDecimal) lastPeriodPlatformCount.get("totalAcctTotalCost");
        todayTotalDataOverview.setAcctTotalCost(todayTotalAcctTotalCost);
        todayTotalDataOverview.setLastPeriodAcctTotalCost(yesterdayTotalAcctTotalCost);
        todayTotalDataOverview.setAcctTotalCostMonthonmonth(yesterdayTotalAcctTotalCost.compareTo(BigDecimal.ZERO) == 0? BigDecimal.ZERO:(todayTotalAcctTotalCost.subtract(yesterdayTotalAcctTotalCost))
                .divide(yesterdayTotalAcctTotalCost,2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
        todayTotalDataOverview.setPeriodType(periodType.getCode());
        todayTotalDataOverview.setCorporateId(corporateId);
        todayTotalDataOverview.setCreateBy("1");
        todayTotalDataOverview.setDeleted(1);
        performanceDataOverviewMapper.insert(todayTotalDataOverview);


        //统计今天巨量汇总统计数据
        //删除今天巨量汇总统计数据
        performanceDataOverviewMapper.delete(new LambdaQueryWrapper<PerformanceDataOverview>().eq(PerformanceDataOverview::getPlatformId, GlobalConstant.PLATFORM_OCEAN_ID)
                .isNull(PerformanceDataOverview::getUserId).eq(PerformanceDataOverview::getPeriodType, periodType.getCode()).eq(PerformanceDataOverview::getCorporateId, corporateId)
                .eq(PerformanceDataOverview::getDeleted,1));
        PerformanceDataOverview oceanDataOverview = new PerformanceDataOverview();
        //统计新开主体数
        oceanDataOverview.setNewSubjectCount((Integer) platformCount.get("oceanNewSubjectCount"));
        oceanDataOverview.setLastPeriodNewSubjectCount((Integer) lastPeriodPlatformCount.get("oceanNewSubjectCount"));
        oceanDataOverview.setNewSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("oceanNewSubjectCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("oceanNewSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanNewSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanNewSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新开账户数
        oceanDataOverview.setNewAcctCount((Integer) platformCount.get("oceanNewAcctCount"));
        oceanDataOverview.setLastPeriodNewAcctCount((Integer) lastPeriodPlatformCount.get("oceanNewAcctCount"));
        oceanDataOverview.setNewAcctCountMonthonmonth((Integer) lastPeriodPlatformCount.get("oceanNewAcctCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("oceanNewAcctCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanNewAcctCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanNewAcctCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新增商机数
        oceanDataOverview.setNewBusinessOppCount((Integer) platformCount.get("oceanNewBusinessOppCount"));
        oceanDataOverview.setLastPeriodNewBusinessOppCount((Integer) lastPeriodPlatformCount.get("oceanNewBusinessOppCount"));
        oceanDataOverview.setNewBusinessOppCountMonthonmonth((Integer) lastPeriodPlatformCount.get("oceanNewBusinessOppCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("oceanNewBusinessOppCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanNewBusinessOppCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanNewBusinessOppCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));


        //统计首充主体数
        oceanDataOverview.setFirtRechargeSubjectCount((Integer) platformCount.get("oceanFirstRechargeSubjectCount"));
        oceanDataOverview.setLastPeriodFirtRechargeSubjectCount((Integer) lastPeriodPlatformCount.get("oceanFirstRechargeSubjectCount"));
        oceanDataOverview.setFirtRechargeSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("oceanFirstRechargeSubjectCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("oceanFirstRechargeSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanFirstRechargeSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("oceanFirstRechargeSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计账户总消耗
        BigDecimal todayOceanAcctTotalCost = (BigDecimal) platformCount.get("oceanAcctTotalCost");
        BigDecimal yesterdayOceanAcctTotalCost = (BigDecimal) lastPeriodPlatformCount.get("oceanAcctTotalCost");
        oceanDataOverview.setAcctTotalCost(todayOceanAcctTotalCost);
        oceanDataOverview.setLastPeriodAcctTotalCost(yesterdayOceanAcctTotalCost);
        oceanDataOverview.setAcctTotalCostMonthonmonth(yesterdayOceanAcctTotalCost.compareTo(BigDecimal.ZERO)==0?BigDecimal.ZERO:(todayOceanAcctTotalCost.subtract(yesterdayOceanAcctTotalCost))
                .divide(yesterdayOceanAcctTotalCost,2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
        oceanDataOverview.setPeriodType(periodType.getCode());
        oceanDataOverview.setCorporateId(corporateId);
        oceanDataOverview.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
        oceanDataOverview.setCreateBy("1");
        oceanDataOverview.setDeleted(1);
        performanceDataOverviewMapper.insert(oceanDataOverview);


        //统计今天小红书汇总统计数据
        //删除今天小红书汇总统计数据
        performanceDataOverviewMapper.delete(new LambdaQueryWrapper<PerformanceDataOverview>().eq(PerformanceDataOverview::getPlatformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)
                .isNull(PerformanceDataOverview::getUserId).eq(PerformanceDataOverview::getPeriodType, periodType.getCode()).eq(PerformanceDataOverview::getCorporateId, corporateId)
                .eq(PerformanceDataOverview::getDeleted,1));
        PerformanceDataOverview xhsDataOverview = new PerformanceDataOverview();
        //统计新开主体数
        xhsDataOverview.setNewSubjectCount((Integer) platformCount.get("xhsNewSubjectCount"));
        xhsDataOverview.setLastPeriodNewSubjectCount((Integer) lastPeriodPlatformCount.get("xhsNewSubjectCount"));
        xhsDataOverview.setNewSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("xhsNewSubjectCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("xhsNewSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsNewSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsNewSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新开账户数
        xhsDataOverview.setNewAcctCount((Integer) platformCount.get("xhsNewAcctCount"));
        xhsDataOverview.setLastPeriodNewAcctCount((Integer) lastPeriodPlatformCount.get("xhsNewAcctCount"));
        xhsDataOverview.setNewAcctCountMonthonmonth((Integer) lastPeriodPlatformCount.get("xhsNewAcctCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("xhsNewAcctCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsNewAcctCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsNewAcctCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新增商机数
        xhsDataOverview.setNewBusinessOppCount((Integer) platformCount.get("xhsNewBusinessOppCount"));
        xhsDataOverview.setLastPeriodNewBusinessOppCount((Integer) lastPeriodPlatformCount.get("xhsNewBusinessOppCount"));
        xhsDataOverview.setNewBusinessOppCountMonthonmonth((Integer) lastPeriodPlatformCount.get("xhsNewBusinessOppCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("xhsNewBusinessOppCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsNewBusinessOppCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsNewBusinessOppCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));


        //统计首充主体数
        xhsDataOverview.setFirtRechargeSubjectCount((Integer) platformCount.get("xhsFirstRechargeSubjectCount"));
        xhsDataOverview.setLastPeriodFirtRechargeSubjectCount((Integer) lastPeriodPlatformCount.get("xhsFirstRechargeSubjectCount"));
        xhsDataOverview.setFirtRechargeSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("xhsFirstRechargeSubjectCount") == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("xhsFirstRechargeSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsFirstRechargeSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("xhsFirstRechargeSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计账户总消耗
        BigDecimal todayxhsAcctTotalCost = (BigDecimal) platformCount.get("xhsAcctTotalCost");
        BigDecimal yesterdayxhsAcctTotalCost = (BigDecimal) lastPeriodPlatformCount.get("xhsAcctTotalCost");
        xhsDataOverview.setAcctTotalCost(todayxhsAcctTotalCost);
        xhsDataOverview.setLastPeriodAcctTotalCost(yesterdayxhsAcctTotalCost);
        xhsDataOverview.setAcctTotalCostMonthonmonth(yesterdayxhsAcctTotalCost.compareTo(BigDecimal.ZERO) == 0?BigDecimal.ZERO:(todayxhsAcctTotalCost.subtract(yesterdayxhsAcctTotalCost))
                .divide(yesterdayxhsAcctTotalCost,2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
        xhsDataOverview.setPeriodType(periodType.getCode());
        xhsDataOverview.setCorporateId(corporateId);
        xhsDataOverview.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
        xhsDataOverview.setCreateBy("1");
        xhsDataOverview.setDeleted(1);
        performanceDataOverviewMapper.insert(xhsDataOverview);


        //统计今天小红书汇总统计数据
        //删除今天小红书汇总统计数据
        performanceDataOverviewMapper.delete(new LambdaQueryWrapper<PerformanceDataOverview>().eq(PerformanceDataOverview::getPlatformId, GlobalConstant.PLATFORM_TENCENT_ID)
                .isNull(PerformanceDataOverview::getUserId).eq(PerformanceDataOverview::getPeriodType, periodType.getCode()).eq(PerformanceDataOverview::getCorporateId, corporateId));
        PerformanceDataOverview txDataOverview = new PerformanceDataOverview();
        //统计新开主体数
        txDataOverview.setNewSubjectCount((Integer) platformCount.get("txNewSubjectCount"));
        txDataOverview.setLastPeriodNewSubjectCount((Integer) lastPeriodPlatformCount.get("txNewSubjectCount"));
        txDataOverview.setNewSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("txNewSubjectCount")== 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("txNewSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txNewSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txNewSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新开账户数
        txDataOverview.setNewAcctCount((Integer) platformCount.get("txNewAcctCount"));
        txDataOverview.setLastPeriodNewAcctCount((Integer) lastPeriodPlatformCount.get("txNewAcctCount"));
        txDataOverview.setNewAcctCountMonthonmonth((Integer) lastPeriodPlatformCount.get("txNewAcctCount")== 0 ? BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("txNewAcctCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txNewAcctCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txNewAcctCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计新增商机数
        txDataOverview.setNewBusinessOppCount((Integer) platformCount.get("txNewBusinessOppCount"));
        txDataOverview.setLastPeriodNewBusinessOppCount((Integer) lastPeriodPlatformCount.get("txNewBusinessOppCount"));
        txDataOverview.setNewBusinessOppCountMonthonmonth((Integer) lastPeriodPlatformCount.get("txNewBusinessOppCount")==0?BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("txNewBusinessOppCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txNewBusinessOppCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txNewBusinessOppCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));


        //统计首充主体数
        txDataOverview.setFirtRechargeSubjectCount((Integer) platformCount.get("txFirstRechargeSubjectCount"));
        txDataOverview.setLastPeriodFirtRechargeSubjectCount((Integer) lastPeriodPlatformCount.get("txFirstRechargeSubjectCount"));
        txDataOverview.setFirtRechargeSubjectCountMonthonmonth((Integer) lastPeriodPlatformCount.get("txFirstRechargeSubjectCount")==0?BigDecimal.ZERO:(BigDecimal.valueOf((Integer) platformCount.get("txFirstRechargeSubjectCount")).subtract(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txFirstRechargeSubjectCount"))))
                .divide(BigDecimal.valueOf((Integer) lastPeriodPlatformCount.get("txFirstRechargeSubjectCount")),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

        //统计账户总消耗
        BigDecimal todayTxAcctTotalCost = (BigDecimal) platformCount.get("txAcctTotalCost");
        BigDecimal yesterdayTxAcctTotalCost = (BigDecimal) lastPeriodPlatformCount.get("txAcctTotalCost");
        txDataOverview.setAcctTotalCost(todayTxAcctTotalCost);
        txDataOverview.setLastPeriodAcctTotalCost(yesterdayTxAcctTotalCost);
        txDataOverview.setAcctTotalCostMonthonmonth(yesterdayTxAcctTotalCost.compareTo(BigDecimal.ZERO)==0?BigDecimal.ZERO:(todayTxAcctTotalCost.subtract(yesterdayTxAcctTotalCost))
                .divide(yesterdayTxAcctTotalCost,2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
        txDataOverview.setPeriodType(periodType.getCode());
        txDataOverview.setCorporateId(corporateId);
        txDataOverview.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
        txDataOverview.setCreateBy("1");
        txDataOverview.setDeleted(1);
        performanceDataOverviewMapper.insert(txDataOverview);


        Map<String, Integer> userNewSubjectTotalMap = (Map<String, Integer>) platformCount.get("userNewSubjectTotalMap");
        Map<String, Integer> userOceanNewSubjectMap = (Map<String, Integer>) platformCount.get("userOceanNewSubjectMap");
        Map<String, Integer> userXhsNewSubjectMap = (Map<String, Integer>) platformCount.get("userXhsNewSubjectMap");
        Map<String, Integer> userTxNewSubjectMap = (Map<String, Integer>) platformCount.get("userTxNewSubjectMap");
        Map<String, Integer> userNewAcctTotalMap = (Map<String, Integer>) platformCount.get("userNewAcctTotalMap");
        Map<String, Integer> userOceanNewAcctMap = (Map<String, Integer>) platformCount.get("userOceanNewAcctMap");
        Map<String, Integer> userXhsNewAcctMap = (Map<String, Integer>) platformCount.get("userXhsNewAcctMap");
        Map<String, Integer> userTxNewAcctMap = (Map<String, Integer>) platformCount.get("userTxNewAcctMap");

        Map<String, Integer> userNewBusinessOppTotalMap = (Map<String, Integer>) platformCount.get("userNewBusinessOppTotalMap");
        Map<String, Integer> userOceanNewBusinessOppMap = (Map<String, Integer>) platformCount.get("userOceanNewBusinessOppMap");
        Map<String, Integer> userXhsNewBusinessOppMap = (Map<String, Integer>) platformCount.get("userXhsNewBusinessOppMap");
        Map<String, Integer> userTxNewBusinessOppMap = (Map<String, Integer>) platformCount.get("userTxNewBusinessOppMap");


        Map<String, Integer> userFirstRechargeSubjectTotalMap = (Map<String, Integer>) platformCount.get("userFirstRechargeSubjectTotalMap");
        Map<String, Integer> userOceanFirstRechargeSubjectMap = (Map<String, Integer>) platformCount.get("userOceanFirstRechargeSubjectMap");
        Map<String, Integer> userXhsFirstRechargeSubjectMap = (Map<String, Integer>) platformCount.get("userXhsFirstRechargeSubjectMap");
        Map<String, Integer> userTxFirstRechargeSubjectMap = (Map<String, Integer>) platformCount.get("userTxFirstRechargeSubjectMap");

        Map<String, BigDecimal> userAcctTotalCostTotalMap = (Map<String, BigDecimal>) platformCount.get("userAcctTotalCostTotalMap");
        Map<String, BigDecimal> userOceanAcctTotalCostMap = (Map<String, BigDecimal>) platformCount.get("userOceanAcctTotalCostMap");
        Map<String, BigDecimal> userXhsAcctTotalCostMap = (Map<String, BigDecimal>) platformCount.get("userXhsAcctTotalCostMap");
        Map<String, BigDecimal> userTxAcctTotalCostMap = (Map<String, BigDecimal>) platformCount.get("userTxAcctTotalCostMap");


        Map<String, Integer> userYesterdayNewSubjectTotalMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userNewSubjectTotalMap");
        Map<String, Integer> userYesterdayOceanNewSubjectMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userOceanNewSubjectMap");
        Map<String, Integer> userYesterdayXhsNewSubjectMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userXhsNewSubjectMap");
        Map<String, Integer> userYesterdayTxNewSubjectMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userTxNewSubjectMap");
        Map<String, Integer> userYesterdayNewAcctTotalMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userNewAcctTotalMap");
        Map<String, Integer> userYesterdayOceanNewAcctMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userOceanNewAcctMap");
        Map<String, Integer> userYesterdayXhsNewAcctMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userXhsNewAcctMap");
        Map<String, Integer> userYesterdayTxNewAcctMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userTxNewAcctMap");

        Map<String, Integer> userYesterdayNewBusinessOppTotalMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userNewBusinessOppTotalMap");
        Map<String, Integer> userYesterdayOceanNewBusinessOppMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userOceanNewBusinessOppMap");
        Map<String, Integer> userYesterdayXhsNewBusinessOppMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userXhsNewBusinessOppMap");
        Map<String, Integer> userYesterdayTxNewBusinessOppMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userTxNewBusinessOppMap");


        Map<String, Integer> userYesterdayFirstRechargeSubjectTotalMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userFirstRechargeSubjectTotalMap");
        Map<String, Integer> userYesterdayOceanFirstRechargeSubjectMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userOceanFirstRechargeSubjectMap");
        Map<String, Integer> userYesterdayXhsFirstRechargeSubjectMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userXhsFirstRechargeSubjectMap");
        Map<String, Integer> userYesterdayTxFirstRechargeSubjectMap = (Map<String, Integer>) lastPeriodPlatformCount.get("userTxFirstRechargeSubjectMap");

        Map<String, BigDecimal> userYesterdayAcctTotalCostTotalMap = (Map<String, BigDecimal>) lastPeriodPlatformCount.get("userAcctTotalCostTotalMap");
        Map<String, BigDecimal> userYesterdayOceanAcctTotalCostMap = (Map<String, BigDecimal>) lastPeriodPlatformCount.get("userOceanAcctTotalCostMap");
        Map<String, BigDecimal> userYesterdayXhsAcctTotalCostMap = (Map<String, BigDecimal>) lastPeriodPlatformCount.get("userXhsAcctTotalCostMap");
        Map<String, BigDecimal> userYesterdayTxAcctTotalCostMap = (Map<String, BigDecimal>) lastPeriodPlatformCount.get("userTxAcctTotalCostMap");


        List<PerformanceDataOverview> userDataOverviewList = new ArrayList<>();
        for (PerformanceUser user : userList) {
            PerformanceDataOverview userTotalDataOverview = new PerformanceDataOverview();
            //统计新开主体数
            userTotalDataOverview.setNewSubjectCount(userNewSubjectTotalMap.get(user.getUserId()));
            userTotalDataOverview.setLastPeriodNewSubjectCount(userYesterdayNewSubjectTotalMap.get(user.getUserId()));
            userTotalDataOverview.setNewSubjectCountMonthonmonth(userYesterdayNewSubjectTotalMap.get(user.getUserId()) ==0? BigDecimal.ZERO:(BigDecimal.valueOf(userNewSubjectTotalMap.get(user.getUserId())).subtract(BigDecimal.valueOf(userYesterdayNewSubjectTotalMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayNewSubjectTotalMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

            //统计新开账户数
            userTotalDataOverview.setNewAcctCount(userNewAcctTotalMap.get(user.getUserId()));
            userTotalDataOverview.setLastPeriodNewAcctCount(userYesterdayNewAcctTotalMap.get(user.getUserId()));
            userTotalDataOverview.setNewAcctCountMonthonmonth(userYesterdayNewAcctTotalMap.get(user.getUserId()) == 0? BigDecimal.ZERO:(BigDecimal.valueOf(userNewAcctTotalMap.get(user.getUserId())).subtract(BigDecimal.valueOf(userYesterdayNewAcctTotalMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayNewAcctTotalMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

            //统计新增商机数
            userTotalDataOverview.setNewBusinessOppCount(userNewBusinessOppTotalMap.get(user.getUserId()));
            userTotalDataOverview.setLastPeriodNewBusinessOppCount(userYesterdayNewBusinessOppTotalMap.get(user.getUserId()));
            userTotalDataOverview.setNewBusinessOppCountMonthonmonth(userYesterdayNewBusinessOppTotalMap.get(user.getUserId()) == 0? BigDecimal.ZERO:(BigDecimal.valueOf(userNewBusinessOppTotalMap.get(user.getUserId())).subtract(BigDecimal.valueOf(userYesterdayNewBusinessOppTotalMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayNewBusinessOppTotalMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));


            //统计首充主体数
            userTotalDataOverview.setFirtRechargeSubjectCount(userFirstRechargeSubjectTotalMap.get(user.getUserId()));
            userTotalDataOverview.setLastPeriodFirtRechargeSubjectCount(userYesterdayFirstRechargeSubjectTotalMap.get(user.getUserId()));
            userTotalDataOverview.setFirtRechargeSubjectCountMonthonmonth(userYesterdayFirstRechargeSubjectTotalMap.get(user.getUserId()) ==0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userFirstRechargeSubjectTotalMap.get(user.getUserId())).subtract(BigDecimal.valueOf(userYesterdayFirstRechargeSubjectTotalMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayFirstRechargeSubjectTotalMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

            //统计账户总消耗
            BigDecimal todayUserAcctTotalCost = userAcctTotalCostTotalMap.get(user.getUserId());
            BigDecimal yesterdayUserAcctTotalCost = userYesterdayAcctTotalCostTotalMap.get(user.getUserId());
            userTotalDataOverview.setAcctTotalCost(todayUserAcctTotalCost);
            userTotalDataOverview.setLastPeriodAcctTotalCost(yesterdayUserAcctTotalCost);
            userTotalDataOverview.setAcctTotalCostMonthonmonth(yesterdayUserAcctTotalCost.compareTo(BigDecimal.ZERO)==0 ? BigDecimal.ZERO:(todayUserAcctTotalCost.subtract(yesterdayUserAcctTotalCost))
                    .divide(yesterdayUserAcctTotalCost,2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            userTotalDataOverview.setPeriodType(periodType.getCode());
            userTotalDataOverview.setCorporateId(corporateId);
            userTotalDataOverview.setUserId(user.getUserId());
            userTotalDataOverview.setCreateBy("1");
            userTotalDataOverview.setDeleted(1);
            userDataOverviewList.add(userTotalDataOverview);


            PerformanceDataOverview userOceanDataOverview = new PerformanceDataOverview();
            //统计新开主体数
            userOceanDataOverview.setNewSubjectCount(userOceanNewSubjectMap.get(user.getUserId()));
            userOceanDataOverview.setLastPeriodNewSubjectCount(userYesterdayOceanNewSubjectMap.get(user.getUserId()));
            userOceanDataOverview.setNewSubjectCountMonthonmonth(userYesterdayOceanNewSubjectMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewSubjectMap.get(user.getUserId())).subtract(BigDecimal.valueOf(userYesterdayOceanNewSubjectMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayOceanNewSubjectMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));

            //统计新开账户数
            userOceanDataOverview.setNewAcctCount(userOceanNewAcctMap.get(user.getUserId()));
            userOceanDataOverview.setLastPeriodNewAcctCount(userYesterdayOceanNewAcctMap.get(user.getUserId()));
            userOceanDataOverview.setNewAcctCountMonthonmonth(userYesterdayOceanNewAcctMap.get(user.getUserId()) ==0?BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewAcctMap.get(user.getUserId())).subtract(BigDecimal.valueOf(userYesterdayOceanNewAcctMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayOceanNewAcctMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));

            //统计新增商机数
            userOceanDataOverview.setNewBusinessOppCount(userOceanNewBusinessOppMap.get(user.getUserId()));
            userOceanDataOverview.setLastPeriodNewBusinessOppCount(userYesterdayOceanNewBusinessOppMap.get(user.getUserId()));
            userOceanDataOverview.setNewBusinessOppCountMonthonmonth(userYesterdayOceanNewBusinessOppMap.get(user.getUserId()) ==0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanNewBusinessOppMap.get(user.getUserId())).subtract(BigDecimal.valueOf(userYesterdayOceanNewBusinessOppMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayOceanNewBusinessOppMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));


            //统计首充主体数
            userOceanDataOverview.setFirtRechargeSubjectCount(userOceanFirstRechargeSubjectMap.get(user.getUserId()));
            userOceanDataOverview.setLastPeriodFirtRechargeSubjectCount(userYesterdayOceanFirstRechargeSubjectMap.get(user.getUserId()));
            userOceanDataOverview.setFirtRechargeSubjectCountMonthonmonth(userYesterdayOceanFirstRechargeSubjectMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userOceanFirstRechargeSubjectMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayOceanFirstRechargeSubjectMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayOceanFirstRechargeSubjectMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));

            //统计账户总消耗
            BigDecimal todayUserOceanAcctTotalCost = userOceanAcctTotalCostMap.get(user.getUserId());
            BigDecimal yesterdayUserOceanAcctTotalCost = userYesterdayOceanAcctTotalCostMap.get(user.getUserId());
            userOceanDataOverview.setAcctTotalCost(todayUserOceanAcctTotalCost);
            userOceanDataOverview.setLastPeriodAcctTotalCost(yesterdayUserOceanAcctTotalCost);
            userOceanDataOverview.setAcctTotalCostMonthonmonth(yesterdayUserOceanAcctTotalCost.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO:(todayUserOceanAcctTotalCost.subtract(yesterdayUserOceanAcctTotalCost))
                    .divide(yesterdayUserOceanAcctTotalCost,2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            userOceanDataOverview.setPeriodType(periodType.getCode());
            userOceanDataOverview.setCorporateId(corporateId);
            userOceanDataOverview.setUserId(user.getUserId());
            userOceanDataOverview.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            userOceanDataOverview.setCreateBy("1");
            userOceanDataOverview.setDeleted(1);
            userDataOverviewList.add(userOceanDataOverview);


            PerformanceDataOverview userXhsDataOverview = new PerformanceDataOverview();
            //统计新开主体数
            userXhsDataOverview.setNewSubjectCount(userXhsNewSubjectMap.get(user.getUserId()));
            userXhsDataOverview.setLastPeriodNewSubjectCount(userYesterdayXhsNewSubjectMap.get(user.getUserId()));
            userXhsDataOverview.setNewSubjectCountMonthonmonth(userYesterdayXhsNewSubjectMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userXhsNewSubjectMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayXhsNewSubjectMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayXhsNewSubjectMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));
            //统计新开账户数
            userXhsDataOverview.setNewAcctCount(userXhsNewAcctMap.get(user.getUserId()));
            userXhsDataOverview.setLastPeriodNewAcctCount(userYesterdayXhsNewAcctMap.get(user.getUserId()));
            userXhsDataOverview.setNewAcctCountMonthonmonth(userYesterdayXhsNewAcctMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userXhsNewAcctMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayXhsNewAcctMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayXhsNewAcctMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));

            //统计新增商机数
            userXhsDataOverview.setNewBusinessOppCount(userXhsNewBusinessOppMap.get(user.getUserId()));
            userXhsDataOverview.setLastPeriodNewBusinessOppCount(userYesterdayXhsNewBusinessOppMap.get(user.getUserId()));
            userXhsDataOverview.setNewBusinessOppCountMonthonmonth(userYesterdayXhsNewBusinessOppMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userXhsNewBusinessOppMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayXhsNewBusinessOppMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayXhsNewBusinessOppMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));


            //统计首充主体数
            userXhsDataOverview.setFirtRechargeSubjectCount(userXhsFirstRechargeSubjectMap.get(user.getUserId()));
            userXhsDataOverview.setLastPeriodFirtRechargeSubjectCount(userYesterdayXhsFirstRechargeSubjectMap.get(user.getUserId()));
            userXhsDataOverview.setFirtRechargeSubjectCountMonthonmonth(userYesterdayXhsFirstRechargeSubjectMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userXhsFirstRechargeSubjectMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayXhsFirstRechargeSubjectMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayXhsFirstRechargeSubjectMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));

            //统计账户总消耗
            BigDecimal todayUserXhsAcctTotalCost = userXhsAcctTotalCostMap.get(user.getUserId());
            BigDecimal yesterdayUserXhsAcctTotalCost = userYesterdayXhsAcctTotalCostMap.get(user.getUserId());
            userXhsDataOverview.setAcctTotalCost(todayUserXhsAcctTotalCost);
            userXhsDataOverview.setLastPeriodAcctTotalCost(yesterdayUserXhsAcctTotalCost);
            userXhsDataOverview.setAcctTotalCostMonthonmonth(yesterdayUserXhsAcctTotalCost.compareTo(BigDecimal.ZERO) == 0?BigDecimal.ZERO:(todayUserXhsAcctTotalCost.subtract(yesterdayUserXhsAcctTotalCost))
                    .divide(yesterdayUserXhsAcctTotalCost,2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(100)));
            userXhsDataOverview.setPeriodType(periodType.getCode());
            userXhsDataOverview.setCorporateId(corporateId);
            userXhsDataOverview.setUserId(user.getUserId());
            userXhsDataOverview.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            userXhsDataOverview.setCreateBy("1");
            userXhsDataOverview.setDeleted(1);
            userDataOverviewList.add(userXhsDataOverview);


            PerformanceDataOverview userTxDataOverview = new PerformanceDataOverview();
            //统计新开主体数
            userTxDataOverview.setNewSubjectCount(userTxNewSubjectMap.get(user.getUserId()));
            userTxDataOverview.setLastPeriodNewSubjectCount(userYesterdayTxNewSubjectMap.get(user.getUserId()));
            userTxDataOverview.setNewSubjectCountMonthonmonth(userYesterdayTxNewSubjectMap.get(user.getUserId())== 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userTxNewSubjectMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayTxNewSubjectMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayTxNewSubjectMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));

            //统计新开账户数
            userTxDataOverview.setNewAcctCount(userTxNewAcctMap.get(user.getUserId()));
            userTxDataOverview.setLastPeriodNewAcctCount(userYesterdayTxNewAcctMap.get(user.getUserId()));
            userTxDataOverview.setNewAcctCountMonthonmonth(userYesterdayTxNewAcctMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userTxNewAcctMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayTxNewAcctMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayTxNewAcctMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));

            //统计新增商机数
            userTxDataOverview.setNewBusinessOppCount(userTxNewBusinessOppMap.get(user.getUserId()));
            userTxDataOverview.setLastPeriodNewBusinessOppCount(userYesterdayTxNewBusinessOppMap.get(user.getUserId()));
            userTxDataOverview.setNewBusinessOppCountMonthonmonth(userYesterdayTxNewBusinessOppMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO:(BigDecimal.valueOf(userTxNewBusinessOppMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayTxNewBusinessOppMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayTxNewBusinessOppMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));


            //统计首充主体数
            userTxDataOverview.setFirtRechargeSubjectCount(userTxFirstRechargeSubjectMap.get(user.getUserId()));
            userTxDataOverview.setLastPeriodFirtRechargeSubjectCount(userYesterdayTxFirstRechargeSubjectMap.get(user.getUserId()));
            userTxDataOverview.setFirtRechargeSubjectCountMonthonmonth(userYesterdayTxFirstRechargeSubjectMap.get(user.getUserId()) == 0 ? BigDecimal.ZERO: (BigDecimal.valueOf(userTxFirstRechargeSubjectMap.get(user.getUserId()))
                    .subtract(BigDecimal.valueOf(userYesterdayTxFirstRechargeSubjectMap.get(user.getUserId()))))
                    .divide(BigDecimal.valueOf(userYesterdayTxFirstRechargeSubjectMap.get(user.getUserId())),2, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100)));

            //统计账户总消耗
            BigDecimal todayUserTxAcctTotalCost = userTxAcctTotalCostMap.get(user.getUserId());
            BigDecimal yesterdayUserTxAcctTotalCost = userYesterdayTxAcctTotalCostMap.get(user.getUserId());
            userTxDataOverview.setAcctTotalCost(todayUserTxAcctTotalCost);
            userTxDataOverview.setLastPeriodAcctTotalCost(yesterdayUserTxAcctTotalCost);
            userTxDataOverview.setAcctTotalCostMonthonmonth(yesterdayUserTxAcctTotalCost.compareTo(BigDecimal.ZERO) == 0?BigDecimal.ZERO:(todayUserTxAcctTotalCost.subtract(yesterdayUserTxAcctTotalCost))
                    .divide(yesterdayUserTxAcctTotalCost,2, RoundingMode.HALF_EVEN)
                    .multiply(BigDecimal.valueOf(100)));
            userTxDataOverview.setPeriodType(periodType.getCode());
            userTxDataOverview.setCorporateId(corporateId);
            userTxDataOverview.setUserId(user.getUserId());
            userTxDataOverview.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
            userTxDataOverview.setCreateBy("1");
            userTxDataOverview.setDeleted(1);
            userDataOverviewList.add(userTxDataOverview);
        }

        List<String> userIds= userList.stream().map(PerformanceUser::getUserId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(userDataOverviewList)) {
            performanceDataOverviewMapper.delete(new LambdaQueryWrapper<PerformanceDataOverview>().in(PerformanceDataOverview::getUserId, userIds)
                    .eq(PerformanceDataOverview::getCorporateId, corporateId).eq(PerformanceDataOverview::getDeleted,1).eq(PerformanceDataOverview::getPeriodType,periodType.getCode()));
            performanceDataOverviewMapper.insert(userDataOverviewList);
        }
    }


    private Map<String, Object> getPerformanceDataOverview(PeriodType periodType, Long corporateId, List<PerformanceUser> userList) {
        //统计在名单内成员巨量新开主体数
        int oceanNewSubjectCount = performanceDataOverviewMapper.getOceanNewSubjectCount(periodType.getCode(), corporateId);
        //统计在名单内成员小红书新开主体数
        int xhsNewSubjectCount = performanceDataOverviewMapper.getXhsNewSubjectCount(periodType.getCode(), corporateId);
        //统计在名单内成员腾讯新开主体数
        int txNewSubjectCount = 0;

        //统计在名单内各个成员的巨量新开主体数
        List<PerformanceCountVo> userOceanNewSubjectCountList = performanceDataOverviewMapper.getOceanNewSubjectCountByUserId(periodType.getCode(), corporateId);
        // 在名单内各个成员的巨量新开主体数Map
        Map<String, Integer> userOceanNewSubjectCountMap = CollectionUtils.isEmpty(userOceanNewSubjectCountList) ? Collections.EMPTY_MAP : userOceanNewSubjectCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));

        //统计在名单内各个成员的巨量新开主体数
        List<PerformanceCountVo> userXhsNewSubjectCountList = performanceDataOverviewMapper.getXhsNewSubjectCountByUserId(periodType.getCode(), corporateId);
        // 在名单内各个成员的巨量新开主体数Map
        Map<String, Integer> userXhsNewSubjectCountMap = CollectionUtils.isEmpty(userXhsNewSubjectCountList) ? Collections.EMPTY_MAP : userXhsNewSubjectCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));

        Map<String, Integer> userNewSubjectTotalMap = new HashMap<>();
        Map<String, Integer> userOceanNewSubjectMap = new HashMap<>();
        Map<String, Integer> userXhsNewSubjectMap = new HashMap<>();
        Map<String, Integer> userTxNewSubjectMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            Integer userNewSubjectTotalCount = 0;
            if (userOceanNewSubjectCountMap != null && userOceanNewSubjectCountMap.containsKey(user.getUserId())) {
                userNewSubjectTotalCount = userNewSubjectTotalCount + userOceanNewSubjectCountMap.get(user.getUserId());
                userOceanNewSubjectMap.put(user.getUserId(), userOceanNewSubjectCountMap.get(user.getUserId()));
            } else {
                userOceanNewSubjectMap.put(user.getUserId(), 0);
            }
            if (userXhsNewSubjectCountMap != null && userXhsNewSubjectCountMap.containsKey(user.getUserId())) {
                userNewSubjectTotalCount = userNewSubjectTotalCount + userXhsNewSubjectCountMap.get(user.getUserId());
                userXhsNewSubjectMap.put(user.getUserId(), userXhsNewSubjectCountMap.get(user.getUserId()));
            } else {
                userXhsNewSubjectMap.put(user.getUserId(), 0);
            }
            userTxNewSubjectMap.put(user.getUserId(), 0);
            userNewSubjectTotalMap.put(user.getUserId(), userNewSubjectTotalCount);
        }

        //统计在名单内各个成员的所有平台巨量总的新开主体数

        //统计在名单内成员巨量新开账户数
        int oceanNewAcctCount = performanceDataOverviewMapper.getOceanNewAcctCount(periodType.getCode(), corporateId);
        //统计在名单内成员小红书新开账户数
        int xhsNewAcctCount = performanceDataOverviewMapper.getXhsNewAcctCount(periodType.getCode(), corporateId);
        //统计在名单内成员腾讯新开账户数
        int txNewAcctCount = performanceDataOverviewMapper.getTxNewAcctCount(periodType.getCode(), corporateId);

        //统计在名单内各成员巨量新开账户数
        List<PerformanceCountVo> userOceanNewAcctCountList = performanceDataOverviewMapper.getOceanNewAcctCountByUserId(periodType.getCode(), corporateId);
        // 在名单内各个成员的巨量新开主体数Map
        Map<String, Integer> userOceanNewAcctCountMap = CollectionUtils.isEmpty(userOceanNewAcctCountList) ? Collections.EMPTY_MAP : userOceanNewAcctCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));
        //统计在名单内各成员巨量新开账户数
        List<PerformanceCountVo> userXhsNewAcctCountList = performanceDataOverviewMapper.getXhsNewAcctCountByUserId(periodType.getCode(), corporateId);
        // 在名单内各个成员的巨量新开主体数Map
        Map<String, Integer> userXhsNewAcctCountMap = CollectionUtils.isEmpty(userXhsNewAcctCountList) ? Collections.EMPTY_MAP : userXhsNewAcctCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));

        // 在名单内各个成员的腾讯的新开主体数Map
        List<PerformanceCountVo> userTxNewAcctCountList = performanceDataOverviewMapper.getTxNewAcctCountByUserId(periodType.getCode(), corporateId);

        // 在名单内各个成员的巨量新开主体数Map
        Map<String, Integer> userTxNewAcctCountMap = CollectionUtils.isEmpty(userTxNewAcctCountList) ? Collections.EMPTY_MAP : userTxNewAcctCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));


        Map<String, Integer> userNewAcctTotalMap = new HashMap<>();
        Map<String, Integer> userOceanNewAcctMap = new HashMap<>();
        Map<String, Integer> userXhsNewAcctMap = new HashMap<>();
        Map<String, Integer> userTxNewAcctMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            Integer userNewAcctTotalCount = 0;
            if (userOceanNewAcctCountMap != null && userOceanNewAcctCountMap.containsKey(user.getUserId())) {
                userNewAcctTotalCount = userNewAcctTotalCount + userOceanNewAcctCountMap.get(user.getUserId());
                userOceanNewAcctMap.put(user.getUserId(), userOceanNewAcctCountMap.get(user.getUserId()));
            } else {
                userOceanNewAcctMap.put(user.getUserId(), 0);
            }
            if (userXhsNewAcctCountMap != null && userXhsNewAcctCountMap.containsKey(user.getUserId())) {
                userNewAcctTotalCount = userNewAcctTotalCount + userXhsNewAcctCountMap.get(user.getUserId());
                userXhsNewAcctMap.put(user.getUserId(), userXhsNewAcctCountMap.get(user.getUserId()));
            } else {
                userXhsNewAcctMap.put(user.getUserId(), 0);
            }
            if (userTxNewAcctCountMap != null && userTxNewAcctCountMap.containsKey(user.getUserId())) {
                userNewAcctTotalCount = userNewAcctTotalCount + userTxNewAcctCountMap.get(user.getUserId());
                userTxNewAcctMap.put(user.getUserId(), userTxNewAcctCountMap.get(user.getUserId()));
            } else {
                userTxNewAcctMap.put(user.getUserId(), 0);
            }
            userNewAcctTotalMap.put(user.getUserId(), userNewAcctTotalCount);
        }

        //统计在名单内成员巨量新开商机数
        int oceanNewBusinessOppCount = performanceDataOverviewMapper.getNewBusinessOppCount(periodType.getCode(), 1, corporateId);
        //统计在名单内成员小红书新开商机数
        int xhsNewBusinessOppCount = performanceDataOverviewMapper.getNewBusinessOppCount(periodType.getCode(), 2, corporateId);
        //统计在名单内成员腾讯新开商机数
        int txNewBusinessOppCount = performanceDataOverviewMapper.getNewBusinessOppCount(periodType.getCode(), 3, corporateId);

        //在名单内各个成员的巨量新开商机数
        List<PerformanceCountVo> userOceanNewBusinessOppCountList = performanceDataOverviewMapper.getNewBusinessOppCountByUserId(periodType.getCode(), 1, corporateId);
        // 在名单内各个成员的巨量新开主体数Map
        Map<String, Integer> userOceanNewBusinessOppCountMap = CollectionUtils.isEmpty(userOceanNewBusinessOppCountList) ? Collections.EMPTY_MAP : userOceanNewBusinessOppCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));
        //在名单内各个成员的小红书新开商机数
        List<PerformanceCountVo> userXhsNewBusinessOppCountList = performanceDataOverviewMapper.getNewBusinessOppCountByUserId(periodType.getCode(), 2, corporateId);
        // 在名单内各个成员的小红书新开主体数Map
        Map<String, Integer> userXhsNewBusinessOppCountMap = CollectionUtils.isEmpty(userXhsNewBusinessOppCountList) ? Collections.EMPTY_MAP : userXhsNewBusinessOppCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));
        //在名单内各个成员的腾讯新开商机数
        List<PerformanceCountVo> userTxNewBusinessOppCountList = performanceDataOverviewMapper.getNewBusinessOppCountByUserId(periodType.getCode(), 3, corporateId);
        // 在名单内各个成员的小红书新开主体数Map
        Map<String, Integer> userTxNewBusinessOppCountMap = CollectionUtils.isEmpty(userTxNewBusinessOppCountList) ? Collections.EMPTY_MAP : userTxNewBusinessOppCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));


        Map<String, Integer> userNewBusinessOppTotalMap = new HashMap<>();
        Map<String, Integer> userOceanNewBusinessOppMap = new HashMap<>();
        Map<String, Integer> userXhsNewBusinessOppMap = new HashMap<>();
        Map<String, Integer> userTxNewBusinessOppMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            Integer userNewBusinessOppTotalCount = 0;
            if (userOceanNewBusinessOppCountMap != null && userOceanNewBusinessOppCountMap.containsKey(user.getUserId())) {
                userNewBusinessOppTotalCount = userNewBusinessOppTotalCount + userOceanNewBusinessOppCountMap.get(user.getUserId());
                userOceanNewBusinessOppMap.put(user.getUserId(), userOceanNewBusinessOppCountMap.get(user.getUserId()));
            } else {
                userOceanNewBusinessOppMap.put(user.getUserId(), 0);
            }
            if (userXhsNewBusinessOppCountMap != null && userXhsNewBusinessOppCountMap.containsKey(user.getUserId())) {
                userNewBusinessOppTotalCount = userNewBusinessOppTotalCount + userXhsNewBusinessOppCountMap.get(user.getUserId());
                userXhsNewBusinessOppMap.put(user.getUserId(), userXhsNewBusinessOppCountMap.get(user.getUserId()));
            } else {
                userXhsNewBusinessOppMap.put(user.getUserId(), 0);
            }
            if (userTxNewBusinessOppCountMap != null && userTxNewBusinessOppCountMap.containsKey(user.getUserId())) {
                userNewBusinessOppTotalCount = userNewBusinessOppTotalCount + userTxNewBusinessOppCountMap.get(user.getUserId());
                userTxNewBusinessOppMap.put(user.getUserId(), userTxNewBusinessOppCountMap.get(user.getUserId()));
            } else {
                userTxNewBusinessOppMap.put(user.getUserId(), 0);
            }
            userNewBusinessOppTotalMap.put(user.getUserId(), userNewBusinessOppTotalCount);
        }

        //统计在名单内成员巨量首充主体数
        int oceanFirstRechargeSubjectCount = performanceDataOverviewMapper.getOceanFirstRechargeSubjectConut(periodType.getCode(), corporateId);
        //统计在名单内成员小红书首充主体数
        int xhsFirstRechargeSubjectCount = performanceDataOverviewMapper.getXhsFirstRechargeSubjectConut(periodType.getCode(), corporateId);
        //统计在名单内各个成员的巨量首充主体数
        List<PerformanceCountVo> userOceanFirstRechargeSubjectCountList = performanceDataOverviewMapper.getOceanFirstRechargeSubjectConutByUserId(periodType.getCode(), corporateId);
        Map<String, Integer> userOceanFirstRechargeSubjectCountMap = CollectionUtils.isEmpty(userOceanFirstRechargeSubjectCountList) ? Collections.EMPTY_MAP :
                userOceanFirstRechargeSubjectCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));


        //统计在名单内各个成员的小红书首充主体数
        List<PerformanceCountVo> userXhsFirstRechargeSubjectCountList = performanceDataOverviewMapper.getXhsFirstRechargeSubjectConutByUserId(periodType.getCode(), corporateId);

        Map<String, Integer> userXhsFirstRechargeSubjectCountMap = CollectionUtils.isEmpty(userXhsFirstRechargeSubjectCountList) ? Collections.EMPTY_MAP :
                userXhsFirstRechargeSubjectCountList.stream().collect(Collectors.toMap(PerformanceCountVo::getUserId, PerformanceCountVo::getCount));


        Map<String, Integer> userFirstRechargeSubjectTotalMap = new HashMap<>();
        Map<String, Integer> userOceanFirstRechargeSubjectMap = new HashMap<>();
        Map<String, Integer> userXhsFirstRechargeSubjectMap = new HashMap<>();
        Map<String, Integer> userTxFirstRechargeSubjectMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            Integer userFirstRechargeSubjectTotalCount = 0;
            if (userOceanFirstRechargeSubjectCountMap != null && userOceanFirstRechargeSubjectCountMap.containsKey(user.getUserId())) {
                userFirstRechargeSubjectTotalCount = userFirstRechargeSubjectTotalCount + userOceanFirstRechargeSubjectCountMap.get(user.getUserId());
                userOceanFirstRechargeSubjectMap.put(user.getUserId(), userOceanFirstRechargeSubjectCountMap.get(user.getUserId()));
            } else {
                userOceanFirstRechargeSubjectMap.put(user.getUserId(), 0);
            }
            if (userXhsFirstRechargeSubjectCountMap != null && userXhsFirstRechargeSubjectCountMap.containsKey(user.getUserId())) {
                userFirstRechargeSubjectTotalCount = userFirstRechargeSubjectTotalCount + userXhsFirstRechargeSubjectCountMap.get(user.getUserId());
                userXhsFirstRechargeSubjectMap.put(user.getUserId(), userXhsFirstRechargeSubjectCountMap.get(user.getUserId()));
            } else {
                userXhsFirstRechargeSubjectMap.put(user.getUserId(), 0);
            }
            userTxFirstRechargeSubjectMap.put(user.getUserId(), 0);
            userFirstRechargeSubjectTotalMap.put(user.getUserId(), userFirstRechargeSubjectTotalCount);
        }

        //统计在名单内成员腾讯首充主体数
        int txFirstRechargeSubjectCount = 0;
        Map<String, LocalDateTime> range = null;
        switch (periodType) {
            case TODAY:
                range = DateUtils.getTodayRange();
                break;
            case BEFORE_YESTERDAY:
                range = DateUtils.getDayBeforeYesterdayRange();
                break;
            case YESTERDAY:
                range = DateUtils.getYesterdayRange();
                break;
            case THIS_WEEK:
                range = DateUtils.getThisWeekRange();
                break;
            case LAST_WEEK:
                range = DateUtils.getLastWeekRange();
                break;
            case THIS_MONTH:
                range = DateUtils.getThisMonthRange();
                break;
            case LAST_MONTH:
                range = DateUtils.getLastMonthRange();
                break;
            default:
                range = DateUtils.getYesterdayRange();
                break;
        }
        log.info("range:{}", range);
        //统计在名单内成员巨量总消耗
        List<UserAdvVo> oceanUserAdv = performanceDataOverviewMapper.queryOceanUserAdv(corporateId);
        BigDecimal oceanAcctTotalCost = BigDecimal.ZERO;
        Map<String, BigDecimal> userOceanAcctTotalCostMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(oceanUserAdv)) {
            List<String> oceanTablesNames = getTableNamesByDateRange(range.get("startTime"), range.get("endTime"), OCEAN_TABLE_NAME);
            List<Long> advertiserIds = oceanUserAdv.stream().map(UserAdvVo::getAdvertiserId).collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(oceanTablesNames)&& !CollectionUtils.isEmpty(advertiserIds)) {
                oceanAcctTotalCost = performanceDataOverviewMapper.getOceanAcctTotalCost(oceanTablesNames, advertiserIds, range.get("startTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        , range.get("endTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), corporateId);
            }

            Map<String, List<UserAdvVo>> userAdvertiserIdMap = oceanUserAdv.stream().collect(Collectors.groupingBy(UserAdvVo::getUserId));

            List<AdvCostVo> advCostVoList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(oceanTablesNames)&& !CollectionUtils.isEmpty(advertiserIds)) {
                advCostVoList = performanceDataOverviewMapper.getOceanAcctTotalCostByAdv(oceanTablesNames, advertiserIds, range.get("startTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        , range.get("endTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), corporateId);
            }

            log.info("advCostVoList:{}", advCostVoList);

            for (PerformanceUser user : userList) {
                BigDecimal userOceanAcctTotalCost = BigDecimal.ZERO;
                if (!CollectionUtils.isEmpty(userAdvertiserIdMap) && userAdvertiserIdMap.containsKey(user.getUserId())) {
                    List<Long> userAdvertiserIdList = userAdvertiserIdMap.get(user.getUserId()).stream().map(UserAdvVo::getAdvertiserId).collect(Collectors.toList());
                    for (AdvCostVo advCostVo : advCostVoList) {
                        if (userAdvertiserIdList.contains(advCostVo.getAdvertiserId())) {
                            userOceanAcctTotalCost = userOceanAcctTotalCost.add(advCostVo.getCost());
                        }
                    }
                }
                userOceanAcctTotalCostMap.put(user.getUserId(), userOceanAcctTotalCost);
            }
        }
        List<UserAdvVo> xhsUserAdv = performanceDataOverviewMapper.queryXhsUserAdv(corporateId);
        BigDecimal xhsAcctTotalCost = BigDecimal.ZERO;
        Map<String, BigDecimal> userXhsAcctTotalCostMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(xhsUserAdv)) {
            List<String> xhsTablesNames = getTableNamesByDateRange(range.get("startTime"), range.get("endTime"), XHS_TABLE_NAME);
            List<String> advertiserIds = xhsUserAdv.stream().map(UserAdvVo::getSubAdvertiserId).collect(Collectors.toList());
            //统计在名单内成员腾讯总消耗
            if (!CollectionUtils.isEmpty(xhsTablesNames)&& !CollectionUtils.isEmpty(advertiserIds)){
                xhsAcctTotalCost = performanceDataOverviewMapper.getXhsAcctTotalCost(xhsTablesNames, advertiserIds, range.get("startTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        , range.get("endTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), corporateId);
            }
            Map<String, List<UserAdvVo>> userAdvertiserIdMap = xhsUserAdv.stream().collect(Collectors.groupingBy(UserAdvVo::getUserId));

            List<XhsAdvCostVo> advCostVoList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(xhsTablesNames)&& !CollectionUtils.isEmpty(advertiserIds)){
                advCostVoList = performanceDataOverviewMapper.getXhsAcctTotalCostByAdv(xhsTablesNames, advertiserIds, range.get("startTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        , range.get("endTime").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), corporateId);
            }
            for (PerformanceUser user : userList) {
                BigDecimal userXhsAcctTotalCost = BigDecimal.ZERO;
                if (!CollectionUtils.isEmpty(userAdvertiserIdMap) && userAdvertiserIdMap.containsKey(user.getUserId())) {
                    List<String> userAdvertiserIdList = userAdvertiserIdMap.get(user.getUserId()).stream().map(UserAdvVo::getSubAdvertiserId).collect(Collectors.toList());
                    for (XhsAdvCostVo advCostVo : advCostVoList) {
                        if (userAdvertiserIdList.contains(advCostVo.getAdvertiserId())) {
                            userXhsAcctTotalCost = userXhsAcctTotalCost.add(advCostVo.getCost());
                        }
                    }
                }
                userXhsAcctTotalCostMap.put(user.getUserId(), userXhsAcctTotalCost);
            }
        }
        Map<String, BigDecimal> userAcctTotalCostTotalMap = new HashMap<>();

        Map<String, BigDecimal> userTxAcctTotalCostMap = new HashMap<>();
        for (PerformanceUser user : userList) {
            BigDecimal userAcctTotalCostTotalSum = BigDecimal.ZERO;
            if (!CollectionUtils.isEmpty(userOceanAcctTotalCostMap) && userOceanAcctTotalCostMap.containsKey(user.getUserId())) {
                userAcctTotalCostTotalSum = userAcctTotalCostTotalSum.add(userOceanAcctTotalCostMap.get(user.getUserId()));
            } else {
                userOceanAcctTotalCostMap.put(user.getUserId(), BigDecimal.ZERO);
            }
            if (!CollectionUtils.isEmpty(userXhsAcctTotalCostMap) && userXhsAcctTotalCostMap.containsKey(user.getUserId())) {
                userAcctTotalCostTotalSum = userAcctTotalCostTotalSum.add(userXhsAcctTotalCostMap.get(user.getUserId()));
            } else {
                userXhsAcctTotalCostMap.put(user.getUserId(), BigDecimal.ZERO);
            }
            userTxAcctTotalCostMap.put(user.getUserId(), BigDecimal.ZERO);
            userAcctTotalCostTotalMap.put(user.getUserId(), userAcctTotalCostTotalSum);
        }
        //统计在名单内成员腾讯总消耗
        BigDecimal txAcctTotalCost = BigDecimal.ZERO;
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("oceanNewSubjectCount", oceanNewSubjectCount);
        result.put("xhsNewSubjectCount", xhsNewSubjectCount);
        result.put("txNewSubjectCount", txNewSubjectCount);
        result.put("totalNewSubjectCount", oceanNewSubjectCount + xhsNewSubjectCount + txNewSubjectCount);
        result.put("oceanNewAcctCount", oceanNewAcctCount);
        result.put("xhsNewAcctCount", xhsNewAcctCount);
        result.put("txNewAcctCount", txNewAcctCount);
        result.put("totalNewAcctCount", oceanNewAcctCount + xhsNewAcctCount + txNewAcctCount);
        result.put("oceanNewBusinessOppCount", oceanNewBusinessOppCount);
        result.put("xhsNewBusinessOppCount", xhsNewBusinessOppCount);
        result.put("txNewBusinessOppCount", txNewBusinessOppCount);
        result.put("totalNewBusinessOppCount", oceanNewBusinessOppCount + xhsNewBusinessOppCount + txNewBusinessOppCount);
        result.put("oceanFirstRechargeSubjectCount", oceanFirstRechargeSubjectCount);
        result.put("xhsFirstRechargeSubjectCount", xhsFirstRechargeSubjectCount);
        result.put("txFirstRechargeSubjectCount", txFirstRechargeSubjectCount);
        result.put("totalFirstRechargeSubjectCount", oceanFirstRechargeSubjectCount + xhsFirstRechargeSubjectCount + txFirstRechargeSubjectCount);
        result.put("oceanAcctTotalCost", oceanAcctTotalCost);
        result.put("xhsAcctTotalCost", xhsAcctTotalCost);
        result.put("txAcctTotalCost", txAcctTotalCost);
        result.put("totalAcctTotalCost", oceanAcctTotalCost.add(xhsAcctTotalCost).add(txAcctTotalCost));
        result.put("userNewSubjectTotalMap", userNewSubjectTotalMap);
        result.put("userOceanNewSubjectMap", userOceanNewSubjectMap);
        result.put("userXhsNewSubjectMap", userXhsNewSubjectMap);
        result.put("userTxNewSubjectMap", userTxNewSubjectMap);
        result.put("userNewAcctTotalMap", userNewAcctTotalMap);
        result.put("userOceanNewAcctMap", userOceanNewAcctMap);
        result.put("userXhsNewAcctMap", userXhsNewAcctMap);
        result.put("userTxNewAcctMap", userTxNewAcctMap);
        result.put("userNewBusinessOppTotalMap", userNewBusinessOppTotalMap);
        result.put("userOceanNewBusinessOppMap", userOceanNewBusinessOppMap);
        result.put("userXhsNewBusinessOppMap", userXhsNewBusinessOppMap);
        result.put("userTxNewBusinessOppMap", userTxNewBusinessOppMap);
        result.put("userFirstRechargeSubjectTotalMap", userFirstRechargeSubjectTotalMap);
        result.put("userOceanFirstRechargeSubjectMap", userOceanFirstRechargeSubjectMap);
        result.put("userXhsFirstRechargeSubjectMap", userXhsFirstRechargeSubjectMap);
        result.put("userTxFirstRechargeSubjectMap", userTxFirstRechargeSubjectMap);
        result.put("userAcctTotalCostTotalMap", userAcctTotalCostTotalMap);
        result.put("userOceanAcctTotalCostMap", userOceanAcctTotalCostMap);
        result.put("userXhsAcctTotalCostMap", userXhsAcctTotalCostMap);
        result.put("userTxAcctTotalCostMap", userTxAcctTotalCostMap);
        return result;
    }

    //判断巨量消耗报表是否存在
    public void checkTableExists(String tableName) {
        tableName = tableName.replace("`", "");
        // 检查表是否存在
        if (oceanConsumeReportMapper.checkTableExists(tableName) == 0) {
            String createTableSql = "CREATE TABLE `" + tableName + "` LIKE `" + OCEAN_TABLE_NAME + "`"; // 基于模板表创建
            oceanConsumeReportMapper.createTable(createTableSql);
        }
    }


    /**
     * 根据时间范围获取需要查询的表名列表
     */
    public List<String> getTableNamesByDateRange(LocalDateTime startTime, LocalDateTime endTime, String tablePrefix) {
        List<String> tableNames = new ArrayList<>();

        // 参数校验
        if (startTime == null || endTime == null || tablePrefix == null) {
            return tableNames;
        }

        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }


        // 设置基准月份（2025年5月）
        YearMonth baselineMonth = YearMonth.of(2025, 5);
        YearMonth startMonth = YearMonth.from(startTime);
        YearMonth endMonth = YearMonth.from(endTime);

        if(endMonth.isBefore(baselineMonth)){
            return tableNames;
        }
        // 如果开始时间在2025年5月之前，则从2025年5月开始
        YearMonth actualStartMonth = startMonth.isBefore(baselineMonth) ? baselineMonth : startMonth;

        // 如果调整后的开始时间晚于结束时间，返回空列表
        if (actualStartMonth.isAfter(endMonth)) {
            return tableNames;
        }

        // 遍历所有涉及的月份
        YearMonth currentMonth = actualStartMonth;
        while (!currentMonth.isAfter(endMonth)) {
            String tableName = tablePrefix + "_" + currentMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            tableNames.add(tableName);
            currentMonth = currentMonth.plusMonths(1);
        }

        return tableNames;
    }
}
