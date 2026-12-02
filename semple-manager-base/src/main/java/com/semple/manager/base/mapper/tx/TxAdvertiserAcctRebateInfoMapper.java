package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctRebateInfo;
import com.semple.manager.base.vo.resp.QueryTxHistoryRebateInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

public interface TxAdvertiserAcctRebateInfoMapper extends BaseMapper<TxAdvertiserAcctRebateInfo> {
    Page<QueryTxHistoryRebateInfoRespVo> queryHistoryRebateInfo(Page<?> page, @Param("corporateId") Long corporateId,
                                                                @Param("advertiserId") Long advertiserId,
                                                                @Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
