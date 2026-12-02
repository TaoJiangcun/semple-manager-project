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
package com.semple.manager.report.service.xhs.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.report.bean.SysUser;
import com.semple.manager.report.bean.xhs.XhsReportStockRoster;
import com.semple.manager.report.exception.ReportServiceException;
import com.semple.manager.report.mapper.SysUserMapper;
import com.semple.manager.report.mapper.xhs.XhsReportStockRosterMapper;
import com.semple.manager.report.service.xhs.XhsReportDarkSpotAssessmentService;
import com.semple.manager.report.service.xhs.XhsReportStockRosterService;
import com.semple.manager.report.vo.XhsReportStockRosterRespVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 小红书报表-存量名单 服务实现类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Service
@RequiredArgsConstructor
public class XhsReportStockRosterServiceImpl extends ServiceImpl<XhsReportStockRosterMapper, XhsReportStockRoster> implements XhsReportStockRosterService {

    private final SysUserMapper sysUserMapper;

    private final XhsReportDarkSpotAssessmentService xhsReportDarkSpotAssessmentService;

    @Override
    public Boolean submit(XhsReportStockRoster param) {
        //月份列表
        List<String> monthList = Arrays.asList(param.getMonthStr().split(",")).stream().map(x -> x.trim()).filter(x -> StringUtils.isNotBlank(x)).distinct().sorted().collect(Collectors.toList());
        if (monthList.size() != 2) {
            throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "所选月份必须是双月");
        }
        int month0 = DateUtil.parse(monthList.get(0), "yyyy-MM").month();
        int month1 = DateUtil.parse(monthList.get(1), "yyyy-MM").month();
        if (month1 % 2 != 1 || month1 - month0 != 1) {
            throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "所选月份必须是双月");
        }

        //主体名称列表
        List<String> subjectNameList = Arrays.asList(param.getSubjectName().replaceAll("[\r\n]+", ",").split(",")).stream().map(x -> x.trim()).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());

        for (String month : monthList) {
            //月份重复录入校验
            Long count = baseMapper.selectCount(new LambdaQueryWrapper<XhsReportStockRoster>().like(XhsReportStockRoster::getMonthStr, month));
            if (count > 0) {
                throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), month + "的规则已存在");
            }
        }

        param.setMonthStr(monthList.stream().collect(Collectors.joining(",")));
        param.setSubjectName(subjectNameList.stream().collect(Collectors.joining(",")));
        param.setCreateBy(param.getUserId());

        // 新建数据时，需要对月份列表里所有已过月份数据进行重新计算
        String currentMonth = DateUtil.format(new Date(), "yyyy-MM");
        monthList = monthList.stream().filter(x -> x.compareTo(currentMonth) <= 0).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(monthList)) {
            //对月份列表里所有已过月份数据进行重新计算
            xhsReportDarkSpotAssessmentService.calculateData(DateUtil.formatDate(DateUtil.yesterday()));
        }

        return baseMapper.insert(param) > 0;
    }

    @Override
    public List<XhsReportStockRosterRespVo> listRecord() {
        List<XhsReportStockRoster> stockRosterList = baseMapper.listRecord();

        if (CollectionUtil.isEmpty(stockRosterList)) {
            return Collections.EMPTY_LIST;
        }

        List<String> userIds = stockRosterList.stream().map(XhsReportStockRoster::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userMap = sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        List<XhsReportStockRosterRespVo> retList = new ArrayList<>();
        XhsReportStockRosterRespVo stockRosterRespVo = null;
        for (XhsReportStockRoster po : stockRosterList) {
            stockRosterRespVo = new XhsReportStockRosterRespVo();
            stockRosterRespVo.setId(po.getId());
            stockRosterRespVo.setName(po.getName());
            stockRosterRespVo.setCreateName(userMap.get(po.getCreateBy()));
            stockRosterRespVo.setCreateDay(po.getCreateTime());
            stockRosterRespVo.setMonthList(Arrays.asList(po.getMonthStr().split(",")).stream().map(x -> DateUtil.format(DateUtil.parse(x, "yyyy-MM"), "yyyy年M月")).collect(Collectors.toList()));
            stockRosterRespVo.setSubjectName(Arrays.asList(po.getSubjectName().split(",")));
            stockRosterRespVo.setCount(stockRosterRespVo.getSubjectName().size());
            stockRosterRespVo.setCanRemove(this.verifyCanRemove(Arrays.asList(po.getMonthStr().split(","))));

            retList.add(stockRosterRespVo);
        }

        return retList.stream().sorted(Comparator.comparing(XhsReportStockRosterRespVo::getCreateDay).reversed()).collect(Collectors.toList());
    }

    @Override
    public Boolean remove(Long id) {
        XhsReportStockRoster xhsReportStockRoster = baseMapper.selectById(id);
        if (xhsReportStockRoster == null) {
            return false;
        }

        //判断是否可删数据
        List<String> monthList = Arrays.asList(xhsReportStockRoster.getMonthStr().split(","));
        if (!this.verifyCanRemove(monthList)) {
            throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前数据不可删除");
        }

        //删除当前的是当月数据时，重新计算当前月
        if (ObjectUtil.equal(monthList.get(0), DateUtil.format(new Date(), "yyyy-MM"))) {
            //重新计算当前月
            xhsReportDarkSpotAssessmentService.calculateData(DateUtil.formatDate(DateUtil.yesterday()));
        }

        return baseMapper.deleteById(id) > 0;
    }

    /**
     * 校验是否可删除
     * 已结束的数据不可删除（最大月份已过），
     * 未开始的数据 或 最小月是当前月的数据可以删（当前月 <= 最小月份）
     * @param monthList
     * @return true：可删  false：不可删
     */
    public boolean verifyCanRemove(List<String> monthList){
        if (CollectionUtil.isEmpty(monthList)) {
            return true;
        }

        // 获取当前月份，格式为 YYYY-MM
        String currentMonth = DateUtil.format(new Date(), "yyyy-MM");

        // 获取monthList中的第一个月份
        String firstMonth = monthList.get(0);

        //已结束的数据不可删除（最大月份已过）
        if (currentMonth.compareTo(monthList.get(1)) > 0) {
            return false;
        }

        // 比较当前月份是否小于等于第一个月份
        return currentMonth.compareTo(firstMonth) <= 0;
    }
}
