package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.vo.InvoiceApproval;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author longfei
 * @classname InvoiceApprovalService
 * @date 2024-11-14 18:59
 * @description TODO
 */
public interface InvoiceApprovalService extends IService<InvoiceApproval> {
    Boolean submitApproval(AddInvoiceApprovalReqVo addInvoiceApprovalReqVo, Long corporateId, String createBy);
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    /**
     * 判断是主体是否存在先开后付未关联打款订单
     * @param addInvoiceApprovalReqVo
     * @return Boolean true 存在
     */
    Boolean isExistPostPaymentNotPay (QueryIsExistInvoiceApprovalReqVo queryIsExistInvoiceApprovalReqVo);

    Page<QueryInvoiceApprovalRespVo> findInvoiceApprovalPage(InvoiceApprovalPageReqVo invoiceApprovalPageReqVo);

    /**
     * 查询可开票金额
     * @param custId 客户id
     * @param invoiceTitle 开票抬头（客户打款账户名称）
     * @param invoiceSubject 开票主体名称（收款公司）
     * @return
     */
    QueryInvoiceAmountRespVO findInvoiceAmount(String custId, String invoiceTitle, String invoiceSubject,  String timeNode);

    /**
     * 查询可退款金额
     * @param payAccountId 客户打款账户id
     * @param recipientInfoId 公司收款账户id
     */
    QueryRefundableAmountRespVO findRefundableAmount(Long corporateId,Long payAccountId, Long recipientInfoId);


    /***
     * 按照金额查询可开票记录
     * @param reqVo
     * @param flag 1.提交申请计算 2.详情查询
     * @return
     */
    InvoicePayListRespVo queryInvoicePayRecord(QueryInvoicePayRecordReqVo reqVo,Long corporateId, String userId,Integer flag);


    /***
     *  按月开票获取可开金额
     * @param reqVo
     * @return
     */
    List<InvoicePayRecordMonCountRespVo> queryInvoicePayRecordByMon( Long corporateId, QueryInvoicePayRecordMonCountReq reqVo);

     /**
       * @author feilong
       * @date 2025/2/21 14:49
      * @param id 记录id
      * @return 审批详情
       * @description  获取开票记录审批详情
       */
    QueryInvoiceApprovalDetailRespVo findInvoiceApprovalDetail(String id);


    /**
     * 发票详情
     * @return
     */
    Page<InvoicePayRecordRespVo> queryInvoiceDetailRecord(QueryInvoicePayRecordReqVo reqVo, Long corporateId, String userId);

    /**
     * 导出发票详情明细列表
     * @param id
     * @return
     */
    String exportInvoiceDetail(Long corporateId, Long id);


    /***
     * 先开后付关联打款单
     * @param reqVo
     */
    void saveRelation(InvoiceApprovalRelationReqVo reqVo);

     /**
       * @author feilong
       * @date 2025/12/22 9:55
      * @return boolean
       * @description 关联审批单前置检查，判断关联的红票是否在审批中
       */
    boolean saveRelationCheck(Long invoiceId);

     /**
       * @author feilong
       * @date 2025/5/15 14:35
       * @param invoiceMethod 开票方式 1.客户开票，2我司开票
       * @param custId 客户id
       * @param invoiceTitleId 开票抬头（客户打款账户名称）
       * @param invoiceSubject 开票主体名称（收款公司）
       * @description 红票开票时分页获取满足条件的蓝票
       */
    Page<QueryRelationBlueInvoiceRespVo> queryRelationBlueInvoice(Integer invoiceMethod,String custId,Long invoiceTitleId,String invoiceSubject, BigDecimal amount,Integer pageIndex,Integer pageSize);

    Page<QueryCustInvoiceStatsDetailRespVo> queryPaymentInvoiceStatsDetail(QueryPaymentInvoiceStatsReqVo reqVo);
}
