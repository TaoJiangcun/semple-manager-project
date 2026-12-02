package com.semple.manager.common.service;

import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName FeishuApassService
 * @Description 飞书apass接口
 * @Author aofaming
 * @Date 2024/5/29 10:38
 * @Version 1.0
 */
public interface FeishuApassService {





    /***
     * 获取根据客户id和 备款账户id 获取备款
     * @author aofaming
     * @date 2024/5/29 10:47
       * @param custIdList 
 * @param reserveFundIdList 
       * @return Map<Object> 
     */
    JSONObject getReserveAmount(List<String> custIdList, List<String> reserveFundIdList);





    /***
     * 根据账户id 或者返点id 获取返点
     * @author aofaming
     * @date 2024/5/29 11:34
       * @param acctIdList 
 * @param returnPIdList 
       * @return Map<Object> 
     */
    JSONObject getReturnPoint(List<String> acctIdList,List<String> returnPIdList);






    /***
     * 根据客户id或者 微信群id 获取客户信息
     * @author aofaming
     * @date 2024/5/29 11:46
       * @param acctIdList 
 * @param returnPIdList 
       * @return Map<Object> 
     */
    JSONObject getCustInfo(List<String> custIdList, List<String> custWxIdList);






    /***
     * 根据广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/5/29 11:45
       * @param advIdList 
 * @param advertisingAccountLogList 
       * @return Map<Object> 
     */
    JSONObject getAdvInfo(List<String> advIdList,List<String> adLogIdList);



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
    void updateReserveAmount(BigDecimal reserveAmount, Long reserveId, String urlId, int isAdd);




    /***
     *  批量同步平台交易明细记录
     * @author aofaming
     * @date 2024/5/28 15:44
     * @param transferInDetailList

     */
    void batchInsertTransferDetail(List<Map<String, Object>> transferInDetailList);



}
