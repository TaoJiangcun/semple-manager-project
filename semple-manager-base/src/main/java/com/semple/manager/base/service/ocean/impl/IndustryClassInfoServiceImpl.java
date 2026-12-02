package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.IndustryClassInfo;
import com.semple.manager.base.bean.ocean.IndustryClassRuleInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.IndustryClassInfoMapper;
import com.semple.manager.base.mapper.ocean.IndustryClassRuleInfoMapper;
import com.semple.manager.base.service.ocean.IndustryClassInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddIndustryClassReqVo;
import com.semple.manager.base.vo.resp.QueryIndustryClassRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * @ClassName IndustryClassInfoServiceImpl
 * @Description 行业分类信息业务实现类
 * @Author aofaming
 * @Date 2024/7/8 18:11
 * @Version 1.0
 */
@Service
public class IndustryClassInfoServiceImpl implements IndustryClassInfoService {

    @Autowired
    private IndustryClassInfoMapper industryClassInfoMapper;

    @Autowired
    private IndustryClassRuleInfoMapper industryClassRuleInfoMapper;


    @Override
    @Transactional
    public boolean add(AddIndustryClassReqVo addReqVo, String createBy) {
        // 判断行业分类是否重复
        LambdaQueryWrapper<IndustryClassInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IndustryClassInfo::getAcctTypeRuleId, addReqVo.getAcctTypeRuleId())
                .eq(IndustryClassInfo::getIndustryClassName, addReqVo.getIndustryClassName());
        if (industryClassInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一个账户分类下，行业分类名称不允许重复");
        }
        // 新增行业分类
        IndustryClassInfo industryClassInfo = new IndustryClassInfo();
        industryClassInfo.setAcctTypeRuleId(addReqVo.getAcctTypeRuleId());
        industryClassInfo.setIndustryClassName(addReqVo.getIndustryClassName());
        industryClassInfo.setCreateBy(createBy);
        industryClassInfo.setUpdateBy(createBy);
        if (industryClassInfoMapper.insert(industryClassInfo) != 1) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "新增行业分类失败");
        }
        // 判断同一次提交中行业分类规则是否重复
        // {[[68, 154], [68, 161], [68, 153], [68, 152]],dm}
        Map<String, Set<Long>> industryClassRuleInfoMap = new HashMap<>();
        List<IndustryClassRuleInfo> industryClassRuleInfos = new ArrayList<>();
        if (addReqVo.getAddIndustryClassRuleInfos()!=null && !addReqVo.getAddIndustryClassRuleInfos().isEmpty()) {
            addReqVo.getAddIndustryClassRuleInfos().forEach(
                    industryClassRuleInfo -> {
                        // 判断投放形式是否为空
                        // 组装行业分类规则
                        String distributionMode;
                        if (industryClassRuleInfo.getDistributionModeId() != null) {
                            distributionMode = industryClassRuleInfo.getDistributionModeId().toString();
                        } else {
                            distributionMode = "";
                        }
                        if (industryClassRuleInfo.getIndustryClassRuleInfoList() == null || industryClassRuleInfo.getIndustryClassRuleInfoList().isEmpty()) {
                            if (industryClassRuleInfoMap.containsKey("_" + distributionMode)) {
                                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一次提交中，行业分类规则不允许重复");
                            }
                            // 判断数据库中同一账户分类规则下是否存在相同行业分类规则
                            QueryWrapper<IndustryClassRuleInfo> industryClassRuleInfoWrapper = new QueryWrapper<>();
                            industryClassRuleInfoWrapper.eq("industry_class_info.acct_type_rule_id", addReqVo.getAcctTypeRuleId())
                                    .eq("t.distribution_mode_id", distributionMode)
                                    .eq("t.deleted",1)
                                    .isNull("t.first_industry_id")
                                    .isNull("t.second_industry_id");
                            if (industryClassRuleInfoMapper.findCount(industryClassRuleInfoWrapper) > 0) {
                                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一账户分类规则下，行业分类规则不允许重复");
                            }
                            industryClassRuleInfoMap.put("_" + distributionMode, new HashSet<>());
                            IndustryClassRuleInfo saveIndustryClassRuleInfo = new IndustryClassRuleInfo();
                            saveIndustryClassRuleInfo.setDistributionModeId(industryClassRuleInfo.getDistributionModeId());
                            saveIndustryClassRuleInfo.setIndustryClassId(industryClassInfo.getId());
                            saveIndustryClassRuleInfo.setCreateBy(createBy);
                            saveIndustryClassRuleInfo.setUpdateBy(createBy);
                            industryClassRuleInfos.add(saveIndustryClassRuleInfo);
                        } else {
                            industryClassRuleInfo.getIndustryClassRuleInfoList().forEach(
                                    industryClassRuleInfoList -> {
                                        // 获取一级行业
                                        String firstIndustryId = String.valueOf(industryClassRuleInfoList.get(0));
                                        industryClassRuleInfoList.remove(0);
                                        // 判断一级行业加投放规则是否存在
                                        Set<Long> secondIndustryIdSet = new HashSet<>();
                                        if (industryClassRuleInfoMap.containsKey(firstIndustryId + "_" + distributionMode)) {
                                            secondIndustryIdSet = industryClassRuleInfoMap.get(firstIndustryId + "_" + distributionMode);
                                        }
                                        // 计算当前规则二级分类是否重复
                                        int secondIndustryIdSize = industryClassRuleInfoList.size();
                                        int historySecondIndustryIdSize = secondIndustryIdSet.size();
                                        secondIndustryIdSet.addAll(industryClassRuleInfoList);
                                        if (secondIndustryIdSize + historySecondIndustryIdSize != secondIndustryIdSet.size()) {
                                            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一次提交中，行业分类规则不允许重复");
                                        }
                                        // 判断数据库中同一账户分类规则下是否存在相同行业分类规则
                                        QueryWrapper<IndustryClassRuleInfo> industryClassRuleInfoWrapper = new QueryWrapper<>();
                                        industryClassRuleInfoWrapper.eq("industry_class_info.acct_type_rule_id", addReqVo.getAcctTypeRuleId())
                                                .eq("t.first_industry_id", firstIndustryId)
                                                .in("t.second_industry_id", industryClassRuleInfoList)
                                                .eq("t.deleted", 1);
                                        if (StringUtils.hasLength(distributionMode)) {
                                            industryClassRuleInfoWrapper.eq("t.distribution_mode_id", distributionMode);
                                        } else {
                                            industryClassRuleInfoWrapper.isNull("t.distribution_mode_id");
                                        }
                                        if (industryClassRuleInfoMapper.findCount(industryClassRuleInfoWrapper) > 0) {
                                            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一账户分类规则下，行业分类规则不允许重复");
                                        }
                                        industryClassRuleInfoMap.put(firstIndustryId + "_" + distributionMode, secondIndustryIdSet);
                                        // 缓存结果，用于插入数据库
                                        industryClassRuleInfoList.forEach(
                                                secondIndustryId -> {
                                                    IndustryClassRuleInfo saveIndustryClassRuleInfo = new IndustryClassRuleInfo();
                                                    saveIndustryClassRuleInfo.setFirstIndustryId(Long.valueOf(firstIndustryId));
                                                    saveIndustryClassRuleInfo.setSecondIndustryId(secondIndustryId);
                                                    saveIndustryClassRuleInfo.setDistributionModeId(industryClassRuleInfo.getDistributionModeId());
                                                    saveIndustryClassRuleInfo.setIndustryClassId(industryClassInfo.getId());
                                                    saveIndustryClassRuleInfo.setCreateBy(createBy);
                                                    saveIndustryClassRuleInfo.setUpdateBy(createBy);
                                                    industryClassRuleInfos.add(saveIndustryClassRuleInfo);
                                                }
                                        );
                                    }
                            );
                        }
                    }
            );
        }
        return !industryClassRuleInfoMapper.insert(industryClassRuleInfos).isEmpty();
    }

    @Override
    public Integer delete(String userId, Long id) {
        // 获取行业分信息
        IndustryClassInfo industryClassInfo = industryClassInfoMapper.selectById(id);
        if (industryClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "行业分类不存在");
        }
        // 删除行业分类关联的行业分类规则
        LambdaUpdateWrapper<IndustryClassRuleInfo> updateIndustryClassRuleInfoWrapper = new LambdaUpdateWrapper<>();
        updateIndustryClassRuleInfoWrapper.eq(IndustryClassRuleInfo::getIndustryClassId, id)
                .set(IndustryClassRuleInfo::getDeleted, 0)
                .set(IndustryClassRuleInfo::getUpdateBy, userId);
        industryClassRuleInfoMapper.update(updateIndustryClassRuleInfoWrapper);
        LambdaUpdateWrapper<IndustryClassInfo> infoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        infoLambdaUpdateWrapper.eq(IndustryClassInfo::getId, id)
                .set(IndustryClassInfo::getDeleted, 0)
                .set(IndustryClassInfo::getUpdateBy, userId);
        return industryClassInfoMapper.update(infoLambdaUpdateWrapper);
    }

    @Override
    public Page<QueryIndustryClassRespVo> findPage(Integer pageIndex, Integer pageSize, Long acctTypeRuleId, String industryClassName, Long industryClassId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<IndustryClassInfo> queryMapper = new QueryWrapper<>();
        queryMapper.eq("t.deleted", 1)
                .orderByAsc("t.create_time");
        if (StringUtils.hasLength(industryClassName)) {
            queryMapper.like("t.industry_class_name", industryClassName);
        }
        if (industryClassId != null && industryClassId > 0L) {
            queryMapper.eq("t.id", industryClassId);
        }
        if (acctTypeRuleId != null && acctTypeRuleId > 0L) {
            queryMapper.eq("t.acct_type_rule_id", acctTypeRuleId);
        }
        return (Page<QueryIndustryClassRespVo>) industryClassInfoMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryMapper);
    }

    @Override
    public List<QueryIndustryClassRespVo> findAll(Long acctTypeRuleId, String industryClassName, Long industryClassId) {
        QueryWrapper<IndustryClassInfo> queryMapper = new QueryWrapper<>();
        queryMapper.eq("t.deleted", 1)
                .orderByAsc("t.create_time");
        if (StringUtils.hasLength(industryClassName)) {
            queryMapper.like("t.industry_class_name", industryClassName);
        }
        if (industryClassId != null && industryClassId > 0L) {
            queryMapper.eq("t.id", industryClassId);
        }
        if (acctTypeRuleId != null && acctTypeRuleId > 0L) {
            queryMapper.eq("t.acct_type_rule_id", acctTypeRuleId);
        }
        return industryClassInfoMapper.findList(queryMapper);
    }

}
