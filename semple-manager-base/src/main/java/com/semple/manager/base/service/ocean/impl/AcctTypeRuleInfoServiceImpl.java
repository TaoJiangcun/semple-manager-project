package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.AcctTypeRuleEffectiveStatusEnum;
import com.semple.manager.base.enums.EffectiveModeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AcctTypeRuleInfoService;
import com.semple.manager.base.service.ocean.AdvertiserAcctRebateInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AcctTypeRuleCopyReqVo;
import com.semple.manager.base.vo.resp.AcctTypeRuleInfoRespVo;
import com.semple.manager.feign.quartz.JobFeignService;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.quartz.vo.req.DeleteSysJobReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import io.jsonwebtoken.lang.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className IndustryClassRuleInfoServiceImpl
 * @date 2024/7/24
 * @description 行业分类规则信息表 服务实现类
 */
@Service
public class AcctTypeRuleInfoServiceImpl extends ServiceImpl<AcctTypeRuleInfoMapper, AcctTypeRuleInfo> implements AcctTypeRuleInfoService {

    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    @Autowired
    private AdvertiserAcctRebateInfoService advertiserAcctRebateInfoService;

    @Autowired
    private IndustryClassInfoMapper industryClassInfoMapper;

    @Autowired
    private IndustryClassRuleInfoMapper industryClassRuleInfoMapper;

    @Autowired
    private JobFeignService jobFeignService;

    @Autowired
    private RebateInfoMapper rebateInfoMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;

    @Override
    public boolean insert(AcctTypeRuleInfo acctTypeRuleInfo, String createBy) {
        // 判断同一账户分类下是否存在相同规则名称
        LambdaQueryWrapper<AcctTypeRuleInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AcctTypeRuleInfo::getAcctTypeId, acctTypeRuleInfo.getAcctTypeId())
                .eq(AcctTypeRuleInfo::getRuleName, acctTypeRuleInfo.getRuleName())
                .ne(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在形同的规则名");
        }
        acctTypeRuleInfo.setCreateBy(createBy);
        acctTypeRuleInfo.setUpdateBy(createBy);
        return baseMapper.insert(acctTypeRuleInfo) == 1;
    }

    @Override
    public boolean updateById(Long id, AcctTypeRuleInfo acctTypeRuleInfo, String updateBy) {
        // 获取当前规则信息
        AcctTypeRuleInfo acctTypeRuleInfoObj = this.getById(id);
        if (acctTypeRuleInfoObj == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前规则不存在");
        }
        // 判断当前账户分类是否存在同名规则
        LambdaQueryWrapper<AcctTypeRuleInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AcctTypeRuleInfo::getAcctTypeId, acctTypeRuleInfoObj.getAcctTypeId())
                .eq(AcctTypeRuleInfo::getRuleName, acctTypeRuleInfo.getRuleName())
                .ne(AcctTypeRuleInfo::getId, id);
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在相同的名称的规则");
        }
        acctTypeRuleInfoObj.setRuleName(acctTypeRuleInfo.getRuleName());
        acctTypeRuleInfoObj.setUpdateBy(updateBy);
        acctTypeRuleInfoObj.setUpdateTime(null);
        return this.updateById(acctTypeRuleInfoObj);
    }

    @Override
    @Transactional
    public boolean deleteById(Long id, String updateBy) {
        AcctTypeRuleInfo acctTypeRuleInfoObj = this.getById(id);
        if (acctTypeRuleInfoObj == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前规则不存在");
        }
        // 生效中和已失效的不可删除
        if (AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode().equals(acctTypeRuleInfoObj.getEffectiveStatusCode())
                || AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode().equals(acctTypeRuleInfoObj.getEffectiveStatusCode())) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前规则状态,不可删除");
        }
        // 删除账户分类规则
        LambdaUpdateWrapper<AcctTypeRuleInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AcctTypeRuleInfo::getId, id)
                .set(AcctTypeRuleInfo::getUpdateBy, updateBy)
                .set(AcctTypeRuleInfo::getUpdateTime, new Date())
                .set(AcctTypeRuleInfo::getDeleted, 0);
        //删除账户分类规则下的行业分类
        LambdaQueryWrapper<IndustryClassInfo> infoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        infoLambdaQueryWrapper.eq(IndustryClassInfo::getAcctTypeRuleId, id);
        List<IndustryClassInfo> industryClassInfos = industryClassInfoMapper.selectList(infoLambdaQueryWrapper);
        if (!industryClassInfos.isEmpty()) {
            LambdaUpdateWrapper<IndustryClassInfo> industryClassInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            industryClassInfoLambdaUpdateWrapper.eq(IndustryClassInfo::getAcctTypeRuleId, id)
                    .set(IndustryClassInfo::getDeleted, 0)
                    .set(IndustryClassInfo::getUpdateTime, new Date())
                    .set(IndustryClassInfo::getUpdateBy, updateBy);
            industryClassInfoMapper.update(industryClassInfoLambdaUpdateWrapper);
            // 删除行业分类下关联的规则
            List<Long> industryClassIds = new ArrayList<>();
            industryClassInfos.forEach(industryClassInfo -> industryClassIds.add(industryClassInfo.getId()));
            LambdaUpdateWrapper<IndustryClassRuleInfo> industryClassRuleInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            industryClassRuleInfoLambdaUpdateWrapper.in(IndustryClassRuleInfo::getIndustryClassId, industryClassIds)
                    .set(IndustryClassRuleInfo::getDeleted, 0)
                    .set(IndustryClassRuleInfo::getUpdateTime, new Date())
                    .set(IndustryClassRuleInfo::getUpdateBy, updateBy);
            industryClassRuleInfoMapper.update(null, industryClassRuleInfoLambdaUpdateWrapper);
        }
        // 修改账户规则关联的返点信息为已失效
        LambdaUpdateWrapper<RebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(RebateInfo::getAcctTypeRuleId, id).in(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode(), AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode())
                .set(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
        rebateInfoMapper.update(null, rebateInfoLambdaUpdateWrapper);
        return this.update(updateWrapper);
    }

    @Override
    public boolean openRuleById(Long id, AcctTypeRuleInfo acctTypeRuleInfo, String updateBy) {
        AcctTypeRuleInfo acctTypeRuleInfoObj = this.getById(id);
        if (acctTypeRuleInfoObj == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前规则不存在");
        }
        // 判断当前账户分类下是否存在待生效规则
        LambdaQueryWrapper<AcctTypeRuleInfo> acctTypeRuleInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        acctTypeRuleInfoLambdaQueryWrapper.eq(AcctTypeRuleInfo::getAcctTypeId, acctTypeRuleInfoObj.getAcctTypeId())
                .eq(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
        AcctTypeRuleInfo acctTypeRuleInfoObj1 = this.getOne(acctTypeRuleInfoLambdaQueryWrapper);
        if (acctTypeRuleInfoObj1 != null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前规则无法开启，原因：已存在一个待生效的规则");
        }
        // 判断当前规则下行业分类是否为空， 为空不可开启
        LambdaQueryWrapper<IndustryClassInfo> industryClassInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        industryClassInfoLambdaQueryWrapper.eq(IndustryClassInfo::getAcctTypeRuleId, id);
        if (industryClassInfoMapper.selectCount(industryClassInfoLambdaQueryWrapper) <= 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前规则下行业分类为空，不可开启");
        }
        // 判断规则生效方式
        LambdaUpdateWrapper<AcctTypeRuleInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AcctTypeRuleInfo::getId, id)
                .set(AcctTypeRuleInfo::getUpdateBy, updateBy)
                .set(AcctTypeRuleInfo::getImmediateEffectiveCode, acctTypeRuleInfo.getImmediateEffectiveCode());
        if (EffectiveModeEnum.IMMEDIATE_EFFECTIVE.getCode().equals(acctTypeRuleInfo.getImmediateEffectiveCode())) {
            // 立即生效
            updateWrapper.set(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode());
            updateWrapper.set(AcctTypeRuleInfo::getEffectiveTime, new Date());
            // 修改上一个失效, 同时将关联的返点改成失效
            LambdaQueryWrapper<AcctTypeRuleInfo> aq = new LambdaQueryWrapper<>();
            aq.eq(AcctTypeRuleInfo::getAcctTypeId, acctTypeRuleInfoObj.getAcctTypeId())
                    .eq(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode());
            AcctTypeRuleInfo acctTypeRuleInfo1 = this.getOne(aq);
            if (acctTypeRuleInfo1 != null) {
                // 存在生效中的规则，修改关联的返点规则为失效
                LambdaUpdateWrapper<RebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                rebateInfoLambdaUpdateWrapper.eq(RebateInfo::getAcctTypeRuleId, acctTypeRuleInfo1.getId())
                        .in(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode(), AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode())
                        .set(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
                rebateInfoMapper.update(rebateInfoLambdaUpdateWrapper);
                acctTypeRuleInfo1.setEffectiveStatusCode(AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
                acctTypeRuleInfo1.setEndTime(new Date());
                acctTypeRuleInfo1.setUpdateBy(updateBy);
                acctTypeRuleInfo1.setUpdateTime(null);
                this.updateById(acctTypeRuleInfo1);
            }
            AcctTypeRuleInfo newTypeRuleInfo =  this.getById(id);
            this.updateAdvertiserAcctRebateInfo(acctTypeRuleInfo1,newTypeRuleInfo);
        } else {
            // 时间生效
            // 判断生效时间是否大于当前时间1分钟
            if (acctTypeRuleInfo.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000) {
                throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR.getCode(), "生效时间必须大于当前时间1分钟");
            }
            updateWrapper.set(AcctTypeRuleInfo::getEffectiveTime, acctTypeRuleInfo.getEffectiveTime());
            updateWrapper.set(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
            // 添加定时任务，定时开启规则
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(id.toString());
            addSysJobReqVo.setJobName("acctTypeRuleInfoUpdateInEffective");
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.AcctTypeRuleInfoUpdateInEffective");
            addSysJobReqVo.setJobGroup("base");
            addSysJobReqVo.setStatus(1);
            addSysJobReqVo.setStartTime(acctTypeRuleInfo.getEffectiveTime());
            addSysJobReqVo.setIsImmediate(1);
            jobFeignService.insertJob(addSysJobReqVo);
        }
        updateWrapper.set(AcctTypeRuleInfo::getUpdateTime, new Date())
                .set(AcctTypeRuleInfo::getUpdateBy, updateBy);
        return this.update(updateWrapper);
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        // 获取记录
        AcctTypeRuleInfo acctTypeRuleInfoObj = this.getById(id);
        if (acctTypeRuleInfoObj == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前规则不存在");
        }
        // 获取当前生效的账户分类规则
        LambdaQueryWrapper<AcctTypeRuleInfo> acctTypeRuleInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        acctTypeRuleInfoLambdaQueryWrapper.eq(AcctTypeRuleInfo::getAcctTypeId, acctTypeRuleInfoObj.getAcctTypeId())
                .eq(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode());
        AcctTypeRuleInfo inEffectAcctTypeRuleInfo = this.getOne(acctTypeRuleInfoLambdaQueryWrapper);
        if (inEffectAcctTypeRuleInfo != null){
            // 存在生效中的规则，修改关联的返点规则为失效
            LambdaUpdateWrapper<RebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            rebateInfoLambdaUpdateWrapper.eq(RebateInfo::getAcctTypeRuleId, inEffectAcctTypeRuleInfo.getId())
                    .in(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode(), AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode())
                    .set(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode())
                    .set(RebateInfo::getEndTime, new Date());
            rebateInfoMapper.update(rebateInfoLambdaUpdateWrapper);
        }
        // 修改已生效的规则为失效
        LambdaUpdateWrapper<AcctTypeRuleInfo> aq = new LambdaUpdateWrapper<>();
        aq.eq(AcctTypeRuleInfo::getAcctTypeId, acctTypeRuleInfoObj.getAcctTypeId())
                .eq(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode())
                .set(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode())
                .set(AcctTypeRuleInfo::getUpdateTime, new Date())
                .set(AcctTypeRuleInfo::getEndTime, new Date())
                .set(AcctTypeRuleInfo::getUpdateBy, acctTypeRuleInfoObj.getCreateBy());
        this.update(aq);
        acctTypeRuleInfoObj.setEffectiveStatusCode(AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode());
        acctTypeRuleInfoObj.setEffectiveTime(new Date());
        acctTypeRuleInfoObj.setUpdateTime(new Date());
        this.updateAdvertiserAcctRebateInfo(inEffectAcctTypeRuleInfo, acctTypeRuleInfoObj);
        return this.updateById(acctTypeRuleInfoObj);
    }

    private void updateAdvertiserAcctRebateInfo(AcctTypeRuleInfo oldAcctTypeRuleInfo, AcctTypeRuleInfo newAcctTypeRuleInfo){
        if (oldAcctTypeRuleInfo != null) {
            //将已经生效的广告账户都改为失效
            LambdaUpdateWrapper<AdvertiserAcctRebateInfo> advertiserAcctInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            advertiserAcctInfoLambdaUpdateWrapper.eq(AdvertiserAcctRebateInfo::getAcctTypeRuleId, oldAcctTypeRuleInfo.getId())
                    .isNull(AdvertiserAcctRebateInfo::getEndTime)
                    .set(AdvertiserAcctRebateInfo::getEndTime, new Date())
                    .set(AdvertiserAcctRebateInfo::getUpdateBy, 1);
            advertiserAcctRebateInfoService.update(advertiserAcctInfoLambdaUpdateWrapper);
        }
        if (newAcctTypeRuleInfo != null) {
            // 获取关联的广告账户信息
            List<Long> advertiserAcctIds = advertiserAcctInfoMapper.selectObjs(new LambdaQueryWrapper<AdvertiserAcctInfo>().eq(AdvertiserAcctInfo::getAcctTypeId, newAcctTypeRuleInfo.getAcctTypeId()));
            if (Collections.isEmpty(advertiserAcctIds)){
                return;
            }
            // 广告账户重新匹配返点信息
            advertiserAcctRebateInfoService.updateAdvertiserAcctRebateInfoByAdvertiserAcctInfo(newAcctTypeRuleInfo.getAcctTypeId());
        }
    }

    @Override
    public boolean closeRuleById(Long id, String updateBy) {
        AcctTypeRuleInfo acctTypeRuleInfoObj = this.getById(id);
        if (acctTypeRuleInfoObj == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前规则不存在");
        }
        if (!AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode().equals(acctTypeRuleInfoObj.getEffectiveStatusCode())) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR.getCode(), "只能关闭待生效状态的规则");
        }
        LambdaUpdateWrapper<AcctTypeRuleInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AcctTypeRuleInfo::getId, id)
                .set(AcctTypeRuleInfo::getUpdateBy, updateBy)
                .set(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.PENDING_ACTIVATION.getCode())
                .set(AcctTypeRuleInfo::getEndTime, new Date())
                .set(AcctTypeRuleInfo::getUpdateTime, null);
        // 修改关联的返点为失效
        LambdaUpdateWrapper<RebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(RebateInfo::getAcctTypeRuleId, id).in(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.IN_EFFECTIVE.getCode(), AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode())
                .set(RebateInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
        rebateInfoMapper.update(rebateInfoLambdaUpdateWrapper);
        // 调用动态任务，删除定时任务
        DeleteSysJobReqVo deleteSysJobReqVo = new DeleteSysJobReqVo();
        deleteSysJobReqVo.setJobId(id.toString());
        deleteSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.AcctTypeRuleInfoUpdateInEffective");
        deleteSysJobReqVo.setJobGroup("base");
        Result<String> result = jobFeignService.deleteJob(deleteSysJobReqVo);
        if (!result.getCode().equals("000000")) {
            log.error("删除定时任务失败,msg=" + result.getMsg());
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR.getCode(), "删除定时任务失败");
        }

        return this.update(updateWrapper);
    }

    @Transactional
    @Override
    public boolean copyRule(AcctTypeRuleCopyReqVo reqVo, String userId) {
        // 获取被复制的规则id,判断是否存在
        AcctTypeRuleInfo acctTypeRuleInfo = this.getById(reqVo.getAcctTypeRuleId());
        if (acctTypeRuleInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "被复制的规则不存在");
        }
        // 判断代理商是否为当前企业下
        AgentInfo agentInfo = agentInfoMapper.selectById(reqVo.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前代理商不存在");
        }
        if (!agentInfo.getCorporateId().equals(reqVo.getCorporateId())){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "所选代理商非当前企业下");
        }
        // 判断账户分类是否为当前代理商下
        AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectById(reqVo.getAcctTypeId());
        if (acctTypeInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前账户分类不存在");
        }
        if (!acctTypeInfo.getAgentId().equals(reqVo.getAgentId())){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "所选账户分类非当前代理商下");
        }
        // 判断当前账户分类下是否存在待生效的规则， 判断当前在名称是否重复
        LambdaQueryWrapper<AcctTypeRuleInfo> queryPendingEffectiveQueryWrapper = new LambdaQueryWrapper<>();
        queryPendingEffectiveQueryWrapper.eq(AcctTypeRuleInfo::getAcctTypeId, reqVo.getAcctTypeId())
                .eq(AcctTypeRuleInfo::getEffectiveStatusCode, AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode())
                .eq(AcctTypeRuleInfo::getDeleted, 1);
        if (this.count(queryPendingEffectiveQueryWrapper)>0){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对应账户分类下已存在待生效规则");
        }
        LambdaQueryWrapper<AcctTypeRuleInfo> queryByNameQueryWrapper = new LambdaQueryWrapper<>();
        queryByNameQueryWrapper.eq(AcctTypeRuleInfo::getAcctTypeId, reqVo.getAcctTypeId())
                .eq(AcctTypeRuleInfo::getRuleName, reqVo.getRuleName())
                .eq(AcctTypeRuleInfo::getDeleted, 1);
        long count = this.count(queryByNameQueryWrapper);
        if (count>0){
            reqVo.setRuleName(reqVo.getRuleName()+String.format("%02d", count));
        }
        // 复制账户分类规则到指定代理商的账户分类下
        AcctTypeRuleInfo newAcctTypeRuleInfo = new AcctTypeRuleInfo();
        newAcctTypeRuleInfo.setAcctTypeId(reqVo.getAcctTypeId());
        newAcctTypeRuleInfo.setRuleName(reqVo.getRuleName());
        newAcctTypeRuleInfo.setEffectiveStatusCode(AcctTypeRuleEffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
        newAcctTypeRuleInfo.setImmediateEffectiveCode(reqVo.getImmediateEffectiveCode());
        if (EffectiveModeEnum.TIME_EFFECTIVE.getCode().equals(reqVo.getImmediateEffectiveCode())){
            newAcctTypeRuleInfo.setEffectiveTime(reqVo.getEffectiveTime());
        }
        newAcctTypeRuleInfo.setCreateBy(userId);
        newAcctTypeRuleInfo.setUpdateBy(userId);
        this.save(newAcctTypeRuleInfo);
        // 复制行业分类到新增加的账户分类规则下
        LambdaQueryWrapper<IndustryClassInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IndustryClassInfo::getAcctTypeRuleId, acctTypeRuleInfo.getId()).eq(IndustryClassInfo::getDeleted, 1);
        List<IndustryClassInfo> industryClassInfoList = industryClassInfoMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(industryClassInfoList)){
            return true;
        }
        List<IndustryClassInfo> newIndustryClassInfoList = new ArrayList<>();
        List<IndustryClassRuleInfo> newIndustryClassRuleInfoList = new ArrayList<>();
        for (IndustryClassInfo industryClassInfo : industryClassInfoList){
            IndustryClassInfo newIndustryClassInfo = new IndustryClassInfo();
            newIndustryClassInfo.setId(IdWorker.getId());
            newIndustryClassInfo.setAcctTypeRuleId(newAcctTypeRuleInfo.getId());
            newIndustryClassInfo.setIndustryClassName(industryClassInfo.getIndustryClassName());
            newIndustryClassInfo.setCreateBy(userId);
            newIndustryClassInfo.setUpdateBy(userId);
            newIndustryClassInfoList.add(newIndustryClassInfo);
            // 复制行业分类规则到新增加的行业分类下
            LambdaQueryWrapper<IndustryClassRuleInfo> queryIndustryClassRuleInfoQueryWrapper = new LambdaQueryWrapper<>();
            queryIndustryClassRuleInfoQueryWrapper.eq(IndustryClassRuleInfo::getIndustryClassId, industryClassInfo.getId()).eq(IndustryClassRuleInfo::getDeleted, 1);
            List<IndustryClassRuleInfo> industryClassRuleInfoList = industryClassRuleInfoMapper.selectList(queryIndustryClassRuleInfoQueryWrapper);
            if (CollectionUtils.isEmpty(industryClassRuleInfoList)){
                continue;
            }
            for (IndustryClassRuleInfo industryClassRuleInfo : industryClassRuleInfoList){
                IndustryClassRuleInfo newIndustryClassRuleInfo = new IndustryClassRuleInfo();
                newIndustryClassRuleInfo.setFirstIndustryId(industryClassRuleInfo.getFirstIndustryId());
                newIndustryClassRuleInfo.setSecondIndustryId(industryClassRuleInfo.getSecondIndustryId());
                newIndustryClassRuleInfo.setDistributionModeId(industryClassRuleInfo.getDistributionModeId());
                newIndustryClassRuleInfo.setIndustryClassId(newIndustryClassInfo.getId());
                newIndustryClassRuleInfo.setCreateBy(userId);
                newIndustryClassRuleInfo.setUpdateBy(userId);
                newIndustryClassRuleInfoList.add(newIndustryClassRuleInfo);
            }
        }
        // 判断账户分了是否为立即生效， 如果为立即生效，调用修改生效状态接口,否则添加定时任务
        if (EffectiveModeEnum.IMMEDIATE_EFFECTIVE.getCode().equals(newAcctTypeRuleInfo.getImmediateEffectiveCode())){
            this.updateEffectiveStatusById(newAcctTypeRuleInfo.getId());
        } else {
            // 添加定时任务，定时开启规则
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(newAcctTypeRuleInfo.getId().toString());
            addSysJobReqVo.setJobName("acctTypeRuleInfoUpdateInEffective");
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.AcctTypeRuleInfoUpdateInEffective");
            addSysJobReqVo.setJobGroup("base");
            addSysJobReqVo.setStatus(1);
            addSysJobReqVo.setStartTime(acctTypeRuleInfo.getEffectiveTime());
            addSysJobReqVo.setIsImmediate(1);
            jobFeignService.insertJob(addSysJobReqVo);
        }
        industryClassInfoMapper.batchInsert(newIndustryClassInfoList);
        industryClassRuleInfoMapper.batchInsert(newIndustryClassRuleInfoList);
        return true;
    }

    @Override
    public AcctTypeRuleInfoRespVo findById(Long id) {
        return baseMapper.findById(id);
    }

    @Override
    public Page<AcctTypeRuleInfoRespVo> finPage(Integer pageIndex, Integer pageSize, Long acctTypeId, String effectiveStatusCode) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<AcctTypeRuleInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .orderByAsc("effectiveStatus.sort");
        if (acctTypeId != null) {
            queryWrapper.eq("t.acct_type_id", acctTypeId);
        }
        if (StringUtils.hasLength(effectiveStatusCode)) {
            queryWrapper.eq("t.effective_status_code", effectiveStatusCode);
        }
        return (Page<AcctTypeRuleInfoRespVo>) baseMapper.finPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    @Override
    public List<AcctTypeRuleInfoRespVo> finSelect(Long acctTypeId, String effectiveStatusCode) {
        QueryWrapper<AcctTypeRuleInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .orderByAsc("effectiveStatus.sort");
        if (acctTypeId != null) {
            queryWrapper.eq("t.acct_type_id", acctTypeId);
        }
        if (StringUtils.hasLength(effectiveStatusCode)) {
            queryWrapper.in("t.effective_status_code", effectiveStatusCode.split(","));
        }
        return baseMapper.findList(queryWrapper);
    }


}
