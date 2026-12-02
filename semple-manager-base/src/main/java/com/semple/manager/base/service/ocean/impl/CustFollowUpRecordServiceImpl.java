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
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.CustfollowStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.CustFollowUpRecordService;
import com.semple.manager.base.service.ocean.OceanConsumeReportService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.CustFollowUpRecordPageReqVo;
import com.semple.manager.base.vo.req.ocean.CustFollowUpClaimReqVo;
import com.semple.manager.base.vo.resp.CustFollowUpRecordRespVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpRecordCirculationRespVo;
import com.semple.manager.base.vo.resp.ocean.CustMinDateRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 客户跟进记录 服务实现类
 *
 * @author zengzhewen
 * @since 2025-09-18
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustFollowUpRecordServiceImpl extends ServiceImpl<CustFollowUpRecordMapper, CustFollowUpRecord> implements CustFollowUpRecordService {

    private final CustFollowUpRecordPlatformMapper custFollowUpRecordPlatformMapper;

    private final SysUserMapper sysUserMapper;

    private final SysDictItemMapper sysDictItemMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final CustFollowUpRecordTimesMapper custFollowUpRecordTimesMapper;

    private final CustFollowUpRecordCirculationMapper custFollowUpRecordCirculationMapper;

    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    private final TransRecordMapper transRecordMapper;

    private final TransRecordOceanSecondaryMapper transRecordOceanSecondaryMapper;

    private final OceanConsumeReportService oceanConsumeReportService;

    private final RedisUtils redisUtils;

    /** 跟进状态前缀 */
    private static final String REMARK_PREFIX = "跟进状态：";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submit(CustFollowUpRecord param) {

        //绑了客户不让编辑
        if (param.getId() != null) {
            Long count = customerInfoMapper.selectCount(new LambdaQueryWrapper<CustomerInfo>().eq(CustomerInfo::getFollowUpId, param.getId()));
            if (count > 0) {
                // 关联了客户 只允许修改备注信息
                String remarks = param.getRemarks();
                List<Integer> platformIds = param.getPlatformIds();
                param = baseMapper.selectById(param.getId());
                param.setRemarks(StringUtils.isNotBlank(remarks) ? remarks : " ");
                param.setPlatformIds(platformIds);
            }
        }

        //校验主体名称重复
        this.verificationRepeat(param.getId(), param.getSubjectName());

        boolean isSave = false;
        if (param.getId() == null) {
            param.setFollowStatus(CustfollowStatusEnum.START.getCode());
            param.setCreateBy(param.getUserId());
            isSave = true;
        } else {
            param.setFollowStatus(null);
            param.setUpdateBy(param.getUserId());
            //删除平台
            custFollowUpRecordPlatformMapper.delete(new LambdaQueryWrapper<CustFollowUpRecordPlatform>()
                    .eq(CustFollowUpRecordPlatform::getFollowUpId, param.getId()));
        }

        this.saveOrUpdate(param);

        //保存流转记录
        if (isSave) {
            String remark = REMARK_PREFIX + CustfollowStatusEnum.START.getMsg();
            this.saveCirculationRecord(param, new Date(), remark);
        }

        //保存平台
        List<CustFollowUpRecordPlatform> platformList = new ArrayList<>();
        CustFollowUpRecordPlatform custFollowUpRecordPlatform = null;
        for (Integer platformId : param.getPlatformIds()) {
            custFollowUpRecordPlatform = new CustFollowUpRecordPlatform();
            custFollowUpRecordPlatform.setPlatformId(platformId);
            custFollowUpRecordPlatform.setFollowUpId(param.getId());
            platformList.add(custFollowUpRecordPlatform);
        }

        return custFollowUpRecordPlatformMapper.insert(platformList).size() > 0;
    }

    /**
     * 校验重复
     */
    public void verificationRepeat(Long id, String subjectName) {
        CustFollowUpRecord custFollowUpRecord = baseMapper.selectOne(new LambdaQueryWrapper<CustFollowUpRecord>()
                .eq(CustFollowUpRecord::getSubjectName, subjectName));
        if (custFollowUpRecord != null && (id == null || !ObjectUtil.equals(custFollowUpRecord.getId(), id))) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户主体重复");
        }
    }

    @Override
    public Page<CustFollowUpRecordRespVo> pageList(CustFollowUpRecordPageReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);
        Page<CustFollowUpRecord> followUpRecordPage = null;
        if (ObjectUtil.equal(param.getIsPublic(), 0)) {
            //公海
            followUpRecordPage = baseMapper.pageByClaim(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        } else {
            followUpRecordPage = baseMapper.pageList(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        }
        if (CollectionUtil.isEmpty(followUpRecordPage.getRecords())) {
            return new Page<>(param.getPageIndex(), param.getPageSize());
        }

        List<Long> ids = followUpRecordPage.getRecords().stream().map(CustFollowUpRecord::getId).collect(Collectors.toList());
        Map<Long, List<Integer>> followUpPlatformMap = custFollowUpRecordPlatformMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecordPlatform>()
                .in(CustFollowUpRecordPlatform::getFollowUpId, ids)).stream().collect(Collectors.groupingBy(CustFollowUpRecordPlatform::getFollowUpId, Collectors.mapping(CustFollowUpRecordPlatform::getPlatformId, Collectors.toList())));

        List<String> userIds = followUpRecordPage.getRecords().stream().flatMap(respVo -> Stream.of(respVo.getCreateBy(), respVo.getResponId())).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        Map<String, String> userMap = sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        Map<Integer, String> platformMap = sysDictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictTypeCode, "CUST_FOLLOW_UP_PLATFORM")).stream().collect(Collectors.toMap(x -> Integer.valueOf(x.getDictItemValue()), SysDictItem::getDictItemName));

        //绑定了客户的商机
        List<Long> followIds = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>().in(CustomerInfo::getFollowUpId, ids)).stream().map(CustomerInfo::getFollowUpId).distinct().collect(Collectors.toList());

        List<CustFollowUpRecordRespVo> list = BeanUtil.copyToList(followUpRecordPage.getRecords(), CustFollowUpRecordRespVo.class);
        list.forEach(x -> {
            x.setCreateName(userMap.get(x.getCreateBy()));
            x.setPlatformIds(followUpPlatformMap.get(x.getId()));
            x.setPlatformNames(followUpPlatformMap.get(x.getId()).stream().map(po -> platformMap.get(po)).collect(Collectors.toList()));
            x.setResponName(userMap.get(x.getResponId()));
            x.setIsBindCust(followIds.contains(x.getId()) ? true : false);
        });

        Page<CustFollowUpRecordRespVo> page = new Page<>(param.getPageIndex(), param.getPageSize(), followUpRecordPage.getTotal());
        page.setRecords(list);
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean remove(Long id) {

        Long count = customerInfoMapper.selectCount(new LambdaQueryWrapper<CustomerInfo>().eq(CustomerInfo::getFollowUpId, id));
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前商机关联了客户，不允许编辑");
        }

        //删除平台
        custFollowUpRecordPlatformMapper.delete(new LambdaQueryWrapper<CustFollowUpRecordPlatform>()
                .eq(CustFollowUpRecordPlatform::getFollowUpId, id));

        return this.removeById(id);
    }

    @Override
    public CustFollowUpRecordRespVo detail(Long id) {
        CustFollowUpRecord custFollowUpRecord = this.getById(id);
        if (custFollowUpRecord == null) {
            return null;
        }

        List<Integer> platformIds = custFollowUpRecordPlatformMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecordPlatform>()
                .eq(CustFollowUpRecordPlatform::getFollowUpId, id)).stream().map(CustFollowUpRecordPlatform::getPlatformId).collect(Collectors.toList());

        CustFollowUpRecordRespVo custFollowUpRecordRespVo = BeanUtil.copyProperties(custFollowUpRecord, CustFollowUpRecordRespVo.class);
        custFollowUpRecordRespVo.setPlatformIds(platformIds);

        CustomerInfo customerInfo = customerInfoMapper.selectOne(new LambdaQueryWrapper<CustomerInfo>().eq(CustomerInfo::getFollowUpId, id));
        custFollowUpRecordRespVo.setIsBindCust(customerInfo != null ? true : false);

        return custFollowUpRecordRespVo;
    }

    @Override
    public Map<String, List<SysDictItem>> dictList() {
        return sysDictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .in(SysDictItem::getDictTypeCode, Arrays.asList("CUST_FOLLOW_UP_ATTRIBUTE,CUST_INDUSTRY,CUST_FOLLOW_UP_STATUS,CUST_FOLLOW_UP_PLATFORM".split(",")))).stream().collect(Collectors.groupingBy(SysDictItem::getDictTypeCode));
    }

    /**
     * 同步商机状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncFirstState(String custId, Integer operationType, Date date) {
        if (operationType < 1 || operationType > 3) {
            return;
        }

        //校验商机是否存在第一次（开户、充值、消耗）
        CustomerInfo customerInfo = customerInfoMapper.selectById(custId);
        if (customerInfo == null || customerInfo.getFollowUpId() == null) {
            log.error("客户未绑定商机");
            return;
        }

        //已存在第一次记录
        CustFollowUpRecordTimes custFollowUpRecordTimes = custFollowUpRecordTimesMapper.selectOne(new LambdaQueryWrapper<CustFollowUpRecordTimes>().eq(CustFollowUpRecordTimes::getFollowUpId, customerInfo.getFollowUpId()));
        if (custFollowUpRecordTimes != null && ((operationType == 1 && custFollowUpRecordTimes.getOpenTime() != null)
                || (operationType == 2 && custFollowUpRecordTimes.getPayTime() != null)
                || (operationType == 3 && custFollowUpRecordTimes.getCostTime() != null))) {
            log.error("已存在第一次记录，custFollowUpRecordTimes：{}", JSONUtil.toJsonStr(custFollowUpRecordTimes));
            return;
        }

        //当前操作状态
        Integer followStatus = operationType == 1 ? CustfollowStatusEnum.OPEN.getCode() : operationType == 2 ? CustfollowStatusEnum.PAY.getCode() : CustfollowStatusEnum.COST.getCode();

        CustFollowUpRecord custFollowUpRecord = baseMapper.selectById(customerInfo.getFollowUpId());
        //允许从充值到消耗，不能从消耗到充值。允许直接有消耗 没有开户（是客户钱包对应的广告账户的话，没有开户动作）
        //状态只能升 不允许降
        if (custFollowUpRecord.getFollowStatus() < followStatus) {
            //更新商机状态
            custFollowUpRecord.setFollowStatus(followStatus);
            baseMapper.updateById(custFollowUpRecord);

            //流转记录
            if (followStatus != 1) {
                //开户时才有操作人
                custFollowUpRecord.setCreateBy(null);
            }
            String remark = REMARK_PREFIX + CustfollowStatusEnum.getByCode(followStatus).getMsg();
            this.saveCirculationRecord(custFollowUpRecord, date, remark);
        }

        //新增|修改商机时间表
        if (custFollowUpRecordTimes == null) {
            custFollowUpRecordTimes = new CustFollowUpRecordTimes();
        }

        String dayStr = DateUtil.formatDate(date);
        if (operationType == 1) {
            custFollowUpRecordTimes.setOpenTime(dayStr);
        } else if (operationType == 2) {
            custFollowUpRecordTimes.setPayTime(dayStr);
        } else {
            custFollowUpRecordTimes.setCostTime(dayStr);
        }
        custFollowUpRecordTimes.setFollowUpId(custFollowUpRecord.getId());
        custFollowUpRecordTimesMapper.insertOrUpdate(custFollowUpRecordTimes);
    }


    /**
     * 保存流转记录
     * @param custFollowUpRecord
     */
    public void saveCirculationRecord(CustFollowUpRecord custFollowUpRecord, Date date, String remark) {
        CustFollowUpRecordCirculation custFollowUpRecordCirculation = new CustFollowUpRecordCirculation();
        custFollowUpRecordCirculation.setFollowUpId(custFollowUpRecord.getId());
        custFollowUpRecordCirculation.setRemark(remark);
        custFollowUpRecordCirculation.setCreateTime(date);
        custFollowUpRecordCirculation.setCreateBy(custFollowUpRecord.getCreateBy());
        custFollowUpRecordCirculationMapper.insert(custFollowUpRecordCirculation);
    }

    @Override
    public void syncStateByBuildCust(String custId, Long id) {
        if (StringUtils.isBlank(custId) || id == null) {
            return;
        }

        CustFollowUpRecord record = baseMapper.selectById(id);

        //广告账户表查最早开户时间
        Date openTime = advertiserAcctInfoMapper.queryMinBuildTimeByCust(custId);

        //交易记录、二代交易记录查最早支付时间
        Date payTime1 = transRecordMapper.queryMinBuildTimeByCust(custId);
        Date payTime2 = transRecordOceanSecondaryMapper.queryMinBuildTimeByCust(custId);

        //消耗表查最早消耗日期
        String costDate = oceanConsumeReportService.queryMinBuildTimeByCust(custId);

        //检查当前商机状态 并刷新状态+流转记录+记录时间
        this.checkStausAndRefresh(record, openTime, payTime1, payTime2, costDate);
    }

    /**
     * 检查当前商机状态 并刷新状态+流转记录+记录时间
     * @param record   商机信息
     * @param openTime 开户时间
     * @param payTime1 最早交易时间（一代）
     * @param payTime2 最早交易时间（二代）
     * @param costDate 最早消耗时间
     */
    @Transactional(rollbackFor = Exception.class)
    public void checkStausAndRefresh(CustFollowUpRecord record, Date openTime, Date payTime1, Date payTime2, String costDate) {
        // 合并两个支付时间，取较早的时间
        Date payTime = null;
        if (payTime1 != null && payTime2 != null) {
            payTime = payTime1.before(payTime2) ? payTime1 : payTime2;
        } else if (payTime1 != null) {
            payTime = payTime1;
        } else {
            payTime = payTime2;
        }

        // 将时间转换为Date类型进行比较
        Date costTime = null;
        if (costDate != null) {
            try {
                costTime = Date.from(java.time.LocalDate.parse(costDate).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
            } catch (Exception e) {
                log.warn("解析消耗时间失败: {}", costDate);
            }
        }

        // 创建时间状态映射并按时间排序
        TreeMap<Date, Integer> timeToStatusMap = new TreeMap<>();
        if (openTime != null) {
            timeToStatusMap.put(openTime, CustfollowStatusEnum.OPEN.getCode());
        }
        if (payTime != null) {
            timeToStatusMap.put(payTime, CustfollowStatusEnum.PAY.getCode());
        }
        if (costTime != null) {
            timeToStatusMap.put(costTime, CustfollowStatusEnum.COST.getCode());
        }

        if (CollectionUtil.isEmpty(timeToStatusMap)) {
            return;
        }

        // 按时间顺序逐步更新状态，确保状态递增
        Integer currentStatus = record.getFollowStatus();
        Integer maxReachableStatus = currentStatus;

        //流转记录
        List<CustFollowUpRecordCirculation> circulationList = new ArrayList<>();

        for (Map.Entry<Date, Integer> entry : timeToStatusMap.entrySet()) {
            Integer status = entry.getValue();

            //开始前的状态，用来判断有没有发生状态变化
            Integer startStatus = maxReachableStatus;

            // 检查状态是否可以升级（遵循顺序规则）
            if (status == CustfollowStatusEnum.OPEN.getCode() && currentStatus == CustfollowStatusEnum.START.getCode()) {
                maxReachableStatus = Math.max(maxReachableStatus, CustfollowStatusEnum.OPEN.getCode());
            } else if (status == CustfollowStatusEnum.PAY.getCode() && maxReachableStatus < CustfollowStatusEnum.PAY.getCode()) {
                maxReachableStatus = Math.max(maxReachableStatus, CustfollowStatusEnum.PAY.getCode());
            } else if (status == CustfollowStatusEnum.COST.getCode() && maxReachableStatus < CustfollowStatusEnum.COST.getCode()) {
                maxReachableStatus = Math.max(maxReachableStatus, CustfollowStatusEnum.COST.getCode());
            }

            String str = REMARK_PREFIX + CustfollowStatusEnum.getByCode(maxReachableStatus).getMsg();

            //判断有没有发生状态变化，有的话记录流转记录
            if (maxReachableStatus != startStatus) {
                circulationList.add(new CustFollowUpRecordCirculation(record.getId(), str, entry.getKey()));
            }
        }

        // 保存流转记录
        if (CollectionUtil.isNotEmpty(circulationList)) {
            custFollowUpRecordCirculationMapper.insert(circulationList);
        }

        //更新时间记录
        CustFollowUpRecordTimes custFollowUpRecordTimes = custFollowUpRecordTimesMapper.selectOne(new LambdaQueryWrapper<CustFollowUpRecordTimes>().eq(CustFollowUpRecordTimes::getFollowUpId, record.getId()));
        if (custFollowUpRecordTimes == null) {
            custFollowUpRecordTimes = new CustFollowUpRecordTimes();
            custFollowUpRecordTimes.setFollowUpId(record.getId());
        }
        custFollowUpRecordTimes.setOpenTime(openTime != null ? DateUtil.formatDate(openTime) : null);
        custFollowUpRecordTimes.setPayTime(payTime != null ? DateUtil.formatDate(openTime) : null);
        custFollowUpRecordTimes.setCostTime(costDate);
        custFollowUpRecordTimesMapper.insertOrUpdate(custFollowUpRecordTimes);

        // 更新状态
        if (maxReachableStatus > currentStatus) {
            CustFollowUpRecord updateRecord = new CustFollowUpRecord();
            updateRecord.setId(record.getId());
            updateRecord.setFollowStatus(maxReachableStatus);
            baseMapper.updateById(updateRecord);
        }
    }


    @Override
    public List<CustFollowUpRecordCirculationRespVo> circulationList(Long id) {
        List<CustFollowUpRecordCirculation> circulationList = custFollowUpRecordCirculationMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecordCirculation>()
                .eq(CustFollowUpRecordCirculation::getFollowUpId, id)
                .orderByDesc(CustFollowUpRecordCirculation::getCreateTime)
        );
        if (CollectionUtil.isEmpty(circulationList)) {
            return Collections.EMPTY_LIST;
        }

        List<String> userIds = circulationList.stream().map(CustFollowUpRecordCirculation::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userNameMap = CollectionUtil.isNotEmpty(userIds) ? sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName)) : Collections.EMPTY_MAP;


        List<CustFollowUpRecordCirculationRespVo> respVos = BeanUtil.copyToList(circulationList, CustFollowUpRecordCirculationRespVo.class);
        respVos.forEach(x -> {
            x.setCreateByName(userNameMap.getOrDefault(x.getCreateBy(), "系统"));
        });
        return respVos;
    }

    @Override
    public void refreshTime() {

        //3分钟频控
        if (redisUtils.exists(RedisKeyConstant.BUSINESS_REFRESH_LOCK_KEY)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "3分钟后再刷新");
        }

        //刷新开户、充值时间
        List<CustFollowUpRecord> recordList = baseMapper.selectList(Wrappers.emptyWrapper()).stream().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(recordList)) {
            log.error("商机为空");
            return;
        }

        List<Long> ids = recordList.stream().map(CustFollowUpRecord::getId).distinct().collect(Collectors.toList());

        //商机-<客户id列表>
        Map<Long, List<String>> custIdMap = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>().in(CustomerInfo::getFollowUpId, ids)).stream().collect(Collectors.groupingBy(CustomerInfo::getFollowUpId, Collectors.mapping(CustomerInfo::getId, Collectors.toList())));
        if (CollectionUtil.isEmpty(custIdMap)) {
            log.error("客户未绑定商机");
            return;
        }
        List<String> custIds = custIdMap.values().stream().flatMap(List::stream).collect(Collectors.toList());

        //广告账户表查最早开户时间
        Map<Long, Date> openTimeMap = this.findMinTimeByFollowUpId(custIdMap, advertiserAcctInfoMapper.queryMinBuildTimeByCustList(custIds));

        //交易记录、二代交易记录查最早支付时间
        Map<Long, Date> payTimeMap1 = this.findMinTimeByFollowUpId(custIdMap, transRecordMapper.queryMinBuildTimeByCustList(custIds));
        Map<Long, Date> payTimeMap2 = this.findMinTimeByFollowUpId(custIdMap, transRecordOceanSecondaryMapper.queryMinBuildTimeByCustList(custIds));

        for (CustFollowUpRecord record : recordList) {
            Long id = record.getId();
            if (!custIdMap.containsKey(id)) {
                //没绑客户的商机跳过
                continue;
            }
            //检查当前商机状态 并刷新状态+流转记录+记录时间
            this.checkStausAndRefresh(record, openTimeMap.get(id), payTimeMap1.get(id), payTimeMap2.get(id), null);
        }

        redisUtils.set(RedisKeyConstant.BUSINESS_REFRESH_LOCK_KEY, "1", 60 * 3);
        redisUtils.set(RedisKeyConstant.BUSINESS_REFRESH_TIME_KEY, DateUtil.now());
    }


    /**
     * 找出每个商机对应的最小时间
     * @param custIdMap       商机-客户列表
     * @param custMinDateList 客户-最小时间
     * @return
     */
    public Map<Long, Date> findMinTimeByFollowUpId(Map<Long, List<String>> custIdMap, List<CustMinDateRespVo> custMinDateList) {
        if (CollectionUtil.isEmpty(custMinDateList)) {
            return Collections.EMPTY_MAP;
        }

        // 预先构建客户ID到时间的映射
        Map<String, Date> custTimeMap = new HashMap<>();
        Date currentTime = null;
        for (CustMinDateRespVo vo : custMinDateList) {
            String custId = vo.getCustId();
            currentTime = vo.getMinTime();

            if (!custTimeMap.containsKey(custId) ||
                    (currentTime != null && currentTime.before(custTimeMap.get(custId)))) {
                custTimeMap.put(custId, currentTime);
            }
        }

        Map<Long, Date> result = new HashMap<>();
        List<String> custIds = null;
        for (Map.Entry<Long, List<String>> entry : custIdMap.entrySet()) {
            Long key = entry.getKey();
            custIds = entry.getValue();

            Date minTime = null;
            for (String custId : custIds) {
                Date time = custTimeMap.get(custId);
                if (time != null && (minTime == null || time.before(minTime))) {
                    minTime = time;
                }
            }

            result.put(key, minTime);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enterPublic() {
        //初步建联+离职+不在公共池
        List<CustFollowUpRecord> custFollowUpRecordList = baseMapper.enterPublicList();
        if (CollectionUtil.isEmpty(custFollowUpRecordList)) {
            return;
        }

        //更新状态进公海池
        custFollowUpRecordList.forEach(x -> x.setIsPublic(0));
        baseMapper.updateById(custFollowUpRecordList);

        Date date = new Date();
        List<CustFollowUpRecordCirculation> list = new ArrayList<>();
        CustFollowUpRecordCirculation recordCirculation = null;
        for (CustFollowUpRecord custFollowUpRecord : custFollowUpRecordList) {
            recordCirculation = new CustFollowUpRecordCirculation();
            recordCirculation.setFollowUpId(custFollowUpRecord.getId());
            recordCirculation.setRemark("员工离职，商机转入公海池");
            recordCirculation.setCreateTime(date);
            list.add(recordCirculation);
        }

        //保存流转记录
        custFollowUpRecordCirculationMapper.insert(list);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean claimRecord(CustFollowUpClaimReqVo param) {
        CustFollowUpRecord custFollowUpRecord = baseMapper.selectById(param.getId());
        if (custFollowUpRecord == null || custFollowUpRecord.getFollowStatus() != CustfollowStatusEnum.START.getCode() || !ObjectUtil.equal(custFollowUpRecord.getIsPublic(), 0)) {
            return false;
        }

        param.setRemark(StringUtils.isNotBlank(param.getRemark()) ? param.getRemark() : "");

        custFollowUpRecord.setResponId(param.getUserId());
        custFollowUpRecord.setIsPublic(1);
        baseMapper.updateById(custFollowUpRecord);

        CustFollowUpRecordCirculation recordCirculation = new CustFollowUpRecordCirculation();
        recordCirculation.setFollowUpId(custFollowUpRecord.getId());
        recordCirculation.setRemark("认领线索，线索转为商机\n备注信息：" + param.getRemark());
        recordCirculation.setFiles(CollectionUtil.isNotEmpty(param.getFiles()) ? param.getFiles().stream().collect(Collectors.joining(",")) : null);
        recordCirculation.setCreateTime(new Date());
        recordCirculation.setCreateBy(param.getUserId());
        custFollowUpRecordCirculationMapper.insert(recordCirculation);

        return true;
    }
}
