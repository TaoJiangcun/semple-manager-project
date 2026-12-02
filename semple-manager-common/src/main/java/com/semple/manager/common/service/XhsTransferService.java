package com.semple.manager.common.service;

import cn.hutool.json.JSONObject;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordWalletDetailReqVo;
import com.semple.manager.common.entity.QueryXhsTransferBalanceReq;
import com.semple.manager.common.entity.QueryXhsTransferBalanceResp;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.Result;

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/5/13 14:27
 * @description: 小红书交易
 */
public interface XhsTransferService {

    /**
     * 转账
     * @param amount 转账金额，单位元，保留两位小数
     * @param fromWalletId 转出账户 子账号ID/代理商vsellerId
     * @param toWalletId 转入账户 子账号ID/代理商vsellerId
     * @param walletType 0:现金  1：:授信  4:赔付返货
     * @return
     */
    JSONObject transfer(String amount, String fromWalletId, String toWalletId, String token, String xhsUserId, String uuid, Integer walletType);

    /**
     * 校验转账结果
     * @param jsonObject
     * @param typeEnum
     * @param transferJson
     * @param transferBizRequestNo
     */
    boolean verificationTransferStatus(JSONObject jsonObject, TransferTypeEnum typeEnum, org.json.JSONObject transferJson, String transferBizRequestNo,List<Map<String,String>> advList);

    /**
     * 查询转账单详情
     * @param token
     * @param transferBizRequestNo
     * @param transferJson
     * @param retryCount
     * @param typeEnum
     * @param xhsUserId
     * @param virtualSellerId
     * @param transfer_no
     */
    void queryTransferDetail(String token, String transferBizRequestNo, org.json.JSONObject transferJson, int retryCount,
                             TransferTypeEnum typeEnum, String xhsUserId, String virtualSellerId, String transfer_no,List<Map<String,String>> advList);

    /**
     * 查询广告账户余额
     * @param param
     * @return
     */
    Result<List<QueryXhsTransferBalanceResp>> queryXhsTransferBalance(List<QueryXhsTransferBalanceReq> param);

    /**
     * 查询资金类型转账单详情
     * @param token
     * @param transferBizRequestNo
     * @param transferJson
     * @param retryCount
     * @param typeEnum
     * @param xhsUserId
     * @param virtualSellerId
     */
    void queryTransferDetailByWallet(String token, String transferBizRequestNo, org.json.JSONObject transferJson, int retryCount, TransferTypeEnum typeEnum, String xhsUserId,
                                     String virtualSellerId, AddXhsTransRecordWalletDetailReqVo reqVo,List<Map<String,String>> advList);

}
