package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxIllegalComplaint;
import com.semple.manager.base.vo.resp.tx.QueryTxIllegalComplaintRespVo;

import java.util.Date;

public interface TxIllegalComplaintService extends IService<TxIllegalComplaint> {

    /**
     * @author feilong
     * @date 2025/6/13 13:53
     * @description 同步腾讯申诉记录明细
     */
    void syncIllegalComplaint(Integer type);

    Page<QueryTxIllegalComplaintRespVo> findPage(Long corporateId,String advertiserName, String illegalOrderId, Date illegalTime,String complaintStatus, String custId, String responsId, Integer pageIndex, Integer pageSize);

}
