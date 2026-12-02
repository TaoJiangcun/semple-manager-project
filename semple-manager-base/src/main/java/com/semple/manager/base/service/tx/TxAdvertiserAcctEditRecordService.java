package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctEditRecord;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordRespVo;

public interface TxAdvertiserAcctEditRecordService extends IService<TxAdvertiserAcctEditRecord> {
    Page<QueryAdvertiserAcctEditRecordRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize);

}
