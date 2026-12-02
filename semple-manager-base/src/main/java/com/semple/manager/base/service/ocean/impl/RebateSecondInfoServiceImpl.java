package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AdvertiserAcctRebateInfo;
import com.semple.manager.base.bean.ocean.RebateInfo;
import com.semple.manager.base.bean.ocean.RebateSecondInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.RebateSecondInfoMapper;
import com.semple.manager.base.service.ocean.RebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.QueryRebateInforReqVo;
import com.semple.manager.base.vo.req.UpdateRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @ClassName RebateSecondInfoServiceImpl
 * @Author feilong
 * @Date 2026/4/28 11:09
 * @Description
 */
@Service
public class RebateSecondInfoServiceImpl extends ServiceImpl<RebateSecondInfoMapper, RebateSecondInfo> implements RebateSecondInfoService {
    @Override
    public RebateSecondInfo insert(AddRebateSecondInfoReqVo addRebateSecondInfoReqVo) {
        RebateSecondInfo rebateSecondInfo = new RebateSecondInfo();
        BeanUtils.copyProperties(addRebateSecondInfoReqVo, rebateSecondInfo);
        rebateSecondInfo.setCreateBy(addRebateSecondInfoReqVo.getCreatedBy());
        rebateSecondInfo.setUpdateBy(addRebateSecondInfoReqVo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<RebateSecondInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RebateSecondInfo::getAgentId, addRebateSecondInfoReqVo.getAgentId())
                .eq(RebateSecondInfo::getAcctTypeId, addRebateSecondInfoReqVo.getAcctTypeId())
                .eq(RebateSecondInfo::getAcctTypeRuleId, addRebateSecondInfoReqVo.getAcctTypeRuleId())
                .eq(RebateSecondInfo::getIndustryTypeId, addRebateSecondInfoReqVo.getIndustryTypeId())
                .eq(RebateSecondInfo::getSystemTagId, addRebateSecondInfoReqVo.getSystemTagId())
                .eq(RebateSecondInfo::getDeleted, 1)
                .in(RebateSecondInfo::getEffectiveStatusCode,"PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (baseMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前返点信息已存在，请更新！");
        }
        rebateSecondInfo.setEffectiveStatusCode(addRebateSecondInfoReqVo.getEffectiveStatusCode());
        if (baseMapper.insert(rebateSecondInfo) != 1) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return this.getById(rebateSecondInfo.getId());
    }

    @Override
    public Boolean delete(Long id, String userId) {
        RebateSecondInfo rebateSecondInfo = this.getById(id);
        if (rebateSecondInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 已失效的返点不可删除
        if (rebateSecondInfo.getEffectiveStatusCode().equals("EXPIRED_EFFECTIVE")) {
            throw new BaseServiceException(ExceptionEnum.REBATE_EFFECTIVE_STATUS_NOT_DELETE);
        }
        LambdaUpdateWrapper<RebateSecondInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(RebateSecondInfo::getId, id)
                .set(RebateSecondInfo::getDeleted, 0)
                .set(RebateSecondInfo::getUpdateBy, userId);
        return this.update(updateWrapper);
    }

    @Override
    public Long update(UpdateRebateSecondInfoReqVo updateRebateSecondInfoReqVo) {
        if (updateRebateSecondInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            RebateSecondInfo oldRebateSecondInfo = new RebateSecondInfo();
            oldRebateSecondInfo.setAgentId(updateRebateSecondInfoReqVo.getAgentId());
            oldRebateSecondInfo.setAcctTypeId(updateRebateSecondInfoReqVo.getAcctTypeId());
            oldRebateSecondInfo.setAcctTypeRuleId(updateRebateSecondInfoReqVo.getAcctTypeRuleId());
            oldRebateSecondInfo.setIndustryTypeId(updateRebateSecondInfoReqVo.getIndustryTypeId());
            oldRebateSecondInfo.setSystemTagId(updateRebateSecondInfoReqVo.getSystemTagId());
            oldRebateSecondInfo.setUpdateBy(updateRebateSecondInfoReqVo.getUpdateBy());
            // 修改当前生效的返点为失效
            this.update(new LambdaUpdateWrapper<>(RebateSecondInfo.class).eq(RebateSecondInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(RebateSecondInfo::getAgentId, updateRebateSecondInfoReqVo.getAgentId())
                    .eq(RebateSecondInfo::getAcctTypeId, updateRebateSecondInfoReqVo.getAcctTypeId())
                    .eq(RebateSecondInfo::getAcctTypeRuleId, updateRebateSecondInfoReqVo.getAcctTypeRuleId())
                    .eq(RebateSecondInfo::getIndustryTypeId, updateRebateSecondInfoReqVo.getIndustryTypeId())
                    .eq(RebateSecondInfo::getSystemTagId, updateRebateSecondInfoReqVo.getSystemTagId())
                    .set(RebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(RebateSecondInfo::getUpdateBy, updateRebateSecondInfoReqVo.getUpdateBy())
                    .set(RebateSecondInfo::getEndTime, new Date()));
        } else if (updateRebateSecondInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<RebateSecondInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            rebateInfoLambdaUpdateWrapper.eq(RebateSecondInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(RebateSecondInfo::getAgentId, updateRebateSecondInfoReqVo.getAgentId())
                    .eq(RebateSecondInfo::getAcctTypeId, updateRebateSecondInfoReqVo.getAcctTypeId())
                    .eq(RebateSecondInfo::getAcctTypeRuleId, updateRebateSecondInfoReqVo.getAcctTypeRuleId())
                    .eq(RebateSecondInfo::getIndustryTypeId, updateRebateSecondInfoReqVo.getIndustryTypeId())
                    .eq(RebateSecondInfo::getSystemTagId, updateRebateSecondInfoReqVo.getSystemTagId())
                    .set(RebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(RebateSecondInfo::getUpdateBy, updateRebateSecondInfoReqVo.getUpdateBy())
                    .set(RebateSecondInfo::getEndTime, new Date());
            this.update(rebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        RebateSecondInfo rebateSecondInfo = new RebateSecondInfo();
        rebateSecondInfo.setAcctTypeId(updateRebateSecondInfoReqVo.getAcctTypeId());
        rebateSecondInfo.setAcctTypeRuleId(updateRebateSecondInfoReqVo.getAcctTypeRuleId());
        rebateSecondInfo.setAgentId(updateRebateSecondInfoReqVo.getAgentId());
        rebateSecondInfo.setIndustryTypeId(updateRebateSecondInfoReqVo.getIndustryTypeId());
        rebateSecondInfo.setSystemTagId(updateRebateSecondInfoReqVo.getSystemTagId());
        rebateSecondInfo.setRebateTypeId(updateRebateSecondInfoReqVo.getRebateTypeId());
        rebateSecondInfo.setPrivatePolicy(updateRebateSecondInfoReqVo.getPrivatePolicy());
        rebateSecondInfo.setPublicPolicy(updateRebateSecondInfoReqVo.getPublicPolicy());
        rebateSecondInfo.setPrivateAfter(updateRebateSecondInfoReqVo.getPrivateAfter());
        rebateSecondInfo.setPublicAfter(updateRebateSecondInfoReqVo.getPublicAfter());
        rebateSecondInfo.setEffectiveTime(updateRebateSecondInfoReqVo.getEffectiveTime());
        rebateSecondInfo.setEffectiveStatusCode(updateRebateSecondInfoReqVo.getEffectiveStatusCode());
        rebateSecondInfo.setCreateBy(updateRebateSecondInfoReqVo.getUpdateBy());
        rebateSecondInfo.setUpdateBy(updateRebateSecondInfoReqVo.getUpdateBy());
        this.save(rebateSecondInfo);
        return rebateSecondInfo.getId();
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        RebateSecondInfo rebateSecondInfo = this.getById(id);
        if (rebateSecondInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        rebateSecondInfo.setUpdateTime(new Date());
        rebateSecondInfo.setEffectiveTime(new Date());
        rebateSecondInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        this.updateById(rebateSecondInfo);
        // 修改历史返点为失效
        return this.update(new LambdaUpdateWrapper<>(RebateSecondInfo.class).eq(RebateSecondInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                .eq(RebateSecondInfo::getAgentId, rebateSecondInfo.getAgentId())
                .eq(RebateSecondInfo::getAcctTypeId, rebateSecondInfo.getAcctTypeId())
                .eq(RebateSecondInfo::getAcctTypeRuleId, rebateSecondInfo.getAcctTypeRuleId())
                .eq(RebateSecondInfo::getIndustryTypeId, rebateSecondInfo.getIndustryTypeId())
                .eq(RebateSecondInfo::getSystemTagId, rebateSecondInfo.getSystemTagId())
                .ne(RebateSecondInfo::getId, id)
                .set(RebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                .set(RebateSecondInfo::getUpdateBy, rebateSecondInfo.getUpdateBy())
                .set(RebateSecondInfo::getEndTime, new Date()));
    }

    @Override
    public Page<RebateSecondInfoRespVo> findAll(Integer pageIndex, Integer pageSize,Long corporateId, Long agentId, String id, String effectiveStatus) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, agentId, id,effectiveStatus);
    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long agentId, Long rePointId) {
        return baseMapper.findGroupByEffectiveStatusCount(corporateId, agentId, rePointId);
    }

    @Override
    public List<RebateSecondInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, Long acctTypeId, Long acctTypeRuleId, Long industryClassId, Long systemTagId, BigDecimal publicPolicy, String publicPolicyWhere, BigDecimal privatePolicy, String privatePolicyWhere, String id) {
        return baseMapper.findUpdateRebate(corporateId, agentId, acctTypeId, acctTypeRuleId, industryClassId, systemTagId, publicPolicy, publicPolicyWhere, privatePolicy, privatePolicyWhere, id);
    }

    @Override
    public List<RebateSecondInfoRespVo> findList(List<Long> ids) {
        return baseMapper.findList(ids);
    }
}
