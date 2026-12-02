package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.tx.TxWalletRebateInfoMapper;
import com.semple.manager.base.service.tx.TxWalletRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author feilong
 * @date 2025年11月03日 14:50
 * @description
 */
@Service
public class TxWalletRebateInfoServiceImpl extends ServiceImpl<TxWalletRebateInfoMapper, TxWalletRebateInfo> implements TxWalletRebateInfoService {


    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        TxWalletRebateInfo txWalletRebateInfo = this.getById(id);
        if (txWalletRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 修改当前生效的返点为失效
        LambdaUpdateWrapper<TxWalletRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        walletRebateInfoLambdaUpdateWrapper.eq(TxWalletRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                .eq(TxWalletRebateInfo::getWalletId, txWalletRebateInfo.getWalletId())
                .set(TxWalletRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                .set(TxWalletRebateInfo::getUpdateBy, txWalletRebateInfo.getUpdateBy())
                .set(TxWalletRebateInfo::getEndTime, new Date());
        this.update(null, walletRebateInfoLambdaUpdateWrapper);
        txWalletRebateInfo.setUpdateTime(new Date());
        txWalletRebateInfo.setEffectiveTime(new Date());
        txWalletRebateInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        return this.updateById(txWalletRebateInfo);
    }

    @Override
    public Map<String, GetWalletRebateInfoRespVo> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo) {
        Map<String, GetWalletRebateInfoRespVo> map = new HashMap<>();
        List<GetWalletRebateInfoRespVo> rebateInfoList = this.baseMapper.queryRebateInfo(reqVo);
        rebateInfoList.forEach(item -> {
            map.put(String.valueOf(item.getWalletId()),item);
        });
        return map;
    }
    @Override
    public List<TxWalletRebateInfoRespVo> findList(Wrapper<TxWalletRebateInfo> wrapper) {
        QueryWrapper<TxWalletRebateInfo> queryWrapper = (QueryWrapper<TxWalletRebateInfo>) wrapper;
        queryWrapper.eq("t.deleted",1);
        return baseMapper.findList(queryWrapper);
    }

    @Override
    public Page<TxWalletRebateInfoRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String custId, String effectiveStatus, String id) {
        QueryWrapper<TxWalletRebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("agent_info.corporate_id", corporateId);
        if (StringUtils.hasLength(custId)) {
            queraWrapper.eq("t.cust_id", custId);
        }
        if (StringUtils.hasLength(effectiveStatus)) {
            queraWrapper.eq("t.effective_status_code", effectiveStatus);
        }
        // 增加返点id搜索
        if(!StringUtils.isEmpty(id)){
            queraWrapper.eq("t.id", id);
        }
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), queraWrapper);
    }

    @Override
    public TxWalletRebateInfo insert(AddWalletRebateInfoReqVo addWalletRebateInfoReqVo) {
        TxWalletRebateInfo txWalletRebateInfo = new TxWalletRebateInfo();
        BeanUtils.copyProperties(addWalletRebateInfoReqVo, txWalletRebateInfo);
        txWalletRebateInfo.setCreateBy(addWalletRebateInfoReqVo.getCreatedBy());
        txWalletRebateInfo.setUpdateBy(addWalletRebateInfoReqVo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<TxWalletRebateInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(TxWalletRebateInfo::getWalletId, addWalletRebateInfoReqVo.getWalletId())
                .eq(TxWalletRebateInfo::getDeleted, 1)
                .in(TxWalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前钱包已存在返点信息，请更新！");
        }
        txWalletRebateInfo.setEffectiveStatusCode(addWalletRebateInfoReqVo.getEffectiveStatusCode());
        if (!this.save(txWalletRebateInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return this.getById(txWalletRebateInfo.getId());
    }

    @Override
    public Long update(UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo) {
        if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            LambdaUpdateWrapper<TxWalletRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            walletRebateInfoLambdaUpdateWrapper.eq(TxWalletRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(TxWalletRebateInfo::getWalletId, updateWalletRebateInfoReqVo.getWalletId())
                    .set(TxWalletRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(TxWalletRebateInfo::getUpdateBy, updateWalletRebateInfoReqVo.getUpdateBy())
                    .set(TxWalletRebateInfo::getEndTime, new Date());
            this.update(walletRebateInfoLambdaUpdateWrapper);
        } else if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<TxWalletRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            walletRebateInfoLambdaUpdateWrapper.eq(TxWalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(TxWalletRebateInfo::getWalletId, updateWalletRebateInfoReqVo.getWalletId())
                    .set(TxWalletRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(TxWalletRebateInfo::getUpdateBy, updateWalletRebateInfoReqVo.getUpdateBy())
                    .set(TxWalletRebateInfo::getEndTime, new Date());
            this.update(null, walletRebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        TxWalletRebateInfo txWalletRebateInfo = new TxWalletRebateInfo();
        txWalletRebateInfo.setAgentId(updateWalletRebateInfoReqVo.getAgentId());
        txWalletRebateInfo.setCustId(updateWalletRebateInfoReqVo.getCustId());
        txWalletRebateInfo.setWalletId(updateWalletRebateInfoReqVo.getWalletId());
        txWalletRebateInfo.setRebateTypeId(updateWalletRebateInfoReqVo.getRebateTypeId());
        txWalletRebateInfo.setPrivatePolicy(updateWalletRebateInfoReqVo.getPrivatePolicy());
        txWalletRebateInfo.setPublicPolicy(updateWalletRebateInfoReqVo.getPublicPolicy());
        txWalletRebateInfo.setPrivateAfter(updateWalletRebateInfoReqVo.getPrivateAfter());
        txWalletRebateInfo.setPublicAfter(updateWalletRebateInfoReqVo.getPublicAfter());
        txWalletRebateInfo.setEffectiveTime(updateWalletRebateInfoReqVo.getEffectiveTime());
        txWalletRebateInfo.setEffectiveStatusCode(updateWalletRebateInfoReqVo.getEffectiveStatusCode());
        txWalletRebateInfo.setCreateBy(updateWalletRebateInfoReqVo.getUpdateBy());
        txWalletRebateInfo.setUpdateBy(updateWalletRebateInfoReqVo.getUpdateBy());
        this.save(txWalletRebateInfo);
        return txWalletRebateInfo.getId();
    }

    @Override
    public Boolean delete(Long id, String userId) {
        TxWalletRebateInfo txWalletRebateInfo = this.getById(id);
        if (txWalletRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到钱包返点信息");
        }
        // 已失效的返点不可删除
        if (txWalletRebateInfo.getEffectiveStatusCode().equals("EXPIRED_EFFECTIVE")) {
            throw new BaseServiceException(ExceptionEnum.REBATE_EFFECTIVE_STATUS_NOT_DELETE);
        }
        LambdaUpdateWrapper<TxWalletRebateInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TxWalletRebateInfo::getId, id)
                .set(TxWalletRebateInfo::getDeleted, 0)
                .set(TxWalletRebateInfo::getUpdateBy, userId);
        return this.update(updateWrapper);
    }

    @Override
    public List<TxWalletRebateInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, String walletName, String id, String custId) {
        QueryWrapper<TxWalletRebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("t.deleted", 1).eq("agent_info.corporate_id", corporateId);
        if (agentId != null) {
            queraWrapper.eq("t.agent_id", agentId);
        }

        if (!StringUtils.isEmpty(id)) {
            queraWrapper.eq("t.id", id);
        }
        if (!StringUtils.isEmpty(custId)) {
            queraWrapper.eq("t.cust_id", custId);
        }
        if (!StringUtils.isEmpty(walletName)) {
            queraWrapper.and(q->q.like("s1.wallet_name", walletName).or().eq("s1.wallet_id", walletName));
        }
        return baseMapper.findUpdateRebate(queraWrapper);
    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, String custId, String id) {
        QueryWrapper<TxWalletRebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("agent_info.corporate_id", corporateId);
        if (StringUtils.hasLength(custId)) {
            queraWrapper.eq("t.cust_id", custId);
        }
        if(!StringUtils.isEmpty(id)){
            queraWrapper.eq("t.id", id);
        }
        return baseMapper.findGroupByEffectiveStatusCount(queraWrapper);
    }
}
