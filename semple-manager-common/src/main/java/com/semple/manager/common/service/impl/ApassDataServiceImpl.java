package com.semple.manager.common.service.impl;

import com.semple.manager.base.vo.req.AddPlatformTransferDetailReqVo;
import com.semple.manager.base.vo.req.UpdatePlatformTransferReqVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.service.ApassDataService;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.PlatformTransferDetailFeginService;
import com.semple.manager.feign.base.PlatformTransferFeginService;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName ApassDateServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/22 17:19
 * @Version 1.0
 */
@Service
@Slf4j
public class ApassDataServiceImpl implements ApassDataService {

    @Autowired
    private PlatformTransferFeginService platformTransferFeginService;


    @Autowired
    private PlatformTransferDetailFeginService platformTransferDetailFeginService;

    @Autowired
    private BaseConfig baseConfig;


    @Override
    public void upatePlatformTranserStatus(List<Map<String,Object>> list ) {
        List<UpdatePlatformTransferReqVo> updatePlatformTransferList = new ArrayList<>();
        List<Map<String, Object>> updatePlatformTransferMapList = new ArrayList<>();
        for(Map<String,Object> map: list) {
            String id = String.valueOf(map.get("id"));
            Integer status = (Integer)map.get("status");
            String reason = String.valueOf(map.get("reason"));
            UpdatePlatformTransferReqVo updateVo = new UpdatePlatformTransferReqVo();
            Map<String, Object> updatePlatformTransferMap = new HashMap<>();
            updateVo.setId(id);
            updateVo.setTranStatus(status+"");
            updatePlatformTransferMap.put("Id", id);
            updatePlatformTransferMap.put("TransactionStatus", status);

            if(map.get("reason")!=null){
                updateVo.setReason(reason);
                updatePlatformTransferMap.put("reason", map.get("reason"));
            }

            if(map.get("tranVoucher")!=null){
                updateVo.setTranVoucher(String.valueOf(map.get("tranVoucher")));
                updatePlatformTransferMap.put("TransactionVoucher", map.get("tranVoucher"));
            }
            updatePlatformTransferList.add(updateVo);
            updatePlatformTransferMapList.add(updatePlatformTransferMap);
        }

        //批量更新平台交易记录
        platformTransferFeginService.batchUpdate(updatePlatformTransferList);
        //同步apaass
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("Transaction", updatePlatformTransferMapList);
            String result = HttpClientUtils.doPost(baseConfig.feishuAddTransactionUrl, JsonUtils.toJson(paramMap), headers);
        } catch (Exception e) {
            log.error("调用星裴apass 推送 平台交易 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void insertPlatformTransferDetail(List<Map<String, Object>> transferOutDetailList) {
        // 转入平台交易明细
        List<AddPlatformTransferDetailReqVo> transferDetailList = new ArrayList<>();
        List<Map<String, Object>> feishuTransationDetailList = new ArrayList<>();
        // 转出平台交易明细
        for (Map<String, Object> transferOutDetailMap : transferOutDetailList) {
            Map<String, Object> feishuTransationDetailMap = new HashMap<>();
            AddPlatformTransferDetailReqVo transferDetailReqVo = new AddPlatformTransferDetailReqVo();
            transferDetailReqVo.setId((String) transferOutDetailMap.get("id"));
            transferDetailReqVo.setPlatformTranId((String) transferOutDetailMap.get("platformTranId"));
            transferDetailReqVo.setPostReturnAmount((BigDecimal) transferOutDetailMap.get("postReturnAmount"));
            transferDetailReqVo.setPreReturnAmount((BigDecimal) transferOutDetailMap.get("postReturnAmount"));
            transferDetailReqVo.setReturnPoint((BigDecimal) transferOutDetailMap.get("returnPoint"));
            transferDetailReqVo.setReturnPointType((String) transferOutDetailMap.get("returnPointType"));
            transferDetailReqVo.setTranOutId((String) transferOutDetailMap.get("tranOutId"));
            transferDetailReqVo.setReserveFundId(String.valueOf((Long) transferOutDetailMap.get("reserveFundId")));

            feishuTransationDetailMap.put("AmountAfterRebate", (BigDecimal) transferOutDetailMap.get("postReturnAmount"));
            feishuTransationDetailMap.put("AmountBeforeRebate", (BigDecimal) transferOutDetailMap.get("preReturnAmount"));
            feishuTransationDetailMap.put("Id", (String) transferOutDetailMap.get("id"));
            feishuTransationDetailMap.put("Rebate", (String) transferOutDetailMap.get("returnPoint"));
            feishuTransationDetailMap.put("RebateType", (String) transferOutDetailMap.get("returnPointType"));
            feishuTransationDetailMap.put("ReserveAccountId", (Long) transferOutDetailMap.get("reserveFund"));
            feishuTransationDetailMap.put("TransactionID", (String) transferOutDetailMap.get("platformTranId"));
            feishuTransationDetailMap.put("RefundId", (String) transferOutDetailMap.get("tranOutId"));
            transferDetailList.add(transferDetailReqVo);
            feishuTransationDetailList.add(feishuTransationDetailMap);
        }

        //批量添加平台交易明细
        platformTransferDetailFeginService.batchInsert(transferDetailList);

        try {
            //同步交易明细apass系统
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("TransactionDetail", feishuTransationDetailList);
            String result = HttpClientUtils.doPost(baseConfig.feishuAddTransactionDetailUrl, JsonUtils.toJson(paramMap), headers);
        } catch (Exception e) {
            log.error("调用星裴apass 推送 平台交易明细 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public void updateReserveAmount(BigDecimal reserveAmount,Long reserveId,String urlId,int isAdd,String transactionId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("amount", reserveAmount);
        paramJson.put("is_add", isAdd);
        paramJson.put("choice_id", reserveId);
        paramJson.put("url_id", urlId);
        paramJson.put("transaction_id", transactionId);
        String data = JsonUtils.toJson(paramJson);
        try {
            //调用飞书 apass 更新 转账方备款账户余额
            String result = HttpClientUtils.doPost(baseConfig.feishuUpdateReserveFundUrl, data, headers);
        } catch (Exception e) {
            log.error("调用巨量千川 查询转账单信息（代理） 异常：{}");
        }
    }

    @Override
    public void batchInsertTransferDetail(List<Map<String, Object>> transferInDetailList) {
        // 转入平台交易明细
        List<AddPlatformTransferDetailReqVo> transferDetailList = new ArrayList<>();
        List<Map<String, Object>> feishuTransationDetailList = new ArrayList<>();
        for (Map<String, Object> transferInDetailMap : transferInDetailList) {

            Map<String, Object> feishuTransationDetailMap = new HashMap<>();
            AddPlatformTransferDetailReqVo transferDetailReqVo = new AddPlatformTransferDetailReqVo();
            String id = UUidUtil.getUUid();
            transferDetailReqVo.setId(id);
            transferDetailReqVo.setPlatformTranId((String) transferInDetailMap.get("platformTranId"));
            transferDetailReqVo.setPostReturnAmount((BigDecimal) transferInDetailMap.get("postReturnAmount"));
            transferDetailReqVo.setPreReturnAmount((BigDecimal) transferInDetailMap.get("preReturnAmount"));
            transferDetailReqVo.setReturnPoint((BigDecimal) transferInDetailMap.get("returnPoint"));
            transferDetailReqVo.setReturnPointType((String) transferInDetailMap.get("returnPointType"));
            transferDetailReqVo.setReserveFundId(String.valueOf((Long) transferInDetailMap.get("reserveFundId")));
            transferDetailReqVo.setTranOutId((String) transferInDetailMap.get("tranOutId"));

            feishuTransationDetailMap.put("AmountAfterRebate", (BigDecimal) transferInDetailMap.get("postReturnAmount"));
            feishuTransationDetailMap.put("AmountBeforeRebate", (BigDecimal) transferInDetailMap.get("preReturnAmount"));
            feishuTransationDetailMap.put("Id", id);
            feishuTransationDetailMap.put("Rebate", (BigDecimal) transferInDetailMap.get("returnPoint"));
            feishuTransationDetailMap.put("RebateType", (String) transferInDetailMap.get("returnPointType"));
            feishuTransationDetailMap.put("ReserveAccountId", (Long) transferInDetailMap.get("reserveFundId"));
            feishuTransationDetailMap.put("TransactionID", (String) transferInDetailMap.get("platformTranId"));
            feishuTransationDetailMap.put("RefundId", String.valueOf(transferInDetailMap.get("tranOutId")));
            transferDetailList.add(transferDetailReqVo);
            feishuTransationDetailList.add(feishuTransationDetailMap);
        }

        //批量添加平台交易明细
        platformTransferDetailFeginService.batchInsert(transferDetailList);

        try {
            //同步交易明细apass系统
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("TransactionDetail", feishuTransationDetailList);
            String result = HttpClientUtils.doPost(baseConfig.feishuAddTransactionDetailUrl, JsonUtils.toJson(paramMap), headers);
        } catch (Exception e) {
            log.error("调用星裴apass 推送 平台交易明细 异常：{}", ExceptionUtils.getThrowables(e));
        }
    }
}
