package com.semple.manager.report.service.xhs.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.xhs.XhsTransactionRecordReqVo;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.base.vo.resp.ocean.AdvertiserCostRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsConsumeReportSyncStatusRespVo;
import com.semple.manager.feign.base.OneStopAuthInfoFeignService;
import com.semple.manager.feign.out.XhsAccountFeignService;
import com.semple.manager.feign.out.XhsFeignService;
import com.semple.manager.out.vo.resp.XhsSubAccountPageRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountRespVo;
import com.semple.manager.report.bean.AgentInfo;
import com.semple.manager.report.bean.Corporate;
import com.semple.manager.report.bean.xhs.*;
import com.semple.manager.report.constants.ReportConstants;
import com.semple.manager.report.exception.ReportServiceException;
import com.semple.manager.report.mapper.AgentInfoMapper;
import com.semple.manager.report.mapper.CorporateMapper;
import com.semple.manager.report.mapper.xhs.*;
import com.semple.manager.report.service.xhs.XhsConsumeReportService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年09月03日 10:07
 * @description
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class XhsConsumeReportServiceImpl extends ServiceImpl<XhsConsumeReportMapper, XhsConsumeReport> implements XhsConsumeReportService {

    private final CorporateMapper corporateMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final OneStopAuthInfoFeignService oneStopAuthInfoFeignService;

    private final XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;

    private final XhsAccountFeignService xhsAccountFeignService;

    private final XhsRebateInfoMapper xhsRebateInfoMapper;

    @Qualifier("com.semple.manager.feign.out.XhsFeignService")
    private final XhsFeignService xhsFeignService;

    private final XhsDailyConsumptionSubjectMapper xhsDailyConsumptionSubjectMapper;

    private final XhsDailyConsumptionMapper xhsDailyConsumptionMapper;

    private final XhsAveragePointMapper xhsAveragePointMapper;

    private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

    private final RedisUtils redisUtils;

    private final TransactionTemplate transactionTemplate;

    private static final String TABLE_NAME = "xhs_consume_report";
    private static final int SUB_ACCOUNT_PAGE_SIZE = 500;
    private static final int TRANSACTION_RECORD_BATCH_SIZE = 100;
    private static final int TRANSACTION_RECORD_PAGE = 1;
    private static final int TRANSACTION_RECORD_PAGE_SIZE = 50;
    private static final int SYNC_LOCK_EXPIRE_SECONDS = 60 * 60 * 7;
    private static final String SYNC_TASK_EXISTS_MSG = "已存在更新中的任务，请稍后再试~";
    private static final String SYNC_STATUS_RUNNING = "RUNNING";
    private static final String SYNC_STATUS_SUCCESS = "SUCCESS";
    private static final String SYNC_STATUS_FAILED = "FAILED";
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Async
    @Override
    public void syncData(String dayStr) {
        String lockValue = this.buildLockValue();
        if (!redisUtils.lock(ReportConstants.XHS_CONSUME_REPORT_SYNC, lockValue, SYNC_LOCK_EXPIRE_SECONDS)) {
            return;
        }
        boolean success = false;
        try {
            this.markSyncStart();
            this.doSyncData(dayStr);
            success = true;
        } catch (Exception e) {
            log.error("同步小红书消耗报表数据异常，dayStr={}", dayStr, e);
        } finally {
            this.markSyncFinish(success);
            redisUtils.unlock(ReportConstants.XHS_CONSUME_REPORT_SYNC, lockValue);
        }
    }

    /**
     * 近期轮巡同步小红书消耗报表。
     *
     * @return 实际触发同步的日期列表
     */
    @Override
    public List<String> syncRecentData() {
        List<String> syncDayList = new ArrayList<>();
        for (String dayStr : this.buildRecentSyncDayList()) {
            // 每个日期先初始化对应的月动态表，再根据该日最大创建时间判断是否需要补拉。
            String tableName = this.initializeTable(dayStr);
            Date maxCreateTime = baseMapper.getMaxCreateTimeByDay(tableName, dayStr);
            if (!this.shouldSyncRecentDay(maxCreateTime)) {
                log.info("小红书近期轮巡同步跳过，dayStr={},tableName={},maxCreateTime={}", dayStr, tableName, maxCreateTime);
                continue;
            }
            syncDayList.add(dayStr);
        }
        this.startRecentSyncTask(syncDayList);
        return syncDayList;
    }

    /**
     * 异步执行近期轮巡同步，避免接口等待多日同步任务。
     *
     * @param syncDayList 需要轮巡同步的日期列表
     */
    private void startRecentSyncTask(List<String> syncDayList) {
        if (CollectionUtils.isEmpty(syncDayList)) {
            return;
        }
        String lockValue = this.buildLockValue();
        if (!redisUtils.lock(ReportConstants.XHS_CONSUME_REPORT_SYNC, lockValue, SYNC_LOCK_EXPIRE_SECONDS)) {
            throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), SYNC_TASK_EXISTS_MSG);
        }
        this.markSyncStart();
        List<String> asyncSyncDayList = new ArrayList<>(syncDayList);
        CompletableFuture.runAsync(() -> {
            boolean success = false;
            try {
                for (String dayStr : asyncSyncDayList) {
                    this.doSyncData(dayStr);
                }
                success = true;
            } catch (Exception e) {
                log.error("小红书近期轮巡同步异常，syncDayList={}", asyncSyncDayList, e);
            } finally {
                this.markSyncFinish(success);
                redisUtils.unlock(ReportConstants.XHS_CONSUME_REPORT_SYNC, lockValue);
            }
        });
    }

    @Override
    public void updateData(String startDate, String endDate) {
        LocalDate start = this.parseUpdateDate(startDate, "开始时间");
        LocalDate end = this.parseUpdateDate(endDate, "结束时间");
        this.validateUpdateDateRange(start, end);

        String lockValue = this.buildLockValue();
        if (!redisUtils.lock(ReportConstants.XHS_CONSUME_REPORT_SYNC, lockValue, SYNC_LOCK_EXPIRE_SECONDS)) {
            throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), SYNC_TASK_EXISTS_MSG);
        }
        this.markSyncStart();

        CompletableFuture.runAsync(() -> {
            boolean success = false;
            try {
                LocalDate current = start;
                while (!current.isAfter(end)) {
                    this.doSyncData(current.format(DAY_FORMATTER));
                    current = current.plusDays(1);
                }
                success = true;
            } catch (Exception e) {
                log.error("手动更新小红书消耗报表数据异常，startDate={}, endDate={}", startDate, endDate, e);
            } finally {
                this.markSyncFinish(success);
                redisUtils.unlock(ReportConstants.XHS_CONSUME_REPORT_SYNC, lockValue);
            }
        });
    }

    /**
     * 生成不包含昨天的前 7 天日期列表。
     *
     * @return 从近到远排列的日期列表
     */
    private List<String> buildRecentSyncDayList() {
        LocalDate today = LocalDate.now();
        List<String> dayList = new ArrayList<>();
        for (int day = 2; day <= 8; day++) {
            dayList.add(today.minusDays(day).format(DAY_FORMATTER));
        }
        return dayList;
    }

    /**
     * 判断近期轮巡日期是否需要同步。
     *
     * @param maxCreateTime 指定日期最大创建时间
     * @return true 表示需要同步
     */
    private boolean shouldSyncRecentDay(Date maxCreateTime) {
        if (maxCreateTime == null) {
            return true;
        }
        LocalDate createDate = maxCreateTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return ChronoUnit.DAYS.between(createDate, LocalDate.now()) <= 3;
    }

    @Override
    public XhsConsumeReportSyncStatusRespVo syncStatus() {
        XhsConsumeReportSyncStatusRespVo respVo = new XhsConsumeReportSyncStatusRespVo();
        boolean syncing = redisUtils.exists(ReportConstants.XHS_CONSUME_REPORT_SYNC);
        String syncStatus = redisUtils.get(ReportConstants.XHS_CONSUME_REPORT_SYNC_STATUS);
        respVo.setSyncing(syncing);
        respVo.setSyncTime(redisUtils.get(ReportConstants.XHS_CONSUME_REPORT_SYNC_TIME));
        respVo.setSyncStatus(syncing ? SYNC_STATUS_RUNNING : syncStatus);
        return respVo;
    }

    /**
     * 判断当前是否可以执行小红书消耗同步任务。
     *
     * @return true 表示没有任务处理中，false 表示已有任务处理中
     */
    @Override
    public Boolean checkSyncTaskAvailable() {
        return !Boolean.TRUE.equals(redisUtils.exists(ReportConstants.XHS_CONSUME_REPORT_SYNC));
    }

    private void markSyncStart() {
        // 页面展示的数据更新时间取任务开始时间；任务结束时只更新状态，不覆盖该时间。
        redisUtils.set(ReportConstants.XHS_CONSUME_REPORT_SYNC_TIME, DateUtils.localDateTimeToStr(LocalDateTime.now()));
        redisUtils.set(ReportConstants.XHS_CONSUME_REPORT_SYNC_STATUS, SYNC_STATUS_RUNNING);
    }

    private void markSyncFinish(boolean success) {
        // 前端轮询 syncStatus 时，通过状态变化判断是否停止自动回显轮询。
        redisUtils.set(ReportConstants.XHS_CONSUME_REPORT_SYNC_STATUS, success ? SYNC_STATUS_SUCCESS : SYNC_STATUS_FAILED);
    }

    private void doSyncData(String dayStr) {
        // 获取公司信息
        List<Corporate> corporateList = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1).orderByAsc(Corporate::getId));
        if (CollectionUtils.isEmpty(corporateList)) {
            return;
        }
        // 获取消耗报表数据
        if (StringUtils.isEmpty(dayStr)) {
            // 默认同步昨天数据，避免空日期任务重复回拉多天数据。
            dayStr = DateUtils.localDateToStr(LocalDate.now().minusDays(1));
            this.syncDayData(dayStr, corporateList);
        } else {
            this.syncDayData(dayStr, corporateList);
        }
    }

    /**
     * 具体执行消耗统计方法
     * @param dayStr
     * @param corporateList
     */
    private void syncDayData(String dayStr, List<Corporate> corporateList) {
        String tableName = this.initializeTable(dayStr);
        List<XhsConsumeReport> allConsumeReportList = new ArrayList<>();
        List<XhsSubAccountRespVo> allSubAccountList = new ArrayList<>();
        for (Corporate corporate : corporateList) {
            // 同步消耗报表数据
            this.syncConsumeReport(corporate, dayStr, tableName, allConsumeReportList, allSubAccountList);
        }
        this.reloadConsumeReportIfNecessary(dayStr, tableName, allConsumeReportList);
        this.bindBrandUserId(allSubAccountList);
        for (Corporate corporate : corporateList) {
            this.countCustomersData(corporate, dayStr, tableName);
        }
    }

    private String buildLockValue() {
        return DateUtils.localDateTimeToStr(LocalDateTime.now()) + "|" + UUID.randomUUID();
    }

    private LocalDate parseUpdateDate(String date, String fieldName) {
        try {
            return LocalDate.parse(date, DAY_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ReportServiceException(ExceptionEnum.PARAM_ERROR.getCode(), fieldName + "格式错误");
        }
    }

    private void validateUpdateDateRange(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new ReportServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开始时间不能大于结束时间");
        }
        this.validateNotTodayOrFuture(start, "开始时间");
        this.validateNotTodayOrFuture(end, "结束时间");
    }

    private void validateNotTodayOrFuture(LocalDate date, String fieldName) {
        LocalDate today = LocalDate.now();
        if (date.isEqual(today)) {
            throw new ReportServiceException(ExceptionEnum.PARAM_ERROR.getCode(), fieldName + "不能选择当天");
        }
        if (date.isAfter(today)) {
            throw new ReportServiceException(ExceptionEnum.PARAM_ERROR.getCode(), fieldName + "不能选择未来日期");
        }
    }

    // 统计消耗报表数据
    private void countCustomersData(Corporate corporate, String dayStr, String tableName) {
        // 计算每天的平均点位
        BigDecimal averagePoint = this.computeAveragePoint(corporate,dayStr,tableName);
        XhsAveragePoint xhsAveragePoint = new XhsAveragePoint();
        xhsAveragePoint.setDataDate(DateUtils.strToDate(dayStr));
        xhsAveragePoint.setAveragePoint(averagePoint);
        xhsAveragePoint.setCorporateId(corporate.getId());
        // 判断是否已存在，如果已存在则更新，如果不存在则插入
        XhsAveragePoint xhsAveragePointResp = xhsAveragePointMapper.selectOne(new LambdaQueryWrapper<>(XhsAveragePoint.class).eq(XhsAveragePoint::getDataDate, xhsAveragePoint.getDataDate()).eq(XhsAveragePoint::getCorporateId, xhsAveragePoint.getCorporateId()));
        if (xhsAveragePointResp ==  null) {
            xhsAveragePointMapper.insert(xhsAveragePoint);
        } else {
            xhsAveragePointResp.setAveragePoint(xhsAveragePoint.getAveragePoint());
            xhsAveragePointMapper.updateById(xhsAveragePointResp);
        }
        // 计算每天的累计消耗
        BigDecimal dailyConsume = baseMapper.sumDailyConsume(corporate.getId(),tableName, dayStr);
        XhsDailyConsumption xhsDailyConsumption = new XhsDailyConsumption();
        xhsDailyConsumption.setDataDate(DateUtils.strToDate(dayStr));
        xhsDailyConsumption.setFee(dailyConsume);
        xhsDailyConsumption.setCorporateId(corporate.getId());
        XhsDailyConsumption xhsDailyConsumptionResp = xhsDailyConsumptionMapper.selectOne(new LambdaQueryWrapper<>(XhsDailyConsumption.class).eq(XhsDailyConsumption::getDataDate, xhsDailyConsumption.getDataDate()).eq(XhsDailyConsumption::getCorporateId, xhsDailyConsumption.getCorporateId()));
        if (xhsDailyConsumptionResp == null){
            xhsDailyConsumptionMapper.insert(xhsDailyConsumption);
        } else {
            xhsDailyConsumptionResp.setFee(xhsDailyConsumption.getFee());
            xhsDailyConsumptionMapper.updateById(xhsDailyConsumptionResp);
        }
        // 计算每天消耗的主题数，以及日销大于3k的主体数,以及日销大于等于1w的主体数
        int countCustomersSub = baseMapper.countCustomersSub(corporate.getId(),tableName, dayStr);
        int countCustomer3kSub = baseMapper.countCustomer3kSub(corporate.getId(),tableName, dayStr);
        int countCustomer1wSub = baseMapper.countCustomer1WSub(corporate.getId(),tableName, dayStr);
        XhsDailyConsumptionSubject xhsDailyConsumptionSubject = new XhsDailyConsumptionSubject();
        xhsDailyConsumptionSubject.setDataDate(DateUtils.strToDate(dayStr));
        xhsDailyConsumptionSubject.setActiveSubjectNum(countCustomersSub);
        xhsDailyConsumptionSubject.setDailySales3kActiveSubjectNum(countCustomer3kSub);
        xhsDailyConsumptionSubject.setDailySales1wActiveSubjectNum(countCustomer1wSub);
        xhsDailyConsumptionSubject.setCorporateId(corporate.getId());
        XhsDailyConsumptionSubject xhsDailyConsumptionSubjectResp = xhsDailyConsumptionSubjectMapper.selectOne(new LambdaQueryWrapper<>(XhsDailyConsumptionSubject.class).eq(XhsDailyConsumptionSubject::getDataDate, xhsDailyConsumptionSubject.getDataDate()).eq(XhsDailyConsumptionSubject::getCorporateId, xhsDailyConsumptionSubject.getCorporateId()));
        if (xhsDailyConsumptionSubjectResp == null){
            xhsDailyConsumptionSubjectMapper.insert(xhsDailyConsumptionSubject);
        } else {
            xhsDailyConsumptionSubjectResp.setActiveSubjectNum(xhsDailyConsumptionSubject.getActiveSubjectNum());
            xhsDailyConsumptionSubjectResp.setDailySales3kActiveSubjectNum(xhsDailyConsumptionSubject.getDailySales3kActiveSubjectNum());
            xhsDailyConsumptionSubjectResp.setDailySales1wActiveSubjectNum(xhsDailyConsumptionSubject.getDailySales1wActiveSubjectNum());
            xhsDailyConsumptionSubjectMapper.updateById(xhsDailyConsumptionSubjectResp);
        }
    }
    /**
     * 同步单个公司单日小红书消耗报表。
     *
     * @param corporate 公司信息
     * @param dayStr 日期，格式 yyyy-MM-dd
     * @param tableName 小红书消耗动态表名
     * @param allConsumeReportList 本次任务待写入的消耗记录
     * @param allSubAccountList 本次任务拉取到的子账号列表
     */
    private void syncConsumeReport(Corporate corporate, String dayStr, String tableName, List<XhsConsumeReport> allConsumeReportList, List<XhsSubAccountRespVo> allSubAccountList) {
        List<AgentInfo> agentInfos = agentInfoMapper.selectList(new LambdaQueryWrapper<>(AgentInfo.class).eq(AgentInfo::getCorporateId, corporate.getId()).eq(AgentInfo::getDeleted, 1).eq(AgentInfo::getPlatformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID).eq(AgentInfo::getAgentType, 1).orderByAsc(AgentInfo::getId));
        if (CollectionUtils.isEmpty(agentInfos)) {
            return;
        }
        for (AgentInfo agentInfo : agentInfos) {
            // 获取代理商授权和账号分类，缺少基础配置时跳过当前代理商。
            Result<List<OneStopAuthInfoRespVo>> oneStopAuthInfoRespVos = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(agentInfo.getId(), GlobalConstant.AGENT_TYPE_XHS_SPOTLIGHT);
            if (!isSuccess(oneStopAuthInfoRespVos) || CollectionUtils.isEmpty(oneStopAuthInfoRespVos.getData())) {
                log.error("获取小红书代理商授权失败，agentId={}", agentInfo.getId());
                continue;
            }
            List<XhsAcctTypeInfo> xhsAcctTypeInfos = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<>(XhsAcctTypeInfo.class).eq(XhsAcctTypeInfo::getAgentId, agentInfo.getId()).eq(XhsAcctTypeInfo::getDeleted, 1));
            if (CollectionUtils.isEmpty(xhsAcctTypeInfos)) {
                continue;
            }
            String appId = oneStopAuthInfoRespVos.getData().get(0).getAppId();
            String acctId = xhsAcctTypeInfos.get(0).getAcctId();
            String token = this.getXhsToken(appId);
            if (StringUtils.isEmpty(token)) {
                log.error("获取小红书授权token失败，appId={}", appId);
                continue;
            }

            int page = 1;
            long totalPage = 1;
            while (page <= totalPage) {
                Result<XhsSubAccountPageRespVo> xhsSubAccountPageRespVoResult = xhsAccountFeignService.queryXhsSubAccount(token, acctId, page, SUB_ACCOUNT_PAGE_SIZE, null, null, null);
                if (!isSuccess(xhsSubAccountPageRespVoResult) || xhsSubAccountPageRespVoResult.getData() == null) {
                    log.error("获取小红书代理商下子账户列表失败，Token={},acctid={}", token, acctId);
                    break;
                }
                List<XhsSubAccountRespVo> xhsSubAccountRespVos = xhsSubAccountPageRespVoResult.getData().getList();
                if (CollectionUtils.isEmpty(xhsSubAccountRespVos)) {
                    break;
                }
                allSubAccountList.addAll(xhsSubAccountRespVos);
                this.appendConsumeReports(corporate.getId(), dayStr, appId, acctId, xhsSubAccountRespVos, allConsumeReportList);

                Long total = xhsSubAccountPageRespVoResult.getData().getTotal();
                totalPage = total == null || total <= 0 ? page : (total + SUB_ACCOUNT_PAGE_SIZE - 1) / SUB_ACCOUNT_PAGE_SIZE;
                page++;
            }
        }
    }

    /**
     * 批量拉取子账号当天消耗，并追加到本次待重建列表。
     *
     * @param corporateId 公司ID
     * @param dayStr 日期
     * @param appId 小红书应用ID
     * @param acctId 代理商主账号ID
     * @param xhsSubAccountRespVos 子账号列表
     * @param allConsumeReportList 本次待写入的消耗记录
     */
    private void appendConsumeReports(Long corporateId, String dayStr, String appId, String acctId, List<XhsSubAccountRespVo> xhsSubAccountRespVos, List<XhsConsumeReport> allConsumeReportList) {
        for (List<XhsSubAccountRespVo> subAccountBatch : this.partitionList(xhsSubAccountRespVos, TRANSACTION_RECORD_BATCH_SIZE)) {
            // 每个消耗批次重新获取 token，避免长时间同步过程中 token 过期。
            String token = this.getXhsToken(appId);
            if (StringUtils.isEmpty(token)) {
                log.error("获取小红书授权token失败，appId={},acctId={}", appId, acctId);
                break;
            }
            List<String> virtualSellerIds = subAccountBatch.stream()
                    .map(XhsSubAccountRespVo::getVirtualSellerId)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(virtualSellerIds)) {
                continue;
            }
            XhsTransactionRecordReqVo reqVo = new XhsTransactionRecordReqVo();
            reqVo.setToken(token);
            reqVo.setUserId(acctId);
            reqVo.setVirtualSellerIds(virtualSellerIds);
            reqVo.setStartTime(dayStr);
            reqVo.setEndTime(dayStr);
            reqVo.setPage(TRANSACTION_RECORD_PAGE);
            reqVo.setPageSize(TRANSACTION_RECORD_PAGE_SIZE);
            reqVo.setDateKey(1);
            reqVo.setWalletTypeList(Arrays.asList(0, 1));
            reqVo.setTradeTypeList(Collections.singletonList(3));
            Result<Map<String, BigDecimal>> transactionRecordResp = xhsAccountFeignService.queryTransactionRecord(reqVo);
            if (!isSuccess(transactionRecordResp) || transactionRecordResp.getData() == null) {
                log.error("获取小红书离线报表数据失败，Token={},virtualSellerIds={}", token, virtualSellerIds);
                continue;
            }
            for (XhsSubAccountRespVo xhsSubAccountRespVo : subAccountBatch) {
                BigDecimal fee = transactionRecordResp.getData().getOrDefault(xhsSubAccountRespVo.getVirtualSellerId(), BigDecimal.ZERO);
                if (fee.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                allConsumeReportList.add(this.buildConsumeReport(corporateId, dayStr, xhsSubAccountRespVo, fee));
            }
        }
    }

    /**
     * 优先从 Redis 获取小红书 token，缓存为空时才调用远程接口刷新。
     *
     * @param appId 小红书应用ID
     * @return 可用 token，获取失败返回 null
     */
    private String getXhsToken(String appId) {
        String key = String.format(RedisKeyConstant.XHS_AUTH_ACCESS_TOKEN_KEY, appId);
        if (redisUtils.exists(key)) {
            String token = redisUtils.get(key);
            if (StringUtils.isNotEmpty(token)) {
                return token;
            }
        }
        Result<String> tokenResp = xhsFeignService.getToken(appId);
        if (!isSuccess(tokenResp) || StringUtils.isEmpty(tokenResp.getData())) {
            return null;
        }
        return tokenResp.getData();
    }

    /**
     * 按固定大小拆分列表，用于控制单次查询交易流水的账号数量。
     *
     * @param list 原始列表
     * @param size 每批数量
     * @param <T> 元素类型
     * @return 分批后的列表
     */
    private <T> List<List<T>> partitionList(List<T> list, int size) {
        List<List<T>> result = new ArrayList<>();
        for (int start = 0; start < list.size(); start += size) {
            result.add(list.subList(start, Math.min(start + size, list.size())));
        }
        return result;
    }

    /**
     * 组装小红书消耗动态表记录，提前分配主键便于后续批量插入。
     *
     * @param corporateId 公司ID
     * @param dayStr 日期
     * @param xhsSubAccountRespVo 子账号信息
     * @param fee 当天消耗
     * @return 消耗报表记录
     */
    private XhsConsumeReport buildConsumeReport(Long corporateId, String dayStr, XhsSubAccountRespVo xhsSubAccountRespVo, BigDecimal fee) {
        XhsConsumeReport xhsConsumeReport = new XhsConsumeReport();
        xhsConsumeReport.setId(IdUtil.getSnowflakeNextId());
        xhsConsumeReport.setDateStr(dayStr);
        xhsConsumeReport.setCampaignAccountId(String.valueOf(xhsSubAccountRespVo.getAdvertiserId()));
        xhsConsumeReport.setSubAdvertiserName(xhsSubAccountRespVo.getVirtualSellerName());
        xhsConsumeReport.setSubAdvertiserId(xhsSubAccountRespVo.getVirtualSellerId());
        // 消耗表记录主账户ID，供后续报表维度使用。
        xhsConsumeReport.setBrandUserId(xhsSubAccountRespVo.getBrandUserId());
        xhsConsumeReport.setOpenSubject(xhsSubAccountRespVo.getCompanyName());
        xhsConsumeReport.setFee(fee);
        xhsConsumeReport.setCorporateId(corporateId);
        return xhsConsumeReport;
    }

    /**
     * 绑定广告账户的广告主ID，避免后续报表查询缺少主账号维度。
     *
     * @param xhsSubAccountRespVos 本次同步拿到的子账号列表
     */
    private void bindBrandUserId(List<XhsSubAccountRespVo> xhsSubAccountRespVos) {
        if (CollectionUtils.isEmpty(xhsSubAccountRespVos)) {
            return;
        }
        List<String> virtualSellerIds = xhsSubAccountRespVos.stream().map(XhsSubAccountRespVo::getVirtualSellerId).filter(StringUtils::isNotEmpty).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(virtualSellerIds)) {
            return;
        }
        // 小红书广告账户绑定广告主ID，只处理历史未补齐 brandUserId 的账号。
        List<XhsAdvertiserAcctInfo> advertiserAcctInfos = xhsAdvertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().in(XhsAdvertiserAcctInfo::getSubAdvertiserId, virtualSellerIds).isNull(XhsAdvertiserAcctInfo::getBrandUserId));
        if (CollectionUtil.isNotEmpty(advertiserAcctInfos)) {
            Map<String, String> brandUserIdMap = xhsSubAccountRespVos.stream()
                    .filter(x -> StringUtils.isNotEmpty(x.getVirtualSellerId()))
                    .collect(Collectors.toMap(XhsSubAccountRespVo::getVirtualSellerId, XhsSubAccountRespVo::getBrandUserId, (a, b) -> a));
            advertiserAcctInfos.forEach(x -> x.setBrandUserId(brandUserIdMap.get(x.getSubAdvertiserId())));
            xhsAdvertiserAcctInfoMapper.updateById(advertiserAcctInfos);
        }
    }

    /**
     * 本次拉取消耗大于库内当天消耗时，物理删除当天旧数据并批量重建。
     *
     * @param dayStr 日期
     * @param tableName 动态表名
     * @param xhsConsumeReportList 本次拉取并组装的消耗记录
     */
    private void reloadConsumeReportIfNecessary(String dayStr, String tableName, List<XhsConsumeReport> xhsConsumeReportList) {
        if (CollectionUtils.isEmpty(xhsConsumeReportList)) {
            log.info("小红书消耗报表同步跳过，本次未获取到有效消耗，dayStr:{},tableName:{}", dayStr, tableName);
            return;
        }
        BigDecimal receiveFee = this.sumFee(xhsConsumeReportList);
        Boolean reloaded = transactionTemplate.execute(status -> {
            BigDecimal storedFee = baseMapper.sumDailyConsumeByDay(tableName, dayStr);
            log.info("小红书消耗报表同步金额对比，dayStr:{},tableName:{},receiveFee:{},storedFee:{},receiveCount:{}", dayStr, tableName, receiveFee, storedFee, xhsConsumeReportList.size());
            if (!this.shouldReloadConsumeReport(receiveFee, storedFee)) {
                log.info("小红书消耗报表同步跳过，本次消耗未大于库内金额，dayStr:{},tableName:{},receiveFee:{},storedFee:{}", dayStr, tableName, receiveFee, storedFee);
                return false;
            }
            int deleteCount = baseMapper.deleteByDay(tableName, dayStr);
            log.info("小红书消耗报表同步开始重建当天数据，dayStr:{},tableName:{},deleteCount:{}", dayStr, tableName, deleteCount);
            baseMapper.batchInsert(xhsConsumeReportList, tableName);
            log.info("小红书消耗报表同步完成重建当天数据，dayStr:{},tableName:{},insertCount:{}", dayStr, tableName, xhsConsumeReportList.size());
            return true;
        });
        if (!Boolean.TRUE.equals(reloaded)) {
            return;
        }
    }

    /**
     * 计算本次拉取到的小红书消耗总金额。
     *
     * @param xhsConsumeReportList 消耗记录列表
     * @return 总消耗
     */
    private BigDecimal sumFee(List<XhsConsumeReport> xhsConsumeReportList) {
        return xhsConsumeReportList.stream()
                .map(XhsConsumeReport::getFee)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 判断是否需要重建当天消耗数据。
     *
     * @param receiveFee 本次拉取总消耗
     * @param storedFee 库内当天总消耗
     * @return true 表示需要删除并重建
     */
    private boolean shouldReloadConsumeReport(BigDecimal receiveFee, BigDecimal storedFee) {
        BigDecimal storedAmount = storedFee == null ? BigDecimal.ZERO : storedFee;
        return receiveFee != null && receiveFee.compareTo(storedAmount) > 0;
    }

    /**
     * 判断 Feign 调用是否成功。
     *
     * @param result Feign 返回结果
     * @return true 表示成功
     */
    private boolean isSuccess(Result<?> result) {
        return result != null && "000000".equals(result.getCode());
    }

    private BigDecimal computeAveragePoint(Corporate corporate,String dayStr, String tableName) {
        // 获取指定日期的全部消耗报表
        List<XhsConsumeReport> xhsConsumeReports = baseMapper.getConsumeReport(corporate.getId(), tableName, dayStr);
        if (CollectionUtils.isEmpty(xhsConsumeReports)) {
            return BigDecimal.ZERO;
        }
        Date startTime = DateUtils.strToDateTime(dayStr + " 00:00:00", DateUtils.DATETIME_FORMAT);
        Date endTime = DateUtils.strToDateTime(dayStr + " 23:59:59", DateUtils.DATETIME_FORMAT);
        BigDecimal totalFee = new BigDecimal(0);
        BigDecimal totalActualPayment = new BigDecimal(0);
        for (XhsConsumeReport xhsConsumeReport : xhsConsumeReports) {
            totalFee = totalFee.add(xhsConsumeReport.getFee());
            // 获取账户当天的返点信息
            List<XhsRebateInfo> xhsRebateInfos = xhsRebateInfoMapper.getRebateInfo(corporate.getId(),xhsConsumeReport.getSubAdvertiserId(), startTime, endTime);
            if (CollectionUtils.isEmpty(xhsRebateInfos)) {
                totalActualPayment = totalActualPayment.add(xhsConsumeReport.getFee());
            } else {
                Optional<XhsRebateInfo> maxPublicPolicyObj = xhsRebateInfos.stream().max(Comparator.comparing(XhsRebateInfo::getPublicPolicy));
                Optional<XhsRebateInfo> maxPrivatePolicyObj = xhsRebateInfos.stream().max(Comparator.comparing(XhsRebateInfo::getPrivatePolicy));
                BigDecimal maxPolicy = maxPublicPolicyObj.get().getPublicPolicy().compareTo(maxPrivatePolicyObj.get().getPrivatePolicy()) > 0 ? maxPublicPolicyObj.get().getPublicPolicy() : maxPrivatePolicyObj.get().getPrivatePolicy();
                Optional<XhsRebateInfo> maxPublicAfterObj = xhsRebateInfos.stream().max(Comparator.comparing(XhsRebateInfo::getPublicAfter));
                Optional<XhsRebateInfo> maxPrivateAfterObj = xhsRebateInfos.stream().max(Comparator.comparing(XhsRebateInfo::getPrivateAfter));
                BigDecimal maxAfter = maxPublicAfterObj.get().getPublicAfter().compareTo(maxPrivateAfterObj.get().getPrivateAfter())>0?maxPublicAfterObj.get().getPublicAfter():maxPrivateAfterObj.get().getPrivateAfter();
                BigDecimal rebate = maxAfter.add(maxPolicy);
                BigDecimal actualPayment = this.getPostReturnAmount(maxPublicPolicyObj.get().getRebateType(), rebate,  xhsConsumeReport.getFee());
                BigDecimal actualPayment1 = this.getPostReturnAmount(maxPrivatePolicyObj.get().getRebateType(), rebate,  xhsConsumeReport.getFee());
                actualPayment = actualPayment.compareTo(actualPayment1)>0?actualPayment:actualPayment1;
                actualPayment1 = this.getPostReturnAmount(maxPublicAfterObj.get().getRebateType(), rebate,  xhsConsumeReport.getFee());
                actualPayment = actualPayment.compareTo(actualPayment1)>0?actualPayment:actualPayment1;
                actualPayment1 = this.getPostReturnAmount(maxPrivateAfterObj.get().getRebateType(), rebate,  xhsConsumeReport.getFee());
                actualPayment = actualPayment.compareTo(actualPayment1)>0?actualPayment:actualPayment1;
                totalActualPayment = totalActualPayment.add(actualPayment);
            }
        }
        return totalFee.divide(totalActualPayment, 6, RoundingMode.HALF_EVEN).subtract(BigDecimal.ONE).multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_EVEN);
    }

    public BigDecimal getPostReturnAmount(Integer pointType, BigDecimal returnPoint, BigDecimal amount) {
        BigDecimal pointAmount = null;
        if (pointType.equals(1)) {
            //现金点 充值账户币*(1-返点/100)
            pointAmount = amount.multiply(BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100)))).setScale(2, RoundingMode.HALF_EVEN);
        } else if (pointType.equals(2)) {
            //货点 充值账户币/(1+货点/100)
            pointAmount = amount.divide(BigDecimal.ONE.add(returnPoint.divide(new BigDecimal(100))), 2, RoundingMode.HALF_EVEN);
        } else if (pointType.equals(3)) {
            //现金金额 = 充值账户币/(1-返点/100)
            pointAmount = amount.divide(BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100))), 2, RoundingMode.HALF_EVEN);
        } else if (pointType.equals(4)) {
            //现金金额 = 充值账户币(1+返点/100)
            pointAmount = amount.add(amount.multiply(returnPoint).divide(new BigDecimal(100), 2, RoundingMode.HALF_EVEN));
        } else {
            log.error("获取账户信息时，返点类型异常，无法获取到返点类型！");
        }
        return pointAmount;
    }
    /**
     * 动态建表
     *
     * @param dayStr
     */
    public String initializeTable(String dayStr) {
        //获取动态表名
        String tableName = getTableNames(dayStr, dayStr).get(0);
        //校验表是否存在，不存在就新建
        this.checkTableExists(tableName);
        return tableName;
    }


    /**
     * 根据日期范围，获取要查询的表名
     *
     * @param startDay
     * @param endDay
     * @return
     */
    public List<String> getTableNames(String startDay, String endDay) {
        return this.getMonthList(startDay, endDay).stream().map(x -> "`" + TABLE_NAME + "_" + x + "`").collect(Collectors.toList());
    }


    /**
     * 获取月份列表（查询不同数据库）
     *
     * @param startDay yyyy-mm-dd
     * @param endDay
     * @return
     */
    public List<String> getMonthList(String startDay, String endDay) {
        List<String> monthList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM");

        LocalDate startDate = LocalDate.parse(startDay, formatter);
        LocalDate endDate = LocalDate.parse(endDay, formatter);

        LocalDate current = startDate.withDayOfMonth(1); // 统一从每月第一天开始
        LocalDate endMonth = endDate.withDayOfMonth(1);

        while (!current.isAfter(endMonth)) {
            monthList.add(current.format(outputFormat));
            current = current.plusMonths(1);
        }
        return monthList;
    }


    /**
     * 校验表是否存在，不存在就新建
     *
     * @param tableName
     */
    public void checkTableExists(String tableName) {
        tableName = tableName.replace("`", "");
        // 检查表是否存在
        if (baseMapper.checkTableExists(tableName) == 0) {
            log.info("表不存在，开始创建表：{}", tableName);
            String createTableSql = "CREATE TABLE `" + tableName + "` LIKE `" + TABLE_NAME + "`"; // 基于模板表创建
            baseMapper.createTable(createTableSql);
        }
    }

    @Override
    public void checkSyncTask() {
        String s = redisUtils.get(ReportConstants.XHS_CONSUME_REPORT_SYNC);
        if (StringUtils.isEmpty(s)){
            return;
        }
        LocalDateTime execTime = this.parseLockTime(s);
        if (execTime != null && LocalDateTime.now().isBefore(execTime.plusMinutes(30))){
            return;
        }
        redisUtils.delete(ReportConstants.XHS_CONSUME_REPORT_SYNC);
        this.syncData("");
    }

    private LocalDateTime parseLockTime(String lockValue) {
        String lockTime = lockValue;
        int separatorIndex = lockValue.indexOf("|");
        if (separatorIndex > 0) {
            lockTime = lockValue.substring(0, separatorIndex);
        }
        try {
            return DateUtils.strToLocalDateTime(lockTime, DateUtils.DATETIME_FORMAT);
        } catch (Exception e) {
            log.warn("解析小红书消耗同步锁时间失败，lockValue={}", lockValue);
            return null;
        }
    }

    @Override
    public Map<String, BigDecimal> queryAdvertiserCostAmount(List<String> advertiserIds, Long corporateId, String start, String end) {
        List<String> tableNames = this.getTableNames(start, end);

        //有效表
        List<String> effectiveTable = new ArrayList<>();

        //校验表是否存在
        for (String tableName : tableNames) {
            if (baseMapper.checkTableExists(tableName.replace("`", "")) > 0) {
                effectiveTable.add(tableName);
            }
        }
        if (CollectionUtil.isEmpty(effectiveTable)) {
            return Collections.EMPTY_MAP;
        }
        return baseMapper.queryAdvertiserCostAmount(tableNames, advertiserIds, corporateId, start, end)
                .stream()
                .collect(Collectors.groupingBy(
                        AdvertiserCostRespVo::getAdvertiserId,
                        Collectors.reducing(BigDecimal.ZERO, AdvertiserCostRespVo::getAmount, BigDecimal::add)
                ));
    }
}
