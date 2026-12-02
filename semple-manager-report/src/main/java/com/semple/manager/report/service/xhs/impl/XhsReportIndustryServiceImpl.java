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
import com.semple.manager.base.vo.resp.XhsIndustryInfoRespVo;
import com.semple.manager.node.ForestNodeMerger;
import com.semple.manager.report.bean.SysUser;
import com.semple.manager.report.bean.xhs.XhsIndustryInfo;
import com.semple.manager.report.bean.xhs.XhsReportIndustry;
import com.semple.manager.report.exception.ReportServiceException;
import com.semple.manager.report.mapper.SysUserMapper;
import com.semple.manager.report.mapper.xhs.XhsIndustryInfoMapper;
import com.semple.manager.report.mapper.xhs.XhsReportIndustryMapper;
import com.semple.manager.report.service.xhs.XhsReportDarkSpotAssessmentService;
import com.semple.manager.report.service.xhs.XhsReportIndustryService;
import com.semple.manager.report.vo.XhsIndustryInfoTreeVo;
import com.semple.manager.report.vo.XhsReportIndustryReqVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 小红书报表-行业分类 服务实现类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Service
@RequiredArgsConstructor
public class XhsReportIndustryServiceImpl extends ServiceImpl<XhsReportIndustryMapper, XhsReportIndustry> implements XhsReportIndustryService {

    private final XhsIndustryInfoMapper xhsIndustryInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final XhsReportDarkSpotAssessmentService xhsReportDarkSpotAssessmentService;


    @Override
    public Boolean submit(XhsReportIndustry param) {

        //校验重复
        this.verificationRepeat(param.getId(), param.getType());

        //行业去重
        param.setIndustryIds(Arrays.asList(param.getIndustryIds().split(",")).stream().distinct().filter(x->StringUtils.isNotBlank(x)).collect(Collectors.joining(",")));

        //校验行业是否已被其他行业录入

        //查询其他行业
        LambdaQueryWrapper<XhsReportIndustry> queryWrapper = new LambdaQueryWrapper<>();
        if (param.getId() != null) {
            queryWrapper.ne(XhsReportIndustry::getId, param.getId());
        }
        List<XhsReportIndustry> reportIndustryList = baseMapper.selectList(queryWrapper);

        if (CollectionUtil.isNotEmpty(reportIndustryList)) {
            for (XhsReportIndustry otherXhsReportIndustry : reportIndustryList) {
                //其他分类已绑的行业
                List<String> bindIndustryIds = Arrays.asList(otherXhsReportIndustry.getIndustryIds().split(","));

                //将要绑定的行业
                List<String> needBindIndustryIds = Arrays.asList(param.getIndustryIds().split(","));

                needBindIndustryIds = needBindIndustryIds.stream().filter(x -> bindIndustryIds.contains(x)).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(needBindIndustryIds)) {
                    String msg = this.queryIndustryInfos(needBindIndustryIds).values().stream().map(x -> "一级行业：" + x.getParentName() + ",二级行业：" + x.getName()).collect(Collectors.joining("、"));
                    throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法添加 " + msg + " ,已属于其它行业分类");
                }
            }
        }

        if (param.getId() == null) {
            param.setCreateBy(param.getUserId());
        } else {
            param.setUpdateBy(param.getUserId());
        }

        //判断是否需要重新计算数据
        if (param.getId() != null) {
            XhsReportIndustry xhsReportIndustryByBefore = baseMapper.selectById(param.getId());
            //编辑前的行业分类
            List<String> oldIndustry = Arrays.asList(xhsReportIndustryByBefore.getIndustryIds().split(","));
            //编辑后的行业分类
            List<String> recentIndustry = Arrays.asList(param.getIndustryIds().split(","));

            if (oldIndustry.size() != recentIndustry.size() || !oldIndustry.containsAll(recentIndustry)) {
                //编辑时 如果行业分类发生变动，上双月和本双月数据重新计算
                xhsReportDarkSpotAssessmentService.calculateData(DateUtil.formatDate(DateUtil.yesterday()));
            }
        }

        return this.saveOrUpdate(param);
    }


    /**
     * 校验重复
     */
    public void verificationRepeat(Long id, String type) {
        XhsReportIndustry xhsReportIndustry = baseMapper.selectOne(new LambdaQueryWrapper<XhsReportIndustry>()
                .eq(XhsReportIndustry::getType, type));
        if (xhsReportIndustry != null && (id == null || !ObjectUtil.equals(xhsReportIndustry.getId(), id))) {
            throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public List<XhsReportIndustryReqVo> listRecord() {
        List<XhsReportIndustry> reportIndustryList = baseMapper.listRecord();
        if (CollectionUtil.isEmpty(reportIndustryList)) {
            return Collections.EMPTY_LIST;
        }

        List<String> userIds = reportIndustryList.stream().map(XhsReportIndustry::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userMap = sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        List<XhsReportIndustryReqVo> retList = new ArrayList<>();
        XhsReportIndustryReqVo xhsReportIndustryReqVo = null;
        for (XhsReportIndustry industry : reportIndustryList) {
            xhsReportIndustryReqVo = new XhsReportIndustryReqVo();
            xhsReportIndustryReqVo.setId(industry.getId());
            xhsReportIndustryReqVo.setType(industry.getType());
            xhsReportIndustryReqVo.setIndustryAttribute(industry.getIndustryAttribute());
            xhsReportIndustryReqVo.setCreateName(userMap.get(industry.getCreateBy()));
            xhsReportIndustryReqVo.setCreateDay(industry.getCreateTime());
            xhsReportIndustryReqVo.setUpdateDay(industry.getUpdateTime());

            //绑定的二级行业信息
            List<String> industryIdList = Arrays.asList(industry.getIndustryIds().split(","));
            Map<String, XhsIndustryInfoRespVo> respVoMap = this.queryIndustryInfos(industryIdList);

            //按一级行业分组<一级行业id，二级行业列表>
            Map<String, List<XhsIndustryInfoRespVo>> industryMap = respVoMap.values().stream().collect(Collectors.groupingBy(XhsIndustryInfoRespVo::getParentId));
            List<XhsReportIndustryReqVo.Industry> detailList = new ArrayList<>();
            for (Map.Entry<String, List<XhsIndustryInfoRespVo>> entry : industryMap.entrySet()) {
                detailList.add(new XhsReportIndustryReqVo.Industry(entry.getValue().get(0).getParentName(), entry.getValue().stream().map(XhsIndustryInfoRespVo::getName).collect(Collectors.toList())));
            }

            xhsReportIndustryReqVo.setDetails(detailList);
            retList.add(xhsReportIndustryReqVo);
        }
        return retList;
    }

    @Override
    public Map<String, XhsIndustryInfoRespVo> queryIndustryInfos(List<String> industryIds) {
        List<XhsIndustryInfo> list = xhsIndustryInfoMapper.selectBatchIds(industryIds);
        if (CollectionUtil.isEmpty(list)) {
            return Collections.EMPTY_MAP;
        }

        List<String> parentIds = list.stream().map(XhsIndustryInfo::getParentTaxonomyId).distinct().collect(Collectors.toList());
        Map<String, String> parentIndustryInfoMap = xhsIndustryInfoMapper.selectBatchIds(parentIds).stream().collect(Collectors.toMap(XhsIndustryInfo::getTaxonomyId, XhsIndustryInfo::getTaxonomyName));

        List<XhsIndustryInfoRespVo> retList = new ArrayList<>();
        XhsIndustryInfoRespVo xhsIndustryInfoRespVo = null;
        for (XhsIndustryInfo industryInfo : list) {
            xhsIndustryInfoRespVo = new XhsIndustryInfoRespVo();
            xhsIndustryInfoRespVo.setId(industryInfo.getTaxonomyId());
            xhsIndustryInfoRespVo.setName(industryInfo.getTaxonomyName());
            xhsIndustryInfoRespVo.setParentId(industryInfo.getParentTaxonomyId());
            xhsIndustryInfoRespVo.setParentName(parentIndustryInfoMap.get(industryInfo.getParentTaxonomyId()));
            retList.add(xhsIndustryInfoRespVo);
        }
        return retList.stream().collect(Collectors.toMap(XhsIndustryInfoRespVo::getId, Function.identity()));
    }


    @Override
    public List<List<String>> detail(Long id) {
        XhsReportIndustry xhsReportIndustry = baseMapper.selectById(id);
        if (xhsReportIndustry == null || StringUtils.isBlank(xhsReportIndustry.getIndustryIds())) {
            return Collections.EMPTY_LIST;
        }

        List<String> industryIdList = Arrays.asList(xhsReportIndustry.getIndustryIds().split(","));

        List<XhsIndustryInfoRespVo> industryList = this.queryIndustryInfos(industryIdList).values().stream().collect(Collectors.toList());
        return industryList.stream().map(x -> Arrays.asList(x.getParentId(), x.getId())).collect(Collectors.toList());
    }

    @Override
    public List<XhsIndustryInfoTreeVo> tree(Integer level) {
        List<XhsIndustryInfo> xhsIndustryInfoList = xhsIndustryInfoMapper.selectList(new LambdaQueryWrapper<XhsIndustryInfo>().le(level != null,XhsIndustryInfo::getTaxonomyLevel, level));
        if (CollectionUtil.isEmpty(xhsIndustryInfoList)) {
            return Collections.EMPTY_LIST;
        }

        List<XhsIndustryInfoTreeVo> treeVoList = xhsIndustryInfoList.stream().map(x -> {
            XhsIndustryInfoTreeVo xhsIndustryInfoTreeVo = new XhsIndustryInfoTreeVo();
            xhsIndustryInfoTreeVo.setId(x.getTaxonomyId());
            xhsIndustryInfoTreeVo.setName(x.getTaxonomyName());
            xhsIndustryInfoTreeVo.setParentId(x.getParentTaxonomyId());
            return xhsIndustryInfoTreeVo;
        }).collect(Collectors.toList());

        return ForestNodeMerger.mergeByString(treeVoList);
    }
}
