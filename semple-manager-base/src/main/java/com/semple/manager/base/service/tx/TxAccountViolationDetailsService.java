package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxAccountViolationDetails;
import com.semple.manager.base.vo.resp.tx.QueryTxAccountViolationDetailsRespVo;

import java.util.Date;

public interface TxAccountViolationDetailsService extends IService<TxAccountViolationDetails> {

    /**
     * @author feilong
     * @date 2025/6/13 13:53
     * @description 同步腾讯违规账户明细
     */
    void syncAccountViolationDetails(Integer type);

    Page<QueryTxAccountViolationDetailsRespVo> findPage(Long corporateId,String companyName, String orderId, Date illegalTime,Date pushTime,String custId,String responsId, Integer pageIndex, Integer pageSize);
}
