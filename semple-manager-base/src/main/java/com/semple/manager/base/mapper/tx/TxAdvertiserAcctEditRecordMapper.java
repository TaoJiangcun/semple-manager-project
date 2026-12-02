package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctEditRecord;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordRespVo;
import org.apache.ibatis.annotations.Param;

public interface TxAdvertiserAcctEditRecordMapper extends BaseMapper<TxAdvertiserAcctEditRecord> {
    Page<QueryAdvertiserAcctEditRecordRespVo> findPage(Page<?>page, @Param("corporateId")Long corporateId);

}
