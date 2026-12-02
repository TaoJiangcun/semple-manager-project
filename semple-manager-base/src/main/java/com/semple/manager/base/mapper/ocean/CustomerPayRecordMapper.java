package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustomerPayRecord;
import com.semple.manager.base.bean.vo.CustPayRecordVo;
import com.semple.manager.base.bean.vo.GetInvoiceAmountVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName CustomerPayRecordMapper
 * @Description 客户打款记录mapper
 * @Author aofaming
 * @Date 2024/8/2 15:56
 * @Version 1.0
 */
@Repository
public interface CustomerPayRecordMapper extends BaseMapper<CustomerPayRecord> {



    /***
     * 查询对公打款列表
     * @author aofaming
     * @date 2024/8/2 16:43
       * @param page
 * @param customerPayRecord
       * @return Page<QueryCustPayRecordListRespVo>
     */
    @DataPermission(alias = "r",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustPayRecordListRespVo> queryList(Page<QueryCustPayRecordListReqVo> page,@Param("queryCustPayRecordListReqVo") QueryCustPayRecordListReqVo queryCustPayRecordListReqVo);



    @DataPermission(alias = "r",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal queryTotalAmount(@Param("queryCustPayRecordListReqVo") QueryCustPayRecordListReqVo queryCustPayRecordListReqVo);




    /***
     * 根据审批状态查询
     * @author aofaming
     * @date 2024/8/5 12:02
       * @param approveStatus
       * @return List<QueryCustPayRecordListRespVo>
     */
    @Deprecated
    List<CustPayRecordVo> queryByStatus(ExportPayRecordDataReqVo exportDataReq);




    /***
     * 更新
     * @author aofaming
     * @date 2024/8/5 19:15
       * @param customerPayRecord
       * @return int
     */
    int  updateApproveStatus(String id);




    /***
     * 查询打款记录
     * @author aofaming
     * @date 2024/8/6 10:28
       * @param paramMap
       * @return CustomerPayRecord
     */
    List<CustomerPayRecord> queryPayRecord(Map<String,Object> paramMap);





    /***
     * 查询已认领打款记录
     * @author aofaming
     * @date 2024/8/6 16:48
       * @param page
       * @return Page<QueryClaimListRespVo>
     */
    @DataPermission(alias = "r",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryClaimListRespVo> queryClaimList(Page<QueryClaimListReqVo> page,@Param("queryClaimListReqVo") QueryClaimListReqVo queryClaimListReqVo);




    /***
     * 查询认领打款记录
     * @author aofaming
     * @date 2024/8/6 17:21
       * @param page
 * @param getPayRecordReqVo
       * @return Page<GetPayRecordReqVo>
     */
    Page<GetPayRecordRespVo> getPayRecord(Page<GetPayRecordReqVo> page, @Param("getPayRecordReqVo") GetPayRecordReqVo getPayRecordReqVo);



    /***
     * 获取打款审核状态数量汇总统计
     * @author aofaming
     * @date 2024/8/31 13:54

     * @return PayRecordStatusCountVo
     */
    @DataPermission(alias = "r",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Long getStatusSum(@Param("getPayRecordStatuSumReqVo") GetPayRecordStatuSumReqVo getPayRecordStatuSumReqVo);

    /**
     * 查询主体打款金额
     * @param custId 客户id
     * @param invoiceTitle 客户打款账户名称
     * @param invoiceSubject 开票主体名称
     * @return
     */
    List<CustomerPayRecord> queryMainPayment(@Param("custId") String custId, @Param("invoiceTitles") List<String> invoiceTitles, @Param("invoiceSubject") String invoiceSubject, @Param("refundInvoiceTimeNode") String refundInvoiceTimeNode);

    /**
     * 查询主体打款可退金额
     * @param custId
     * @param invoiceTitle
     * @param invoiceSubject
     * @return
     */
    List<QueryPayRefundAmountRespVo> queryPayRefundAmount(@Param("custId") String custId, @Param("invoiceTitle") String invoiceTitle, @Param("invoiceSubject") String invoiceSubject, @Param("refundInvoiceTimeNode") String refundInvoiceTimeNode);


    /***
     * 查询客户已认领的打款记录，且认领人为当前用户
     * @param page
     * @param custId
     * @param userId
     * @return
     */
    Page<InvoicePayRecordRespVo> queryCustPayRecordList(Page<QueryInvoicePayRecordReqVo> page,@Param("queryInvoicePayRecordReqVo")QueryInvoicePayRecordReqVo queryInvoicePayRecordReqVo);



    void updatePayRecordCust(@Param("recordId") String recordId,@Param("updateBy")  String updateBy);

    @DataPermission(alias = "base",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS,filter = "cust_id")
    Page<QueryCustPaymentInvoiceStatsRespVo> queryCustPaymentStats(Page<?> page,@Param("reqVo") QueryPaymentInvoiceStatsReqVo reqVo);
    List<QueryCustPaymentInvoiceStatsRespVo> queryCustPaymentStatsByCustIds(@Param("reqVo") QueryPaymentInvoiceStatsReqVo reqVo);

    /*
    * 查询开票统计抬头使用 1.按客户维度统计 2.按打款维度统计
     */
    QueryPaymentInvoiceStatsRespVo queryPaymentStats(@Param("reqVo") QueryPaymentInvoiceStatsReqVo reqVo,@Param("type") Integer type);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustPaymentInvoiceStatsDetailRespVo> queryPaymentInvoiceStatsDetail(Page<?> page,@Param("reqVo")QueryPaymentInvoiceStatsReqVo reqVo);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal queryPaymentInvoiceStatsDetailSum(@Param("reqVo")QueryPaymentInvoiceStatsReqVo reqVo);

    List<GetInvoiceAmountVo> getInvoiceAmount(@Param("corporateId") Long corporateId,@Param("companyNames") List<String> companyNames, @Param("startDate") String startDate, @Param("endDate") String endDate);
    List<GetInvoiceAmountVo> getSubjectPayAmount(@Param("corporateId") Long corporateId,@Param("companyNames") List<String> companyNames,@Param("startDate") String startDate,@Param("endDate") String endDate);

    List<GetInvoiceAmountVo> getSubPayAmount(@Param("corporateId") Long corporateId,@Param("companyNames") List<String> companyNames,@Param("custId") String custId,@Param("startDate") String startDate,@Param("endDate") String endDate);
    List<GetInvoiceAmountVo> getCustSubjectPayAmount(@Param("corporateId") Long corporateId,@Param("custId") String custId,@Param("startDate") String startDate,@Param("endDate") String endDate);
    List<GetInvoiceAmountVo> getSubjectPayAmountByOtherContract(@Param("corporateId") Long corporateId,@Param("companyNames") List<String> companyNames,@Param("startDate") String startDate,@Param("endDate") String endDate);
}
