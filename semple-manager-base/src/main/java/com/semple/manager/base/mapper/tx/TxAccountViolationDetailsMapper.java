package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.tx.TxAccountViolationDetails;
import com.semple.manager.base.vo.resp.tx.QueryTxAccountViolationDetailsRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

public interface TxAccountViolationDetailsMapper extends BaseMapper<TxAccountViolationDetails> {

    Page<QueryTxAccountViolationDetailsRespVo> findPage(Page<?> page,@Param("companyName") String companyName, @Param("orderId") String orderId, @Param("illegalTime") Date illegalTime,
                                                        @Param("pushTime") Date pushTime, @Param("custId") String custId, @Param("responsId") String responsId);
}
