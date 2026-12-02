package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctRebateInfo;
import com.semple.manager.base.vo.resp.QueryTxHistoryRebateInfoRespVo;

import java.util.Date;

public interface TxAdvertiserAcctRebateInfoService extends IService<TxAdvertiserAcctRebateInfo> {
    // 新增生效返点信息时调用
    boolean addAdvertiserAcctRebateInfoByRebateId(Long rebateId);

    Page<QueryTxHistoryRebateInfoRespVo> queryHistoryRebateInfo(Long corporateId, Long advertiserId, Date startTime, Date endTime, Integer pageIndex, Integer pageSize);
}
