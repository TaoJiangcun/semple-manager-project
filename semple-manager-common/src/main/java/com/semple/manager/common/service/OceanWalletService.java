package com.semple.manager.common.service;

import com.semple.manager.common.entity.WalletCanTransferResultBean;
import com.semple.manager.data.vo.req.QueryWalletInfoListReqVo;
import com.semple.manager.out.vo.resp.OceanWalletAccountRelationRespVo;
import com.semple.manager.out.vo.resp.OceanWalletIdListRespVo;
import com.semple.manager.out.vo.resp.OceanWalletInfoRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
   * @author feilong
   * @date 2025/3/4 10:25
   * @description 巨量钱包
   */
public interface OceanWalletService {


     /**
       * @author feilong
       * @date 2025/3/4 13:39
      * @param accessToken 巨量token
      * @param accountId 账户id,如果账户类型为AGENT,传代理商id
      * @param accountType 账户类型,AGENT:代理商,AD:巨量广告主，LOCAL:本地推广告主
      * @return OceanWalletIdList
       * @description
       */
    OceanWalletIdListRespVo getWalletIdList(String accessToken, String accountId, String accountType);

     /**
       * @author feilong
       * @date 2025/3/4 14:26
      * @param accessToken 巨量token
      * @param accountId 账户id,如果账户类型为AGENT,传代理商id
      * @param accountType 账户类型,AGENT:代理商,AD:巨量广告主，LOCAL:本地推广告主
      * @param walletIdList 要查询的钱包id列表
      * @return null
       * @description
       */
    List<OceanWalletInfoRespVo> getWalletInfoList(QueryWalletInfoListReqVo queryWalletInfoListReqVo);

    OceanWalletInfoRespVo getMainWalletInfo(String accessToken, String accountId, String accountType, Long mainWalletId);

    List<OceanWalletAccountRelationRespVo> getWalletAccountRelationList(String accessToken, String accountId, String accountType,
                                                                        Long walletId);


    /***
     * 查询钱包最大可转余额
     * @param accessToken
     * @param accountId
     * @param mainWalletId
     * @param subWalletList
     * @param transferDirection
     * @return
     */
    List<WalletCanTransferResultBean> queryCanTransferBlance(String accessToken, Long accountId, Long mainWalletId, List<Long> subWalletList, String transferDirection, int retryCount, String groupName,
                                                             String custName, Long corporateId, String responsOpenUserId, TransferTypeEnum typeEnum, String roomConversationId, String guid, List<String> atList, String clientIp);


    /***
     * 检查转账金额是否足够
     * @param walletCanTransferResultBeanList
     * @param acctType
     * @param remitterDetailMap
     * @param payeeDetailMap
     * @param atList
     * @param roomConversationId
     * @param clientId
     * @param corporateId
     * @param groupNam
     * @param custName
     * @param targetAccountList
     * @param transEnum
     * @param responsOpenUserId
     * @param clientIp
     * @return
     */
    public JSONObject checkTransferAmount(List<WalletCanTransferResultBean> walletCanTransferResultBeanList, Map<String, String> remitterIsBrandMap, Map<String, BigDecimal> remitterDetailMap,Map<String,String> remitterBussinessLineMap,
                                       Map<String, String> payeeIsBrandMap,Map<String, BigDecimal> payeeDetailMap,Map<String,String> payeeBussinessLineMap, List<String> atList,
                                       String roomConversationId, String guid, Long corporateId, String groupNam, String custName, List<Map<String, Object>> targetAccountList, TransferTypeEnum transEnum, String responsOpenUserId, String clientIp);


    /***
     * 发起钱包转账
     * @param accessToken
     * @param bizRequestNo
     * @param mainWalletId
     * @param accountId
     * @param targetAccountList
     * @param transferDirection
     * @param groupName
     * @param custName
     * @param corporateId
     * @param responsOpenUserId
     * @param typeEnum
     * @param roomConversationId
     * @param clientId
     * @param atList
     * @param clientIp
     * @return
     */
    String createTransfer(String accessToken,String bizRequestNo,Long mainWalletId,Long accountId,List<Map<String, Object>> targetAccountList
            , String transferDirection ,String groupName, String custName, Long corporateId, String responsOpenUserId,
                          TransferTypeEnum typeEnum, String roomConversationId, String guid, List<String> atList, String clientIp);


    /***
     * 查询钱包转账单信息
     * @param accessToken
     * @param accountId
     * @param transferBizRequestNo
     * @param transferSerial
     * @param transferJson
     * @param domainName
     * @param retryCount
     * @param typeEnum
     */
    void queryWalletTransferDetail(String accessToken, Long accountId, String transferBizRequestNo, String transferSerial, JSONObject transferJson ,String domainName, int retryCount,
                                   TransferTypeEnum typeEnum);


    /***
     * 查询钱包转账单信息 重试
     * @param accessToken
     * @param accountId
     * @param transferBizRequestNo
     * @param transferSerial
     * @param transferJson
     * @param domainName
     * @param retryCount
     * @param typeEnum
     */
    void queryWalletTransferDetailRetry(String accessToken, Long accountId, String transferBizRequestNo, String transferSerial, JSONObject transferJson ,String domainName, int retryCount,
                                   TransferTypeEnum typeEnum);
    /***
     * 查询钱包余额
     * @param accessToken
     * @param accountId
     * @param walletId
     * @param retry
     * @return
     */
    Map<String,BigDecimal> getWalletBalance(String accessToken, Long accountId,Long walletId,Long corporateId, String openUserId, String groupName, String custName,Integer retry);


    /****
     * 批量查询钱包余额
     * @param accessToken
     * @param accountId
     * @param walletId
     * @param retryCount
     */
    Map<String, BigDecimal> getWalletBalance(String accessToken,Long accountId, Long walletId,int retryCount);
}
