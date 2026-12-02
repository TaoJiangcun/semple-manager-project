package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctEditRecordDetail;
import com.semple.manager.base.vo.resp.tx.QueryTxAdvertiserAcctEditRecordDetailRespVo;
import org.apache.ibatis.annotations.Param;

public interface TxAdvertiserAcctEditRecordDetailMapper extends BaseMapper<TxAdvertiserAcctEditRecordDetail> {
    Page<QueryTxAdvertiserAcctEditRecordDetailRespVo> findPage(Page<?>page, @Param("advertiserAcctEditRecordId") Long advertiserAcctEditRecordId);
}
