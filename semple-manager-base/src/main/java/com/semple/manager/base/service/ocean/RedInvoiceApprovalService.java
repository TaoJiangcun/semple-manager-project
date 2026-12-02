package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RedInvoiceApproval;
import com.semple.manager.base.vo.req.AddRedInvoiceApproval;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalDetailRespVo;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalRespVo;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

public interface RedInvoiceApprovalService extends IService<RedInvoiceApproval> {

    Boolean submitApproval(AddRedInvoiceApproval addRedInvoiceApproval, Long corporateId, String createBy);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryRedInvoiceApprovalRespVo> findRedInvoiceApprovalPage(Long corporateId,
                                                                   String custId,
                                                                   Long invoiceTitleId,
                                                                   String invoiceSubject,
                                                                   String approvalStatusCode,
                                                                   BigDecimal amount,
                                                                   String blueInvoiceNumber,
                                                                   String redInvoiceNum,
                                                                   Long id, String startDay,String endDay,
                                                                   Integer pageIndex,
                                                                   Integer pageSize);

    QueryRedInvoiceApprovalDetailRespVo findRedInvoiceApprovalDetail(Long id);
}
