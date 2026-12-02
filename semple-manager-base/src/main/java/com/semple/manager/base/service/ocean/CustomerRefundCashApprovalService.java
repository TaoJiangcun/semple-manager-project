package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustomerRefundCashApproval;
import com.semple.manager.base.bean.ocean.InvoiceRed;
import com.semple.manager.base.vo.req.AddApprovalFilesReqVo;
import com.semple.manager.base.vo.req.AddCustomerRefundCashApprovalReqVo;
import com.semple.manager.base.vo.req.ApprovalPageReqVo;
import com.semple.manager.base.vo.req.QueryCustomerRefundCashReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashRespVo;
import com.semple.manager.base.vo.resp.RefundCashApprovalRespVo;
import com.semple.manager.base.vo.resp.ocean.QueryCustomerRefundCashPageTitleSumRespVo;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Date;

/**
 * @author longfei
 * @classname CustomerRefundCashApprovalService
 * @date 2024-11-06 18:11
 * @description 退现金审批
 */
public interface CustomerRefundCashApprovalService extends IService<CustomerRefundCashApproval> {
    Boolean submitApproval(AddCustomerRefundCashApprovalReqVo addCustomerRefundCashApprovalReqVo, Long corporateId, String createBy);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryCustomerRefundCashApprovalRespVo> queryAprovalPage(ApprovalPageReqVo approvalPageReqVo);

    Page<QueryCustomerRefundCashRespVo> queryPage(QueryCustomerRefundCashReqVo reqVo);

     /**
       * @param reqVo
       * @return: QueryCustomerRefundCashPageTitleRespVo
       * @author feilong
       * @date 2026-03-26 15:58:09
       * @description 查询退现审批页面待退款,已退款统计
       */
    QueryCustomerRefundCashPageTitleSumRespVo queryPageTitle(ApprovalPageReqVo reqVo);

    String exportRecord(Long corporateId, String custId, String payAcct, String recipientAcct, Date startTime, Date endTime);

    /**
     * 识别红字发票信息
     * @return
     */
    InvoiceRed getImportInvoiceAmount(@RequestBody AddApprovalFilesReqVo file);

    /**
     * 获取红票信息
     * @param reFundId
     * @return
     */
    InvoiceRed queryInvoiceRedById(Long reFundId);

    /**
     * 退现金详情
     * @return
     */
    RefundCashApprovalRespVo detail(Long id);

    /**
     * 导出详情项
     * @param id
     * @return
     */
    String exportDetailItem(Long id);

}
