package com.semple.manager.payrecord.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.AddCustPayRecordReqVo;
import com.semple.manager.base.vo.req.BatchInsertPayRecordReqVo;
import com.semple.manager.base.vo.req.GetPayRecordReqVo;
import com.semple.manager.base.vo.req.QueryClaimListReqVo;
import com.semple.manager.base.vo.req.QueryCustPayRecordListReqVo;
import com.semple.manager.base.vo.resp.GetPayRecordRespVo;
import com.semple.manager.base.vo.resp.GetPayRecordStatusRespVo;
import com.semple.manager.base.vo.resp.QueryClaimListRespVo;
import com.semple.manager.base.vo.resp.QueryCustPayRecordListRespVo;
import com.semple.manager.base.vo.resp.QueryPayRecordRespVo;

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
                          String collectAcctNo,BigDecimal amount,String receiptTime,String serialNum,BigDecimal collectBankBalance,String messageId,String mailAcct);

    /**
     * 同步序银通对公打款记录
     * @return
     */
    Boolean syncPayRecordByXYT();
    
}
