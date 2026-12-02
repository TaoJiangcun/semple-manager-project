package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.vo.InvoiceApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryPaymentInvoiceStatsReqVo;
import com.semple.manager.base.vo.resp.*;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author longfei
 * @classname InvoiceApprovalMapper
 * @date 2024-11-14 19:01
 * @description TODO
 */
@MapperScan
public interface InvoiceApprovalMapper extends BaseMapper<InvoiceApproval> {

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryInvoiceApprovalRespVo> findInvoiceApprovalPage(Page<?> page, @Param(Constants.WRAPPER) QueryWrapper<InvoiceApproval> wrapper);


    /***
     * 通过打款id查询开票信息
     * @param payRecordIds
     * @return
     */
    List<InvoicePayRecordRespVo> queryInvoiceByPayRecordId(@Param("payRecordIds") List<String> payRecordIds, @Param("invoiceTime") Date invoiceTime);

    /**
     * @param custId         客户id
     * @param invoiceSubject 开票主体
     * @param invoiceTitles   开票抬头
     * @return Integer 先开后付未关联打款单的数量
     * @author feilong
     * @date 2025/2/21 14:16
     * @description
     */
    Integer countExistPostPaymentNotPay(@Param("custId") String custId,
                                        @Param("invoiceSubject") String invoiceSubject,
                                        @Param("invoiceTitles") List<String> invoiceTitles);


    List<InvoicePayRecordMonCountRespVo> queryInvoicePayRecordByMon(@Param("months") List<String> months,
                                                                    @Param("custId") String custId,
                                                                    @Param("invoiceSubject") String invoiceSubject,
                                                                    @Param("payAcctNames") List<String> payAcctNames,
                                                                    @Param("refundInvoiceTimeNode") String refundInvoiceTimeNode);

    BigDecimal queryInvoiceableAmountByMon(@Param("custId") String custId,
                                           @Param("invoiceSubject") String invoiceSubject,
                                           @Param("payAcctNames") List<String> payAcctNames,
                                           @Param("month") String month,
                                           @Param("refundInvoiceTimeNode") String refundInvoiceTimeNode);

    QueryInvoiceApprovalDetailRespVo findInvoiceApprovalDetail(@Param("id") String id);

    List<InvoiceableAmountPayRecordCountRespVo> queryInvoiceableAmountPayRecordCount(@Param("custId") String custId,
                                                                                     @Param("invoiceSubject") String invoiceSubject,
                                                                                     @Param("payAcctNames") List<String> payAcctNames,
                                                                                     @Param("month") String month,
                                                                                     @Param("refundInvoiceTimeNode") String refundInvoiceTime);

    Page<QueryRelationBlueInvoiceRespVo> queryRelationBlueInvoice(IPage<?> page, @Param(Constants.WRAPPER) QueryWrapper<InvoiceApproval> wrapper);

    Long queryRelationBlueInvoiceCount(@Param(Constants.WRAPPER) QueryWrapper<InvoiceApproval> wrapper);

    Long countInvoiceApprovalrRelationRedInvoiceAndRedIsPending(@Param("id") Long id);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustInvoiceStatsDetailRespVo> queryPaymentInvoiceStatsDetail(Page<?> page, @Param("reqVo") QueryPaymentInvoiceStatsReqVo reqVo);
}
