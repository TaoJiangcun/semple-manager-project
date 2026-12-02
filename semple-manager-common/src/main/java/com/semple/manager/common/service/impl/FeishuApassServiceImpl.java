package com.semple.manager.common.service.impl;

import com.semple.manager.base.vo.req.AddPlatformTransferDetailReqVo;
import com.semple.manager.base.vo.req.UpdatePlatformTransferReqVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.service.FeishuApassService;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.PlatformTransferDetailFeginService;
import com.semple.manager.feign.base.PlatformTransferFeginService;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName FeishuApassServiceImpl
 * @Description 飞书apass接口
 * @Author aofaming
 * @Date 2024/5/29 10:39
 * @Version 1.0
 */
@Service
@Slf4j
public class FeishuApassServiceImpl implements FeishuApassService {


    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private PlatformTransferFeginService platformTransferFeginService;


    @Autowired
    private PlatformTransferDetailFeginService platformTransferDetailFeginService;

    @Override
    public JSONObject getReserveAmount(List<String> custIdList, List<String> reserveFundIdList) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
            Map<String, Object> paramMap = new HashMap<>();
            if(CollectionUtils.isEmpty(custIdList)){
                List<String> clist = new ArrayList<>();
                clist.add("");
                paramMap.put("customerId", clist);
            }else{
                paramMap.put("customerId", custIdList);
            }
            if(CollectionUtils.isEmpty(reserveFundIdList)){
                List<String> rlist = new ArrayList<>();
                rlist.add("");
                paramMap.put("reserveFundsId", rlist);
            }else{
                paramMap.put("reserveFundsId", reserveFundIdList);
            }
            String result = HttpClientUtils.doPost(baseConfig.feishuGetReserveAmountUrl, JsonUtils.toJson(paramMap), headers);
            JSONObject jsonObject = new JSONObject(result);
            String code = jsonObject.getString("code");
            String status = jsonObject.getString("status");
            if(code.equals("0")){
                JSONObject dataJson =  jsonObject.getJSONObject("data");
                String reserveStr =dataJson.getString("varText_fece4a8");
                JSONObject reserveJson = new JSONObject(reserveStr);
//                List<Map<String,Object>> reserve = (List<Map<String,Object>>)httpResultMap.get("1799731607281787");
//                Map<String,Object> mpa = reserve.get(0);
//                String reserveType = (String)mpa.get("option_97c83cb00d6");
//                String reserveName = (String)mpa.get("text_8a5786eb34c");
//                String dkAmount = (String)mpa.get("dkAmount");
//                BigDecimal reserveAmount = (BigDecimal)mpa.get("number_051bc1100cd");
//                Map<String,Object> custInfoMap = (Map<String,Object>)mpa.get("lookup_74968ef59ec");
//
//                Map<String,Object> resultMap = new HashMap<>();
//                resultMap.put()
                return reserveJson;
            }else{
                log.error("调用星裴apass 获取备款账户信息 失败，code:{},status:{}",code,status);
                return null;
            }
        } catch (Exception e) {
            log.error("调用星裴apass 推送 平台交易 异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    public JSONObject getReturnPoint(List<String> acctIdList, List<String> returnPIdList) {

        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
            Map<String, Object> paramMap = new HashMap<>();
            if(CollectionUtils.isEmpty(acctIdList)){
                List<String> alist = new ArrayList<>();
                alist.add("");
                paramMap.put("accountId", alist);
            }else{
                paramMap.put("accountId", acctIdList);
            }
            if(CollectionUtils.isEmpty(returnPIdList)){
                List<String> rlist = new ArrayList<>();
                rlist.add("");
                paramMap.put("id", rlist);
            }else{
                paramMap.put("id", returnPIdList);
            }
            String result = HttpClientUtils.doPost(baseConfig.feishuGetReturnPointUrl, JsonUtils.toJson(paramMap), headers);
            JSONObject jsonObject = new JSONObject(result);
            String code = jsonObject.getString("code");
            String status = jsonObject.getString("status");
            if(code.equals("0")){
                JSONObject dataJson =  jsonObject.getJSONObject("data");
                String reserveStr =dataJson.getString("varText_181a896");
                JSONObject returnPointJson = new JSONObject(reserveStr);
//                List<Map<String,Object>> reserve = (List<Map<String,Object>>)httpResultMap.get("1799731607281787");
//                Map<String,Object> mpa = reserve.get(0);
//                String reserveType = (String)mpa.get("option_97c83cb00d6");
//                String reserveName = (String)mpa.get("text_8a5786eb34c");
//                String dkAmount = (String)mpa.get("dkAmount");
//                BigDecimal reserveAmount = (BigDecimal)mpa.get("number_051bc1100cd");
//                Map<String,Object> custInfoMap = (Map<String,Object>)mpa.get("lookup_74968ef59ec");
//
//                Map<String,Object> resultMap = new HashMap<>();
//                resultMap.put()
                return returnPointJson;
            }else{
                log.error("调用星裴apass 获取账户返点信息 失败，code:{},status:{}",code,status);
                return null;
            }
        } catch (Exception e) {
            log.error("调用星裴apass获取账户返点信息 异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    public JSONObject getCustInfo(List<String> custIdList,List<String> custWxIdList) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
            Map<String, Object> paramMap = new HashMap<>();
            if(CollectionUtils.isEmpty(custIdList)){
                List<String> alist = new ArrayList<>();
                alist.add("");
                paramMap.put("customIdArr", alist);
            }else{
                paramMap.put("customIdArr", custIdList);
            }
            if(CollectionUtils.isEmpty(custWxIdList)){
                List<String> rlist = new ArrayList<>();
                rlist.add("");
                paramMap.put("customWxIDArr", rlist);
            }else{
                paramMap.put("customWxIDArr", custWxIdList);
            }
            String result = HttpClientUtils.doPost(baseConfig.feishuGetCustInfUrl, JsonUtils.toJson(paramMap), headers);
            JSONObject jsonObject = new JSONObject(result);
            String code = jsonObject.getString("code");
            String status = jsonObject.getString("status");
            if(code.equals("0")){
                JSONObject dataJson =  jsonObject.getJSONObject("data");
                String custStr =dataJson.getString("varText_ce1d30c");
                JSONObject  custJson =new JSONObject(custStr);
                return custJson;
            }else{
                log.error("调用星裴apass 获取账户返点信息 失败，code:{},status:{}",code,status);
                return null;
            }
        } catch (Exception e) {
            log.error("调用星裴apass获取账户返点信息 异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    public JSONObject getAdvInfo(List<String> advIdList, List<String> adLogIdList) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
            Map<String, Object> paramMap = new HashMap<>();
            if(CollectionUtils.isEmpty(advIdList)){
                List<String> alist = new ArrayList<>();
                alist.add("");
                paramMap.put("advertisingAccount", alist);
            }else{
                paramMap.put("advertisingAccount", advIdList);
            }
            if(CollectionUtils.isEmpty(adLogIdList)){
                List<String> rlist = new ArrayList<>();
                rlist.add("");
                paramMap.put("advertisingAccountLog", rlist);
            }else{
                paramMap.put("advertisingAccountLog", adLogIdList);
            }
            String result = HttpClientUtils.doPost(baseConfig.feishuGetAdvInfoUrl, JsonUtils.toJson(paramMap), headers);
            JSONObject jsonObject = new JSONObject(result);
            String code = jsonObject.getString("code");
            String status = jsonObject.getString("status");
            if(code.equals("0")){
                JSONObject dataJson =  jsonObject.getJSONObject("data");
                String advStr =  dataJson.getString("varText_a9bf4b9");
                JSONObject advJson = new JSONObject(advStr);
                return advJson;
            }else{
                log.error("调用星裴apass 获取广告账户信息失败，code:{},status:{}",code,status);
                return null;
            }
        } catch (Exception e) {
            log.error("调用星裴apass获取广告账户信息 异常：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }

    @Override
    public void upatePlatformTranserStatus(List<Map<String,Object>> list ) {
        List<UpdatePlatformTransferReqVo> updatePlatformTransferList = new ArrayList<>();
        List<Map<String, Object>> updatePlatformTransferMapList = new ArrayList<>();
        for(Map<String,Object> map: list) {
            String id = String.valueOf(map.get("id"));
            Integer status = (Integer)map.get("status");
            UpdatePlatformTransferReqVo updateVo = new UpdatePlatformTransferReqVo();
            Map<String, Object> updatePlatformTransferMap = new HashMap<>();
            updateVo.setId(id);
            updateVo.setTranStatus(status+"");
            updatePlatformTransferMap.put("Id", id);
            updatePlatformTransferMap.put("TransactionStatus",status);
            if(map.get("reason")!=null){
                updateVo.setReason(String.valueOf(map.get("reason")));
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
            transferDetailReqVo.setReserveFundId((String) transferOutDetailMap.get("reserveFundId"));

            feishuTransationDetailMap.put("AmountAfterRebate", (BigDecimal) transferOutDetailMap.get("postReturnAmount"));
            feishuTransationDetailMap.put("AmountBeforeRebate", (BigDecimal) transferOutDetailMap.get("preReturnAmount"));
            feishuTransationDetailMap.put("Id", (String) transferOutDetailMap.get("id"));
            feishuTransationDetailMap.put("Rebate", (String) transferOutDetailMap.get("returnPoint"));
            feishuTransationDetailMap.put("RebateType", (String) transferOutDetailMap.get("returnPointType"));
            feishuTransationDetailMap.put("ReserveAccountId", (String) transferOutDetailMap.get("reserveFund"));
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
    public void updateReserveAmount(BigDecimal reserveAmount,Long reserveId,String urlId,int isAdd) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("amount", reserveAmount);
        paramJson.put("is_add", isAdd);
        paramJson.put("choice_id", reserveId);
        paramJson.put("url_id", urlId);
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
            transferDetailReqVo.setReserveFundId((String) transferInDetailMap.get("reserveFund"));

            feishuTransationDetailMap.put("AmountAfterRebate", (BigDecimal) transferInDetailMap.get("postReturnAmount"));
            feishuTransationDetailMap.put("AmountBeforeRebate", (BigDecimal) transferInDetailMap.get("preReturnAmount"));
            feishuTransationDetailMap.put("Id", id);
            feishuTransationDetailMap.put("Rebate", (String) transferInDetailMap.get("returnPoint"));
            feishuTransationDetailMap.put("RebateType", (String) transferInDetailMap.get("returnPointType"));
            feishuTransationDetailMap.put("ReserveAccountId", (String) transferInDetailMap.get("reserveFund"));
            feishuTransationDetailMap.put("TransactionID", (String) transferInDetailMap.get("platformTranId"));
            feishuTransationDetailMap.put("RefundId", (String) transferInDetailMap.get("tranOutId"));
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
