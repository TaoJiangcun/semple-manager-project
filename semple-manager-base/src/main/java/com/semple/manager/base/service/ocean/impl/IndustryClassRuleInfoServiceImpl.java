package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AcctTypeRuleInfo;
import com.semple.manager.base.bean.ocean.IndustryClassInfo;
import com.semple.manager.base.bean.ocean.IndustryClassRuleInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AcctTypeRuleInfoMapper;
import com.semple.manager.base.mapper.ocean.IndustryClassInfoMapper;
import com.semple.manager.base.mapper.ocean.IndustryClassRuleInfoMapper;
import com.semple.manager.base.mapper.ocean.OceanIndustryInfoMapper;
import com.semple.manager.base.service.ocean.IndustryClassRuleInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddIndustryClassRuleInfo;
import com.semple.manager.base.vo.resp.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.*;
import java.util.stream.Collectors;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className IndustryClassRuleInfoServiceImpl
 * @date 2024/7/26
 * @description 行业分类规则Service实现类
 */
@Service
public class IndustryClassRuleInfoServiceImpl extends ServiceImpl<IndustryClassRuleInfoMapper, IndustryClassRuleInfo> implements IndustryClassRuleInfoService {

    @Autowired
    private IndustryClassInfoMapper industryClassInfoMapper;

    @Autowired
    private AcctTypeRuleInfoMapper acctTypeRuleInfoMapper;

    @Autowired
    private OceanIndustryInfoMapper oceanIndustryInfoMapper;

    @Autowired
    private IndustryClassRuleInfoMapper industryClassRuleInfoMapper;

    @Override
    public boolean update(Long id, List<AddIndustryClassRuleInfo> updateIndustryClassRuleInfo, String updateBy,Integer operation) {
        // 获取行业分类信息
        IndustryClassInfo industryClassInfo = industryClassInfoMapper.selectById(id);
        if (industryClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "行业分类不存在，修改失败");
        }
        // 获账户分类规则信息
        AcctTypeRuleInfo acctTypeRuleInfo = acctTypeRuleInfoMapper.selectById(industryClassInfo.getAcctTypeRuleId());
        if (acctTypeRuleInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "父规则不存在，修改失败");
        }
        // 20260107 产品要求放开
//        if (!acctTypeRuleInfo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")
//                && !acctTypeRuleInfo.getEffectiveStatusCode().equals("PENDING_ACTIVATION")
//        ) {
//            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "父规则不在待生效或未开启状态，不支持修改");
//        }
        // 判断同一规则下是否存在相同行业分类规则
        // 判断同一次提交中行业分类规则是否重复
        // {[[68, 154], [68, 161], [68, 153], [68, 152]],dm}
        Map<String, Set<Long>> industryClassRuleInfoMap = new HashMap<>();
        List<IndustryClassRuleInfo> industryClassRuleInfos = new ArrayList<>();
        if (updateIndustryClassRuleInfo!= null && !updateIndustryClassRuleInfo.isEmpty()){
            updateIndustryClassRuleInfo.forEach(
                    industryClassRuleInfo -> {
                        // 判断投放形式是否为空
                        // 组装行业分类规则
                        String distributionMode;
                        if (industryClassRuleInfo.getDistributionModeId() != null) {
                            distributionMode = industryClassRuleInfo.getDistributionModeId().toString();
                        } else {
                            distributionMode = "";
                        }
                        if(industryClassRuleInfo.getIndustryClassRuleInfoList() == null || industryClassRuleInfo.getIndustryClassRuleInfoList().isEmpty()){
                            if (industryClassRuleInfoMap.containsKey("_" + distributionMode)) {
                                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一次提交中，行业分类规则不允许重复");
                            }
                            QueryWrapper<IndustryClassRuleInfo> industryClassRuleInfoWrapper = new QueryWrapper<>();
                            industryClassRuleInfoWrapper.eq("industry_class_info.acct_type_rule_id", industryClassInfo.getAcctTypeRuleId())
                                    .ne("t.industry_class_id",id)
                                    .eq("t.distribution_mode_id", distributionMode)
                                    .isNull("t.first_industry_id")
                                    .isNull("t.second_industry_id")
                                    .eq("t.deleted",1);
                            if (industryClassRuleInfoMapper.findCount(industryClassRuleInfoWrapper) > 0){
                                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "同一账户分类规则下，行业分类规则不允许重复");
                            }
                            industryClassRuleInfoMap.put("_" + distributionMode, new HashSet<>());
                            IndustryClassRuleInfo saveIndustryClassRuleInfo = new IndustryClassRuleInfo();
                            saveIndustryClassRuleInfo.setDistributionModeId(industryClassRuleInfo.getDistributionModeId());
                            saveIndustryClassRuleInfo.setIndustryClassId(industryClassInfo.getId());
                            saveIndustryClassRuleInfo.setCreateBy(updateBy);
                            saveIndustryClassRuleInfo.setUpdateBy(updateBy);
                            industryClassRuleInfos.add(saveIndustryClassRuleInfo);
                        }  else {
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
                                        industryClassRuleInfoWrapper.eq("industry_class_info.acct_type_rule_id", industryClassInfo.getAcctTypeRuleId())
                                                .ne("t.industry_class_id",id)
                                                .eq("t.first_industry_id", firstIndustryId)
                                                .in("t.second_industry_id", industryClassRuleInfoList)
                                                .eq("t.deleted",1);
                                        if (StringUtils.hasLength(distributionMode)){
                                            industryClassRuleInfoWrapper.eq("t.distribution_mode_id", distributionMode);
                                        } else {
                                            industryClassRuleInfoWrapper.isNull("t.distribution_mode_id");
                                        }
                                        if (industryClassRuleInfoMapper.findCount(industryClassRuleInfoWrapper) > 0){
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
                                                    saveIndustryClassRuleInfo.setCreateBy(updateBy);
                                                    saveIndustryClassRuleInfo.setUpdateBy(updateBy);
                                                    industryClassRuleInfos.add(saveIndustryClassRuleInfo);
                                                }
                                        );
                                    }
                            );
                        }
                    }
            );
        }
        // 删除历史添加的记录
        LambdaUpdateWrapper<IndustryClassRuleInfo> industryClassRuleInfoUpdateWrapper = new LambdaUpdateWrapper<>();
        industryClassRuleInfoUpdateWrapper.eq(IndustryClassRuleInfo::getIndustryClassId, industryClassInfo.getId())
                .set(IndustryClassRuleInfo::getDeleted, 0)
                .set(IndustryClassRuleInfo::getUpdateBy, updateBy);
        industryClassRuleInfoMapper.update(industryClassRuleInfoUpdateWrapper);
        if (industryClassRuleInfos.isEmpty() && operation == 2){
            //当操作为删除，且子规则为空时，删除上级行业分类
            LambdaUpdateWrapper<IndustryClassInfo> industryClassInfoUpdateWrapper = new LambdaUpdateWrapper<>();
            industryClassInfoUpdateWrapper.eq(IndustryClassInfo::getId, industryClassInfo.getId())
                    .set(IndustryClassInfo::getDeleted, 0)
                    .set(IndustryClassInfo::getUpdateBy, updateBy);
            industryClassInfoMapper.update(industryClassInfoUpdateWrapper);
            return  true;
        } else if (industryClassRuleInfos.isEmpty() && operation == 1){
            return true;
        }
        return !industryClassRuleInfoMapper.insert(industryClassRuleInfos).isEmpty();
    }

    @Override
    public Page<QueryIndustryClassRuleInfoListRespVo> findPage(Integer pageIndex, Integer pageSize, Long industryClassId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        // 获取行业分类信息
        QueryIndustryClassRespVo industryClassInfo = industryClassInfoMapper.findById(industryClassId);
        if (industryClassInfo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "行业分类信息不存在");
        }
        // 获取行业分类统计
        List<QueryOceanIndustryInfoFirstIndustryCount> groupByFirstIndustryIdCount = oceanIndustryInfoMapper.findGroupByFirstIndustryIdCount();
        Map<Long,Long> firstIndustryCount = new HashMap<>();
        if (!groupByFirstIndustryIdCount.isEmpty()){
            groupByFirstIndustryIdCount.forEach(
                    firstIndustryId -> {
                        firstIndustryCount.put(firstIndustryId.getFirstIndustryId(),firstIndustryId.getTotal());
                    }
            );
        }
        List<QueryIndustryClassRuleInfoRespVo> industryClassRuleInfoRespVoList = new ArrayList<>();
        List<QueryIndustryClassRuleInfoListRespVo> queryIndustryClassRuleInfoListRespVoList = new ArrayList<>();
        List<QueryIndustryClassRuleVRespList> queryIndustryClassRuleVRespLists = new ArrayList<>();
        // 获取投放规则
        IPage<QueryDistributionModeSelectRespVo> groupByDistributionModeIdPage = industryClassRuleInfoMapper.findGroupByDistributionModeIdPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), industryClassId);
        // 判断投放规则是否为空，为空直接返回
        if (groupByDistributionModeIdPage.getRecords().isEmpty()){
            return new Page<>(groupByDistributionModeIdPage.getPages(), groupByDistributionModeIdPage.getSize(), groupByDistributionModeIdPage.getTotal());
        }
        // 获取投放规则下的一级行业分类
        groupByDistributionModeIdPage.getRecords().forEach(
                distributionMode -> {
                    Long distributionModeId = null;
                    String distributionModeName = "";
                    if (distributionMode != null){
                        distributionModeId = distributionMode.getDistributionModeId();
                        distributionModeName = distributionMode.getDistributionModeName();
                    }
                    // 缓存前端回显数组
                    List<List<Long>> industryClassRuleInfoList = new ArrayList<>();
                    // 缓存分页展示数组
                    List<QueryIndustryClassRuleIndustryInfoRespVo> industryClassRuleInfoIndustryInfoRespVos = new ArrayList<>();
                    List<QueryIndustryInfoRespVo> firstIndustryIdS = industryClassRuleInfoMapper.findGroupByFirstIndustryId(industryClassId, distributionModeId);
                    if (firstIndustryIdS != null && !firstIndustryIdS.isEmpty()){
                        Long finalDistributionModeId = distributionModeId;
                        firstIndustryIdS.forEach(
                                firstIndustryId -> {
                                    if (firstIndustryId == null){
                                        return;
                                    }
                                    List<QueryIndustryInfoRespVo> secondIndustryIdS = industryClassRuleInfoMapper.findGroupBySecondIndustryId(industryClassId, finalDistributionModeId, firstIndustryId.getIndustryId());
                                    // 组装前端回显数据
                                    if (secondIndustryIdS == null || secondIndustryIdS.isEmpty()){
                                        List<Long> industryClassList = new ArrayList<>();
                                        industryClassList.add(firstIndustryId.getIndustryId());
                                        industryClassRuleInfoList.add(industryClassList);
                                    } else {
                                        secondIndustryIdS.forEach(
                                                secondIndustryId -> {
                                                    List<Long> industryClassList = new ArrayList<>();
                                                    industryClassList.add(firstIndustryId.getIndustryId());
                                                    industryClassList.add(secondIndustryId.getIndustryId());
                                                    industryClassRuleInfoList.add(industryClassList);
                                                }
                                        );
                                    }
                                    // 组装分页数据
                                    QueryIndustryClassRuleIndustryInfoRespVo industryClassRuleInfoIndustryInfoRespVo = new QueryIndustryClassRuleIndustryInfoRespVo();
                                    industryClassRuleInfoIndustryInfoRespVo.setFirstIndustryId(firstIndustryId.getIndustryId());
                                    industryClassRuleInfoIndustryInfoRespVo.setFirstIndustryName(firstIndustryId.getIndustryName());
                                    industryClassRuleInfoIndustryInfoRespVo.setChildren(secondIndustryIdS);
                                    industryClassRuleInfoIndustryInfoRespVos.add(industryClassRuleInfoIndustryInfoRespVo);
                                }
                        );
                    }
                    QueryIndustryClassRuleInfoRespVo industryClassRuleInfoRespVo = new QueryIndustryClassRuleInfoRespVo();
                    industryClassRuleInfoRespVo.setDistributionModeId(distributionModeId);
                    industryClassRuleInfoRespVo.setDistributionModeName(distributionModeName);
                    industryClassRuleInfoRespVo.setIndustryInfoList(industryClassRuleInfoIndustryInfoRespVos);
                    // 设置全选状态
                    industryClassRuleInfoRespVo.setIsSelectedAll(firstIndustryCount.size() == industryClassRuleInfoIndustryInfoRespVos.size() &&
                            industryClassRuleInfoIndustryInfoRespVos.stream().allMatch(obj -> obj.getChildren().size() == firstIndustryCount.get(obj.getFirstIndustryId())));
                    industryClassRuleInfoRespVoList.add(industryClassRuleInfoRespVo);

                    QueryIndustryClassRuleVRespList queryIndustryClassRuleVRespList = new QueryIndustryClassRuleVRespList();
                    queryIndustryClassRuleVRespList.setDistributionModeId(distributionModeId);
                    queryIndustryClassRuleVRespList.setIndustryClassRuleInfoList(industryClassRuleInfoList);
                    queryIndustryClassRuleVRespLists.add(queryIndustryClassRuleVRespList);
                }
        );
        QueryIndustryClassRuleInfoListRespVo queryIndustryClassRuleInfoListRespVo = new QueryIndustryClassRuleInfoListRespVo();
        queryIndustryClassRuleInfoListRespVo.setIndustryClassRuleInfoList(queryIndustryClassRuleVRespLists);
        queryIndustryClassRuleInfoListRespVo.setIndustryClassRuleInfoRespVoList(industryClassRuleInfoRespVoList);
        queryIndustryClassRuleInfoListRespVo.setIndustryClassId(industryClassId);
        queryIndustryClassRuleInfoListRespVo.setIndustryClassName(industryClassInfo.getIndustryClassName());
        queryIndustryClassRuleInfoListRespVo.setCreateBy(industryClassInfo.getCreateBy());
        queryIndustryClassRuleInfoListRespVo.setCreateTime(industryClassInfo.getCreateTime());
        queryIndustryClassRuleInfoListRespVo.setAcctTypeRuleId(industryClassInfo.getAcctTypeRuleId());
        queryIndustryClassRuleInfoListRespVoList.add(queryIndustryClassRuleInfoListRespVo);
        Page<QueryIndustryClassRuleInfoListRespVo> page = new Page<>(groupByDistributionModeIdPage.getPages(), groupByDistributionModeIdPage.getSize(), groupByDistributionModeIdPage.getTotal());
        page.setRecords(queryIndustryClassRuleInfoListRespVoList);
        return page;
    }

    @Override
    public List<QueryIndustryClassRuleInfoListRespVo> findList(Long acctTypeId, Long firstIndustryId, Long secondIndustryId, Long distributionModeId) {
        return industryClassRuleInfoMapper.findInEffective(acctTypeId, firstIndustryId, secondIndustryId, distributionModeId);
    }


    @Override
    public Map<String, Long> getIndustryMap() {
        List<QueryIndustryTotalInfoRespVo> queryIndustryTotalInfoRespVoList = industryClassRuleInfoMapper.queryIndustryTotalInfo();
        return queryIndustryTotalInfoRespVoList.stream().collect(Collectors.toMap(x -> Arrays.asList(
                x.getAcctTypeId(),
                x.getFirstIndustryId(),
                x.getSecondIndustryId(),
                x.getDistributionModeId()
        ).stream().map(String::valueOf).collect(Collectors.joining(",")), QueryIndustryTotalInfoRespVo::getIndustryClassId));
    }
}
