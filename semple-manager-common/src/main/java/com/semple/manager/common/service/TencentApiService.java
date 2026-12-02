package com.semple.manager.common.service;

import com.semple.manager.out.vo.req.TxGetIllegalComplaintReqVo;
import com.semple.manager.out.vo.req.TxGetPunishmentReqVo;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.List;

public interface TencentApiService {


    /****
     * 获取资金账户信息
     * @param accessToken
     * @param accountId
     */
    public JSONObject  getfunds(String accessToken,Long accountId,int retry);


    /****
     * 获取代理商创建的共享钱包信息
     * @param accessToken
     * @param accountId
     * @param retryCount
     * @return
     */
    AgencyWalletInfoRespVo agencyWalletListGet(String accessToken, Long accountId, Long walletId, int retryCount);

    /***
     * 发起代理商与子账户之间的转账
     * @param accessToken
     * @param accountId
     * @param fundType
     * @param amount
     * @param transferType
     * @param externalBillNo
     * @param memo
     * @param prefetchAmount
     */
    public JSONObject fundsTransfer(String accessToken, Long accountId, String  fundType, BigDecimal amount, String transferType, String externalBillNo, String memo, int prefetchAmount,int retryCount);


    /****
     * 钱包 id 去查询共享钱包基础信息
     * @param accessToken
     * @param accountId
     * @param walletId
     * @return
     */
    TxWalletBasicInfoRespVo getWalletBasicInfo(String accessToken, Long accountId, Long walletId,int retryCount);


    /***
     * 发起代理商与钱包之间转账
     * @param accessToken
     * @param accountId
     * @param toAccountId
     * @param fundType
     * @param amount
     * @param transferType
     */
    JSONObject walletTransfer(String accessToken,Long accountId,Long toAccountId,String fundType,BigDecimal amount,String transferType,String externalBillNo);
     /** 
       * @author feilong
       * @date 2025/11/3 17:30
      * @param null 
      * @return null
       * @description 查询腾讯广告广告主信息
       */
     TxGetAdvApiRespVo getAdvertiser(String accessToken, Long cursor);

     TxGetWalletInfo getWalletInfo(String accessToken, Long accountId);
     List<TxGetWalletBindingAdvertiser> getWalletBindingAdvertiser(String accessToken, Long agencyId,Long walletId);

    TxGetPunishmentPageRespVo getPunishment(TxGetPunishmentReqVo reqVo);

    TxGetIllegalComplaintPageRespVo getIllegalComplaint(TxGetIllegalComplaintReqVo reqVo);

    /**
     * @Param state
     * @Param authorizationCode 授权码
     * @Return com.semple.manager.utils.util.Result
     * @Author feilong
     * @Date 2026/4/9 18:18
     * @Description  腾讯授权回调,获取token
     */
    Result getAccessToken(String state, String authorizationCode);

    /**
     * @Param refreshToken
     * @Param agentId
     * @Return authUser
     * @Return boolean
     * @Author feilong
     * @Date 2026/4/10 13:42
     * @Description  刷行腾讯token
     */
    boolean refreshToken();
}
