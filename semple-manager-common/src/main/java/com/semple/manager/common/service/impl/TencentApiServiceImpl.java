package com.semple.manager.common.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.config.TencentConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.service.TencentApiService;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.feign.base.AgentInfoFeignService;
import com.semple.manager.feign.base.OneStopAuthInfoFeignService;
import com.semple.manager.out.vo.req.TxGetIllegalComplaintReqVo;
import com.semple.manager.out.vo.req.TxGetPunishmentReqVo;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TencentApiServiceImpl implements TencentApiService {


    @Autowired
    private TencentConfig tencentConfig;

    @Autowired
    private AgentInfoFeignService agentInfoFeignService;

    @Autowired
    private AgentConfigInfoFeignService agentConfigInfoFeignService;

    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private OneStopAuthInfoFeignService oneStopAuthInfoFeignService;

    @Override
    public JSONObject getfunds(String accessToken, Long accountId, int retry) {
        long timestamp = System.currentTimeMillis() / 1000;
        String url = tencentConfig.fundGetUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid() + "&account_id=" + accountId;
        try {
            String result = HttpClientUtils.doGet(url);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String messageCn = resultJson.getString("message_cn");
            if (code == 0) {
                return resultJson;
            } else {
                log.error("获取资金账户信息 code:{},message:{},messageCn:{}", code, message, messageCn);
                retry++;
                if (retry > 7) {
                    return resultJson;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取资金账户信息 结果，次数：{}", retry);
                return getfunds(accessToken, accountId, retry);
            }
        } catch (Exception e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }


    @Override
    public AgencyWalletInfoRespVo agencyWalletListGet(String accessToken, Long accountId, Long walletId, int retry) {
        long timestamp = System.currentTimeMillis() / 1000;
        String url = tencentConfig.agencyWalletListGetUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp
                + "&nonce=" + UUidUtil.getUUid() + "&account_id=" + accountId + "&wallet_id=" + walletId + "&page=1&page_size=10";
        try {
            String result = HttpClientUtils.doGet(url);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String messageCn = resultJson.getString("message_cn");
            AgencyWalletInfoRespVo agencyWalletInfoRespVo = null;
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray walletListJsonArray = dataJson.getJSONArray("wallet_list");
                if (walletListJsonArray != null && walletListJsonArray.length() > 0) {
                    agencyWalletInfoRespVo = new AgencyWalletInfoRespVo();
                    JSONObject walletJson = walletListJsonArray.getJSONObject(0);
                    agencyWalletInfoRespVo.setOwnerId(walletJson.getLong("owner_id"));
                    agencyWalletInfoRespVo.setOwnerName(walletJson.getString("owner_name"));
                    agencyWalletInfoRespVo.setWalletId(walletJson.getLong("wallet_id"));
                    agencyWalletInfoRespVo.setWalletName(walletJson.getString("wallet_name"));
                    agencyWalletInfoRespVo.setMdmId(walletJson.getLong("mdm_id"));
                    agencyWalletInfoRespVo.setMdmName(walletJson.getString("mdm_name"));
                    agencyWalletInfoRespVo.setTotalBalance(walletJson.getBigDecimal("total_balance"));
                    agencyWalletInfoRespVo.setBindAdvertiserCnt(walletJson.getLong("bind_advertiser_cnt"));
                    JSONArray tagListJsonArray = walletJson.getJSONArray("tag_list");
                    if (tagListJsonArray != null && tagListJsonArray.length() > 0) {
                        List<String> tagList = new ArrayList<>();
                        for (int i = 0; i < tagListJsonArray.length(); i++) {
                            tagList.add(tagListJsonArray.getString(i));
                        }
                        agencyWalletInfoRespVo.setTagList(tagList);
                    }
                    JSONArray balanceInfoList = walletJson.getJSONArray("balance_info_list");
                    if (balanceInfoList != null && balanceInfoList.length() > 0) {
                        Map<String, BigDecimal> balanceInfoMap = new HashMap<>();
                        for (int i = 0; i < balanceInfoList.length(); i++) {
                            JSONObject balanceInfoJson = balanceInfoList.getJSONObject(i);
                            balanceInfoMap.put(balanceInfoJson.getString("fund_type"), balanceInfoJson.getBigDecimal("balance"));
                        }
                        agencyWalletInfoRespVo.setBalanceInfoMap(balanceInfoMap);
                    }
                }
                return agencyWalletInfoRespVo;
            } else {
                log.error("获取代理商创建的共享钱包信息列表 code:{},message:{},messageCn:{}", code, message, messageCn);
                retry++;
                if (retry > 7) {
                    return agencyWalletInfoRespVo;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取代理商创建的共享钱包信息列表 结果，次数：{}", retry);
                return agencyWalletListGet(accessToken, accountId, walletId, retry);
            }
        } catch (Exception e) {
            log.error("获取代理商创建的共享钱包信息列表 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public JSONObject fundsTransfer(String accessToken, Long accountId, String fundType, BigDecimal amount, String transferType, String externalBillNo, String memo, int prefetchAmount, int retry) {
        Map<String, Object> params = new HashMap<>();
        params.put("account_id", accountId);
        params.put("fund_type", fundType);
        params.put("amount", amount.intValue());
        params.put("transfer_type", transferType);
        params.put("external_bill_no", externalBillNo);
        params.put("transfer_try_best", 0);
        params.put("high_frequency_transfer", 0);
        params.put("pre_fetch_amount", prefetchAmount);
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String url = tencentConfig.fundTransferAddUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid();
            String result = HttpClientUtils.doPost(url, JsonUtils.toJson(params));
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String messageCn = resultJson.getString("message_cn");
            if (code == 0) {
                return resultJson;
            } else {
                if (prefetchAmount == 1) {
                    log.error("巨量 查询钱包转账单信息（代理） 返回失败 code:{},message:{},requestId:{}", code, message);
                    retry++;
                    if (retry > 7) {
                        return resultJson;
                    }
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        log.error("睡眠被打断！");
                    }
                    log.info("重新获取 转账结果，次数：{}", retry);
                    return fundsTransfer(accessToken, accountId, fundType, amount, transferType, externalBillNo, memo, prefetchAmount, retry);
                } else {
                    return resultJson;
                }
            }
        } catch (Exception e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }


    @Override
    public TxWalletBasicInfoRespVo getWalletBasicInfo(String accessToken, Long accountId, Long walletId,int retry) {
        long timestamp = System.currentTimeMillis() / 1000;
        String url = tencentConfig.getWalletBasicInfoUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp
                + "&nonce=" + UUidUtil.getUUid() + "&account_id=" + accountId + "&wallet_id=" + walletId;
        try {
            String result = HttpClientUtils.doGet(url);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String messageCn = resultJson.getString("message_cn");
            TxWalletBasicInfoRespVo txWalletBasicInfoRespVo = new TxWalletBasicInfoRespVo();
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONObject walletInfoJson = dataJson.getJSONObject("wallet_info");
                txWalletBasicInfoRespVo.setCode(code);
                txWalletBasicInfoRespVo.setMessage(messageCn);
                txWalletBasicInfoRespVo.setWalletId(walletInfoJson.getLong("wallet_id"));
                txWalletBasicInfoRespVo.setWalletName(walletInfoJson.getString("wallet_name"));
                txWalletBasicInfoRespVo.setBalance(walletInfoJson.getBigDecimal("balance"));
                txWalletBasicInfoRespVo.setAgencyId(walletInfoJson.getLong("agency_id"));
                txWalletBasicInfoRespVo.setAgencyName(walletInfoJson.getString("agency_name"));
                txWalletBasicInfoRespVo.setMdmId(walletInfoJson.getLong("mdm_id"));
                txWalletBasicInfoRespVo.setMdmName(walletInfoJson.getString("mdm_name"));
                JSONArray tagListJsonArray = walletInfoJson.getJSONArray("tag_list");
                if (tagListJsonArray != null && tagListJsonArray.length() > 0) {
                    List<String> tagList = new ArrayList<>();
                    for (int i = 0; i < tagListJsonArray.length(); i++) {
                        tagList.add(tagListJsonArray.getString(i));
                    }
                    txWalletBasicInfoRespVo.setTagList(tagList);
                }
                txWalletBasicInfoRespVo.setBindAdvertiserCnt(walletInfoJson.getInt("bind_advertiser_cnt"));
                JSONArray bindingAccountListJsonArray =  walletInfoJson.getJSONArray("binding_account_list");
                if (bindingAccountListJsonArray != null && bindingAccountListJsonArray.length() > 0) {
                    List<Long> bindingAccountList = new ArrayList<>();
                    for (int i = 0; i < bindingAccountListJsonArray.length(); i++) {
                        bindingAccountList.add(bindingAccountListJsonArray.getLong(i));
                    }
                    txWalletBasicInfoRespVo.setBindingAccountList(bindingAccountList);
                }
                JSONArray balanceInfoList = walletInfoJson.getJSONArray("balance_info_list");
                if (balanceInfoList != null && balanceInfoList.length() > 0) {
                    Map<String, BigDecimal> balanceInfoMap = new HashMap<>();
                    for (int i = 0; i < balanceInfoList.length(); i++) {
                        JSONObject balanceInfoJson = balanceInfoList.getJSONObject(i);
                        balanceInfoMap.put(balanceInfoJson.getString("fund_type"), balanceInfoJson.getBigDecimal("balance").divide(new BigDecimal(100)));
                    }
                    txWalletBasicInfoRespVo.setBalanceInfoMap(balanceInfoMap);
                }
                return txWalletBasicInfoRespVo;
            } else {
                log.error("通过钱包 id 去查询共享钱包基础信息 code:{},message:{},messageCn:{}", code, message, messageCn);
                retry++;
                if (retry > 7) {
                    txWalletBasicInfoRespVo.setCode(code);
                    txWalletBasicInfoRespVo.setMessage(messageCn);
                    return txWalletBasicInfoRespVo;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新通过钱包 id 去查询共享钱包基础信息 结果，次数：{}", retry);
                return getWalletBasicInfo(accessToken, accountId, walletId, retry);
            }
        } catch (Exception e) {
            log.error("通过钱包 id 去查询共享钱包基础信息 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public JSONObject walletTransfer(String accessToken, Long accountId, Long toAccountId, String fundType, BigDecimal amount, String transferType, String externalBillNo) {
        Map<String, Object> params = new HashMap<>();
        params.put("account_id", accountId);
        params.put("to_account_id", toAccountId);
        params.put("fund_type", fundType);
        params.put("amount", amount.intValue());
        params.put("transfer_type", transferType);
        params.put("external_bill_no", externalBillNo);
        params.put("transfer_try_best", 0);
        params.put("memo", "钱包充值");
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String url = tencentConfig.walletTransferAddUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid();
            String result = HttpClientUtils.doPost(url, JsonUtils.toJson(params));
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String messageCn = resultJson.getString("message_cn");
            if (code == 0) {
                return resultJson;
            } else {
                return resultJson;
            }
        } catch (Exception e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public TxGetAdvApiRespVo getAdvertiser(String accessToken, Long cursor) {
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String url = tencentConfig.getAdvertiserUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid() + "&fields=" + URLEncoder.encode(JsonUtils.toJson(Collections.singletonList("account_id")), "UTF-8")+"&pagination_mode=PAGINATION_MODE_CURSOR&page_size=100";
            if (cursor != null && cursor > 0) {
                url += "&cursor=" + cursor;
            }
            TxGetAdvApiRespVo txGetAdvApiRespVo = new TxGetAdvApiRespVo();
            String result = HttpClientUtils.doGet(url);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code != 0 || !message.equals("success")) {
                log.error("查询腾讯广告账户信息 code:{},message:{}", code, message);
                return null;
            }
            JSONObject data = resultJson.getJSONObject("data");
            JSONObject cursorPageInfo = data.getJSONObject("cursor_page_info");
            JSONArray list = data.optJSONArray("list");
            if (cursorPageInfo.getBoolean("has_more") && !cursorPageInfo.isNull("cursor")) {
                txGetAdvApiRespVo.setHasMore(true);
                txGetAdvApiRespVo.setCursor(cursorPageInfo.getLong("cursor"));
            }
            List<Long> accountIds = list.toList().stream().map(item -> {
                HashMap<String, Object> itemMap = (HashMap<String, Object>) item;
                return Long.valueOf(itemMap.get("account_id").toString());
            }).collect(Collectors.toList());
            txGetAdvApiRespVo.setAccountIds(accountIds);
            return txGetAdvApiRespVo;
        } catch (IOException e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public TxGetWalletInfo getWalletInfo(String accessToken, Long accountId) {
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String url = tencentConfig.getWalletUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid() + "&account_id=" + accountId;
            TxGetWalletInfo txGetWalletInfo = new TxGetWalletInfo();
            String result = HttpClientUtils.doGet(url);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code != 0 || !message.equals("success")) {
                log.error("查询腾讯广告账户信息 code:{},message:{}", code, message);
                return null;
            }
            JSONObject data = resultJson.getJSONObject("data");
            JSONObject walletInfo = data.getJSONObject("wallet_info");
            if (walletInfo.isNull("wallet_id")) {
                return null;
            }
            txGetWalletInfo.setWalletId(walletInfo.getLong("wallet_id"));
            txGetWalletInfo.setWalletName(walletInfo.getString("wallet_name"));
            txGetWalletInfo.setAgencyId(walletInfo.getLong("agency_id"));
            txGetWalletInfo.setAgencyName(walletInfo.getString("agency_name"));
            txGetWalletInfo.setMdmName(walletInfo.getString("mdm_name"));
            txGetWalletInfo.setBindAdvertiserCnt(walletInfo.getInt("bind_advertiser_cnt"));
            return txGetWalletInfo;
        } catch (IOException e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public List<TxGetWalletBindingAdvertiser> getWalletBindingAdvertiser(String accessToken, Long agencyId, Long walletId) {
        try {
            List<TxGetWalletBindingAdvertiser> txGetWalletBindingAdvertiserList = new ArrayList<>();
            int page = 1;
            int pageSize = 100;
            while (true) {
                long timestamp = System.currentTimeMillis() / 1000;
                String url = tencentConfig.getWalletBindingAdvertiserUrl + "?access_token=" + accessToken + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid() + "&account_id=" + agencyId + "&wallet_id=" + walletId + "&page=" + page + "&page_size=" + pageSize;
                String result = HttpClientUtils.doGet(url);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                if (code != 0 || !message.equals("success")) {
                    log.error("查询腾讯广告账户信息 code:{},message:{}", code, message);
                    return null;
                }
                JSONObject data = resultJson.getJSONObject("data");
                JSONObject pageInfo = data.getJSONObject("page_info");
                JSONArray walletBindingAccountList = data.getJSONArray("wallet_binding_account_list");
                for (int i = 0; i < walletBindingAccountList.length(); i++) {
                    JSONObject walletInfo = walletBindingAccountList.getJSONObject(i);
                    TxGetWalletBindingAdvertiser txGetWalletBindingAdvertiser = new TxGetWalletBindingAdvertiser();
                    txGetWalletBindingAdvertiser.setUid(walletInfo.getLong("uid"));
                    txGetWalletBindingAdvertiser.setUname(walletInfo.getString("uname"));
                    txGetWalletBindingAdvertiser.setWalletId(walletInfo.getLong("wallet_id"));
                    txGetWalletBindingAdvertiser.setIndustryId(walletInfo.getLong("industry_id"));
                    txGetWalletBindingAdvertiser.setIndustryName(walletInfo.getString("industry_name"));
                    txGetWalletBindingAdvertiserList.add(txGetWalletBindingAdvertiser);
                }
                if (pageInfo.getInt("total_page") == page) {
                    break;
                }
                page++;
            }
            return txGetWalletBindingAdvertiserList;
        } catch (IOException e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public TxGetPunishmentPageRespVo getPunishment(TxGetPunishmentReqVo reqVo) {
        Map<String, Object> params = new HashMap<>();
        params.put("account_id_list", reqVo.getAccountIdList());
        if (reqVo.getIllegalStartTime() != null){
            params.put("illegal_start_time", reqVo.getIllegalStartTime());
        }
        if (reqVo.getIllegalEndTime() != null){
            params.put("illegal_end_time", reqVo.getIllegalEndTime());
        }
        Map<String, Object> pageConf = new HashMap<>();
        pageConf.put("page", reqVo.getPage());
        pageConf.put("page_size", reqVo.getPageSize());
        params.put("page_conf", pageConf);
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String url = tencentConfig.getPunishmentQueryUrl + "?access_token=" + reqVo.getAccessToken() + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid();
            String result = HttpClientUtils.doPost(url, JsonUtils.toJson(params));
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code != 0 || !message.equals("success")) {
                log.error("查询腾讯违规账户信息 code:{},message:{}", code, message);
                return null;
            }
            JSONObject data = resultJson.getJSONObject("data");
            JSONObject pageInfo = data.getJSONObject("page_conf");
            if (data.isNull("list")){
                return null;
            }
            JSONArray list = data.getJSONArray("list");
            List<TxGetPunishmentRespVo> txGetPunishmentRespVos = new ArrayList<>();
            list.forEach(item -> {
                JSONObject itemJson = (JSONObject) item;
                TxGetPunishmentRespVo txGetPunishmentRespVo = new TxGetPunishmentRespVo();
                txGetPunishmentRespVo.setOrderId(itemJson.getString("order_id"));
                txGetPunishmentRespVo.setUid(itemJson.getLong("uid"));
                txGetPunishmentRespVo.setCompanyName(itemJson.optString("company_name"));
                txGetPunishmentRespVo.setTid(itemJson.getString("illegal_tid"));
                txGetPunishmentRespVo.setDcid(itemJson.optString("illegal_dc_id"));
                txGetPunishmentRespVo.setIllegalTime(itemJson.optString("illegal_time"));
                txGetPunishmentRespVo.setNewIllegalObj(itemJson.optString("new_illegal_obj"));
                txGetPunishmentRespVo.setActionType(itemJson.optInt("action_type"));
                JSONObject depositData = itemJson.optJSONObject("deposit_data");
                if (depositData != null){
                    txGetPunishmentRespVo.setPunishRatio(depositData.optInt("punish_ratio"));
                    txGetPunishmentRespVo.setPunishMoney(depositData.optInt("punish_money"));
                    txGetPunishmentRespVo.setDeductId(depositData.optInt("deduct_id"));
                    txGetPunishmentRespVo.setDeductMoney(depositData.optInt("deduct_money"));
                }
                txGetPunishmentRespVo.setCreateTime(itemJson.optString("create_time"));
                txGetPunishmentRespVo.setLevel(itemJson.optInt("level"));
                txGetPunishmentRespVo.setReason(itemJson.optString("reason"));
                txGetPunishmentRespVo.setIllegalScene(itemJson.optString("illegal_scene"));
                JSONArray certificateListArray = itemJson.optJSONArray("certificate_list");
                if (certificateListArray != null && !certificateListArray.isEmpty()) {
                    List<String> certificateList = new ArrayList<>();
                    for (int j = 0; j < certificateListArray.length(); j++) {
                        certificateList.add(certificateListArray.getString(j));
                    }
                    txGetPunishmentRespVo.setCertificateList(certificateList);
                }
                txGetPunishmentRespVos.add(txGetPunishmentRespVo);
            });
            TxGetPunishmentPageRespVo txGetPunishmentPageRespVo = new TxGetPunishmentPageRespVo();
            txGetPunishmentPageRespVo.setList(txGetPunishmentRespVos);
            txGetPunishmentPageRespVo.setHasMore(false);
            if (reqVo.getPage()<pageInfo.getInt("total_page")){
                txGetPunishmentPageRespVo.setHasMore(true);
            }
            return txGetPunishmentPageRespVo;
        } catch (Exception e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public TxGetIllegalComplaintPageRespVo getIllegalComplaint(TxGetIllegalComplaintReqVo reqVo) {
        Map<String, Object> params = new HashMap<>();
        params.put("account_id_list", reqVo.getAccountIdList());
        Map<String, Object> illegalDateRange = new HashMap<>();
        if (StringUtils.hasLength(reqVo.getStartTime())){
            illegalDateRange.put("start_date", reqVo.getStartTime());
        }
        if (StringUtils.hasLength(reqVo.getEndTime())){
            illegalDateRange.put("end_date", reqVo.getEndTime());
        }
        params.put("illegal_date_range", illegalDateRange);
        params.put("page", reqVo.getPage());
        params.put("page_size", reqVo.getPageSize());
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String url = tencentConfig.getIllegalComplaintUrl + "?access_token=" + reqVo.getAccessToken() + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid();
            String result = HttpClientUtils.doPost(url, JsonUtils.toJson(params));
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code != 0) {
                log.error("查询广告主违规申述列表 code:{},message:{}", code, message);
                return null;
            }
            JSONObject data = resultJson.getJSONObject("data");
            JSONObject pageInfo = data.getJSONObject("page_info");
            if (data.isNull("list")){
                return null;
            }
            JSONArray list = data.getJSONArray("list");
            List<TxGetIllegalComplaintRespVo> txGetIllegalComplaintRespVos = new ArrayList<>();
            list.forEach(item -> {
                JSONObject itemJson = (JSONObject) item;
                TxGetIllegalComplaintRespVo txGetIllegalComplaintRespVo = new TxGetIllegalComplaintRespVo();
                txGetIllegalComplaintRespVo.setIllegalOrderId(itemJson.optString("illegal_order_id"));
                txGetIllegalComplaintRespVo.setAdvertiserAccountId(itemJson.optLong("advertiser_account_id"));
                txGetIllegalComplaintRespVo.setAdvertiserName(itemJson.optString("advertiser_name"));
                txGetIllegalComplaintRespVo.setActionType(itemJson.optInt("action_type"));
                txGetIllegalComplaintRespVo.setIllegalTime(itemJson.optString("illegal_time"));
                txGetIllegalComplaintRespVo.setIllegalLevel(itemJson.optInt("illegal_level"));
                txGetIllegalComplaintRespVo.setIllegalReason(itemJson.optString("illegal_reason"));
                txGetIllegalComplaintRespVo.setComplaintStatus(itemJson.optString("complaint_status"));
                txGetIllegalComplaintRespVo.setRejectReason(itemJson.optString("reject_reason"));
                JSONArray rejectEvidenceList = itemJson.optJSONArray("reject_evidence_list");
                if (rejectEvidenceList != null && !rejectEvidenceList.isEmpty()) {
                    List<String> rejectEvidenceListList = new ArrayList<>();
                    for (int j = 0; j < rejectEvidenceList.length(); j++) {
                        rejectEvidenceListList.add(rejectEvidenceList.getString(j));
                    }
                    txGetIllegalComplaintRespVo.setRejectEvidenceList(rejectEvidenceListList);
                }
                txGetIllegalComplaintRespVos.add(txGetIllegalComplaintRespVo);
            });
            TxGetIllegalComplaintPageRespVo txGetIllegalComplaintPageRespVo = new TxGetIllegalComplaintPageRespVo();
            txGetIllegalComplaintPageRespVo.setList(txGetIllegalComplaintRespVos);
            txGetIllegalComplaintPageRespVo.setHasMore(false);
            if (reqVo.getPage()<pageInfo.getInt("total_page")){
                txGetIllegalComplaintPageRespVo.setHasMore(true);
            }
            return txGetIllegalComplaintPageRespVo;
        } catch (Exception e) {
            log.error("调用腾讯接口异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public Result getAccessToken(String state, String authorizationCode) {
        Result r = new Result();
        String userId = state.split("_")[1];
        String authUser = state.split("_")[2];
        Long agentId = Long.parseLong(state.split("_")[0]);
        try {
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, BaseConstant.AGENT_TYPE_TENCENT_AD);
            if (agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                if (!CollectionUtils.isEmpty(agentConfigResult.getData())) {
                    AgentConfigInfoRespVo agentConfigInfo = agentConfigResult.getData().get(0);
                    JSONObject agentConfigJson = new JSONObject(agentConfigInfo.getConfig());
                    String appid = agentConfigJson.getString("appid");
                    String secret = agentConfigJson.getString("secret");
                    String url = baseConfig.getTencentAccessTokenUlr +"?client_id="+appid+"&client_secret="+secret+"&grant_type=authorization_code"+"&authorization_code="+authorizationCode;
                    String result = HttpClientUtils.doGet(url);
                    JSONObject resultJson = new JSONObject(result);
                    int code = resultJson.getInt("code");
                    String message = resultJson.getString("message_cn");
                    if (code == 0) {
                        JSONObject dataJson = resultJson.getJSONObject("data");
                        String accessToken = dataJson.getString("access_token");
                        String refreshToken = dataJson.getString("refresh_token");
                        int exipreIn = dataJson.getInt("access_token_expires_in");
                        int refreshTokenExpiresIn = dataJson.getInt("refresh_token_expires_in");
                        //设置到redis 缓存中
                        Map<String, String> tokenMap = new HashMap<>();
                        tokenMap.put("access_token", accessToken);
                        tokenMap.put("refresh_token", refreshToken);
                        tokenMap.put("access_token_expires_in", exipreIn + "");
                        tokenMap.put("agentId", agentId + "");
                        tokenMap.put("refresh_token_expires_in", refreshTokenExpiresIn + "");
                        redisUtils.hmset(String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY,agentId), tokenMap, exipreIn-1000);
                        //授权成功 更新一站式授权为 已授权
                        oneStopAuthInfoFeignService.updateAuthStatusCode(agentId,authUser, BaseConstant.AGENT_TYPE_TENCENT_AD, BaseConstant.ONE_STOP_AUTH_STATUS_AUTHORIZED);
                        r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                        r.setMsg("授权成功");
                        return r;
                    } else {
                        log.error("{}用户授权失败！失败原因：code:{}，message:{}", userId, code, message);
                        r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
                        r.setMsg("授权失败，请重试！");
                        return r;
                    }
                } else {
                    log.error("授权时获取代理商配置信息为空！agentId:{},userId:{}", agentId, userId);
                    r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
                    r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
                    return r;
                }
            } else {
                log.error("授权时获取代理商配置信息异常！code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
                r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
                return r;
            }
        } catch (Exception e) {
            log.error("腾讯广告获取access_token 异常：{}", ExceptionUtils.getThrowables(e));
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            return r;
        }
    }

    @Override
    public boolean refreshToken() {
        // 获取全部腾讯代理商信息
        Result<List<Long>> agentIdsResp = agentInfoFeignService.queryByPlatformIdAndAgentType(GlobalConstant.PLATFORM_TENCENT_ID, 1);
        if (!agentIdsResp.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtils.isEmpty(agentIdsResp.getData())){
            log.error("获取腾讯代理商信息失败");
            return false;
        }
        agentIdsResp.getData().forEach(agentId -> {
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, BaseConstant.AGENT_TYPE_TENCENT_AD);
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtils.isEmpty(agentConfigResult.getData())) {
                log.error("代理商{}腾讯刷新token时获取代理商配置信息异常！code:{},msg:{}",agentId, agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            // 获取缓存token信息
            String redisKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY ,agentId);
            if (!redisUtils.exists(redisKey)){
                return;
            }
            // 判断代理商key是否在超时时间内
            if (redisUtils.ttl(redisKey) > 1200){
                return;
            }
            try {
                AgentConfigInfoRespVo agentConfigInfo = agentConfigResult.getData().get(0);
                JSONObject agentConfigJson = new JSONObject(agentConfigInfo.getConfig());
                String appid = agentConfigJson.getString("appid");
                String secret = agentConfigJson.getString("secret");
                String refreshToken = redisUtils.hget(redisKey,"refresh_token");
                String accessToken = redisUtils.hget(redisKey,"access_token");
                long timestamp = System.currentTimeMillis() / 1000;
                String url = baseConfig.getTencentRefreshTokenUrl +"?client_id="+appid+"&client_secret="+secret+"&refresh_token="+refreshToken+"&access_token=" + accessToken + "&timestamp=" + timestamp + "&nonce=" + UUidUtil.getUUid();;
                String result = HttpClientUtils.doGet(url);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message_cn");
                if (code == 0) {
                    JSONObject dataJson = resultJson.getJSONObject("data");
                    String accessToken1 = dataJson.getString("access_token");
                    String refreshToken1 = dataJson.getString("refresh_token");
                    int exipreIn = dataJson.getInt("access_token_expires_in");
                    int refreshTokenExpiresIn = dataJson.getInt("refresh_token_expires_in");
                    //设置到redis 缓存中
                    Map<String, String> tokenMap = new HashMap<>();
                    tokenMap.put("access_token", accessToken1);
                    tokenMap.put("refresh_token", refreshToken1);
                    tokenMap.put("access_token_expires_in", exipreIn + "");
                    tokenMap.put("agentId", agentId + "");
                    tokenMap.put("refresh_token_expires_in", refreshTokenExpiresIn + "");
                    redisUtils.hmset(String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY,agentId), tokenMap, exipreIn);
                    //授权成功 更新一站式授权为 已授权
                    oneStopAuthInfoFeignService.updateAuthStatusCode(agentId,null, BaseConstant.AGENT_TYPE_TENCENT_AD, BaseConstant.ONE_STOP_AUTH_STATUS_AUTHORIZED);
                } else {
                    oneStopAuthInfoFeignService.updateAuthStatusCode(agentId,null, BaseConstant.AGENT_TYPE_TENCENT_AD, BaseConstant.ONE_STOP_AUTH_STATUS_UNAUTHORIZED);
                    log.error("腾讯刷新token失败！失败原因：code:{}，message:{}",code, message);
                }
            } catch (Exception e){
                oneStopAuthInfoFeignService.updateAuthStatusCode(agentId,null, BaseConstant.AGENT_TYPE_TENCENT_AD, BaseConstant.ONE_STOP_AUTH_STATUS_UNAUTHORIZED);
                log.error("腾讯广告腾讯刷新token异常：{}", ExceptionUtils.getThrowables(e));
            }
        });
        return true;
    }
}
