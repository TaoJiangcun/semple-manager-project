package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctEditRecordDetail;
import com.semple.manager.base.vo.resp.tx.QueryTxAdvertiserAcctEditRecordDetailRespVo;

public interface TxAdvertiserAcctEditRecordDetailService extends IService<TxAdvertiserAcctEditRecordDetail> {
    Page<QueryTxAdvertiserAcctEditRecordDetailRespVo> findPage(Long advertiserAcctEditRecordId, Integer pageIndex, Integer pageSize);

}
