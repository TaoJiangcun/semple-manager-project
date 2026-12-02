package com.semple.manager.base.service.tx.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctRebateInfo;
import com.semple.manager.base.bean.tx.TxRebateInfo;
import com.semple.manager.base.mapper.tx.TxAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.tx.TxAdvertiserAcctRebateInfoMapper;
import com.semple.manager.base.mapper.tx.TxRebateInfoMapper;
import com.semple.manager.base.service.tx.TxAdvertiserAcctRebateInfoService;
import com.semple.manager.base.vo.resp.QueryTxAdvAcctRespVo;
import com.semple.manager.base.vo.resp.QueryTxHistoryRebateInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年08月12日 10:31
 * @description
 */
@Service
public class TxAdvertiserAcctRebateInfoServiceImpl extends ServiceImpl<TxAdvertiserAcctRebateInfoMapper, TxAdvertiserAcctRebateInfo> implements TxAdvertiserAcctRebateInfoService {
    @Autowired
    private TxRebateInfoMapper rebateInfoMapper;
    @Autowired
    private TxAdvertiserAcctInfoMapper txAdvertiserAcctInfoMapper;

    @Override
    public boolean addAdvertiserAcctRebateInfoByRebateId(Long rebateId) {
        // 找出返点关联的全部广告账户
        TxRebateInfo txRebateInfo = rebateInfoMapper.selectById(rebateId);
        if (txRebateInfo == null){
            return false;
        }
        List<QueryTxAdvAcctRespVo> queryTxAdvAcctRespVos = txAdvertiserAcctInfoMapper.queryList(txRebateInfo.getCustId(), txRebateInfo.getAgentId(), txRebateInfo.getIndustryClassId());
        if (CollectionUtil.isEmpty(queryTxAdvAcctRespVos)){
            return false;
        }
        for (QueryTxAdvAcctRespVo queryTxAdvAcctRespVo : queryTxAdvAcctRespVos) {
            TxAdvertiserAcctRebateInfo txAdvertiserAcctRebateInfo = new TxAdvertiserAcctRebateInfo();
            txAdvertiserAcctRebateInfo.setCustId(queryTxAdvAcctRespVo.getCustId());
            txAdvertiserAcctRebateInfo.setAdvertiserId(Long.valueOf(queryTxAdvAcctRespVo.getAdvertiserId()));
            txAdvertiserAcctRebateInfo.setAdvertiserName(queryTxAdvAcctRespVo.getAdvertiserName());
            txAdvertiserAcctRebateInfo.setAgentId(queryTxAdvAcctRespVo.getAgentId());
            txAdvertiserAcctRebateInfo.setDistributionMode(queryTxAdvAcctRespVo.getDistributionMode());
            txAdvertiserAcctRebateInfo.setIndustryClassId(queryTxAdvAcctRespVo.getIndustryClassId());
            txAdvertiserAcctRebateInfo.setFirstIndustry(queryTxAdvAcctRespVo.getFirstIndustry());
            txAdvertiserAcctRebateInfo.setSecondIndustry(queryTxAdvAcctRespVo.getSecondIndustry());
            txAdvertiserAcctRebateInfo.setRebateId(rebateId);
            txAdvertiserAcctRebateInfo.setRebateTypeId(txRebateInfo.getRebateTypeId());
            txAdvertiserAcctRebateInfo.setPublicPolicy(txRebateInfo.getPublicPolicy());
            txAdvertiserAcctRebateInfo.setPublicAfter(txRebateInfo.getPublicAfter());
            txAdvertiserAcctRebateInfo.setPrivatePolicy(txRebateInfo.getPrivatePolicy());
            txAdvertiserAcctRebateInfo.setPrivateAfter(txRebateInfo.getPrivateAfter());
            txAdvertiserAcctRebateInfo.setAdvAcctId(queryTxAdvAcctRespVo.getId());
            txAdvertiserAcctRebateInfo.setCreateBy("1");
            txAdvertiserAcctRebateInfo.setUpdateBy("1");
            baseMapper.insert(txAdvertiserAcctRebateInfo);
        }
        return true;
    }

    @Override
    public Page<QueryTxHistoryRebateInfoRespVo> queryHistoryRebateInfo(Long corporateId, Long advertiserId, Date startTime, Date endTime, Integer pageIndex, Integer pageSize) {
        return baseMapper.queryHistoryRebateInfo(new Page<>(pageIndex, pageSize), corporateId, advertiserId, startTime, endTime);
    }
}
