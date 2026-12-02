package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctRebateInfo;
import com.semple.manager.base.bean.tx.TxRebateInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.tx.TxRebateInfoMapper;
import com.semple.manager.base.service.tx.TxAdvertiserAcctRebateInfoService;
import com.semple.manager.base.service.tx.TxRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.AddTxRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.TxRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.utils.util.JsonUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年08月12日 10:33
 * @description
 */
@Service
public class TxRebateInfoServiceImpl extends ServiceImpl<TxRebateInfoMapper, TxRebateInfo> implements TxRebateInfoService {
    @Autowired
    private TxAdvertiserAcctRebateInfoService txAdvertiserAcctRebateInfoService;
    @Override
    public TxRebateInfo insert(AddTxRebateInfoReqVo txRebateInfoReqVo) {
        TxRebateInfo txRebateInfo = new TxRebateInfo();
        BeanUtils.copyProperties(txRebateInfoReqVo, txRebateInfo);
        txRebateInfo.setCreateBy(txRebateInfoReqVo.getCreatedBy());
        txRebateInfo.setUpdateBy(txRebateInfoReqVo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<TxRebateInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxRebateInfo::getCustId, txRebateInfo.getCustId())
                .eq(TxRebateInfo::getAgentId, txRebateInfo.getAgentId())
                .eq(TxRebateInfo::getIndustryClassId, txRebateInfo.getIndustryClassId())
                .eq(TxRebateInfo::getDeleted, 1)
                .in(TxRebateInfo::getEffectiveStatusCode,"PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前返点信息已存在，请更新！");
        }
        txRebateInfo.setEffectiveStatusCode(txRebateInfo.getEffectiveStatusCode());
        if (!this.save(txRebateInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        // 当返点为生效时，找到符合条件的广告账户，结束当前生效的返点，并新增返点
        if(txRebateInfo.getEffectiveStatusCode().equals("IN_EFFECTIVE")){
            this.updateAdvertiserAcctRebateInfo(null,txRebateInfo);
        }
        return txRebateInfo;
    }

    @Override
    public Boolean delete(Long id, String userId) {
        TxRebateInfo txRebateInfo = this.getById(id);
        if (txRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 已失效的返点不可删除
        if (txRebateInfo.getEffectiveStatusCode().equals("EXPIRED_EFFECTIVE")) {
            throw new BaseServiceException(ExceptionEnum.REBATE_EFFECTIVE_STATUS_NOT_DELETE);
        }
        LambdaUpdateWrapper<TxRebateInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TxRebateInfo::getId, id)
                .set(TxRebateInfo::getDeleted, 0)
                .set(TxRebateInfo::getUpdateBy, userId);
        // 修改没有失效的广告账户返点信息为失效
        LambdaUpdateWrapper<TxAdvertiserAcctRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(TxAdvertiserAcctRebateInfo::getRebateId, txRebateInfo.getId())
                .eq(TxAdvertiserAcctRebateInfo::getDeleted, 1)
                .isNull(TxAdvertiserAcctRebateInfo::getEndTime)
                .set(TxAdvertiserAcctRebateInfo::getEndTime, new Date());
        txAdvertiserAcctRebateInfoService.update(rebateInfoLambdaUpdateWrapper);
        return this.update(updateWrapper);
    }

    @Override
    public Long update(UpdateTxRebateInfoReqVo updateTxRebateInfoReqVo) {
        if (updateTxRebateInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            TxRebateInfo oldRebateInfo = new TxRebateInfo();
            oldRebateInfo.setCustId(updateTxRebateInfoReqVo.getCustId());
            oldRebateInfo.setAgentId(updateTxRebateInfoReqVo.getAgentId());
            oldRebateInfo.setIndustryClassId(updateTxRebateInfoReqVo.getIndustryClassId());
            oldRebateInfo.setUpdateBy(updateTxRebateInfoReqVo.getUpdateBy());
            this.updateAdvertiserAcctRebateInfo(oldRebateInfo, null);
        } else if (updateTxRebateInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<TxRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            rebateInfoLambdaUpdateWrapper.eq(TxRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(TxRebateInfo::getCustId, updateTxRebateInfoReqVo.getCustId())
                    .eq(TxRebateInfo::getAgentId, updateTxRebateInfoReqVo.getAgentId())
                    .eq(TxRebateInfo::getIndustryClassId, updateTxRebateInfoReqVo.getIndustryClassId())
                    .set(TxRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(TxRebateInfo::getUpdateBy, updateTxRebateInfoReqVo.getUpdateBy())
                    .set(TxRebateInfo::getEndTime, new Date());
            this.update(null, rebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        TxRebateInfo txRebateInfo = new TxRebateInfo();
        txRebateInfo.setAgentId(updateTxRebateInfoReqVo.getAgentId());
        txRebateInfo.setCustId(updateTxRebateInfoReqVo.getCustId());
        txRebateInfo.setIndustryClassId(updateTxRebateInfoReqVo.getIndustryClassId());
        txRebateInfo.setRebateTypeId(updateTxRebateInfoReqVo.getRebateTypeId());
        txRebateInfo.setPrivatePolicy(updateTxRebateInfoReqVo.getPrivatePolicy());
        txRebateInfo.setPublicPolicy(updateTxRebateInfoReqVo.getPublicPolicy());
        txRebateInfo.setPrivateAfter(updateTxRebateInfoReqVo.getPrivateAfter());
        txRebateInfo.setPublicAfter(updateTxRebateInfoReqVo.getPublicAfter());
        txRebateInfo.setEffectiveTime(updateTxRebateInfoReqVo.getEffectiveTime());
        txRebateInfo.setEffectiveStatusCode(updateTxRebateInfoReqVo.getEffectiveStatusCode());
        txRebateInfo.setCreateBy(updateTxRebateInfoReqVo.getUpdateBy());
        txRebateInfo.setUpdateBy(updateTxRebateInfoReqVo.getUpdateBy());
        this.save(txRebateInfo);
        if (txRebateInfo.getEffectiveStatusCode().equals("IN_EFFECTIVE")){
            this.updateAdvertiserAcctRebateInfo(null, txRebateInfo);
        }
        return txRebateInfo.getId();
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        TxRebateInfo txRebateInfo = this.getById(id);
        if (txRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        txRebateInfo.setUpdateTime(new Date());
        txRebateInfo.setEffectiveTime(new Date());
        txRebateInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        this.updateById(txRebateInfo);
        this.updateAdvertiserAcctRebateInfo(txRebateInfo, txRebateInfo);
        return true;
    }

    @Override
    public Page<QueryTxRebateInfoRespVo> findPage(TxRebateInfoReqVo reqVo) {
        if (reqVo.getPageSize()== null){
            reqVo.setPageSize(10);
        }
        if (reqVo.getPageIndex()== null){
            reqVo.setPageIndex(1);
        }
        return baseMapper.findPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo.getCorporateId(), reqVo.getCustId(), reqVo.getAgentId(), reqVo.getIndustryClassId(), reqVo.getEffectiveStatus(), reqVo.getRePointId());
    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, String custId, String rePointId) {
        return baseMapper.findGroupByEffectiveStatusCount(corporateId, custId, rePointId);
    }

    @Override
    public List<QueryTxRebateInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, Long industryClassId, String id, String custId) {
        return baseMapper.findUpdateRebate(corporateId, id, agentId, custId, industryClassId);
    }

    private void updateAdvertiserAcctRebateInfo(TxRebateInfo oldTxRebateInfo, TxRebateInfo newTxRebateInfo) {
        if (oldTxRebateInfo != null) {
            // 修改当前生效的返点为失效
            LambdaQueryWrapper<TxRebateInfo> rebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
            rebateInfoLambdaQueryWrapper.select(TxRebateInfo::getId)
                    .eq(TxRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(TxRebateInfo::getCustId, oldTxRebateInfo.getCustId())
                    .eq(TxRebateInfo::getAgentId, oldTxRebateInfo.getAgentId())
                    .eq(TxRebateInfo::getIndustryClassId, oldTxRebateInfo.getIndustryClassId());
            if (newTxRebateInfo != null){
                rebateInfoLambdaQueryWrapper.ne(TxRebateInfo::getId, newTxRebateInfo.getId());
            }
            List<Long> ids = baseMapper.selectObjs(rebateInfoLambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(ids)) {
                this.update(null, new LambdaUpdateWrapper<TxRebateInfo>()
                        .in(TxRebateInfo::getId, ids)
                        .set(TxRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                        .set(TxRebateInfo::getUpdateBy, oldTxRebateInfo.getUpdateBy())
                        .set(TxRebateInfo::getEndTime, new Date()));
                // 修改没有失效
                LambdaUpdateWrapper<TxAdvertiserAcctRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                rebateInfoLambdaUpdateWrapper.in(TxAdvertiserAcctRebateInfo::getRebateId, ids)
                        .eq(TxAdvertiserAcctRebateInfo::getDeleted, 1)
                        .isNull(TxAdvertiserAcctRebateInfo::getEndTime)
                        .set(TxAdvertiserAcctRebateInfo::getEndTime, new Date());
                txAdvertiserAcctRebateInfoService.update( rebateInfoLambdaUpdateWrapper);
            }
        }
        if (newTxRebateInfo != null) {
            txAdvertiserAcctRebateInfoService.addAdvertiserAcctRebateInfoByRebateId(newTxRebateInfo.getId());
        }
    }

    @Override
    public Map<String, QueryTxRebateInfoRespVo> queryRebateInfo(List<QueryRebateInfoReqVo> queryRebateInfoList) {
        Map<String, QueryTxRebateInfoRespVo> rebateInfoMap = new HashMap<>();
        for (QueryRebateInfoReqVo queryRebateInfoReqVo : queryRebateInfoList) {
            QueryTxRebateInfoRespVo QueryTxRebateInfoRespVo = baseMapper.queryRebateInfo(queryRebateInfoReqVo.getAgentId(),queryRebateInfoReqVo.getCustId(),queryRebateInfoReqVo.getIndustryTypeId());
            rebateInfoMap.put(String.valueOf(queryRebateInfoReqVo.getIndustryTypeId()), QueryTxRebateInfoRespVo);
        }
        return rebateInfoMap;
    }
}
