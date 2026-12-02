package com.semple.manager.out.service.xhs.impl;

import com.semple.manager.out.config.XhsConfig;
import com.semple.manager.out.service.xhs.XhsAccountService;
import com.semple.manager.out.vo.resp.XhsAdOrderInfoRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountPageRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountRespVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author feilong
 * @date 2025年09月01日 17:33
 * @description
 */
@Slf4j
@Service
public class XhsAccountServiceImpl implements XhsAccountService {
    @Autowired
    private XhsConfig xhsConfig;
    @Override
    public XhsSubAccountPageRespVo queryXhsSubAccount(String token, String userId, Integer page, Integer pageSize, String virtualSellerId, Long createTimeStart, Long createTimeEnd) {
        XhsSubAccountPageRespVo xhsSubAccountPageRespVo = new XhsSubAccountPageRespVo();
        List<XhsSubAccountRespVo> xhsSubAccountRespVos = new ArrayList<>();
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Token", token);
        Map<String, Object> params = new HashMap<>();
        params.put("user_id", userId);
        params.put("page", page);
        params.put("page_size", pageSize);
        if (StringUtils.hasLength(virtualSellerId)){
            params.put("virtual_seller_id", virtualSellerId);
        }
        if (createTimeStart != null){
            params.put("create_time_start", createTimeStart);
        }
        if (createTimeEnd != null){
            params.put("create_time_end", createTimeEnd);
        }
        try {
            String responseStr = HttpClientUtils.doPost(xhsConfig.getSubAccountsUrl, JsonUtils.toJson(params), headers);
            if (StringUtils.isEmpty(responseStr)){
                return null;
            }
            JSONObject responseJson = new JSONObject(responseStr);
            if (responseJson.getInt("code") != 0 && !responseJson.getBoolean("success")){
                log.error("查询小红书子账号列表失败,{}", responseJson);
                return null;
            }
            JSONObject data = responseJson.getJSONObject("data");
            if (data == null){
                return null;
            }

            Long total = data.getLong("total");
            xhsSubAccountPageRespVo.setTotal(total);
            if (total == 0) {
                xhsSubAccountPageRespVo.setList(Collections.EMPTY_LIST);
                return xhsSubAccountPageRespVo;
            }
            JSONArray subAccounts = data.getJSONArray("sub_accounts");
            for (int i = 0; i < subAccounts.length(); i++) {
                XhsSubAccountRespVo xhsSubAccountRespVo = new XhsSubAccountRespVo();
                JSONObject subAccount = subAccounts.getJSONObject(i);
                xhsSubAccountRespVo.setVirtualSellerId(subAccount.optString("virtual_seller_id"));
                xhsSubAccountRespVo.setVirtualSellerName(subAccount.optString("virtual_seller_name"));
                xhsSubAccountRespVo.setVirtualSellerStatus(subAccount.optString("virtual_seller_status"));
                xhsSubAccountRespVo.setBrandStatus(subAccount.optString("brand_status"));
                xhsSubAccountRespVo.setBrandType(subAccount.optString("brand_type"));
                xhsSubAccountRespVo.setBrandUserId(subAccount.optString("brand_user_id"));
                xhsSubAccountRespVo.setBrandUserName(subAccount.optString("brand_user_name"));
                xhsSubAccountRespVo.setCompanyName(subAccount.optString("company_name"));
                xhsSubAccountRespVo.setAdvertiserId(subAccount.optLong("advertiser_id"));
                xhsSubAccountRespVo.setCreateTime(DateUtils.dateTimeToStr(new Date(subAccount.getLong("create_time")), DateUtils.DATETIME_FORMAT));
                xhsSubAccountRespVos.add(xhsSubAccountRespVo);
            }
            xhsSubAccountPageRespVo.setList(xhsSubAccountRespVos);
            return xhsSubAccountPageRespVo;
        } catch (IOException e) {
            log.error("查询小红书子账户列表失败{}", e.getMessage());
            return null;
        }
    }

    @Override
    public List<XhsAdOrderInfoRespVo> queryXhsAdOrderInfo(String token, Long advertiserId, String startTime, String endTime, Integer page, Integer pageSize) {
        List<XhsAdOrderInfoRespVo> xhsAdOrderInfoRespVos = new ArrayList<>();
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Token", token);
        Map<String, Object> params = new HashMap<>();
        params.put("advertiser_id", advertiserId);
        params.put("start_time", startTime);
        params.put("end_time", endTime);
        params.put("page", page);
        params.put("page_size", pageSize);
        try {
            String responseStr = HttpClientUtils.doPost(xhsConfig.getXhsAdOrderInfoUrl, JsonUtils.toJson(params), headers);
            if (StringUtils.isEmpty(responseStr)){
                return xhsAdOrderInfoRespVos;
            }
            JSONObject responseJson = new JSONObject(responseStr);
            if (responseJson.getInt("code") != 0 && !responseJson.getBoolean("success")){
                log.error("查询小红书计划流水失败,{}", responseJson);
                return xhsAdOrderInfoRespVos;
            }
            JSONObject data = responseJson.getJSONObject("data");
            if (data == null){
                return xhsAdOrderInfoRespVos;
            }
            if (data.getInt("total") < 0){
                return xhsAdOrderInfoRespVos;
            }
            if(!data.has("ad_campaign_trade_detail")){
                return xhsAdOrderInfoRespVos;
            }
            JSONArray adOrderInfos = data.getJSONArray("ad_campaign_trade_detail");
            for(int i = 0; i < adOrderInfos.length(); i++){
                JSONObject adOrderInfo = adOrderInfos.getJSONObject(i);
                XhsAdOrderInfoRespVo xhsAdOrderInfoRespVo = new XhsAdOrderInfoRespVo();
                xhsAdOrderInfoRespVo.setCampaignId(adOrderInfo.optLong("campaign_id"));
                xhsAdOrderInfoRespVo.setCampaignName(adOrderInfo.optString("campaign_name"));
                xhsAdOrderInfoRespVo.setLaunchDate(adOrderInfo.optString("launch_date"));
                xhsAdOrderInfoRespVo.setOrderAmount(adOrderInfo.optLong("order_amount"));
                xhsAdOrderInfoRespVos.add(xhsAdOrderInfoRespVo);
            }
            return xhsAdOrderInfoRespVos;
        } catch (IOException e) {
            log.error("查询小红书计划流水失败{}", e.getMessage());
            return xhsAdOrderInfoRespVos;
        }
    }

    /**
     * 批量查询小红书子账号指定日期的资金流水消耗。
     *
     * @param token 小红书 token
     * @param userId 代理商主账号ID
     * @param virtualSellerIds 子账号ID列表
     * @param startTime 开始日期
     * @param endTime 结束日期
     * @param page 页码
     * @param pageSize 每页数量
     * @param dateKey 日期口径
     * @param walletTypeList 钱包类型
     * @param tradeTypeList 交易类型
     * @return 子账号ID与消耗金额的映射
     */
    @Override
    public Map<String, BigDecimal> queryTransactionRecord(String token, String userId, List<String> virtualSellerIds, String startTime, String endTime, Integer page, Integer pageSize, Integer dateKey, List<Integer> walletTypeList, List<Integer> tradeTypeList) {
        Map<String, BigDecimal> resp = new HashMap<>();
        if (CollectionUtils.isEmpty(virtualSellerIds)) {
            return resp;
        }
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Token", token);
        for (String virtualSellerId : virtualSellerIds) {
            Map<String, Object> params = new HashMap<>();
            params.put("user_id", userId);
            params.put("virtual_seller_id", virtualSellerId);
            params.put("start_date", startTime);
            params.put("end_date", endTime);
            params.put("page_index", page);
            params.put("page_size", pageSize);
            params.put("date_key", dateKey);
            if (!CollectionUtils.isEmpty(walletTypeList)){
                params.put("wallet_type_list", walletTypeList);
            }
            if (!CollectionUtils.isEmpty(tradeTypeList)){
                params.put("trade_type_list", tradeTypeList);
            }
            try {
                String responseStr = HttpClientUtils.doPost(xhsConfig.getTransactionRecordUrl, JsonUtils.toJson(params), headers);
                if (StringUtils.isEmpty(responseStr)){
                    resp.put(virtualSellerId, BigDecimal.ZERO);
                    continue;
                }
                JSONObject responseJson = new JSONObject(responseStr);
                if (responseJson.getInt("code") != 0 && !responseJson.getBoolean("success")){
                    log.error("查询小红书资金流水失败,virtualSellerId={},response={}", virtualSellerId, responseJson);
                    resp.put(virtualSellerId, BigDecimal.ZERO);
                    continue;
                }
                JSONObject data = responseJson.getJSONObject("data");
                if (data == null || !data.has("total_outcome_amount")){
                    resp.put(virtualSellerId, BigDecimal.ZERO);
                    continue;
                }
                resp.put(virtualSellerId, data.getBigDecimal("total_outcome_amount"));
            } catch (IOException e) {
                log.error("查询小红书计划流水失败,virtualSellerId={},error={}", virtualSellerId, e.getMessage());
                resp.put(virtualSellerId, BigDecimal.ZERO);
            }
        }
        return resp;
    }

}
