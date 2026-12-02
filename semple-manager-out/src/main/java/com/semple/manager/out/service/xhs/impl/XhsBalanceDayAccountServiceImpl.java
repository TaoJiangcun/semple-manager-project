package com.semple.manager.out.service.xhs.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayFeignReqVo;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayReqVo;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.feign.base.XhsBalanceDaySyncFeignService;
import com.semple.manager.out.config.XhsConfig;
import com.semple.manager.out.service.XhsService;
import com.semple.manager.out.service.xhs.XhsBalanceDayAccountService;
import com.semple.manager.out.vo.resp.XhsSubAccountRespVo;
import com.semple.manager.utils.util.CommonUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/1/5 13:42
 * @description:
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class XhsBalanceDayAccountServiceImpl implements XhsBalanceDayAccountService {

    private final XhsService xhsService;

    private final XhsConfig xhsConfig;

    private final XhsBalanceDaySyncFeignService xhsBalanceDaySyncFeignService;

    @Override
    public void syncData(List<XhsBalanceDayFeignReqVo> paramList) {

        List<XhsSubAccountRespVo> subAccountList = null;
        List<String> accountIds = null;
        Map<String, BigDecimal> accountBlanceMap = null;
        Map<String, BigDecimal> agentBlanceMap = null;
        List<XhsBalanceDayReqVo.AccountBlance> accountBlanceList = new ArrayList<>();
        List<XhsBalanceDayReqVo.AgentBlance> agentBlanceList = new ArrayList<>();
        for (XhsBalanceDayFeignReqVo param : paramList) {

            //获取小红书token
            String token = xhsService.getToken(param.getAppid());
            if (StringUtils.isBlank(token)) {
                log.error("小红书appid:{}获取token为空");
                continue;
            }

            //获取代理商下子账户id列表
            subAccountList = this.getAccountIds(token, param.getAcctId());
            if (CollectionUtil.isEmpty(subAccountList)) {
                log.error("小红书appid:{}获取子账户id列表为空");
                continue;
            }

            log.error("子账户数量：{}",subAccountList.size());

            //子账户map
            Map<String, XhsSubAccountRespVo> subAccountMap = subAccountList.stream().collect(Collectors.toMap(XhsSubAccountRespVo::getVirtualSellerId, Function.identity()));

            //子账户id列表
            accountIds = subAccountList.stream().map(XhsSubAccountRespVo::getVirtualSellerId).collect(Collectors.toList());

            //获取子账户总可用余额 <子账户id,余额>
            accountBlanceMap = this.getBalance(token, param.getAcctId(), accountIds);
            this.buildAccountBlance(param, subAccountMap, accountBlanceMap, accountBlanceList);

            //获取代理商总可用余额 <子账户id,余额>
            agentBlanceMap = this.getBalance(token, param.getAcctId(), Arrays.asList(param.getVirtualSellerId()));
            this.buildAgentBlance(param, agentBlanceMap, agentBlanceList);
        }

        XhsBalanceDayReqVo xhsBalanceDayReqVo = new XhsBalanceDayReqVo();
        xhsBalanceDayReqVo.setAccountBlanceList(accountBlanceList);
        xhsBalanceDayReqVo.setAgentBlanceList(agentBlanceList);
        try {
            String jsonStr = JSONUtil.toJsonStr(xhsBalanceDayReqVo);
            byte[] bytes = CommonUtils.compressString(jsonStr);
            CompletableFuture.runAsync(() -> xhsBalanceDaySyncFeignService.receiveData(bytes));
        } catch (IOException e) {
            log.error("压缩数据失败", e);
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "数据压缩失败");
        }
    }

    /**
     * 填充账号余额信息
     * @param param
     * @param subAccountMap 账户信息
     * @param accountBlanceMap 账号余额
     * @param accountBlanceList
     */
    public void buildAccountBlance(XhsBalanceDayFeignReqVo param, Map<String, XhsSubAccountRespVo> subAccountMap, Map<String, BigDecimal> accountBlanceMap, List<XhsBalanceDayReqVo.AccountBlance> accountBlanceList) {
        if (CollectionUtil.isEmpty(accountBlanceMap)) {
            return;
        }

        XhsBalanceDayReqVo.AccountBlance accountBlance = null;
        XhsSubAccountRespVo xhsSubAccountRespVo = null;
        for (Map.Entry<String, BigDecimal> entry : accountBlanceMap.entrySet()) {
            xhsSubAccountRespVo = subAccountMap.get(entry.getKey());

            accountBlance = new XhsBalanceDayReqVo.AccountBlance();
            accountBlance.setSubAdvertiserId(xhsSubAccountRespVo.getVirtualSellerId());
            accountBlance.setSubAdvertiserName(xhsSubAccountRespVo.getVirtualSellerName());
            accountBlance.setCampaignAccountId(String.valueOf(xhsSubAccountRespVo.getAdvertiserId()));
            accountBlance.setBalance(entry.getValue());
            accountBlance.setAgentId(param.getAgentId());
            accountBlance.setCorporateId(param.getCorporateId());
            accountBlanceList.add(accountBlance);
        }
    }

    /**
     * 填充代理商余额信息
     * @param param
     * @param agentBlanceMap 代理商余额
     * @param agentBlanceList
     */
    public void buildAgentBlance(XhsBalanceDayFeignReqVo param, Map<String, BigDecimal> agentBlanceMap, List<XhsBalanceDayReqVo.AgentBlance> agentBlanceList) {
        if (CollectionUtil.isEmpty(agentBlanceMap)) {
            return;
        }

        XhsBalanceDayReqVo.AgentBlance agentBlance = new XhsBalanceDayReqVo.AgentBlance();
        agentBlance.setAgentId(param.getAgentId());
        agentBlance.setAgentName(param.getAgentName());
        agentBlance.setBalance(agentBlanceMap.get(param.getVirtualSellerId()));
        agentBlance.setCorporateId(param.getCorporateId());
        agentBlanceList.add(agentBlance);
    }


    /**
     * 小红书-获取代理商子账号列表
     * @param token
     * @param userId 代理商主账户id
     * @return
     */
    public List<XhsSubAccountRespVo> getAccountIds(String token, String userId) {

        Integer pageSize = 500;

        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", token);
        Map<String, Object> paramJson = new HashMap<>();
        paramJson.put("user_id", userId);

        JSONObject data = this.getSubAccountData(header, paramJson, 1, pageSize);
        Integer total = data.getLong("total").intValue();
        if (total == 0) {
            log.error("小红书userId:{}，获取子账户列表数量为空", userId);
            return Collections.EMPTY_LIST;
        }
        JSONArray jsonArray = data.getJSONArray("sub_accounts");

        if (total > pageSize) {
            //计算总页数
            int totalPages = (int) Math.ceil((double) total / pageSize);
            for (int pageIndex = 2; pageIndex <= totalPages; pageIndex++) {
                data = this.getSubAccountData(header, paramJson, pageIndex, pageSize);
                jsonArray.addAll(data.getJSONArray("sub_accounts"));
            }
        }


        //子账户ID列表
        List<XhsSubAccountRespVo> subAccountRespVoList = new ArrayList<>();
        XhsSubAccountRespVo xhsSubAccountRespVo = null;
        JSONObject jsonObject = null;
        for (int i = 0; i < jsonArray.size(); i++) {
            jsonObject = jsonArray.getJSONObject(i);
            xhsSubAccountRespVo = new XhsSubAccountRespVo();
            //账号id
            xhsSubAccountRespVo.setVirtualSellerId(jsonObject.getStr("virtual_seller_id"));
            if (StringUtils.isBlank(xhsSubAccountRespVo.getVirtualSellerId())) {
                continue;
            }
            //账号名称
            xhsSubAccountRespVo.setVirtualSellerName(jsonObject.getStr("virtual_seller_name"));
            //投放账号ID
            xhsSubAccountRespVo.setAdvertiserId(jsonObject.getLong("advertiser_id"));
            subAccountRespVoList.add(xhsSubAccountRespVo);
        }
        return subAccountRespVoList;
    }

    /**
     * 小红书-获取代理商子账号列表——接口调用
     * @param header
     * @param paramJson
     * @param pageIndex
     * @param pageSize
     * @return
     */
    public JSONObject getSubAccountData(Map<String, String> header, Map<String, Object> paramJson, Integer pageIndex, Integer pageSize) {
        paramJson.put("page", pageIndex);
        paramJson.put("page_size", pageSize);

        try {
            log.info("开始调用接口获取小红书代理商子账号列表，入参：{}", JSONUtil.toJsonStr(paramJson));

            String sendResult = HttpClientUtils.doPost(xhsConfig.getSubAccountsUrl, JsonUtils.toJson(paramJson), header);
            JSONObject jsonObject = new JSONObject(sendResult);
            Integer code = jsonObject.getInt("code");
            if (code != 0) {
                log.error("获取小红书代理商子账号列表异常！code：{}，message：{}", code, jsonObject.getStr("msg"));
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), jsonObject.getStr("msg"));
            }
            return jsonObject.getJSONObject("data");
        } catch (IOException e) {
            log.error("获取小红书代理商子账号列表异常！异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取小红书代理商子账号列表异常");
        }
    }


    /**
     * 小红书-代理商主子账号余额查询
     * @param token
     * @param userId
     * @param accountIds
     */
    public Map<String, BigDecimal> getBalance(String token, String userId, List<String> accountIds) {
        Integer pageSize = 100;

        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", token);
        Map<String, Object> paramJson = new HashMap<>();
        paramJson.put("user_id", userId);

        JSONArray jsonArray = new JSONArray(accountIds.size());
        if (accountIds.size() <= pageSize) {
            jsonArray.addAll(this.getBalanceData(header, paramJson, accountIds));
        } else {
            int page = 1;
            while (true) {
                List<String> accountIdList = CommonUtils.pageByList(accountIds, page, pageSize);
                if (CollectionUtil.isEmpty(accountIdList)) {
                    break;
                }
                jsonArray.addAll(this.getBalanceData(header, paramJson, accountIdList));
                page++;
            }
        }

        //过滤空数据
        jsonArray.removeIf(obj -> obj == null || (obj instanceof JSONObject && ((JSONObject) obj).isEmpty()));
        if (jsonArray.size() == 0) {
            return Collections.EMPTY_MAP;
        }

        //账户余额
        Map<String, BigDecimal> accountBlanceMap = new HashMap<>();
        JSONObject jsonObject = null;
        for (int i = 0; i < jsonArray.size(); i++) {
            jsonObject = jsonArray.getJSONObject(i);
            accountBlanceMap.put(jsonObject.getStr("virtual_seller_id"), jsonObject.getBigDecimal("total_available_balance"));
        }

        jsonArray.clear();

        return accountBlanceMap;
    }

    /**
     * 小红书-代理商主子账号余额查询——接口调用
     * @param header
     * @param paramJson
     * @param accountIds
     * @return
     */
    public JSONArray getBalanceData(Map<String, String> header, Map<String, Object> paramJson, List<String> accountIds) {
        paramJson.put("virtual_seller_id_list", JSONUtil.toJsonStr(accountIds));
        try {
            log.info("开始调用接口获取小红书代理商主子账号余额查询，入参：{}", JSONUtil.toJsonStr(paramJson));

            String sendResult = HttpClientUtils.doPost(xhsConfig.getFinanceBalanceQueryUrl, JsonUtils.toJson(paramJson), header);
            JSONObject jsonObject = new JSONObject(sendResult);
            Integer code = jsonObject.getInt("code");
            if (code != 0) {
                log.error("获取小红书代理商主子账号余额查询异常！code：{}，message：{}", code, jsonObject.getStr("msg"));
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), jsonObject.getStr("msg"));
            }
            return jsonObject.getJSONObject("data").getJSONArray("wallet_balance_list");
        } catch (IOException e) {
            log.error("获取小红书代理商主子账号余额查询异常！异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取小红书代理商主子账号余额查询异常");
        }
    }
}
