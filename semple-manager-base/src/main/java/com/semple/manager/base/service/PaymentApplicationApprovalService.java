package com.semple.manager.base.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.PaymentApplicationApproval;
import com.semple.manager.base.vo.req.SubmitPaymentApplicationApproval;
import com.semple.manager.base.vo.req.ocean.PaymentApplicationPageReqVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalTitleSumRespVo;

public interface PaymentApplicationApprovalService extends IService<PaymentApplicationApproval> {
    Boolean submitApproval(SubmitPaymentApplicationApproval submitPaymentApplicationApproval, Long corporateId, String createBy);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryPaymentApplicationApprovalRespVo> findPaymentApplicationApprovalList(PaymentApplicationPageReqVo param);

     /**
       * @param param
       * @return: QueryPaymentApplicationApprovalTitleSumRespVo
       * @author feilong
       * @date 2026-03-26 17:04:07
       * @description 付款申请列表标题统计
       */
    QueryPaymentApplicationApprovalTitleSumRespVo queryPaymentApplicationApprovalTitleSum(PaymentApplicationPageReqVo param);

}
