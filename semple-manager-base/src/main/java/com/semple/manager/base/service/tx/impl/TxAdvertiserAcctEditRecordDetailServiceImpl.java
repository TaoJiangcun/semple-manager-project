package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctEditRecordDetail;
import com.semple.manager.base.mapper.tx.TxAdvertiserAcctEditRecordDetailMapper;
import com.semple.manager.base.service.tx.TxAdvertiserAcctEditRecordDetailService;
import com.semple.manager.base.vo.resp.tx.QueryTxAdvertiserAcctEditRecordDetailRespVo;
import org.springframework.stereotype.Service;

/**
 * @author feilong
 * @date 2025年12月26日 14:17
 * @description
 */
@Service
public class TxAdvertiserAcctEditRecordDetailServiceImpl extends ServiceImpl<TxAdvertiserAcctEditRecordDetailMapper, TxAdvertiserAcctEditRecordDetail> implements TxAdvertiserAcctEditRecordDetailService {
    @Override
    public Page<QueryTxAdvertiserAcctEditRecordDetailRespVo> findPage(Long advertiserAcctEditRecordId, Integer pageIndex, Integer pageSize) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), advertiserAcctEditRecordId);
    }
}
