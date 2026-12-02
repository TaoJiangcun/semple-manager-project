/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.CustFollowUpOperationTypeEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.vo.req.OceanConsumeReportReqVo;
import com.semple.manager.base.vo.req.OceanConsumeReqVo;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportUpdateReqVo;
import com.semple.manager.base.vo.resp.AdvertiserAcctTypeRespVO;
import com.semple.manager.base.vo.resp.OceanConsumeReportStatisticsRespVo;
import com.semple.manager.base.vo.resp.QueryIndustryTotalInfoRespVo;
import com.semple.manager.feign.out.OceanConsumeReportFeignService;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 *  服务实现类
 *
 * @author zengzhewen
 * @since 2025-06-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OceanConsumeReportServiceImpl implements OceanConsumeReportService {


    private final OceanConsumeReportMapper oceanConsumeReportMapper;

    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    private final OneStopAuthInfoService oneStopAuthInfoService;

    private final OceanConsumeReportFeignService oceanConsumeReportFeignService;

    private final OceanConsumeHistoryService oceanConsumeHistoryService;

    private final RebateInfoMapper rebateInfoMapper;

    private final IndustryClassRuleInfoMapper industryClassRuleInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final SysDeptMapper sysDeptMapper;

    private final AgentInfoService agentInfoService;

    private final WalletOceanAdvertiserRelationMapper walletOceanAdvertiserRelationMapper;

    private final WalletAcctInfoMapper walletAcctInfoMapper;

    private final OceanAdvertiserInfoMapper oceanAdvertiserInfoMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final AcctTypeInfoMapper acctTypeInfoMapper;

    private final SystemTagInfoMapper systemTagInfoMapper;

    @Lazy
    @Autowired
    private CustFollowUpRecordService custFollowUpRecordService;

    private final OceanConsumeHistoryMapper oceanConsumeHistoryMapper;

    private final TransactionTemplate transactionTemplate;

    private final RedisUtils redisUtils;

    /**
     * 表名
     */
    private static final String TABLE_NAME = "ocean_consume_report";

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final int SYNC_LOCK_EXPIRE_SECONDS = 60 * 60 * 7;

    private static final String SYNC_TASK_EXISTS_MSG = "已存在更新中的任务，请稍后再试~";

    private static final String DATE_SELECT_ERROR_MSG = "日期选择错误";

    private static final String CONSUME_DATA_NOT_READY_MSG = "未到获取消耗数据时间";

    private static final LocalTime CONSUME_DATA_READY_TIME = LocalTime.of(10, 0);


    @Override
    public void syncData(String dayStr) {
        String lockValue = this.buildLockValue(dayStr);
        if (!redisUtils.lock(RedisKeyConstant.OCEAN_CONSUME_REPORT_SYNC_LOCK_KEY, lockValue, SYNC_LOCK_EXPIRE_SECONDS)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), SYNC_TASK_EXISTS_MSG);
        }
        try {
            this.doSyncData(dayStr);
        } finally {
            redisUtils.unlock(RedisKeyConstant.OCEAN_CONSUME_REPORT_SYNC_LOCK_KEY, lockValue);
        }
    }

    /**
     * 执行单日巨量消耗数据同步。
     *
     * @param dayStr 日期，格式为 yyyy-MM-dd
     */
    private void doSyncData(String dayStr) {

        List<AdvertiserAcctTypeRespVO> advertiserAcctTypeRespVOList = advertiserAcctInfoMapper.queryAcctTypeInfoByAgentId();
        if (CollectionUtil.isEmpty(advertiserAcctTypeRespVOList)) {
            log.info("巨量消耗报表同步跳过，未查询到广告账户类型信息，dayStr:{}", dayStr);
            return;
        }

//        Map<Long, Map<String, String>> tokenMap = new HashMap<Long, Map<String, String>>() {{
//            put(1L, new HashMap<String, String>() {{
//                put("qc", "961b96815efccb37805133b316c766754b2656e1");
//                put("ad", "7f14ce48b84fecdecce898d18bb839e1d7aaef69");
//            }});
//            put(2L, new HashMap<String, String>() {{
//                put("qc", "0ab6ceb91dab4679781d3c5d1e298d3d736ee469");
//                put("ad", "db7922d7523639bb7947a3ad7d5a42dae34adf34");
//            }});
//            put(3L, new HashMap<String, String>() {{
//                put("qc", "5274fc6ebda2b12d23ecb06661c09779c3c65100");
//                put("ad", "7f330b727d246f76f46d2e21c1d5e9b6ba662e78");
//            }});
//        }};

        Map<Long, Long> agentMap = agentInfoService.list().stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getCorporateId));

        List<JSONObject> receiveDataList = new ArrayList<>();
        List<JSONObject> jsonObjects = null;
        Result<String> listResult = null;
        for (AdvertiserAcctTypeRespVO respVO : advertiserAcctTypeRespVOList) {

            //获取千川/AD Token
            String oceanAccessToken = oneStopAuthInfoService.getOceanAccessToken(respVO.getAgentId(), respVO.getAcctTypeClassName());
//            String str = ObjectUtil.equals(respVO.getAcctTypeClassId(), 5L) ? "qc" : "ad";
//            String oceanAccessToken = tokenMap.get(respVO.getAgentId()).get(str);

            OceanConsumeReqVo oceanConsumeReqVo = new OceanConsumeReqVo();
            oceanConsumeReqVo.setAcctId(respVO.getAcctId());
            oceanConsumeReqVo.setQueryDay(dayStr);
            oceanConsumeReqVo.setAccessToken(oceanAccessToken);
            listResult = oceanConsumeReportFeignService.queryByAcctIdAndAcctId(oceanConsumeReqVo);

            if (!listResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取巨量消耗报表接口异常,dayStr:{},agentId:{},acctId:{},code:{},msg:{}", dayStr, respVO.getAgentId(), respVO.getAcctId(), listResult.getCode(), listResult.getMsg());
                continue;
            }

            if (listResult.getData() == null) {
                log.info("巨量消耗报表接口返回空数据，dayStr:{},agentId:{},acctId:{}", dayStr, respVO.getAgentId(), respVO.getAcctId());
                continue;
            }

            jsonObjects = JSONUtil.parseArray(listResult.getData()).toList(JSONObject.class);
            jsonObjects.forEach(x -> {
                x.set("corporateId", agentMap.get(respVO.getAgentId()));
                x.set("agentId", respVO.getAgentId());
                x.set("acctId", respVO.getAcctId());
            });
            receiveDataList.addAll(jsonObjects);
        }

        List<OceanConsumeReport> oceanConsumeReportList = this.buildOceanConsumeReport(receiveDataList);
        if (CollectionUtil.isEmpty(oceanConsumeReportList)) {
            log.info("巨量消耗报表同步跳过，本次未构建到有效数据，dayStr:{}", dayStr);
            return;
        }

        //写入广告账户系统标签
        List<Long> advertiserIds = oceanConsumeReportList.stream().map(OceanConsumeReport::getAdvertiserId).distinct().collect(Collectors.toList());
        Map<String, Long> systemTagMap = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().select(AdvertiserAcctInfo::getAdvertiserId, AdvertiserAcctInfo::getSystemTagId, AdvertiserAcctInfo::getAgentId).in(AdvertiserAcctInfo::getAdvertiserId, advertiserIds)).stream().collect(Collectors.toMap(x -> x.getAgentId() + "_" + x.getAdvertiserId(), AdvertiserAcctInfo::getSystemTagId));

        oceanConsumeReportList.forEach(x -> x.setSystemTagId(systemTagMap.get(x.getAgentId() + "_" + x.getAdvertiserId())));

        //获取动态表名,建表
        String tableName = this.initializeTable(dayStr);

        //拉取的消耗报表数据总金额
        BigDecimal receiveNoGrantCost = sumNoGrantCost(oceanConsumeReportList);
        Boolean reloaded = transactionTemplate.execute(status -> {
            //数据库已存在的当天消耗总金额
            BigDecimal storedNoGrantCost = oceanConsumeReportMapper.sumNoGrantCostByDay(tableName, dayStr);
            log.info("巨量消耗报表同步金额对比，dayStr:{},tableName:{},receiveNoGrantCost:{},storedNoGrantCost:{},receiveCount:{}", dayStr, tableName, receiveNoGrantCost, storedNoGrantCost, oceanConsumeReportList.size());
            if (!shouldReloadConsumeReport(receiveNoGrantCost, storedNoGrantCost)) {
                log.info("巨量消耗报表同步跳过，本次非赠款消耗未大于库内金额，dayStr:{},tableName:{},receiveNoGrantCost:{},storedNoGrantCost:{}", dayStr, tableName, receiveNoGrantCost, storedNoGrantCost);
                return false;
            }

            int reportDeleteCount = oceanConsumeReportMapper.deleteByDay(tableName, dayStr);
            int historyDeleteCount = oceanConsumeHistoryMapper.deleteByDay(dayStr);
            log.info("巨量消耗报表同步开始重建当天数据，dayStr:{},tableName:{},reportDeleteCount:{},historyDeleteCount:{}", dayStr, tableName, reportDeleteCount, historyDeleteCount);

            //写入数据
            oceanConsumeReportMapper.batchInsert(oceanConsumeReportList, tableName);
            Boolean historySyncResult = oceanConsumeHistoryService.syncYesterdayData(tableName, dayStr);
            log.info("巨量消耗报表同步完成重建当天数据，dayStr:{},tableName:{},insertCount:{},historySyncResult:{}", dayStr, tableName, oceanConsumeReportList.size(), historySyncResult);
            return true;
        });
        // 记录任务最新执行时间，便于前端查询同步任务最后一次完成到金额比较阶段的时间。
        String lastSyncTime = formatLastSyncTime(LocalDateTime.now());
        redisUtils.set(RedisKeyConstant.OCEAN_CONSUME_REPORT_LAST_SYNC_TIME_KEY, lastSyncTime);
        log.info("巨量消耗报表同步最新执行时间已写入 Redis，dayStr:{},lastSyncTime:{}", dayStr, lastSyncTime);
        if (!Boolean.TRUE.equals(reloaded)) {
            return;
        }

        //校验客户绑定商机是否首次消耗，同步状态
        DateTime date = DateUtil.parse(dayStr + " 23:59:59", DateUtils.DATETIME_FORMAT);
        CompletableFuture.runAsync(() -> {
            List<OceanConsumeReportStatisticsRespVo> respVoList = this.buildReturn(oceanConsumeReportList);
            respVoList.stream().map(OceanConsumeReportStatisticsRespVo::getCustId).filter(x -> StringUtils.isNotBlank(x)).forEach(custId -> {
                CompletableFuture.runAsync(() -> custFollowUpRecordService.syncFirstState(custId, CustFollowUpOperationTypeEnum.COST.getType(), date));
            });
        });
    }

    /**
     * 轮巡同步近期巨量消耗报表数据。
     * <p>
     * 日期范围固定为不包含昨天的前 7 天；当天动态表无数据时也会触发同步，用于补拉缺失数据。
     *
     * @return 实际触发同步的日期列表，日期格式为 yyyy-MM-dd
     */
    @Override
    public List<String> syncRecentData() {
        LocalDate currentDate = LocalDate.now();
        List<String> syncedDayStrList = new ArrayList<>();
        for (String dayStr : buildRecentSyncDayStrList(currentDate)) {
            // 每个日期先初始化对应月份动态表，保证后续查询和同步都落在正确分表。
            String tableName = this.initializeTable(dayStr);
            Date createTime = oceanConsumeReportMapper.queryAnyCreateTimeByDay(tableName, dayStr);
            // createTime 为空表示当天库内无记录，需要补拉；超过 3 天的旧记录跳过，避免重复轮巡历史数据。
            if (!shouldSyncRecentData(currentDate, createTime)) {
                continue;
            }
            syncedDayStrList.add(dayStr);
        }
        this.startRecentSyncTask(syncedDayStrList);
        return syncedDayStrList;
    }

    /**
     * 异步执行近期轮巡同步，避免接口等待多日同步任务。
     *
     * @param syncDayStrList 需要轮巡同步的日期列表
     */
    private void startRecentSyncTask(List<String> syncDayStrList) {
        if (CollectionUtil.isEmpty(syncDayStrList)) {
            return;
        }
        List<String> asyncSyncDayStrList = new ArrayList<>(syncDayStrList);
        CompletableFuture.runAsync(() -> {
            try {
                for (String dayStr : asyncSyncDayStrList) {
                    this.syncData(dayStr);
                }
            } catch (Exception e) {
                log.error("巨量消耗报表近期轮巡同步异常，syncDayStrList:{}", asyncSyncDayStrList, e);
            }
        });
    }

    /**
     * 同步前端指定日期列表的巨量消耗报表数据。
     *
     * @param reqVo 指定日期同步入参，包含开始日期和结束日期
     * @return 实际触发同步的日期列表
     */
    @Override
    public List<String> syncSelectedData(XhsConsumeReportUpdateReqVo reqVo) {
        List<String> dayStrList = buildSelectedSyncDayStrList(reqVo);
        validateSelectedSyncDayStrList(dayStrList, LocalDate.now(), LocalTime.now());

        if (CollectionUtil.isEmpty(dayStrList)) {
            return Collections.emptyList();
        }

        List<String> syncedDayStrList = new ArrayList<>();
        for (String dayStr : dayStrList) {
            String checkedDayStr = dayStr.trim();
            syncedDayStrList.add(checkedDayStr);
        }
        this.startSelectedSyncTask(syncedDayStrList);
        return syncedDayStrList;
    }

    /**
     * 异步执行前端指定日期同步，避免页面请求等待长时间同步任务。
     *
     * @param syncDayStrList 需要同步的日期列表
     */
    private void startSelectedSyncTask(List<String> syncDayStrList) {
        if (CollectionUtil.isEmpty(syncDayStrList)) {
            return;
        }
        List<String> asyncSyncDayStrList = new ArrayList<>(syncDayStrList);
        CompletableFuture.runAsync(() -> {
            try {
                for (String dayStr : asyncSyncDayStrList) {
                    this.syncData(dayStr);
                }
            } catch (Exception e) {
                log.error("巨量消耗报表指定日期同步异常，syncDayStrList:{}", asyncSyncDayStrList, e);
            }
        });
    }

    /**
     * 查询巨量消耗同步任务最新执行时间。
     *
     * @return 最新执行时间，格式为 yyyy-MM-dd HH:mm:ss
     */
    @Override
    public String getLastSyncTime() {
        return redisUtils.get(RedisKeyConstant.OCEAN_CONSUME_REPORT_LAST_SYNC_TIME_KEY);
    }

    /**
     * 判断当前是否可以执行巨量消耗同步任务。
     *
     * @return true 表示没有任务处理中，false 表示已有任务处理中
     */
    @Override
    public Boolean checkSyncTaskAvailable() {
        return !Boolean.TRUE.equals(redisUtils.exists(RedisKeyConstant.OCEAN_CONSUME_REPORT_SYNC_LOCK_KEY));
    }

    /**
     * 构建不包含昨天的前 7 天日期列表。
     *
     * @param currentDate 当前日期
     * @return 日期字符串列表，格式为 yyyy-MM-dd
     */
    static List<String> buildRecentSyncDayStrList(LocalDate currentDate) {
        return Stream.iterate(2, dayOffset -> dayOffset + 1)
                .limit(7)
                .map(dayOffset -> currentDate.minusDays(dayOffset).format(DAY_FORMATTER))
                .collect(Collectors.toList());
    }

    /**
     * 根据前端传入的开始日期和结束日期构建指定同步日期列表。
     *
     * @param reqVo 指定日期同步入参
     * @return 日期字符串列表，格式为 yyyy-MM-dd，包含开始日期和结束日期
     */
    static List<String> buildSelectedSyncDayStrList(XhsConsumeReportUpdateReqVo reqVo) {
        if (reqVo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), DATE_SELECT_ERROR_MSG);
        }
        LocalDate startDate = parseSelectedSyncDay(reqVo.getStartDate());
        LocalDate endDate = parseSelectedSyncDay(reqVo.getEndDate());
        if (startDate.isAfter(endDate)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), DATE_SELECT_ERROR_MSG);
        }
        List<String> dayStrList = new ArrayList<>();
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            dayStrList.add(currentDate.format(DAY_FORMATTER));
            currentDate = currentDate.plusDays(1);
        }
        return dayStrList;
    }

    /**
     * 判断指定日期是否需要参与近期轮巡同步。
     *
     * @param currentDate 当前日期
     * @param createTime  动态表中当天任意一条记录的创建时间；为空表示当天无记录
     * @return true 表示需要调用 syncData(dayStr)，false 表示跳过
     */
    static boolean shouldSyncRecentData(LocalDate currentDate, Date createTime) {
        if (createTime == null) {
            return true;
        }
        LocalDate createDate = createTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return ChronoUnit.DAYS.between(createDate, currentDate) <= 3;
    }

    /**
     * 判断本次拉取的非赠款消耗金额是否大于库内金额。
     *
     * @param receiveNoGrantCost 本次拉取的非赠款消耗总金额
     * @param storedNoGrantCost 库内已存在的非赠款消耗总金额
     * @return true 表示需要重建当天数据，false 表示跳过写入
     */
    static boolean shouldReloadConsumeReport(BigDecimal receiveNoGrantCost, BigDecimal storedNoGrantCost) {
        BigDecimal receiveTotal = Optional.ofNullable(receiveNoGrantCost).orElse(BigDecimal.ZERO);
        BigDecimal storedTotal = Optional.ofNullable(storedNoGrantCost).orElse(BigDecimal.ZERO);
        return receiveTotal.compareTo(storedTotal) > 0;
    }

    /**
     * 校验前端指定同步日期列表是否允许同步。
     *
     * @param dayStrList 指定日期列表，日期格式为 yyyy-MM-dd
     * @param currentDate 当前日期
     * @param currentTime 当前时间
     */
    static void validateSelectedSyncDayStrList(List<String> dayStrList, LocalDate currentDate, LocalTime currentTime) {
        if (CollectionUtil.isEmpty(dayStrList)) {
            return;
        }
        LocalDate maxSelectableDate = currentDate.minusDays(1);
        for (String dayStr : dayStrList) {
            LocalDate selectedDate = parseSelectedSyncDay(dayStr);
            if (selectedDate.isAfter(maxSelectableDate)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), DATE_SELECT_ERROR_MSG);
            }
            if (selectedDate.isEqual(maxSelectableDate) && currentTime.isBefore(CONSUME_DATA_READY_TIME)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), CONSUME_DATA_NOT_READY_MSG);
            }
        }
    }

    /**
     * 获取巨量消耗同步任务 Redis 锁 key。
     *
     * @return Redis 锁 key
     */
    static String getSyncLockKey() {
        return RedisKeyConstant.OCEAN_CONSUME_REPORT_SYNC_LOCK_KEY;
    }

    /**
     * 获取巨量消耗同步任务最新执行时间 Redis key。
     *
     * @return Redis key
     */
    static String getLastSyncTimeKey() {
        return RedisKeyConstant.OCEAN_CONSUME_REPORT_LAST_SYNC_TIME_KEY;
    }

    /**
     * 格式化巨量消耗同步任务最新执行时间。
     *
     * @param lastSyncTime 最新执行时间
     * @return 时间字符串，格式为 yyyy-MM-dd HH:mm:ss
     */
    static String formatLastSyncTime(LocalDateTime lastSyncTime) {
        return lastSyncTime.format(DATE_TIME_FORMATTER);
    }

    /**
     * 解析前端指定同步日期。
     *
     * @param dayStr 日期字符串
     * @return 日期对象
     */
    private static LocalDate parseSelectedSyncDay(String dayStr) {
        if (StringUtils.isBlank(dayStr)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), DATE_SELECT_ERROR_MSG);
        }
        try {
            return LocalDate.parse(dayStr.trim(), DAY_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), DATE_SELECT_ERROR_MSG);
        }
    }

    /**
     * 构建 Redis 锁 value，用于解锁时校验锁归属。
     *
     * @param dayStr 当前同步日期
     * @return Redis 锁 value
     */
    private String buildLockValue(String dayStr) {
        return dayStr + ":" + IdUtil.fastSimpleUUID();
    }

    /**
     * 汇总本次拉取数据中的非赠款消耗金额。
     *
     * @param oceanConsumeReportList 巨量消耗报表列表
     * @return 非赠款消耗总金额
     */
    private static BigDecimal sumNoGrantCost(List<OceanConsumeReport> oceanConsumeReportList) {
        return oceanConsumeReportList.stream()
                .map(OceanConsumeReport::getNoGrantCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 动态建表
     * @param dayStr
     */
    private String initializeTable(String dayStr){
        //获取动态表名
        String tableName = getTableNames(dayStr, dayStr).get(0);
        //校验表是否存在，不存在就新建
        this.checkTableExists(tableName);
        return tableName;
    }

    @Override
    public Page<OceanConsumeReportStatisticsRespVo> pageList(OceanConsumeReportReqVo reqVo) {

        //当月表不存在就建表
        this.initializeTable(DateUtil.formatDate(new Date()));

        //获取可见的广告账户id列表
        List<Long> queryAdvertiserIds = this.queryVisibleAdvertiserIds(reqVo);
        if (CollectionUtil.isEmpty(queryAdvertiserIds)) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDay(), reqVo.getEndDay());

        //分页获取广告id，就是页面显示的广告账户数据
        List<Long> advertiserIdsByPage = AbstractExtendStrategy.pageByList(queryAdvertiserIds, reqVo.getPageIndex(), reqVo.getPageSize());
        if (CollectionUtil.isEmpty(advertiserIdsByPage)) {
            //超过最大页了
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        //获取消耗记录(这里只获取记录id，下面在根据id单独获取详情)
        List<OceanConsumeReport> oceanConsumeReportList = oceanConsumeReportMapper.queryRecords(tableNames, advertiserIdsByPage, reqVo.getStartDay(), reqVo.getEndDay(), reqVo.getCorporateId());
        if (CollectionUtil.isEmpty(oceanConsumeReportList)) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }
        //表名分组
        Map<String, List<Long>> oceanConsumeReportMap = oceanConsumeReportList.stream().collect(Collectors.groupingBy(OceanConsumeReport::getTableName, Collectors.mapping(OceanConsumeReport::getId, Collectors.toList())));
        oceanConsumeReportList.clear();
        for (Map.Entry<String, List<Long>> entry : oceanConsumeReportMap.entrySet()) {
            oceanConsumeReportList.addAll(oceanConsumeReportMapper.queryByIds(entry.getKey(), entry.getValue()));
        }

        //构建数据
        List<OceanConsumeReportStatisticsRespVo> respVoList = this.buildReturn(oceanConsumeReportList);

        // 分组并聚合
        respVoList = respVoList.stream()
                .collect(Collectors.groupingBy(OceanConsumeReportStatisticsRespVo::getAdvertiserId))
                .values().stream()
                .map(group -> {
                    OceanConsumeReportStatisticsRespVo first = group.get(0);

                    // 累加所有 BigDecimal 字段
                    BigDecimal cost = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getCost);
                    BigDecimal grantCost = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getGrantCost);
                    BigDecimal noGrantCost = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getNoGrantCost);
//                    BigDecimal refundAmount = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getRefundAmount);

                    OceanConsumeReportStatisticsRespVo vo = BeanUtil.copyProperties(first, OceanConsumeReportStatisticsRespVo.class);
                    vo.setDateStr(ObjectUtil.equal(reqVo.getStartDay(), reqVo.getEndDay()) ? reqVo.getStartDay() : reqVo.getStartDay() + "~" + reqVo.getEndDay());
                    vo.setCost(cost);
                    vo.setGrantCost(grantCost);
                    vo.setNoGrantCost(noGrantCost);
//                    vo.setRefundAmount(refundAmount);
                    return vo;
                })
                .collect(Collectors.toList());


        Page<OceanConsumeReportStatisticsRespVo> retPage = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        retPage.setTotal(queryAdvertiserIds.size());
        retPage.setRecords(respVoList);
        return retPage;
    }

    /**
     * 获取可见的广告账户id列表
     * @return
     */
    public List<Long> queryVisibleAdvertiserIds(OceanConsumeReportReqVo reqVo) {
        this.verificationParam(reqVo);

        List<Long> retIds = null;

        //根据客户商务和负责人查询时的前置筛选
        if (!queryBefore(reqVo)) {
            return Collections.EMPTY_LIST;
        }

        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDay(), reqVo.getEndDay());

        //查询广告账户id
        List<Long> queryAdvertiserIds = oceanConsumeReportMapper.queryAdvertiserIds(tableNames, reqVo);
        //广告账户id去重，就是筛选条件具体查询出的广告账户
        queryAdvertiserIds = queryAdvertiserIds.stream().distinct().sorted().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(queryAdvertiserIds)) {
            return Collections.EMPTY_LIST;
        }

        //查询当前用户权限能看到的广告id，取交集，达到数据权限目的
        List<Long> advertiserIdList = advertiserAcctInfoMapper.queryAdvertiserIds();
        retIds = queryAdvertiserIds.stream().filter(advertiserIdList::contains).collect(Collectors.toList());

        //对于系统不存在的广告账户，都能查到
        //先获取系统所有广告账户
        List<Long> allAdvertiserId = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>()
                .select(AdvertiserAcctInfo::getAdvertiserId)).stream().map(AdvertiserAcctInfo::getAdvertiserId).distinct().collect(Collectors.toList());
        //消耗报表查得到，而系统不存在的广告账户
        queryAdvertiserIds.removeAll(allAdvertiserId);
        if (CollectionUtil.isNotEmpty(queryAdvertiserIds)) {
            retIds.addAll(queryAdvertiserIds);
            retIds = retIds.stream().distinct().collect(Collectors.toList());
        }
        return retIds;
    }

    /**
     * 前置查询（根据筛选条件里的客户商务和联系人，查询客户id，然后反查广告账户表和钱包表，获取客户对应广告账户id）
     * @param reqVo
     * @return false:条件筛选客户为空，则查询为空，返回空分页。 true：查询正常，继续往下执行
     */
    public boolean queryBefore(OceanConsumeReportReqVo reqVo) {
        if (StringUtils.isAllBlank(reqVo.getCustId(), reqVo.getBusinessId(), reqVo.getLiaison())) {
            return true;
        }

        List<String> custIds = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                .eq(StringUtils.isNotBlank(reqVo.getBusinessId()), CustomerInfo::getBusinessId, reqVo.getBusinessId())
                .eq(StringUtils.isNotBlank(reqVo.getLiaison()), CustomerInfo::getLiaison, reqVo.getLiaison())
                .eq(StringUtils.isNotBlank(reqVo.getCustId()), CustomerInfo::getId, reqVo.getCustId())).stream().map(CustomerInfo::getId).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custIds)) {
            return false;
        }

        //广告账户表查询客户对应的广告账户列表
        List<Long> advertiserIdsByAccount = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().select(AdvertiserAcctInfo::getAdvertiserId).in(AdvertiserAcctInfo::getCustId, custIds)).stream().map(AdvertiserAcctInfo::getAdvertiserId).distinct().collect(Collectors.toList());

        //客户对应的钱包
        List<Long> walletIds = walletAcctInfoMapper.selectList(new LambdaQueryWrapper<WalletAcctInfo>().in(WalletAcctInfo::getCustId, custIds)).stream().map(WalletAcctInfo::getId).distinct().collect(Collectors.toList());
        //钱包表查询客户对应的广告账户关联表id
        List<Long> oceanAdvertiserInfoIds = CollectionUtil.isNotEmpty(walletIds) ? walletOceanAdvertiserRelationMapper.selectList(new LambdaQueryWrapper<WalletOceanAdvertiserRelation>().in(WalletOceanAdvertiserRelation::getWalletAcctInfoId, walletIds)).stream().map(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId).distinct().collect(Collectors.toList()) : Collections.EMPTY_LIST;
        //广告账户关联id查找广告账户id
        List<Long> advertiserIdsBywallet = CollectionUtil.isNotEmpty(oceanAdvertiserInfoIds) ? oceanAdvertiserInfoMapper.selectBatchIds(oceanAdvertiserInfoIds).stream().map(OceanAdvertiserInfo::getAdvertiserId).distinct().collect(Collectors.toList()) : Collections.EMPTY_LIST;

        //钱包+广告账户表的广告账户
        List<Long> advertiserIds = new ArrayList<>();

        if (CollectionUtil.isNotEmpty(advertiserIdsByAccount)) {
            advertiserIds.addAll(advertiserIdsByAccount);
        }
        if (CollectionUtil.isNotEmpty(advertiserIdsBywallet)) {
            advertiserIds.addAll(advertiserIdsBywallet);
        }
        if (CollectionUtil.isEmpty(advertiserIds)) {
            return false;
        }

        advertiserIds = advertiserIds.stream().filter(x -> x != null).distinct().collect(Collectors.toList());
        reqVo.setAdvertiserIds(advertiserIds);
        return true;
    }

    /**
     * 构建返回数据
     * @param oceanConsumeReportList
     * @return
     */
    private List<OceanConsumeReportStatisticsRespVo> buildReturn(List<OceanConsumeReport> oceanConsumeReportList) {
//        //广告账户列表
//        Map<Long, AdvertiserAcctInfo> advertiserAcctInfoMap = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().in(AdvertiserAcctInfo::getAdvertiserId, advertiserIdsByPage)).stream().collect(Collectors.toMap(AdvertiserAcctInfo::getAdvertiserId, Function.identity()));
//        //行业分类
//        Map<String, Long> industryMap = this.getIndustryMap();
//        //返点
//        Map<String, List<RebateInfo>> rebateInfoMap = this.getRebateInfoMap();
//        //返点类型map
//        Map<Long, String> rebateTypeMap = rebateTypeMapper.selectList(null).stream().collect(Collectors.toMap(RebateType::getId, RebateType::getRebateTypeName));

        //消耗记录里的广告账户id
        List<Long> advertiserIds = oceanConsumeReportList.stream().map(OceanConsumeReport::getAdvertiserId).distinct().collect(Collectors.toList());

        //广告账户表：广告账户-客户对应关系
        Map<String, String> advertiserCustTotalMap = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().in(AdvertiserAcctInfo::getAdvertiserId, advertiserIds)).stream().collect(Collectors.toMap(x -> x.getAgentId() + "_" + x.getAdvertiserId(), AdvertiserAcctInfo::getCustId));

        Map<Long, Long> advertiserIdMap = Collections.EMPTY_MAP;
        Map<Long, Long> advertiserWalletMap = Collections.EMPTY_MAP;
        Map<Long, String> walletCustMap = Collections.EMPTY_MAP;
        if (advertiserIds.size() - advertiserCustTotalMap.size() != 0) {

            //广告账户id-钱包里的广告账户关联id
            advertiserIdMap = oceanAdvertiserInfoMapper.selectList(new LambdaQueryWrapper<OceanAdvertiserInfo>().in(OceanAdvertiserInfo::getAdvertiserId, advertiserIds)).stream().collect(Collectors.toMap(OceanAdvertiserInfo::getAdvertiserId, OceanAdvertiserInfo::getId, (x1, x2) -> x1));
            List<Long> oceanAdvertiserInfoIds = advertiserIdMap.values().stream().distinct().collect(Collectors.toList());
            //钱包里的广告账户关联id-钱包id
            advertiserWalletMap = CollectionUtil.isNotEmpty(oceanAdvertiserInfoIds) ? walletOceanAdvertiserRelationMapper.selectList(new LambdaQueryWrapper<WalletOceanAdvertiserRelation>().in(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId, oceanAdvertiserInfoIds)).stream().collect(Collectors.toMap(WalletOceanAdvertiserRelation::getOceanAdvertiserInfoId, WalletOceanAdvertiserRelation::getWalletAcctInfoId, (x1, x2) -> x1)) : Collections.EMPTY_MAP;
            //钱包id集合
            List<Long> walletIds = advertiserWalletMap.values().stream().distinct().collect(Collectors.toList());
            //钱包-客户绑定关系
            walletCustMap = CollectionUtil.isNotEmpty(walletIds) ? walletAcctInfoMapper.selectBatchIds(walletIds).stream().collect(Collectors.toMap(WalletAcctInfo::getId, s -> Optional.ofNullable(s.getCustId()).orElse(""))) : Collections.EMPTY_MAP;
        }

        //消耗报表绑定客户id
        for (OceanConsumeReport oceanConsumeReport : oceanConsumeReportList) {
            oceanConsumeReport.setCustId(null);
            String key = oceanConsumeReport.getAgentId() + "_" + oceanConsumeReport.getAdvertiserId();
            if (advertiserCustTotalMap.containsKey(key)) {
                oceanConsumeReport.setCustId(advertiserCustTotalMap.get(key));
            } else {
                oceanConsumeReport.setCustId(walletCustMap.get(advertiserWalletMap.get(advertiserIdMap.get(oceanConsumeReport.getAdvertiserId()))));
            }
        }

        //所属客户信息
        List<String> custIds = oceanConsumeReportList.stream().map(OceanConsumeReport::getCustId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        List<CustomerInfo> customerInfos = CollectionUtil.isNotEmpty(custIds) ? customerInfoMapper.selectBatchIds(custIds) : Collections.EMPTY_LIST;
        //客户名称
        Map<String, String> custNameMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        //客户负责人信息
        Map<String, String> custReponseMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));
        //客户商务信息
        Map<String, String> custBusinessIdMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, s -> Optional.ofNullable(s.getBusinessId()).orElse("")));
        //客户联系人
        Map<String, String> custLiaisonMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, s -> Optional.ofNullable(s.getLiaison()).orElse("")));

        List<String> userIds = customerInfos.stream().flatMap(respVo -> Stream.of(respVo.getResponsId(), respVo.getBusinessId())).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        List<SysUser> userList = CollectionUtil.isNotEmpty(userIds) ? sysUserMapper.selectBatchIds(userIds) : Collections.EMPTY_LIST;
        Map<String, String> userNameMap = userList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        //负责人部门信息
        Map<String, String> userDeptMap = userList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));
        List<String> deptIds = userDeptMap.values().stream().filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        Map<String, String> deptNameMap = CollectionUtil.isNotEmpty(deptIds) ? sysDeptMapper.selectBatchIds(deptIds).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

//        AdvertiserAcctInfo advertiserAcctInfo = null;
//        RebateInfo rebateInfo = null;
        Map<Long, String> agentMap = agentInfoMapper.selectList(null).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName));

        Map<String, String> acctTypeMap = acctTypeInfoMapper.selectList(null).stream().collect(Collectors.toMap(x -> x.getAgentId() + "_" + x.getAcctId(), AcctTypeInfo::getAcctTypeName));

        //系统标签
        List<Long> systemTagIds = oceanConsumeReportList.stream().map(OceanConsumeReport::getSystemTagId).filter(x -> x != null).distinct().collect(Collectors.toList());
        Map<Long, String> systemTagMap = CollectionUtil.isNotEmpty(systemTagIds) ? systemTagInfoMapper.selectBatchIds(systemTagIds).stream().collect(Collectors.toMap(SystemTagInfo::getId, SystemTagInfo::getSystemTagName)) : Collections.EMPTY_MAP;

        List<OceanConsumeReportStatisticsRespVo> respVoList = BeanUtil.copyToList(oceanConsumeReportList, OceanConsumeReportStatisticsRespVo.class);
        for (OceanConsumeReportStatisticsRespVo statisticsRespVo : respVoList) {
            if (StringUtils.isBlank(statisticsRespVo.getCustId())) {
                continue;
            }
            statisticsRespVo.setCustName(custNameMap.get(statisticsRespVo.getCustId()));
            statisticsRespVo.setResponsId(custReponseMap.get(statisticsRespVo.getCustId()));
            statisticsRespVo.setResponsName(userNameMap.get(statisticsRespVo.getResponsId()));
            statisticsRespVo.setResponsDept(deptNameMap.get(userDeptMap.get(statisticsRespVo.getResponsId())));
            statisticsRespVo.setBusinessName(userNameMap.get(custBusinessIdMap.get(statisticsRespVo.getCustId())));
            statisticsRespVo.setLiaison(custLiaisonMap.get(statisticsRespVo.getCustId()));
            statisticsRespVo.setAgentName(agentMap.get(statisticsRespVo.getAgentId()));
            statisticsRespVo.setAcctName(acctTypeMap.get(statisticsRespVo.getAgentId() + "_" + statisticsRespVo.getAcctId()));
            statisticsRespVo.setSystemTagName(systemTagMap.get(statisticsRespVo.getSystemTagId()));

//            //广告账户
//            advertiserAcctInfo = advertiserAcctInfoMap.get(statisticsRespVo.getAdvertiserId());
//            //行业分类key
//            String industryKey = Arrays.asList(advertiserAcctInfo.getAcctTypeId(), advertiserAcctInfo.getFirstIndustryId(), advertiserAcctInfo.getSecondIndustryId(), advertiserAcctInfo.getDistributionModeId()).stream().map(String::valueOf).collect(Collectors.joining(","));
//            Long industryTypeId = industryMap.get(industryKey);
//            //返点信息key
//            String rebateInfoKey = Arrays.asList(advertiserAcctInfo.getCustId(), advertiserAcctInfo.getAcctTypeId(), advertiserAcctInfo.getAgentId(), advertiserAcctInfo.getSystemTagId(), industryTypeId).stream().map(String::valueOf).collect(Collectors.joining(","));
//            //匹配指定日期的返点
//            rebateInfo = this.getRebateInfo(rebateInfoMap.get(rebateInfoKey), DateUtil.parse(statisticsRespVo.getDateStr() + " 23:59:59", "yyyy-MM-dd HH:mm:ss"));
//            //广告账户每日返点
//            statisticsRespVo.setRebateTypeName(rebateTypeMap.get(rebateInfo.getRebateTypeId()));
//            statisticsRespVo.setPublicBefore(rebateInfo.getPublicPolicy());
//            statisticsRespVo.setPublicAfter(rebateInfo.getPublicAfter());
//            statisticsRespVo.setPrivateBefore(rebateInfo.getPrivatePolicy());
//            statisticsRespVo.setPrivateAfter(rebateInfo.getPrivateAfter());
        }

//        //计算后返金额
//        this.calculateRefundAmount(respVoList);

        return respVoList;
    }

    /**
     * 根据日期范围，获取要查询的表名
     * @param startDay
     * @param endDay
     * @return
     */
    public List<String> getTableNames(String startDay,String endDay) {
        return this.getMonthList(startDay, endDay).stream().map(x -> "`" + TABLE_NAME + "_" + x + "`").collect(Collectors.toList());
    }

    /**
     * 校验入参
     * @param reqVo
     */
    public void verificationParam(OceanConsumeReportReqVo reqVo){
        reqVo.setStartDay(StringUtils.isNotBlank(reqVo.getStartDay()) ? reqVo.getStartDay() : null);
        reqVo.setEndDay(StringUtils.isNotBlank(reqVo.getEndDay()) ? reqVo.getEndDay() : null);
        reqVo.setCustId(StringUtils.isNotBlank(reqVo.getCustId()) ? reqVo.getCustId() : null);
        reqVo.setAdvertiserName(StringUtils.isNotBlank(reqVo.getAdvertiserName()) ? reqVo.getAdvertiserName() : null);
        reqVo.setCompanyName(StringUtils.isNotBlank(reqVo.getCompanyName()) ? reqVo.getCompanyName() : null);
        reqVo.setBusinessId(StringUtils.isNotBlank(reqVo.getBusinessId()) ? reqVo.getBusinessId() : null);
        reqVo.setLiaison(StringUtils.isNotBlank(reqVo.getLiaison()) ? reqVo.getLiaison() : null);
    }

    @Override
    public Page<OceanConsumeReportStatisticsRespVo> detailList(OceanConsumeReportReqVo reqVo) {
        reqVo.setStartDay(StringUtils.isNotBlank(reqVo.getStartDay()) ? reqVo.getStartDay() : null);
        reqVo.setEndDay(StringUtils.isNotBlank(reqVo.getEndDay()) ? reqVo.getEndDay() : null);

        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDay(), reqVo.getEndDay());

        //查询日期数量
        List<String> dateStrs = oceanConsumeReportMapper.queryDates(tableNames, reqVo);
        //日期去重，就是筛选条件具体查询出数量总数（倒序）
        dateStrs = dateStrs.stream().distinct().sorted(Collections.reverseOrder()).collect(Collectors.toList());

        //分页获取日期，就是页面显示的广告账户数据
        List<String> dateStrsByPage = AbstractExtendStrategy.pageByList(dateStrs, reqVo.getPageIndex(), reqVo.getPageSize());
        if (CollectionUtil.isEmpty(dateStrsByPage)) {
            //超过最大页了
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        //获取消耗记录
        List<OceanConsumeReport> oceanConsumeReportList = oceanConsumeReportMapper.queryRecords(tableNames, Arrays.asList(reqVo.getAdvertiserId()), dateStrsByPage.get(dateStrsByPage.size() - 1), dateStrsByPage.get(0), reqVo.getCorporateId());
        //表名分组
        Map<String, List<Long>> oceanConsumeReportMap = oceanConsumeReportList.stream().collect(Collectors.groupingBy(OceanConsumeReport::getTableName, Collectors.mapping(OceanConsumeReport::getId, Collectors.toList())));
        oceanConsumeReportList.clear();
        for (Map.Entry<String, List<Long>> entry : oceanConsumeReportMap.entrySet()) {
            oceanConsumeReportList.addAll(oceanConsumeReportMapper.queryByIds(entry.getKey(), entry.getValue()));
        }

        //构建数据
        List<OceanConsumeReportStatisticsRespVo> respVoList = this.buildReturn(oceanConsumeReportList);

        // 分组并聚合
        respVoList = respVoList.stream()
                .collect(Collectors.groupingBy(OceanConsumeReportStatisticsRespVo::getDateStr))
                .values().stream()
                .map(group -> {
                    OceanConsumeReportStatisticsRespVo first = group.get(0);

                    // 累加所有 BigDecimal 字段
                    BigDecimal cost = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getCost);
                    BigDecimal grantCost = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getGrantCost);
                    BigDecimal noGrantCost = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getNoGrantCost);
//                    BigDecimal refundAmount = sumBigDecimal(group, OceanConsumeReportStatisticsRespVo::getRefundAmount);

                    OceanConsumeReportStatisticsRespVo vo = BeanUtil.copyProperties(first, OceanConsumeReportStatisticsRespVo.class);
                    vo.setCost(cost);
                    vo.setGrantCost(grantCost);
                    vo.setNoGrantCost(noGrantCost);
//                    vo.setRefundAmount(refundAmount);
                    return vo;
                }).sorted((o1, o2) -> {
                    try {
                        //日期倒序
                        return sdf.parse(o2.getDateStr()).compareTo(sdf.parse(o1.getDateStr()));
                    } catch (ParseException e) {
                        throw new RuntimeException("日期格式错误", e);
                    }
                })
                .collect(Collectors.toList());


        Page<OceanConsumeReportStatisticsRespVo> retPage = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        retPage.setTotal(dateStrs.size());
        retPage.setRecords(respVoList);
        return retPage;
    }



    /**
     * 工具方法：对分组中的 BigDecimal 字段求和
     * @param group
     * @param getter
     * @return
     */
    private static BigDecimal sumBigDecimal(List<OceanConsumeReportStatisticsRespVo> group, Function<OceanConsumeReportStatisticsRespVo, BigDecimal> getter) {
        return group.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 构建数据
     * @param receiveDataList
     * @return
     */
    public List<OceanConsumeReport> buildOceanConsumeReport(List<JSONObject> receiveDataList) {
        if (CollectionUtil.isEmpty(receiveDataList)) {
            return Collections.EMPTY_LIST;
        }
        List<OceanConsumeReport> retList = new ArrayList<>();
        OceanConsumeReport oceanConsumeReport = null;

        for (JSONObject jsonObject : receiveDataList) {
            oceanConsumeReport = new OceanConsumeReport();
            oceanConsumeReport.setId(IdUtil.getSnowflakeNextId());
            oceanConsumeReport.setAdvertiserId(jsonObject.getLong("adv_id"));
            oceanConsumeReport.setAdvertiserName(jsonObject.getStr("adv_name"));
            oceanConsumeReport.setDateStr(jsonObject.getStr("attribution_date"));
            oceanConsumeReport.setCompanyId(jsonObject.getLong("company_id"));
            oceanConsumeReport.setCompanyName(jsonObject.getStr("company_name"));
            //oceanConsumeReport.setCustId(advertiserCustMap.get(oceanConsumeReport.getAdvertiserId()));
            oceanConsumeReport.setFirstIndustry(jsonObject.getStr("first_industry"));
            oceanConsumeReport.setSecondIndustry(jsonObject.getStr("second_industry"));
            oceanConsumeReport.setCost(this.calculateAmount(jsonObject.getLong("cost")));
            oceanConsumeReport.setGrantCost(this.calculateAmount(jsonObject.getLong("grant_cost")));
            oceanConsumeReport.setNoGrantCost(this.calculateAmount(jsonObject.getLong("no_grant_cost")));
            oceanConsumeReport.setCorporateId(jsonObject.getLong("corporateId"));
            oceanConsumeReport.setAgentId(jsonObject.getLong("agentId"));
            oceanConsumeReport.setAcctId(jsonObject.getLong("acctId"));
            jsonObject.remove("corporateId");
            oceanConsumeReport.setDataJson(JSONUtil.toJsonStr(jsonObject));
            retList.add(oceanConsumeReport);
        }
        return retList;
    }


    /**
     * 计算金额
     * @param amount 单位千分之一分
     * @return
     */
    public BigDecimal calculateAmount(Long amount){
        return new BigDecimal(amount).divide(new BigDecimal("100000"));
    }


    /**
     * 计算后返金额逻辑
     * @param list
     * @return
     */
    private void calculateRefundAmount(List<OceanConsumeReportStatisticsRespVo> list) {
        BigDecimal beforePolicy = null;
        BigDecimal afterPolicy = null;

        for (OceanConsumeReportStatisticsRespVo respVo : list) {
            if (respVo.getPublicAfter().compareTo(BigDecimal.ZERO) >= 0) {
                //对公后返和对私后返只允许配置一个，哪个存在，就是哪个对应的前、后返点
                beforePolicy = respVo.getPublicBefore();
                afterPolicy = respVo.getPublicAfter();
            } else {
                beforePolicy = respVo.getPrivateBefore();
                afterPolicy = respVo.getPrivateAfter();
            }

            BigDecimal refundAmount = BigDecimal.ZERO;

            if (respVo.getRebateTypeName().startsWith("返点")) {
                //  1. 返点类型为现金点/货点时，后返金额计算方式：非赠款消耗/（1+前返/100）-非赠款消耗/（1+总返/100）
                refundAmount = formula1(respVo.getNoGrantCost(), beforePolicy).subtract(formula1(respVo.getNoGrantCost(), beforePolicy.add(afterPolicy)));
            } else if (respVo.getRebateTypeName().startsWith("服务费")) {
                //  2. 返点类型为服务费时，后返金额计算方式：非赠款金额（后返/100）
                refundAmount = respVo.getNoGrantCost().multiply(afterPolicy.divide(new BigDecimal("100")));
            }
            respVo.setRefundAmount(refundAmount);
        }
    }


    /**
     * 公式1
     * @param noGrantCost 非赠款
     * @param rebatePolicy 返点
     * @return
     */
    private BigDecimal formula1(BigDecimal noGrantCost, BigDecimal rebatePolicy) {
        return noGrantCost.divide((new BigDecimal("1").add(rebatePolicy.divide(new BigDecimal("100")))));
    }


    /**
     * 校验表是否存在，不存在就新建
     * @param tableName
     */
    public void checkTableExists(String tableName) {
        tableName = tableName.replace("`", "");
        // 检查表是否存在
        if (oceanConsumeReportMapper.checkTableExists(tableName) == 0) {
            String createTableSql = "CREATE TABLE `" + tableName + "` LIKE `" + TABLE_NAME + "`"; // 基于模板表创建
            oceanConsumeReportMapper.createTable(createTableSql);
        }
    }

    /**
     * 获取月份列表（查询不同数据库）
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
     * 获取行业分类
     * key:账户类型Id+一级行业id+二级行业id+投放形式
     */
    public Map<String, Long> getIndustryMap() {
        List<QueryIndustryTotalInfoRespVo> queryIndustryTotalInfoRespVoList = industryClassRuleInfoMapper.queryIndustryTotalInfo();
        return queryIndustryTotalInfoRespVoList.stream().collect(Collectors.toMap(x -> Arrays.asList(
                x.getAcctTypeId(),
                x.getFirstIndustryId(),
                x.getSecondIndustryId(),
                x.getDistributionModeId()
        ).stream().map(String::valueOf).collect(Collectors.joining(",")), QueryIndustryTotalInfoRespVo::getIndustryClassId));
    }

    /**
     * 广告账户每日返点<key，每日返点列表>
     * 如果当天存在2个返点，则用后返政策最高点数的那个政策进行计算
     * key:客户id+账户分类id+代理商Id+系统标签Id+行业分类Id
     * @return
     */
    public Map<String, List<RebateInfo>> getRebateInfoMap() {
        List<RebateInfo> rebateInfoList = rebateInfoMapper.selectList(new LambdaQueryWrapper<RebateInfo>()
//                .eq(RebateInfo::getAgentId, Long.valueOf(AGENT_ID))
                .in(RebateInfo::getEffectiveStatusCode, Arrays.asList(EffectiveStatusEnum.IN_EFFECTIVE, EffectiveStatusEnum.EXPIRED_EFFECTIVE))
        );
        // 分组 + 去重 + 排序
        Map<String, List<RebateInfo>> result = rebateInfoList.stream()
                .collect(Collectors.groupingBy(
                        x -> Arrays.asList(
                                x.getCustId(),
                                x.getAcctTypeId(),
                                x.getAgentId(),
                                x.getSystemTagId(),
                                x.getIndustryTypeId()
                        ).stream().map(String::valueOf).collect(Collectors.joining(",")),
                        Collectors.collectingAndThen(
                                Collectors.groupingBy(
                                        x -> sdf.format(x.getEffectiveTime()),
                                        Collectors.maxBy(Comparator.comparing(
                                                (RebateInfo r) -> r.getPublicAfter().max(r.getPrivateAfter())
                                        ))
                                ),
                                map -> map.values().stream()
                                        .filter(Optional::isPresent)
                                        .map(x -> {
                                            //时间换空间
                                            RebateInfo rebateInfo = new RebateInfo();
                                            rebateInfo.setRebateTypeId(x.get().getRebateTypeId());
                                            rebateInfo.setPublicPolicy(x.get().getPublicPolicy());
                                            rebateInfo.setPublicAfter(x.get().getPublicAfter());
                                            rebateInfo.setPrivatePolicy(x.get().getPrivatePolicy());
                                            rebateInfo.setPrivateAfter(x.get().getPrivateAfter());
                                            rebateInfo.setEffectiveTime(x.get().getEffectiveTime());
                                            return rebateInfo;
                                        })
                                        .sorted(Comparator.comparing(r -> r.getEffectiveTime())) // 正序排列
                                        .collect(Collectors.toList())
                        )
                ));
        rebateInfoList = null;
        result.forEach((k, v) -> {
            //时间换空间
            v.forEach(x -> x.setEffectiveTime(null));
        });
        return result;
    }

    /**
     * 获取在指定时间，广告账户对应的是哪个返点规则
     * @param rebateInfoList
     * @param effectiveTime
     * @return
     */
    private RebateInfo getRebateInfo(List<RebateInfo> rebateInfoList, Date effectiveTime) {
        List<LocalDateTime> effectiveTimeList = rebateInfoList.stream().map(x -> x.getEffectiveTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()).collect(Collectors.toList());
        LocalDateTime target = effectiveTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        int index = this.findInsertionPoint(effectiveTimeList, target);
        if (index < 0) {
            RebateInfo rebateInfo = new RebateInfo();
            rebateInfo.setRebateTypeId(null);
            rebateInfo.setPublicPolicy(BigDecimal.ZERO);
            rebateInfo.setPublicAfter(BigDecimal.ZERO);
            rebateInfo.setPrivatePolicy(BigDecimal.ZERO);
            rebateInfo.setPrivateAfter(BigDecimal.ZERO);
            return rebateInfo;
        }
        return rebateInfoList.get(index);
    }


    /**
     * 二分查找算法
     * @param localDateTimeList
     * @param target
     * @return
     */
    private int findInsertionPoint(List<LocalDateTime> localDateTimeList, LocalDateTime target) {
        int low = 0;
        int high = localDateTimeList.size() - 1;

        while (low <= high) {
            int mid = (low + high) >>> 1; // 防溢出写法
            LocalDateTime midVal = localDateTimeList.get(mid);

            if (midVal.isBefore(target)) {
                low = mid + 1;
            } else if (midVal.isAfter(target)) {
                high = mid - 1;
            } else {
                return mid; // 等于目标时间，直接返回索引
            }
        }
        return low - 1; // 插入点为 low
    }

    @Override
    public OceanConsumeReportStatisticsRespVo amountStatistics(OceanConsumeReportReqVo reqVo) {
        //获取可见的广告账户id列表
        List<Long> queryAdvertiserIds = this.queryVisibleAdvertiserIds(reqVo);

        if (CollectionUtil.isEmpty(queryAdvertiserIds)) {
            OceanConsumeReportStatisticsRespVo respVo = new OceanConsumeReportStatisticsRespVo();
            respVo.setCost(BigDecimal.ZERO);
            respVo.setGrantCost(BigDecimal.ZERO);
            respVo.setNoGrantCost(BigDecimal.ZERO);
            return respVo;
        }

        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDay(), reqVo.getEndDay());

        reqVo.setAdvertiserIds(queryAdvertiserIds);
        List<OceanConsumeReport> oceanConsumeReportList = oceanConsumeReportMapper.amountStatistics(tableNames, reqVo);
        OceanConsumeReport oceanConsumeReport = oceanConsumeReportList.stream()
                .filter(report -> report != null)
                .collect(Collectors.reducing(
                        new OceanConsumeReport(), // identity
                        (report1, report2) -> {
                            OceanConsumeReport aggregated = new OceanConsumeReport();

                            // 累加 cost
                            aggregated.setCost(
                                    addBigDecimal(report1.getCost(), report2.getCost())
                            );

                            // 累加 grantCost
                            aggregated.setGrantCost(
                                    addBigDecimal(report1.getGrantCost(), report2.getGrantCost())
                            );

                            // 累加 noGrantCost
                            aggregated.setNoGrantCost(
                                    addBigDecimal(report1.getNoGrantCost(), report2.getNoGrantCost())
                            );

                            return aggregated;
                        }
                ));

        return BeanUtil.copyProperties(oceanConsumeReport, OceanConsumeReportStatisticsRespVo.class);
    }

    /**
     * 辅助方法：安全地相加两个 BigDecimal
     * @param a
     * @param b
     * @return
     */
    public BigDecimal addBigDecimal(BigDecimal a, BigDecimal b) {
        return (a == null ? BigDecimal.ZERO : a).add(b == null ? BigDecimal.ZERO : b);
    }

    @Override
    public String queryMinBuildTimeByCust(String custId) {
        OceanConsumeReportReqVo oceanConsumeReportReqVo = new OceanConsumeReportReqVo();
        oceanConsumeReportReqVo.setCustId(custId);
        boolean isSuccess = this.queryBefore(oceanConsumeReportReqVo);

        if (!isSuccess) {
            //客户广告账户为空
            return null;
        }

        //客户绑定广告账户+客户钱包绑定广告账户
        List<Long> advertiserIds = oceanConsumeReportReqVo.getAdvertiserIds();

        return oceanConsumeHistoryMapper.queryMinBuildTimeByCust(advertiserIds);
    }
}

