package com.semple.manager.common.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName ApassDataService
 * @Description
 * @Author aofaming
 * @Date 2024/5/22 17:18
 * @Version 1.0
 */
public interface ApassDataService {




    /***
     * 同步平台交易记录交易状态
     * @author aofaming
     * @date 2024/5/22 17:23
       * @param id
 * @param status

     */
    void upatePlatformTranserStatus(List<Map<String,Object>> list);




    void insertPlatformTransferDetail(List<Map<String, Object>> transferOutDetailList);





    /***
     * 更新备款账户信息
     * @author aofaming
     * @date 2024/5/28 16:02
       * @param reserveAmount 
 * @param reserveId 
 * @param urlId 
 * @param isAdd 
       
     */
    void updateReserveAmount(BigDecimal reserveAmount, Long reserveId, String urlId,int isAdd,String transactionId);




    /***
     *  批量同步平台交易明细记录
     * @author aofaming
     * @date 2024/5/28 15:44
       * @param transferInDetailList 
       
     */
    void batchInsertTransferDetail(List<Map<String, Object>> transferInDetailList);









}
