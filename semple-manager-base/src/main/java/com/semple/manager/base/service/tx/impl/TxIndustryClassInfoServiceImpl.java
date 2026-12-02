package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxIndustryClassInfo;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.tx.*;
import com.semple.manager.base.service.tx.TxIndustryClassInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.tx.AddTxIndustryClassInfoReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxIndustryClassInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年08月12日 10:32
 * @description
 */
@Service
public class TxIndustryClassInfoServiceImpl extends ServiceImpl<TxIndustryClassInfoMapper, TxIndustryClassInfo>implements TxIndustryClassInfoService {
   @Autowired
   private TxRebateInfoMapper txRebateInfoMapper;
   @Autowired
   private TxAdvertiserAcctInfoMapper txAdvertiserAcctInfoMapper;
   @Autowired
   private TxRebateInsertApprovalMapper txRebateInsertApprovalMapper;
   @Autowired
   private TxRebateUpdateApprovalMapper txRebateUpdateApprovalMapper;

    @Override
    public Boolean add(AddTxIndustryClassInfoReqVo reqVo, String userId) {
        List<String> industryClassNames = reqVo.getIndustryClassNames().stream().distinct().collect(Collectors.toList());
        if (industryClassNames.size() != reqVo.getIndustryClassNames().size()){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "行业分类名称不可重复");
        }
        LambdaQueryWrapper<TxIndustryClassInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(TxIndustryClassInfo::getIndustryClassName, industryClassNames)
                .eq(TxIndustryClassInfo::getAgentId, reqVo.getAgentId()).eq(TxIndustryClassInfo::getDeleted, 1);
        if (this.count(queryWrapper) > 0){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "行业分类名称不可重复");
        }
        List<TxIndustryClassInfo> txIndustryClassInfoList = industryClassNames.stream().map(industryClassName -> {
            TxIndustryClassInfo txIndustryClassInfo = new TxIndustryClassInfo();
            txIndustryClassInfo.setAgentId(reqVo.getAgentId());
            txIndustryClassInfo.setIndustryClassName(industryClassName);
            txIndustryClassInfo.setCreateBy(userId);
            txIndustryClassInfo.setUpdateBy(userId);
            return txIndustryClassInfo;
        }).collect(Collectors.toList());
        return this.saveBatch(txIndustryClassInfoList);
    }

    @Override
    public Boolean delete(Long id, String userId) {
        TxIndustryClassInfo txIndustryClassInfo = this.getById(id);
        if (txIndustryClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到行业分类信息");
        }
         // 判断，广告账户和返点是否引用行业分类
        if (txRebateInfoMapper.countRelativeRebateByIndustryClassIdAndEffectiveStatus(id, Arrays.asList(EffectiveStatusEnum.IN_EFFECTIVE.getCode(), EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) > 0
                || txAdvertiserAcctInfoMapper.countRelationAdvByIndustryClassId(id) > 0
                || txRebateInsertApprovalMapper.countRelatedRebateInsetApprovalByIndustryClassIdAndApprovalStatusCode(id, ApprovalStatusEnum.PENDING_APPROVAL.getCode()) >0
            || txRebateUpdateApprovalMapper.countRelatedRebateUpdateApprovalByIndustryClassIdAndApprovalStatusCode(id, ApprovalStatusEnum.PENDING_APPROVAL.getCode()) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "该行业分类存在引用，不可删除");
        }
        LambdaUpdateWrapper<TxIndustryClassInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TxIndustryClassInfo::getId, id)
                .set(TxIndustryClassInfo::getDeleted, 0)
                .set(TxIndustryClassInfo::getUpdateBy, userId);
        return this.update(updateWrapper);
    }

    @Override
    public Page<QueryTxIndustryClassInfoRespVo> findPage(Long agentId, Integer pageIndex, Integer pageSize) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), agentId);
    }

    @Override
    public List<QueryTxIndustryClassInfoRespVo> findList(Long agentId) {
        return baseMapper.findList(agentId);
    }
}
