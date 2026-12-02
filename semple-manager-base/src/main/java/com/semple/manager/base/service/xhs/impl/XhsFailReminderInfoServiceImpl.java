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
package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.bean.xhs.XhsConsumeReport;
import com.semple.manager.base.bean.xhs.XhsFailReminderDetailInfo;
import com.semple.manager.base.bean.xhs.XhsFailReminderInfo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsFailReminderDetailInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsFailReminderInfoMapper;
import com.semple.manager.base.service.xhs.XhsAdvertiserAcctInfoService;
import com.semple.manager.base.service.xhs.XhsConsumeReportService;
import com.semple.manager.base.service.xhs.XhsFailReminderInfoService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.PageReqVo;
import com.semple.manager.base.vo.req.xhs.XhsFailReminderInfoDetailPageReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsBrandUserIdRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoDetailPageRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoNotifyRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoPageRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.scheduler.TaskScheduler;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 服务实现类
 * 小红书不达标提醒
 *
 * @author zengzhewen
 * @since 2026-03-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class XhsFailReminderInfoServiceImpl extends ServiceImpl<XhsFailReminderInfoMapper, XhsFailReminderInfo> implements XhsFailReminderInfoService {

    private final SysUserMapper sysUserMapper;

    private final XhsFailReminderDetailInfoMapper xhsFailReminderDetailInfoMapper;

    private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final XhsAdvertiserAcctInfoService xhsAdvertiserAcctInfoService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final XhsConsumeReportService xhsConsumeReportService;

    private final BaseConfig baseConfig;

    private final RedisUtils redisUtils;

    private TaskScheduler taskScheduler = null;

    private final FeiShuImFeignService feiShuImFeignService;

    @Override
    public Boolean submit(XhsFailReminderInfo param) {

        //加redis锁
        if (redisUtils.exists(RedisKeyConstant.XhsFailReminderLock)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "上一个还没执行结束，请等待后再执行");
        }
        redisUtils.set(RedisKeyConstant.XhsFailReminderLock, "1", 60);

        List<String> subjectNameList = StringUtils.isNotBlank(param.getSubjectNames()) ? Arrays.asList(param.getSubjectNames().split("\\r?\\n")).stream().map(x -> x.trim()).filter(x -> StringUtils.isNotBlank(x)).collect(Collectors.toList()) : Collections.EMPTY_LIST;

        //参数校验
        if (StringUtils.isAnyBlank(param.getRuleName(), param.getSubjectNames(), param.getReminderDays(), param.getReminderTime(), param.getReminderUserTypes())
                || subjectNameList.size() == 0
                || param.getRuleName().length() > 30
                || param.getTriggerAmount().compareTo(BigDecimal.ZERO) <= 0
                || (param.getReminderUserTypes().indexOf("2") != -1 && CollectionUtils.isEmpty(param.getReminderUserList()))) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR);
        }
        param.setSubjectNames(subjectNameList.stream().collect(Collectors.joining(",")));

        if (taskScheduler == null) {
            taskScheduler = new TaskScheduler(1);
        }

        //规则状态校验，只有未开始可以编辑、删除
        if (param.getId() != null) {
            Integer status = this.validStatus(param.getId());
            if (status == 3) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已结束状态不允许编辑");
            }

            //编辑时 关闭该规则任务
            taskScheduler.cancelTaskByKey(String.valueOf(param.getId()));
        }

        if (param.getReminderUserTypes().indexOf("2") != -1) {
            param.setReminderUsers(param.getReminderUserList().stream().collect(Collectors.joining(",")));
        }


        //调用子账户列表api，获取最新的主账户名称
        List<String> companyNameList = xhsAdvertiserAcctInfoService.queryXhsBrandUserInfo().stream().map(XhsBrandUserIdRespVo::getCompanyName).distinct().collect(Collectors.toList());
//        Map<String, String> brandUserIdMap = new HashMap<String, String>() {{
//            put("测试主体1", "111");
//            put("测试主体2", "222");
//            put("测试主体3", "333");
//            put("测试主体4", "444");
//            put("测试主体5", "555");
//            put("测试主体6", "666");
//            put("测试主体7", "777");
//            put("测试主体8", "888");
//            put("测试主体9", "999");
//        }};

        //未匹配上的主体名称
        List<String> excludeSubjectName = new ArrayList<>();
        for (String subjectName : subjectNameList) {
            if (!companyNameList.contains(subjectName)) {
                excludeSubjectName.add(subjectName);
            }
        }

        if (CollectionUtil.isNotEmpty(excludeSubjectName)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "部分主体名称不存在，请确保主体名称是否已更换，主体名称：" + excludeSubjectName.stream().collect(Collectors.joining(",")));
        }

        /*//保证名称和id顺序一致
        List<String> subjectIdList = subjectNameList.stream().map(x -> brandUserIdMap.get(x).stream().collect(Collectors.joining("_"))).collect(Collectors.toList());

        param.setSubjectIds(subjectIdList.stream().collect(Collectors.joining(",")));*/

        //校验同一个主体，同一个触发条件，只能存在一个于一个未开始或进行中的规则中
        List<String> excludeNames = new ArrayList<>();
        for (String subjectName : subjectNameList) {
            if (!checkRepeat(subjectName, param.getId())) {
                excludeNames.add(subjectName);
            }
        }

        if (CollectionUtil.isNotEmpty(excludeNames)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), excludeNames + " 在其他规则中已存在，请编辑后再保存");
        }

        param.setOverTime(this.getLastDayOfCurrentOrNextMonth());
        this.saveOrUpdate(param);

        //重新计算定时任务
        List<String> effectiveTimes = this.timeList(param).stream().filter(x -> x.compareTo(DateUtil.now()) > 0).collect(Collectors.toList());
        param.setEffectiveTimeList(effectiveTimes);
        if (CollectionUtil.isNotEmpty(effectiveTimes)) {

            //线程扩容
            taskScheduler.increasePoolSize(taskScheduler.getEffectiveSize() + effectiveTimes.size());
            log.info("提交任务，触发小红书不达标提醒定时任务");
            this.executeTask(param);
        }
        //清除redis锁
        redisUtils.delete(RedisKeyConstant.XhsFailReminderLock);

        return true;
    }


    /**
     * 获取当前月份或下个月份的最后一天日期
     * 如果当前月份是奇数，返回下个月的最后一天；如果是偶数，返回当月的最后一天
     * @return java.lang.String 格式为 yyyy-MM-dd 的日期字符串
     * @author aofaming
     * @date 2026/3/24
     */
    public String getLastDayOfCurrentOrNextMonth() {
        LocalDate currentDate = LocalDate.now();
        int currentMonth = currentDate.getMonthValue();

        // 判断月份是奇数还是偶数
        if (currentMonth % 2 != 0) {
            // 奇数月份，月份 +1
            currentDate = currentDate.plusMonths(1);
        }

        // 获取该月份的最后一天
        LocalDate lastDay = currentDate.withDayOfMonth(currentDate.lengthOfMonth());

        // 返回 yyyy-MM-dd 格式的日期字符串
        return lastDay.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }


    /**
     * 校验 同一个主体，同一个触发条件，只能存在一个于一个未开始或进行中的规则中
     * @param subjectName
     * @return true:无重复  false:重复
     */
    public boolean checkRepeat(String subjectName, Long id) {
        String today = DateUtil.today();
        List<XhsFailReminderInfo> xhsFailReminderInfoList = baseMapper.selectList(new LambdaQueryWrapper<XhsFailReminderInfo>().gt(XhsFailReminderInfo::getOverTime, today).ne(id != null, XhsFailReminderInfo::getId, id));
        if (CollectionUtil.isEmpty(xhsFailReminderInfoList)) {
            return true;
        }
        for (XhsFailReminderInfo failReminderInfo : xhsFailReminderInfoList) {
            if (Arrays.asList(failReminderInfo.getSubjectNames().split(",")).contains(subjectName)) {
                return false;
            }
        }
        return true;
    }


    @Override
    public Page<XhsFailReminderInfoPageRespVo> page(PageReqVo reqVo, Long corporateId) {
        Page<XhsFailReminderInfoPageRespVo> respVoPage = baseMapper.pageRecord(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), corporateId);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }

        Map<String, String> userNameMap = sysUserMapper.selectList(null).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        //查询规则已触发提醒记录
        List<Long> ids = respVoPage.getRecords().stream().map(XhsFailReminderInfoPageRespVo::getId).collect(Collectors.toList());
        Map<Long, Long> reminderCountMap = xhsFailReminderDetailInfoMapper.selectList(new LambdaQueryWrapper<XhsFailReminderDetailInfo>().in(XhsFailReminderDetailInfo::getReminderId, ids)).stream().collect(Collectors.groupingBy(XhsFailReminderDetailInfo::getReminderId, Collectors.mapping(XhsFailReminderDetailInfo::getId, Collectors.counting())));

        String str1 = "双月累计消耗未达到%s万";
        String str2 = "双月%s月%s%s";
        for (XhsFailReminderInfoPageRespVo record : respVoPage.getRecords()) {
            record.setSubjectNameList(Arrays.asList(record.getSubjectNames().split(",")));
            record.setTriggerAmountStr(String.format(str1, record.getTriggerAmount().setScale(2, RoundingMode.HALF_UP).toPlainString()));
            String days = Arrays.asList(record.getReminderDays().split(",")).stream().map(x -> x + "号").collect(Collectors.joining("、"));
            record.setReminderTimeStr(String.format(str2, record.getReminderTimeType() == 1 ? "每" : "第2", days, record.getReminderTime()));
            record.setCreateName(userNameMap.get(record.getCreateBy()));
            record.setStatus(record.getOverTime().compareTo(DateUtil.today()) < 0 ? 3 : !reminderCountMap.containsKey(record.getId()) ? 1 : 2);

            String reminderUserStr = "";
            if (record.getReminderUserTypes().indexOf("1") != -1) {
                reminderUserStr = reminderUserStr.concat("客户负责人");
            }
            if (record.getReminderUserTypes().indexOf("2") != -1) {
                if (StringUtils.isNotBlank(reminderUserStr)) {
                    reminderUserStr = reminderUserStr.concat(",");
                }
                reminderUserStr = reminderUserStr.concat(Arrays.asList(record.getReminderUsers().split(",")).stream().map(x -> userNameMap.get(x)).collect(Collectors.joining(",")));
            }
            record.setReminderUserStr(reminderUserStr);
        }
        return respVoPage;
    }


    /**
     * 查询规则状态 （1：未开始  2：进行中  3：已结束）
     * @param id
     * @param overTime
     * @return
     */
    public Integer queryRuleStatus(Long id, String overTime) {
        if (overTime.compareTo(DateUtil.today()) < 0) {
            return 3;
        }
        Long count = xhsFailReminderDetailInfoMapper.selectCount(new LambdaQueryWrapper<XhsFailReminderDetailInfo>().eq(XhsFailReminderDetailInfo::getReminderId, id));
        return count == 0 ? 1 : 2;
    }


    /**
     * 规则状态校验，只有未开始可以编辑、删除
     * @param id
     * @return 1：未开始  2：进行中  3：已结束）
     */
    public Integer validStatus(Long id) {
        //规则状态校验，只有未开始可以编辑、删除
        XhsFailReminderInfo xhsFailReminderInfo = baseMapper.selectById(id);
        return this.queryRuleStatus(id, xhsFailReminderInfo.getOverTime());
    }


    @Override
    public Boolean remove(Long id) {
        Integer status = this.validStatus(id);
        if (status != 1) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "进行中、已结束状态不允许编辑");
        }

        //编辑时 关闭该规则任务
        if (taskScheduler != null) {
            taskScheduler.cancelTaskByKey(String.valueOf(id));
        }

        return baseMapper.deleteById(id) > 0;
    }


    @Override
    public Page<XhsFailReminderInfoDetailPageRespVo> detailPage(XhsFailReminderInfoDetailPageReqVo reqVo) {
        Page<XhsFailReminderDetailInfo> detailInfoPage = xhsFailReminderDetailInfoMapper.selectPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), new LambdaQueryWrapper<XhsFailReminderDetailInfo>()
                .eq(XhsFailReminderDetailInfo::getReminderId, reqVo.getReminderId())
                .eq(StringUtils.isNotBlank(reqVo.getTriggerTime()), XhsFailReminderDetailInfo::getTriggerTime, reqVo.getTriggerTime())
                .like(StringUtils.isNotBlank(reqVo.getCustId()), XhsFailReminderDetailInfo::getCustIds, reqVo.getCustId())
                .orderByDesc(XhsFailReminderDetailInfo::getCreateTime)
        );
        if (CollectionUtil.isEmpty(detailInfoPage.getRecords())) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        List<XhsFailReminderInfoDetailPageRespVo> list = BeanUtil.copyToList(detailInfoPage.getRecords(), XhsFailReminderInfoDetailPageRespVo.class);
        List<String> custIdList = list.stream().map(XhsFailReminderInfoDetailPageRespVo::getCustIds)
                .filter(StringUtils::isNotEmpty)
                .flatMap(custIds -> Arrays.stream(custIds.split(",")))
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());

        List<CustomerInfo> customerInfoList = CollectionUtil.isNotEmpty(custIdList) ? customerInfoMapper.selectBatchIds(custIdList) : Collections.EMPTY_LIST;
        //客户id-客户名称
        Map<String, String> custNameMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        //客户id-负责人id
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));
        //负责人id列表
        List<String> responseIds = custResponseMap.values().stream().collect(Collectors.toList());
        //负责人id-负责人名称
        Map<String, String> userNameMap = CollectionUtil.isNotEmpty(responseIds) ? sysUserMapper.selectBatchIds(responseIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName)) : Collections.EMPTY_MAP;

        list.forEach(x -> {
            x.setCustAndResponseList(Arrays.stream(x.getCustIds().split(",")).filter(c -> custNameMap.containsKey(c)).map(cid -> custNameMap.get(cid) + "/" + userNameMap.get(custResponseMap.get(cid))).collect(Collectors.toList()));
            x.setTriggerTimeStr(DateUtil.format(x.getTriggerTime(), "yyyy-MM-dd HH:mm"));
        });

        Page<XhsFailReminderInfoDetailPageRespVo> pageVo = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        pageVo.setTotal(detailInfoPage.getTotal());
        pageVo.setRecords(list);
        return pageVo;
    }


    @Override
    public List<String> detailTimeSelect(Long id) {
        List<XhsFailReminderDetailInfo> detailInfoList = xhsFailReminderDetailInfoMapper.selectList(new LambdaQueryWrapper<XhsFailReminderDetailInfo>().eq(XhsFailReminderDetailInfo::getReminderId, id));
        if (CollectionUtil.isEmpty(detailInfoList)) {
            return Collections.EMPTY_LIST;
        }
        return detailInfoList.stream().map(x -> DateUtil.format(x.getTriggerTime(), "yyyy-MM-dd HH:mm:ss")).sorted().distinct().collect(Collectors.toList());
    }

    /**
     * 服务重启后检查配置
     */
    @PostConstruct
    public void start() {
        log.info("服务启动执行-检查小红书不达标提醒规则");

        //筛选未结束的单子
        List<XhsFailReminderInfo> failReminderInfoList = baseMapper.selectList(new LambdaQueryWrapper<XhsFailReminderInfo>().gt(XhsFailReminderInfo::getOverTime, DateUtil.today()));
        if (CollectionUtil.isEmpty(failReminderInfoList)) {
            return;
        }

        //筛选已过最后一次执行时间的单子
        List<String> effectiveTimes = null;
        String now = DateUtil.now();
        for (XhsFailReminderInfo reminderInfo : failReminderInfoList) {
            //未执行的有效时间
            effectiveTimes = this.timeList(reminderInfo).stream().filter(x -> x.compareTo(now) > 0).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(effectiveTimes)) {
                continue;
            }

            reminderInfo.setEffectiveTimeList(effectiveTimes);
        }

        int totalSize = failReminderInfoList.stream()
                .filter(x -> CollectionUtil.isNotEmpty(x.getEffectiveTimeList()))
                .mapToInt(item -> item.getEffectiveTimeList().size())
                .sum();
        if (totalSize == 0) {
            return;
        }

        try {
            Thread.sleep(30);

            taskScheduler = new TaskScheduler(totalSize);

            failReminderInfoList.forEach(x -> this.executeTask(x));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 执行
     * @param xhsFailReminderInfo
     */
    public void executeTask(XhsFailReminderInfo xhsFailReminderInfo) {
        if (CollectionUtil.isEmpty(xhsFailReminderInfo.getEffectiveTimeList())) {
            return;
        }

        Runnable task = () -> {

            log.info("触发小红书不达标提醒定时任务");

            // 获取本双月第1天日期
            String startTime = this.getFirstDayOfMonth(DateUtil.now()).substring(0, 10);
            Date now = DateUtil.parseDateTime(DateUtil.now());
            //当前时间的前一天，就是统计结束日期
            String endTime = DateUtil.formatDateTime(DateUtil.yesterday()).substring(0, 10);

            List<String> subjectNameList = Arrays.asList(xhsFailReminderInfo.getSubjectNames().split(","));

            /*//主体名称-广告主id列表
            Map<String, List<String>> subjectMap = new HashMap<>();
            //广告主id-主体名称
            Map<String, String> subjectNameMap = new HashMap<>();

            List<String> childIdList = null;
            List<String> subjectIdList = Arrays.asList(xhsFailReminderInfo.getSubjectIds().split(","));

            for (int i = 0; i < subjectNameList.size(); i++) {
                childIdList = Arrays.asList(subjectIdList.get(i).split("_"));
                subjectMap.put(subjectNameList.get(i), childIdList);
                for (String childId : childIdList) {
                    subjectNameMap.put(childId, subjectNameList.get(i));
                }
            }

            List<String> subjectIds = subjectMap.values().stream().flatMap(List::stream).distinct().collect(Collectors.toList());
*/
            // 查询时间段内的消耗，是否达到设定标准，开户主体-消耗金额
            Map<String, BigDecimal> sumFeeMap = xhsConsumeReportService.getSumFee(subjectNameList, startTime, endTime).stream().collect(Collectors.groupingBy(XhsConsumeReport::getOpenSubject, Collectors.mapping(XhsConsumeReport::getFee, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
            log.info("消耗查询结果：{}", JSONUtil.toJsonStr(sumFeeMap));
            subjectNameList.forEach(x -> {
                if (!sumFeeMap.containsKey(x)) {
                    sumFeeMap.put(x, BigDecimal.ZERO);
                }
            });

            //查询主体名称——投放账户id列表
            Map<String, List<Long>> companyAdvertiserIdMap = xhsAdvertiserAcctInfoService.queryXhsBrandUserInfo().stream().collect(Collectors.groupingBy(XhsBrandUserIdRespVo::getCompanyName, Collectors.mapping(XhsBrandUserIdRespVo::getAdvertiserId, Collectors.toList())));

            //间隔时间
            long dayCount = ChronoUnit.DAYS.between(LocalDate.parse(startTime, DATE_FORMATTER), LocalDate.parse(endTime, DATE_FORMATTER)) + 1;

            List<XhsFailReminderInfoNotifyRespVo> notifyRespVoList = new ArrayList<>();
            XhsFailReminderInfoNotifyRespVo notifyRespVo = null;

            for (Map.Entry<String, BigDecimal> entry : sumFeeMap.entrySet()) {
                if (entry.getValue().compareTo(xhsFailReminderInfo.getTriggerAmount().multiply(new BigDecimal("10000"))) >= 0) {
                    log.info("{} 满足限制的不达标金额：{}", entry.getKey(), entry.getValue().toPlainString());
                    continue;
                }

                notifyRespVo = new XhsFailReminderInfoNotifyRespVo();
                notifyRespVo.setReminderId(xhsFailReminderInfo.getId());
                notifyRespVo.setTriggerTime(now);
                notifyRespVo.setCorporateId(xhsFailReminderInfo.getCorporateId());
                notifyRespVo.setRuleName(xhsFailReminderInfo.getRuleName());
                notifyRespVo.setSubjectName(entry.getKey());
                notifyRespVo.setTotalCost(entry.getValue());
                notifyRespVo.setAverageCost(entry.getValue().divide(new BigDecimal(dayCount), 2, RoundingMode.HALF_EVEN));
                //构建通知信息
                this.buildNotifyInfo(companyAdvertiserIdMap.get(entry.getKey()), xhsFailReminderInfo, notifyRespVoList, notifyRespVo);
            }

            log.info("通知信息：{}", JSONUtil.toJsonStr(notifyRespVoList));
            if (CollectionUtil.isEmpty(notifyRespVoList)) {
                return;
            }

            //写入记录到数据库
            List<XhsFailReminderDetailInfo> detailInfos = BeanUtil.copyToList(notifyRespVoList, XhsFailReminderDetailInfo.class);
            //这里去重，每个接收人都一套记录，这里去重处理
            Map<String, XhsFailReminderDetailInfo> infoMap = detailInfos.stream().collect(Collectors.toMap(item -> item.getReminderId() + "#" + item.getSubjectName(), Function.identity(), (x1, x2) -> x1));
            detailInfos = infoMap.values().stream().collect(Collectors.toList());
            xhsFailReminderDetailInfoMapper.insert(detailInfos);

            //上传不达标提醒，发送飞书消息
            notifyRespVoList.forEach(x -> {
                x.setTriggerTimeStr(DateUtil.format(x.getTriggerTime(), "yyyy-MM-dd HH:mm"));
                x.setTotalCostStr(x.getTotalCost().setScale(2, RoundingMode.HALF_UP).toPlainString());
                x.setAverageCostStr(x.getAverageCost().setScale(2, RoundingMode.HALF_UP).toPlainString());
            });
            Map<String, List<XhsFailReminderInfoNotifyRespVo>> groupByUserIdMap = notifyRespVoList.stream().collect(Collectors.groupingBy(XhsFailReminderInfoNotifyRespVo::getUserId));
            groupByUserIdMap.forEach((k, v) -> {
                this.sendFeishuMsg(v);
            });
        };

        // 转换为 LocalDateTime 列表
        List<LocalDateTime> timeList = xhsFailReminderInfo.getEffectiveTimeList().stream()
                .filter(Objects::nonNull)
                .map(str -> LocalDateTime.parse(str, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .collect(Collectors.toList());

        //执行定时任务
        taskScheduler.scheduleAtTimes(String.valueOf(xhsFailReminderInfo.getId()), task, timeList);
    }

    /**
     * 获取指定日期 双月第1天日期
     * @param dateStr
     * @return
     */
    public static String getFirstDayOfMonth(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);

        int month = dateTime.getMonthValue();
        LocalDateTime firstDay;

        if (month % 2 == 0) {
            // 偶数月，获取上个月第 1 天
            firstDay = dateTime.minusMonths(1).withDayOfMonth(1);
        } else {
            // 奇数月，获取本月第 1 天
            firstDay = dateTime.withDayOfMonth(1);
        }

        // 设置时间为 00:00:00
        firstDay = firstDay.withHour(0).withMinute(0).withSecond(0).withNano(0);

        return firstDay.format(formatter);
    }


    /**
     * 构建通知信息
     * @param campaignAccountIds  投放账户id列表
     * @param xhsFailReminderInfo 规则信息
     * @param notifyRespVoList    通知人员信息
     */
    public void buildNotifyInfo(List<Long> campaignAccountIds, XhsFailReminderInfo xhsFailReminderInfo, List<XhsFailReminderInfoNotifyRespVo> notifyRespVoList, XhsFailReminderInfoNotifyRespVo notifyRespVo) {
        List<String> campaignAccountIdList = CollectionUtil.isNotEmpty(campaignAccountIds) ? campaignAccountIds.stream().map(String::valueOf).collect(Collectors.toList()) : Collections.EMPTY_LIST;
        List<String> custIds = CollectionUtil.isNotEmpty(campaignAccountIdList) ? xhsAdvertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().in(XhsAdvertiserAcctInfo::getCampaignAccountId, campaignAccountIdList)).stream().map(XhsAdvertiserAcctInfo::getCustId).distinct().collect(Collectors.toList()) : Collections.EMPTY_LIST;
        List<CustomerInfo> customerInfos = CollectionUtil.isNotEmpty(custIds) ? customerInfoMapper.selectBatchIds(custIds) : Collections.EMPTY_LIST;
        Map<String, String> custNameMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> responsIdMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));
        List<String> responsIds = customerInfos.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
        Map<String, String> userNameMap = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectBatchIds(responsIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName)) : Collections.EMPTY_MAP;

        String custInfos = custIds.stream().map(x -> custNameMap.get(x) + "/" + userNameMap.get(responsIdMap.get(x))).collect(Collectors.joining(","));
        notifyRespVo.setCustInfos(custInfos);
        notifyRespVo.setCustIds(custIds.stream().collect(Collectors.joining(",")));

        //通知人员 客户负责人+指定人员
        List<String> userIds = new ArrayList<>();
        if (xhsFailReminderInfo.getReminderUserTypes().indexOf("1") != -1) {
            userIds.addAll(responsIds);
        }
        if (xhsFailReminderInfo.getReminderUserTypes().indexOf("2") != -1) {
            //指定指定人员
            userIds.addAll(Arrays.asList(xhsFailReminderInfo.getReminderUsers().split(",")));
        }
        userIds = userIds.stream().distinct().collect(Collectors.toList());

        userIds.forEach(x -> {
            XhsFailReminderInfoNotifyRespVo respVo = BeanUtil.copyProperties(notifyRespVo, XhsFailReminderInfoNotifyRespVo.class);
            respVo.setUserId(x);
            notifyRespVoList.add(respVo);
        });
    }


    /**
     * 发送飞书不达标提醒
     * @param list
     */
    public void sendFeishuMsg(List<XhsFailReminderInfoNotifyRespVo> list) {
        try {
            XhsFailReminderInfoNotifyRespVo notifyRespVo = list.get(0);

            String saveFileName = System.currentTimeMillis() + notifyRespVo.getUserId() + ".xlsx";
            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/txAdImportFailRecord/";
            File saveFile = new File(savePath + saveFileName);
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(list, XhsFailReminderInfoNotifyRespVo.class, outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "txAdImportFailRecord".concat("/").concat(saveFileName);
            String allPath = baseConfig.customerDownloadPath + "file/downloadfile/txAdImportFailRecord/" + saveFileName;
            FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
            // 发送飞书消息
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, notifyRespVo.getCorporateId()));
            if (!org.springframework.util.StringUtils.hasLength(tenantAccessToken)) {
                log.error("获取租户token失败{},公司id:{}", tenantAccessToken, notifyRespVo.getCorporateId());
                return;
            }
            // 获取飞书消息接收人
            LambdaQueryWrapper<SysUser> sysUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
            sysUserLambdaQueryWrapper.eq(SysUser::getDeleted, 1)
                    .eq(SysUser::getId, notifyRespVo.getUserId());
            SysUser sysUser = sysUserMapper.selectOne(sysUserLambdaQueryWrapper);
            if (sysUser == null) {
                log.error("获取用户信息失败{}", notifyRespVo.getUserId());
                return;
            }
            StringBuilder content = new StringBuilder();
            content.append("规则名称: ").append(notifyRespVo.getRuleName()).append("\n");
            content.append("不达标数据已统计完成，请点击下方按钮【下载明细】查看未达标数据").append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(notifyRespVo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "主体不达标提醒", content.toString(), "下载失败明细", tosVideoBucketDomain.concat(objectKey), false);
            log.info("小红书不规则提醒，结果：{}", JsonUtils.toJson(booleanResult));
        } catch (Exception e) {
            log.error("上传小红书不规则文件异常:", e);
        }
    }


    /**
     * 获取规则配置的执行时间列表
     * @param xhsFailReminderInfo
     * @return
     */
    public List<String> timeList(XhsFailReminderInfo xhsFailReminderInfo) {
        List<String> result = new ArrayList<>();

        Integer reminderTimeType = xhsFailReminderInfo.getReminderTimeType();
        String overTime = xhsFailReminderInfo.getOverTime();
        String reminderDays = xhsFailReminderInfo.getReminderDays();
        String reminderTime = xhsFailReminderInfo.getReminderTime();

        if (StringUtils.isBlank(overTime) || StringUtils.isBlank(reminderDays) || StringUtils.isBlank(reminderTime)) {
            return result;
        }

        // 解析提醒日期列表
        List<String> daysList = Arrays.asList(reminderDays.split(","));

        // 获取 overTime 的年月
        LocalDate overTimeDate = LocalDate.parse(overTime, DATE_FORMATTER);

        // 添加当前月份的日期
        addDatesForMonth(result, overTimeDate, daysList, reminderTime);

        // 如果 reminderTimeType 为 1，还需要加上一个月的日期
        if (reminderTimeType != null && reminderTimeType == 1) {
            // 计算上一个月
            LocalDate prevMonthDate = overTimeDate.minusMonths(1);
            addDatesForMonth(result, prevMonthDate, daysList, reminderTime);
        }


        return result.stream().sorted().collect(Collectors.toList());
    }

    private static void addDatesForMonth(List<String> result, LocalDate baseDate, List<String> daysList, String reminderTime) {
        int year = baseDate.getYear();
        int month = baseDate.getMonthValue();
        int maxDayOfMonth = YearMonth.from(baseDate).lengthOfMonth();

        for (String day : daysList) {
            try {
                int dayOfMonth = Integer.parseInt(day.trim());
                // 检查该月是否有这一天
                if (dayOfMonth > maxDayOfMonth || dayOfMonth < 1) {
                    continue;
                }
                LocalDate dateTime = LocalDate.of(year, month, dayOfMonth);
                String dateTimeStr = dateTime.format(DATE_FORMATTER) + " " + reminderTime;
                result.add(dateTimeStr);
            } catch (NumberFormatException e) {
                log.warn("日期解析失败，day:{}", day);
            }
        }
    }


}
