package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxRebateSecondInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.tx.TxRebateSecondInfoMapper;
import com.semple.manager.base.service.tx.TxRebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.tx.AddTxRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.tx.TxRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName TxRebateSecondInfoServiceImpl
 * @Author feilong
 * @Date 2026/4/28 13:50
 * @Description
 */
@Service
public class TxRebateSecondInfoServiceImpl extends ServiceImpl<TxRebateSecondInfoMapper, TxRebateSecondInfo> implements TxRebateSecondInfoService {

    @Override
    public TxRebateSecondInfo insert(AddTxRebateSecondInfoReqVo addTxRebateSecondInfoReqVo) {
        TxRebateSecondInfo txRebateSecondInfo = new TxRebateSecondInfo();
        BeanUtils.copyProperties(addTxRebateSecondInfoReqVo, txRebateSecondInfo);
        txRebateSecondInfo.setCreateBy(addTxRebateSecondInfoReqVo.getCreatedBy());
        txRebateSecondInfo.setUpdateBy(addTxRebateSecondInfoReqVo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<TxRebateSecondInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxRebateSecondInfo::getAgentId, txRebateSecondInfo.getAgentId())
                .eq(TxRebateSecondInfo::getIndustryClassId, txRebateSecondInfo.getIndustryClassId())
                .eq(TxRebateSecondInfo::getDeleted, 1)
                .in(TxRebateSecondInfo::getEffectiveStatusCode,"PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前返点信息已存在，请更新！");
        }
        txRebateSecondInfo.setEffectiveStatusCode(txRebateSecondInfo.getEffectiveStatusCode());
        if (!this.save(txRebateSecondInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return txRebateSecondInfo;
    }

    @Override
    public Boolean delete(Long id, String userId) {
        TxRebateSecondInfo txRebateSecondInfo = this.getById(id);
        if (txRebateSecondInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 已失效的返点不可删除
        if (txRebateSecondInfo.getEffectiveStatusCode().equals("EXPIRED_EFFECTIVE")) {
            throw new BaseServiceException(ExceptionEnum.REBATE_EFFECTIVE_STATUS_NOT_DELETE);
        }
        LambdaUpdateWrapper<TxRebateSecondInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TxRebateSecondInfo::getId, id)
                .set(TxRebateSecondInfo::getDeleted, 0)
                .set(TxRebateSecondInfo::getUpdateBy, userId);
        return this.update(updateWrapper);
    }

    @Override
    public Long update(UpdateTxRebateSecondInfoReqVo updateTxRebateSecondInfoReqVo) {
        if (updateTxRebateSecondInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            LambdaUpdateWrapper<TxRebateSecondInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            rebateInfoLambdaUpdateWrapper.eq(TxRebateSecondInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(TxRebateSecondInfo::getAgentId, updateTxRebateSecondInfoReqVo.getAgentId())
                    .eq(TxRebateSecondInfo::getIndustryClassId, updateTxRebateSecondInfoReqVo.getIndustryClassId())
                    .set(TxRebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(TxRebateSecondInfo::getUpdateBy, updateTxRebateSecondInfoReqVo.getUpdateBy())
                    .set(TxRebateSecondInfo::getEndTime, new Date());
            this.update(rebateInfoLambdaUpdateWrapper);
        } else if (updateTxRebateSecondInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<TxRebateSecondInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            rebateInfoLambdaUpdateWrapper.eq(TxRebateSecondInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(TxRebateSecondInfo::getAgentId, updateTxRebateSecondInfoReqVo.getAgentId())
                    .eq(TxRebateSecondInfo::getIndustryClassId, updateTxRebateSecondInfoReqVo.getIndustryClassId())
                    .set(TxRebateSecondInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(TxRebateSecondInfo::getUpdateBy, updateTxRebateSecondInfoReqVo.getUpdateBy())
                    .set(TxRebateSecondInfo::getEndTime, new Date());
            this.update(rebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        TxRebateSecondInfo txRebateSecondInfo = new TxRebateSecondInfo();
        txRebateSecondInfo.setAgentId(updateTxRebateSecondInfoReqVo.getAgentId());
        txRebateSecondInfo.setIndustryClassId(updateTxRebateSecondInfoReqVo.getIndustryClassId());
        txRebateSecondInfo.setRebateTypeId(updateTxRebateSecondInfoReqVo.getRebateTypeId());
        txRebateSecondInfo.setPrivatePolicy(updateTxRebateSecondInfoReqVo.getPrivatePolicy());
        txRebateSecondInfo.setPublicPolicy(updateTxRebateSecondInfoReqVo.getPublicPolicy());
        txRebateSecondInfo.setPrivateAfter(updateTxRebateSecondInfoReqVo.getPrivateAfter());
        txRebateSecondInfo.setPublicAfter(updateTxRebateSecondInfoReqVo.getPublicAfter());
        txRebateSecondInfo.setEffectiveTime(updateTxRebateSecondInfoReqVo.getEffectiveTime());
        txRebateSecondInfo.setEffectiveStatusCode(updateTxRebateSecondInfoReqVo.getEffectiveStatusCode());
        txRebateSecondInfo.setCreateBy(updateTxRebateSecondInfoReqVo.getUpdateBy());
        txRebateSecondInfo.setUpdateBy(updateTxRebateSecondInfoReqVo.getUpdateBy());
        this.save(txRebateSecondInfo);
        return txRebateSecondInfo.getId();
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        TxRebateSecondInfo txRebateSecondInfo = this.getById(id);
        if (txRebateSecondInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        txRebateSecondInfo.setUpdateTime(new Date());
        txRebateSecondInfo.setEffectiveTime(new Date());
        txRebateSecondInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        return this.updateById(txRebateSecondInfo);
    }

    @Override
    public Page<QueryTxRebateSecondInfoRespVo> findPage(TxRebateSecondInfoReqVo reqVo) {
        return baseMapper.findPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo.getCorporateId(), reqVo.getAgentId(), reqVo.getIndustryClassId(), reqVo.getEffectiveStatus(), reqVo.getRePointId());
    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long agentId, String rePointId) {
        return baseMapper.findGroupByEffectiveStatusCount(corporateId, agentId, rePointId);
    }

    @Override
    public List<QueryTxRebateSecondInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, Long industryClassId, String id) {
        return baseMapper.findUpdateRebate(corporateId, id,agentId, industryClassId);
    }

    @Override
    public Map<String, QueryTxRebateSecondInfoRespVo> queryRebateInfo(List<QueryRebateSecondInfoReqVo> queryRebateSecondInfoReqVos) {
        Map<String, QueryTxRebateSecondInfoRespVo> rebateInfoMap = new HashMap<>();
        for (QueryRebateSecondInfoReqVo queryRebateSecondInfoReqVo : queryRebateSecondInfoReqVos) {
            QueryTxRebateSecondInfoRespVo queryTxRebateSecondInfoRespVo = baseMapper.queryRebateInfo(queryRebateSecondInfoReqVo.getAgentId(),queryRebateSecondInfoReqVo.getIndustryClassId());
            rebateInfoMap.put(String.valueOf(queryRebateSecondInfoReqVo.getIndustryClassId()), queryTxRebateSecondInfoRespVo);
        }
        return rebateInfoMap;
    }
}
