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

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.SysModifyLog;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.vo.ColumnInfoVo;
import com.semple.manager.base.enums.ModifyTypeEnum;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.SysModifyLogMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.SysModifyLogService;
import com.semple.manager.base.vo.req.SysModifyLogReqVo;
import com.semple.manager.base.vo.resp.SysModifyLogRespVo;
import com.semple.manager.utils.util.DateUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 编辑日志 服务实现类
 *
 * @author zzw
 * @since 2025-05-27
 */
@Service
@Slf4j
public class SysModifyLogServiceImpl extends ServiceImpl<SysModifyLogMapper, SysModifyLog> implements SysModifyLogService {

    @Autowired(required = false)
    private HttpServletRequest request;

    @Autowired
    private SysUserMapper sysUserMapper;


    @Autowired
    private CustomerInfoMapper customerInfoMapper;

    /**
     * 忽略字段
     */
    private static final List<String> ignoreColumn = Arrays.asList("deleted,createBy,createTime,updateBy,updateTime".split(","));

    @Override
    public boolean saveLog(ModifyTypeEnum typeEnum, Long relationId, String platformId, Object before, Object after) {

        String userId = request.getHeader("userId");
        String corporateId = request.getHeader("corporateId");

        SysModifyLog sysModifyLog = new SysModifyLog();
        sysModifyLog.setCorporateId(Long.valueOf(corporateId));
        sysModifyLog.setType(typeEnum.getType());
        sysModifyLog.setRelationId(relationId);
        sysModifyLog.setPlatformId(platformId);
        sysModifyLog.setBeforeData(JSONUtil.toJsonStr(before));
        sysModifyLog.setAfterData(JSONUtil.toJsonStr(after));
        sysModifyLog.setCreateBy(userId);

        return this.save(sysModifyLog);
    }


    @Override
    public Page<SysModifyLogRespVo> pageList(SysModifyLogReqVo reqVo) {

        reqVo.setStartTime(StringUtils.isNotBlank(reqVo.getStartTime()) ? reqVo.getStartTime() + " 00:00:00" : null);
        reqVo.setEndTime(StringUtils.isNotBlank(reqVo.getEndTime()) ? reqVo.getEndTime() + " 23:59:59" : null);

        Page<SysModifyLog> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        LambdaQueryWrapper<SysModifyLog> queryWrapper = new LambdaQueryWrapper<SysModifyLog>()
                .eq(SysModifyLog::getCorporateId, reqVo.getCorporateId())
                .eq(SysModifyLog::getType, reqVo.getType())
                .eq(reqVo.getRelationId() != null, SysModifyLog::getRelationId, reqVo.getRelationId())
                .eq(StringUtils.isNotBlank(reqVo.getPlatformId()), SysModifyLog::getPlatformId, reqVo.getPlatformId())
                .eq(StringUtils.isNotBlank(reqVo.getUserId()), SysModifyLog::getCreateBy, reqVo.getUserId())
                .between(StringUtils.isNoneBlank(reqVo.getStartTime(), reqVo.getEndTime()), SysModifyLog::getCreateTime, reqVo.getStartTime(), reqVo.getEndTime())
                .orderByDesc(SysModifyLog::getCreateTime);
        Page<SysModifyLog> modifyLogPage = baseMapper.selectPage(page, queryWrapper);

        Page<SysModifyLogRespVo> pageVo = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize(), modifyLogPage.getTotal());

        if (CollectionUtil.isEmpty(modifyLogPage.getRecords())) {
            return pageVo;
        }

        List<String> userIds = modifyLogPage.getRecords().stream().map(SysModifyLog::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, SysUser> userMap = sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));

        List<SysModifyLogRespVo> sysModifyLogRespVoList = new ArrayList<>();
        SysModifyLogRespVo sysModifyLogRespVo = null;
        for (SysModifyLog record : modifyLogPage.getRecords()) {
            sysModifyLogRespVo = new SysModifyLogRespVo();
            sysModifyLogRespVo.setId(record.getId());
            sysModifyLogRespVo.setCreateTime(record.getCreateTime());
            sysModifyLogRespVo.setUserId(record.getCreateBy());
            sysModifyLogRespVo.setUserName(userMap.get(record.getCreateBy()).getUserName());
            sysModifyLogRespVo.setRelationId(record.getRelationId());
            sysModifyLogRespVo.setModifyInfoList(this.buildModifyInfo(record.getBeforeData(), record.getAfterData(), ModifyTypeEnum.getByType(reqVo.getType()).getColumnInfoVoList()));
            sysModifyLogRespVoList.add(sysModifyLogRespVo);
        }
        dataTransfer(reqVo.getType(), sysModifyLogRespVoList);
        pageVo.setRecords(sysModifyLogRespVoList);
        return pageVo;
    }


    public void dataTransfer(int type, List<SysModifyLogRespVo> sysModifyLogRespVoList) {
        if (type == 3) {
            List<String> custIds = sysModifyLogRespVoList.stream()
                    .flatMap(vo -> vo.getModifyInfoList().stream())
                    .filter(info -> "所属客户".equals(info.getColumName()))
                    .flatMap(info -> Stream.of(info.getBefore(), info.getAfter()))
                    .filter(Objects::nonNull).distinct()
                    .collect(Collectors.toList());
            Map<String, String> custMap = CollectionUtil.isNotEmpty(custIds) ? customerInfoMapper.selectBatchIds(custIds).stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName)) : Collections.EMPTY_MAP;

            List<String> useIds = sysModifyLogRespVoList.stream()
                    .flatMap(vo -> vo.getModifyInfoList().stream())
                    .filter(info -> "认领人".equals(info.getColumName()))
                    .flatMap(info -> Stream.of(info.getBefore(), info.getAfter()))
                    .filter(Objects::nonNull).distinct()
                    .collect(Collectors.toList());

            Map<String, String> userMap = CollectionUtil.isNotEmpty(useIds) ? sysUserMapper.selectBatchIds(useIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName)) : Collections.EMPTY_MAP;
            for (SysModifyLogRespVo sysModifyLogRespVo : sysModifyLogRespVoList) {
                for (SysModifyLogRespVo.ModifyInfo modifyInfo : sysModifyLogRespVo.getModifyInfoList()) {
                    if (modifyInfo.getColumName().equals("所属客户")) {
                        modifyInfo.setBefore(custMap.get(modifyInfo.getBefore()));
                        modifyInfo.setAfter(custMap.get(modifyInfo.getAfter())==null?modifyInfo.getAfter():custMap.get(modifyInfo.getAfter()));
                    }
                    if (modifyInfo.getColumName().equals("认领状态")) {
                        if (StringUtils.isNotEmpty(modifyInfo.getBefore()) && modifyInfo.getBefore().equals("1")) {
                            modifyInfo.setBefore("已认领");
                        } else if (StringUtils.isNotEmpty(modifyInfo.getBefore()) && modifyInfo.getBefore().equals("2")) {
                            modifyInfo.setBefore("未认领");
                        }

                        if (StringUtils.isNotEmpty(modifyInfo.getAfter()) && modifyInfo.getAfter().equals("1")) {
                            modifyInfo.setAfter("已认领");
                        } else if (StringUtils.isNotEmpty(modifyInfo.getAfter()) && modifyInfo.getAfter().equals("2")) {
                            modifyInfo.setAfter("未认领");
                        }
                    }
                    if (modifyInfo.getColumName().equals("认领人")) {
                        modifyInfo.setBefore(userMap.get(modifyInfo.getBefore()));
                        modifyInfo.setAfter(userMap.get(modifyInfo.getAfter()));
                    }
                }
            }
        }
    }


    /**
     * 构建修改明明细详情
     *
     * @param beforeData
     * @param afterData
     * @param columnInfoVoList 需要显示变更的字段信息
     * @return
     */
    public List<SysModifyLogRespVo.ModifyInfo> buildModifyInfo(String beforeData, String afterData, List<ColumnInfoVo> columnInfoVoList) {
        if (CollectionUtil.isEmpty(columnInfoVoList)) {
            return Collections.EMPTY_LIST;
        }

        Map<String, ColumnInfoVo> columnMap = columnInfoVoList.stream().collect(Collectors.toMap(ColumnInfoVo::getColumnName, Function.identity()));

        Map<String, Object> before = JSONUtil.toBean(beforeData, Map.class);
        Map<String, Object> after = JSONUtil.toBean(afterData, Map.class);

        List<SysModifyLogRespVo.ModifyInfo> list = new ArrayList<>();
        SysModifyLogRespVo.ModifyInfo modifyInfo = null;
        ColumnInfoVo columnInfoVo = null;
        for (Map.Entry<String, Object> entry : before.entrySet()) {
            if (ignoreColumn.contains(entry.getKey()) || !columnMap.containsKey(entry.getKey())) {
                continue;
            }
            columnInfoVo = columnMap.get(entry.getKey());
            Object beforeValue = entry.getValue();
            Object afterValue = after.get(entry.getKey());
            if (!ObjectUtil.equal(beforeValue, afterValue)) {
                modifyInfo = new SysModifyLogRespVo.ModifyInfo();
                //是否图片
                modifyInfo.setDataType(columnInfoVo.getIsImage() ? 2 : 1);
                //字段描述
                modifyInfo.setColumName(columnInfoVo.getDescribe());
                //数据类型兼容
                if (columnInfoVo.getClazz() == String.class) {
                    modifyInfo.setBefore(beforeValue != null ? String.valueOf(beforeValue) : null);
                    modifyInfo.setAfter(afterValue != null ? String.valueOf(afterValue) : null);
                } else if (columnInfoVo.getClazz() == Date.class) {
                    modifyInfo.setBefore(beforeValue != null ? this.formatTimestamp((long) beforeValue, DateUtils.DATETIME_FORMAT) : null);
                    modifyInfo.setAfter(afterValue != null ? this.formatTimestamp((long) afterValue, DateUtils.DATETIME_FORMAT) : null);
                } else if (columnInfoVo.getClazz() == BigDecimal.class) {
                    modifyInfo.setBefore(beforeValue != null ? (new BigDecimal(String.valueOf(beforeValue)).toPlainString()) : null);
                    modifyInfo.setAfter(afterValue != null ? (new BigDecimal(String.valueOf(afterValue)).toPlainString()) : null);
                } else {
                    modifyInfo.setBefore(beforeValue != null ? String.valueOf(beforeValue) : null);
                    modifyInfo.setAfter(afterValue != null ? String.valueOf(afterValue) : null);
                }
                list.add(modifyInfo);
            }
        }
        return list;
    }

    /**
     * 毫秒时间戳转日期字符串
     *
     * @param timestamp
     * @param pattern
     * @return
     */
    public static String formatTimestamp(long timestamp, String pattern) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

}
