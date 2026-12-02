package com.semple.manager.common.service.impl;


import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.common.service.OceanBalanceWarnService;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.OceanWalletService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.feign.base.AcctTypeInfoFeginService;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.feign.base.MessageGroupInfoFeginService;
import com.semple.manager.feign.base.OneStopAuthInfoFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OceanBalanceWarnServiceImpl implements OceanBalanceWarnService {


    @Autowired
    private MessageGroupInfoFeginService messageGroupInfoFeginService;


    @Autowired
    private AcctTypeInfoFeginService acctTypeInfoFeginService;


    @Autowired
    private OneStopAuthInfoFeignService oneStopAuthInfoFeignService;

    @Autowired
    private AgentConfigInfoFeignService agentConfigInfoFeignService;


    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private OceanTransferService oceanTransferService;

    @Autowired
    private OceanWalletService oceanWalletService;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    @Override
    public void agentBalanceWarn(Long corporateId) {
        Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "账户余额不足提醒", null);
        if (!getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
            log.error("获取余额不足消息配置失败，code:{},message:{},messageGroupInfoList:{}", getMsgGroupInfoResult.getCode(), getMsgGroupInfoResult.getMsg(), getMsgGroupInfoResult.getData());
            return;
        }
        List<MessageGroupInfoRespVo> messageGroupInfoList = getMsgGroupInfoResult.getData();
        MessageGroupInfoRespVo messageGroupInfo = messageGroupInfoList.get(0);
        String extendData = messageGroupInfo.getExtendData();
        if (StringUtils.isBlank(extendData)) {
            log.error("获取余额不足消息配置为空，extendData为空");
            return;
        }
        JSONObject extendDateJson = new JSONObject(extendData);
        //代理商广告账户余额不足提醒
        JSONArray advBalanceWarnArray = extendDateJson.getJSONArray("advBalanceWarn");
        for (int i = 0; i < advBalanceWarnArray.length(); i++) {
            JSONObject advBalanceWarnJson = advBalanceWarnArray.getJSONObject(i);
            if(advBalanceWarnJson.isNull("agentId")||advBalanceWarnJson.isNull("balance")){
                continue;
            }
            String agetnId = advBalanceWarnJson.getString("agentId");
            BigDecimal warnBalance = advBalanceWarnJson.getBigDecimal("balance");
            String groupId = advBalanceWarnJson.getString("groupId");
            JSONArray acctTypeIdArray = advBalanceWarnJson.getJSONArray("acctTypeIds");
            List<Long> acctTypeIds = new ArrayList<>();
            for (int j = 0; j < acctTypeIdArray.length(); j++) {
                acctTypeIds.add(Long.parseLong(acctTypeIdArray.getString(j)));
            }
            Result<List<AcctTypeInfoRespVo>> queryByIdsResult = acctTypeInfoFeginService.queryByIds(acctTypeIds);
            if (!queryByIdsResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtils.isEmpty(queryByIdsResult.getData())) {
                log.error("获取账户类型信息失败，code:{},message:{},queryByIdsResult:{}", queryByIdsResult.getCode(), queryByIdsResult.getMsg(), queryByIdsResult.getData());
                return;
            }
            for (AcctTypeInfoRespVo acctTypeInfoRespVo : queryByIdsResult.getData()) {
                String acctTypeClassName = acctTypeInfoRespVo.getAcctTypeClassName();
                Long acctId = Long.parseLong(acctTypeInfoRespVo.getAcctId());
                String agentName = acctTypeInfoRespVo.getAgentName();
                //当天是否发送过余额提醒飞书消息，发送过则跳过
                String isSendBalanceFlagKey = String.format(RedisKeyConstant.SEND_BALANCE_WARN_KEY, agetnId, acctTypeInfoRespVo.getAcctClassTypeId(), DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT));
                if (redisUtils.exists(isSendBalanceFlagKey)) {
                    continue;
                }
                String agentTypeOcean = null;
                if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                        || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                } else if (acctTypeClassName.equals("巨量千川")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
                } else {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                }
                //通过代理商 +授权类型 获取授权信息
                Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(Long.parseLong(agetnId), agentTypeOcean);
                if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())&& CollectionUtils.isEmpty(adAuthInfoResult.getData())) {
                    log.error("获取授权信息失败，code:{},msg:{}", adAuthInfoResult.getCode(), adAuthInfoResult.getMsg());
                    return;
                }

                List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();
                String authOwner = authInfoList.get(0).getAccountOwnerId();
                String accessTokenKey = null;
                switch (acctTypeClassName) {
                    case "巨量广告":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, Long.parseLong(agetnId), authOwner);
                        break;
                    case "信息流":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, Long.parseLong(agetnId), authOwner);
                        break;
                    case "本地推":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, Long.parseLong(agetnId), authOwner);
                        break;
                    case "巨量千川":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, Long.parseLong(agetnId), authOwner);
                        break;
                    case "巨量星图":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, Long.parseLong(agetnId), authOwner);
                        break;
                    default:
                        log.info("账户分类：{} 不支持充值", acctTypeClassName);
                        break;
                }
                if (!redisUtils.exists(accessTokenKey)) {
                    log.error("未获取到token:{}", accessTokenKey);
                    return;
                }
                String accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                List<Long> accountIdList = new ArrayList<>();
                accountIdList.add(acctId);
                Map<String, BigDecimal> advBalanceMap = oceanTransferService.queryTransferBalance(accessToken, acctId, accountIdList, 1);
                if (advBalanceMap != null && advBalanceMap.get("totalTransferAmount").compareTo(warnBalance) <= 0) {
                    //发送代理商账户余额不足预警飞书消息
                    feishuMessageTemplateUtil.sendAdvAgentBalanceWarnMsg(corporateId, agentName, acctTypeInfoRespVo.getAcctTypeName(), acctId, groupId, warnBalance, advBalanceMap);
                    //设置发送标识
                    redisUtils.set(isSendBalanceFlagKey, "1", 60 * 60 * 24);
                }
            }
        }

        //代理商广告账户余额不足提醒
        JSONArray walletBalanceWarnArray = extendDateJson.getJSONArray("walletBalanceWarn");
        for (int i = 0; i < walletBalanceWarnArray.length(); i++) {
            JSONObject walletBalanceWarnJson = walletBalanceWarnArray.getJSONObject(i);
            if (walletBalanceWarnJson.isNull("agentId")|| walletBalanceWarnJson.isNull("agentId")){
                continue;
            }
            String agetnId = walletBalanceWarnJson.getString("agentId");
            BigDecimal warnBalance = walletBalanceWarnJson.getBigDecimal("balance");
            String groupId = walletBalanceWarnJson.getString("groupId");
            JSONArray platformArray = walletBalanceWarnJson.getJSONArray("platforms");

            for (int j = 0; j < platformArray.length(); j++) {
                String platform = platformArray.getString(j);
                String isSendBalanceFlagKey = String.format(RedisKeyConstant.SEND_BALANCE_WALLET_WARN_KEY, agetnId, platform, DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT));
                if (redisUtils.exists(isSendBalanceFlagKey)) {
                    continue;
                }
                Result<List<AgentConfigInfoRespVo>> welletConfigResult = agentConfigInfoFeignService.findPage(Long.parseLong(agetnId), "WALLET");
                if (!welletConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtils.isEmpty(welletConfigResult.getData())) {
                    log.error("获取代理商配置信息失败，code:{},msg:{}", welletConfigResult.getCode(), welletConfigResult.getMsg());
                    return;
                }

                String agentWallet = welletConfigResult.getData().get(0).getConfig();
                String agentName = welletConfigResult.getData().get(0).getAgentName();
                JSONObject walletConfigJson = new JSONObject(agentWallet);
                String mainWalletId = walletConfigJson.getString("walletId");
                String mainWalletName = walletConfigJson.getString("walletName");

                String adAccessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, Long.parseLong(agetnId), "*");
                String qianchuanAccessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, Long.parseLong(agetnId), "*");
                List<String> adAccessTokens = redisUtils.scan(adAccessTokenKey, -1);
                List<String> qianchuanAccessTokens = redisUtils.scan(qianchuanAccessTokenKey, -1);
                //判断token是否存在
                if (CollectionUtils.isEmpty(adAccessTokens) && CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                    return;
                }
                String accessToken = null;
                String accountType = null;
                if (!CollectionUtils.isEmpty(adAccessTokens)) {
                    accessToken = redisUtils.hget(adAccessTokens.get(0), "accessToken");
                    accountType = "巨量广告";
                } else if (CollectionUtils.isEmpty(adAccessTokens) && !CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                    accessToken = redisUtils.hget(qianchuanAccessTokens.get(0), "accessToken");
                    accountType = "巨量千川";
                }

                Result<List<GetCorporateAgentConfigRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.getAgentConfigByAgentId(Long.parseLong(agetnId), accountType);
                if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtils.isEmpty(agentConfigInfoResult.getData())) {
                    log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg());
                    return;
                }
                GetCorporateAgentConfigRespVo corporateAgentConfigRespVo = agentConfigInfoResult.getData().get(0);

                Map<String, BigDecimal> walletBalanceMap = oceanWalletService.getWalletBalance(accessToken, corporateAgentConfigRespVo.getAcctId(), Long.parseLong(mainWalletId), 1);
                if (walletBalanceMap != null) {
                    BigDecimal totalBalance = walletBalanceMap.get(platform.toUpperCase() + "_TotalBalance");
                    BigDecimal adAlltotalBalance = walletBalanceMap.get("ADALL_TotalBalance");
                    BigDecimal balance =null;
                    if(totalBalance.compareTo(adAlltotalBalance)>0){
                        balance = totalBalance;
                    }else {
                        balance = adAlltotalBalance;
                    }
                    if (balance.compareTo(warnBalance) <= 0) {
                        //发送代理商账户余额不足预警飞书消息
                        feishuMessageTemplateUtil.sendWalletBalanceWarnMsg(corporateId, agentName, mainWalletName, mainWalletId, groupId, warnBalance, platform, walletBalanceMap);
                        //设置发送标识
                        redisUtils.set(isSendBalanceFlagKey, "1", 60 * 60 * 24);
                    }
                }
            }
        }
    }
}
