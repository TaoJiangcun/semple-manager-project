package com.semple.manager.common.service;

import com.semple.manager.common.entity.QueryCanTransferResultBean;
import com.semple.manager.out.vo.resp.QueryCanTransferResultRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanAdTransferService
 * @Description 巨量广告资金流水交易service
 * @Author aofaming
 * @Date 2024/5/13 10:59
 * @Version 1.0
 */
public interface OceanTransferService {


    /***
     * 获取最大可转余额
     * @author aofaming
     * @date 2024/5/13 13:32
     * @param accessToken
     * @param agentId
     * @param accountId
     * @param targetAccountIdList
     * @param transferDirection

     */
    List<QueryCanTransferResultBean> queryCanTransferBlance(String accessToken, Long agentId, Long accountId, List<Long> targetAccountIdList, String transferDirection,int retryCount,String groupName,String custName
            ,Long corporateId,String responsOpenUserId,TransferTypeEnum typeEnum,String roomConversationId,String guid,List<String> atList,String clientIp);




    List<QueryCanTransferResultRespVo> queryCanTransferBlance(String acctTypeClassName,String authOwner, Long agentId, Long accountId, List<Long> targetAccountIdList, String transferDirection, int retryCount);

    /***
     * 发起转账
     * @author aofaming
     * @date 2024/5/13 13:35
     * @param accessToken
     * @param account_id
     * @param targetAccountList
     * @param transferDirection

     */
    String createTransfer(String agentType,String bizRequestNo,Long agentId,Long account_id, List<Map<String, Object>> targetAccountList,
                          String transferDirection,String groupName,String custName,Long corporateId,String responsOpenUserId,TransferTypeEnum typeEnum,String roomConversationId,String guid,List<String> atList,String clientIp,String optType);


    /****
     * 查询转账单信息
     * @author aofaming
     * @date 2024/5/13 13:37
     * @param agentId
     * @param transfer_biz_request_no
     * @param transferSerial

     */
    void queryTransferDetail(String accessToken, Long agentId, String transferBizRequestNo, String transferSerial, JSONObject transferJson, String domainName, int retryCount,TransferTypeEnum typeEnum,String optType,List<Long> accountIds);


    void queryTransferDetailRetry(String accessToken, Long agentId, String transferBizRequestNo, String transferSerial, JSONObject transferJson, String domainName, int retryCount,TransferTypeEnum typeEnum,String optType,List<Long> accountIds);



    /***
     * 最大可转金额判断
     * @author aofaming
     * @date 2024/6/5 11:40
       * @param queryCanTransferResult
 * @param totalAmount
 * @param roomConversationId
 * @param clientId
 * @param atList
 * @param transferDetailMap
 * @param sb
 * @param addTransferTotalReqVo
 * @param accountId

     */
    boolean checkTransferAmount(List<QueryCanTransferResultBean> queryCanTransferResult, Map<String, String> remitterIsBrandMap, Map<String, BigDecimal> remitterDetailMap,Map<String, String> payeeIsBrandMap,
                                Map<String, BigDecimal> payeeDetailMap, String roomConversationId, String clientId, List<String> atList, Long corporateId,String groupNam,String custName, List<Map<String, Object>> targetAccountList, TransferTypeEnum transEnum, String responsOpenUserId, String clientIp,String optType);


    /****
     * 查询账户转账余额
     * @param accessToken
     * @param agentId
     * @param accountIdList
     */
    Map<String,BigDecimal>  queryTransferBalance(String accessToken,Long agentId,List<Long> accountIdList,int retryCount);
}
