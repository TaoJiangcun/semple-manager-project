package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName CustomerPayRecordService
 * @Description 对公打款记录service
 * @Author aofaming
 * @Date 2024/8/2 16:02
 * @Version 1.0
 */
public interface CustomerPayRecordService {






    /***
     * 查询对公打款列表
     * @author aofaming
     * @date 2024/8/2 16:45
       * @param reqVo 
       * @return Page<QueryCustPayRecordListRespVo> 
     */
    QueryPayRecordRespVo queryList(QueryCustPayRecordListReqVo reqVo);


    /**
     * 分页
     * @param reqVo
     * @return
     */
    Page<QueryCustPayRecordListRespVo> queryByPage(QueryCustPayRecordListReqVo reqVo);


    /***
     * 添加对公打款单
     * @author aofaming
     * @date 2024/8/2 17:13
       * @param reqVo 
       
     */
    Integer add(AddCustPayRecordReqVo reqVo);


    /***
     * 添加对公打款单确认提交
     * @author aofaming
     * @date 2024/8/2 17:13
     * @param reqVo

     */
    Integer submit(AddCustPayRecordReqVo reqVo);

     /**
       * @author feilong
       * @date 2026/3/3 10:33
      * @param reqVo
      * @return Page<QueryCustPaymentInvoiceStatsRespVo>
       * @description 开票统计列表页
       */
    Page<QueryCustPaymentInvoiceStatsRespVo> queryPaymentInvoiceStats(QueryPaymentInvoiceStatsReqVo reqVo);

     /**
       * @author feilong
       * @date 2026/3/3 16:41
      * @param reqVo
      * @return QueryPaymentInvoiceStatsRespVo
       * @description 开票统计列表页 抬头总统计
       */
    QueryPaymentInvoiceStatsRespVo queryPaymentInvoiceStatsTitle(QueryPaymentInvoiceStatsReqVo reqVo);

    Page<QueryCustPaymentInvoiceStatsDetailRespVo> queryPaymentInvoiceStatsDetail(QueryPaymentInvoiceStatsReqVo reqVo);
     /**
       * @author feilong
       * @date 2026/3/4 16:11
      * @param reqVo
      * @return BigDecimal
       * @description 开票统计打款明显页，抬头数据统计
       */
    BigDecimal queryPaymentInvoiceStatsDetailSum(QueryPaymentInvoiceStatsReqVo reqVo);





    /***
     * 导出对公打款记录为excel
     * @author aofaming
     * @date 2024/8/5 14:17
       * @param approveStatus
     * @param payAcctId
     * @param payAcctNo `
     * @param receiptId
     * @param receiptNoId
     * @param amount
     *  @param startTime
     *  @param endTime
     *  @param claimStatus
     *  @param responsId
     */
    String exportData(String approveStatus,Long payAcctId,String payAcctNo,Long receiptId,Long receiptNoId,BigDecimal amount,String startTime,String endTime,String claimStatus, String responsId);





    /***
     * 查询已认领打款记录列表
     * @author aofaming
     * @date 2024/8/6 15:57
       * @param reqVo 
       * @return Page<QueryClaimListRespVo> 
     */
    Page<QueryClaimListRespVo> queryClaimList(QueryClaimListReqVo reqVo);





    /***
     * 获取认领的打款记录
     * @author aofaming
     * @date 2024/8/6 17:59
       * @param reqVo 
       * @return Page<GetPayRecordRespVo> 
     */
    Page<GetPayRecordRespVo> getPayRecord(GetPayRecordReqVo reqVo);




    /***
     * 认领打款
     * @author aofaming
     * @date 2024/11/28 11:43
       * @param id 
 * @param custId 
       
     */
    void updatePayRecord(String id,String custId);



    /***
     * 获取状态汇总
     * @author aofaming
     * @date 2024/8/31 13:40
       
       * @return List<GetPayRecordStatusRespVo> 
     */
    List<GetPayRecordStatusRespVo> getStatusSum(Long payAcctId,String payAcctNo,Long receiptId,Long receiptNoId,BigDecimal amount,String startTime,String endTime,String claimStatus, String responsId , String custId);



    /***
     * 旭银通 批量添加
     * @author aofaming
     * @date 2024/10/29 9:44
       * @param list 
       
     */
    void batchInsert(List<BatchInsertPayRecordReqVo> list);



    
    /***
     * 添加对公打款记录
     * @author aofaming
     * @date 2024/11/14 14:30
       * @param payAcctName 
 * @param payAcctNo 
 * @param collectAcctName 
 * @param collectAcctNo 
 * @param amount 
 * @param receiptTime 
       
     */
    void addCustPayRecord(String payAcctName,String payAcctNo,String collectAcctName,
                          String collectAcctNo,BigDecimal amount,String receiptTime,String serialNum,BigDecimal collectBankBalance);

    /***
     *  更新已认领打款账户的所属客户
     * @param reqVo
     */
    void updatePayRecordCust(UpdatePayRecordCustReqVo reqVo,Long corporateId);


    /***
     * 获取主体 打款金额，开票金额，未开票金额
     * @param corporateId
     * @param companyNames
     * @param startDate
     * @param endDate
     * @return
     */
    List<SubjectInvoiceAmountRespVo> getSubjectInvoiceAmount(Long corporateId, List<String> companyNames,String custId, String startDate, String endDate);



    List<SubjectInvoiceAmountRespVo> getCustSubjectPayAmount (Long corporateId,String custId, String startDate, String endDate);


    void cleanMsg();
}
