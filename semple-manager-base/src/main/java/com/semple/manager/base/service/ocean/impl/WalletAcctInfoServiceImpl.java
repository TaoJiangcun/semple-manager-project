package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AgentConfigInfoService;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.service.ocean.WalletAcctInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.WalletAcctInfoBindCustReqVo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.base.vo.resp.WalletAcctInfoRespVo;
import com.semple.manager.data.vo.req.QueryWalletInfoListReqVo;
import com.semple.manager.feign.out.OceanWalletFeigenService;
import com.semple.manager.out.vo.resp.OceanWalletIdListRespVo;
import com.semple.manager.out.vo.resp.OceanWalletInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * @author feilong
 * @date 2025年03月04日 15:30
 * @description
 */
@Slf4j
@Service
public class WalletAcctInfoServiceImpl extends ServiceImpl<WalletAcctInfoMapper, WalletAcctInfo> implements WalletAcctInfoService {
    @Autowired
    private OceanWalletFeigenService oceanWalletFeigenService;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private AgentConfigInfoService agentConfigInfoService;
    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;

    @Autowired
    private WalletAcctInfoMapper walletAcctInfoMapper;
    @Autowired
    private WalletRebateInsertApprovalMapper walletRebateInsertApprovalMapper;
    @Autowired
    private WalletRebateUpdateApprovalMapper walletRebateUpdateApprovalMapper;
    @Autowired
    private WalletRebateInfoMapper walletRebateInfoMapper;
    @Autowired
    private OneStopAuthInfoService oneStopAuthInfoService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private PlatformInfoMapper platformInfoMapper;

    @Override
    public Boolean syncWalletInfo(Long corporateId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.OceanWalletSync, corporateId))) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "二次同步需间隔1分钟");
        }
        // 同步信息上锁
        redisUtils.set(String.format(RedisKeyConstant.OceanWalletSync, corporateId), "1", 60);
        LocalDateTime currentDate = LocalDateTime.now();
        redisUtils.set(String.format(RedisKeyConstant.OceanWalletSyncTime, corporateId), DateUtils.localDateTimeToStr(currentDate));
        // 获取对应公司下所有代理商
        LambdaQueryWrapper<AgentInfo> agentQueryWrapper = new LambdaQueryWrapper<>();
        agentQueryWrapper.eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getDeleted, 1);
        List<AgentInfo> agentInfos = agentInfoMapper.selectList(agentQueryWrapper);
        if (CollectionUtils.isEmpty(agentInfos)) {
            return true;
        }
        agentInfos.forEach(agentInfo -> {
            // 判断代理商类型，只有一代可以调用
            if (agentInfo.getAgentType() != 1) {
                return;
            }
            // 判断平台，只有巨量的平台可以调用
            PlatformInfo platformInfo = platformInfoMapper.selectById(agentInfo.getPlatformId());
            if (platformInfo == null) {
                log.info("当前平台不存在{}", agentInfo.getPlatformId());
                return;
            }
            if (!platformInfo.getPlatformName().equals("巨量引擎")) {
                return;
            }
            // 获取代理商主钱包信息
            JSONObject mainWalletInfo = null;
            AgentConfigInfo wallet = agentConfigInfoService.queryConfigInfo(agentInfo.getId(), "WALLET");
            if (wallet != null) {
                mainWalletInfo = new JSONObject(wallet.getConfig());
            }

            String token = "";
            int acctType = 1; // 1.ad 2.千川
            //获取巨量token
            List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList  = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_AD");
            if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
            }
            if(StringUtils.isEmpty(token)){
                oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), "OCEAN_QIANCHUAN");
                if (!CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)){
                    token = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentInfo.getId(), oneStopAuthInfoRespVoList.get(0).getAccountOwnerId()), "accessToken");
                    acctType = 2;
                }
            }
            // 获取代理商token
            if (StringUtils.isEmpty(token)) {
                log.error("获取巨量授权token失败", agentInfo.getId());
                return;
            }
            // 获取账户信息
            LambdaQueryWrapper<AcctTypeInfo> acctTypeInfoQueryWrapper = new LambdaQueryWrapper<>();
            acctTypeInfoQueryWrapper.eq(AcctTypeInfo::getDeleted, 1)
                    .eq(AcctTypeInfo::getAgentId, agentInfo.getId());
            if (acctType == 1){
                acctTypeInfoQueryWrapper.in(AcctTypeInfo::getAcctClassTypeId, 4L,7L);
            } else {
                acctTypeInfoQueryWrapper.in(AcctTypeInfo::getAcctClassTypeId, 5L);
            }
            List<AcctTypeInfo> acctTypeInfo = acctTypeInfoMapper.selectList(acctTypeInfoQueryWrapper);
           if (CollectionUtils.isEmpty(acctTypeInfo)){
               log.error("未获取账户信息，代理商{}", agentInfo.getId());
               return;
           }
            // 获取代理商钱包信息
            Result<OceanWalletIdListRespVo> oceanWalletIdListRespVoResult = oceanWalletFeigenService.getWalletIdList(token, acctTypeInfo.get(0).getAcctId(), "AGENT");
            if (!oceanWalletIdListRespVoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取钱包信息失败");
            }
            OceanWalletIdListRespVo data = oceanWalletIdListRespVoResult.getData();
            if (data == null || CollectionUtils.isEmpty(data.getSubWalletIds())) {
                return;
            }
            // 判断主钱包信息是否为空， 为空则同步钱包信息
            if (mainWalletInfo == null) {
                Result<OceanWalletInfoRespVo> oceanWalletFeigenServiceMainWalletInfo = oceanWalletFeigenService.getMainWalletInfo(token, acctTypeInfo.get(0).getAcctId(), "AGENT", data.getMainWalletId());
                if (!oceanWalletFeigenServiceMainWalletInfo.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取主钱包信息失败");
                }
                JSONObject configJSON = new JSONObject();
                configJSON.put("walletId", oceanWalletFeigenServiceMainWalletInfo.getData().getMainWalletId());
                configJSON.put("walletName", oceanWalletFeigenServiceMainWalletInfo.getData().getSubWalletName());
                AgentConfigInfo walletConfigInfo = new AgentConfigInfo();
                walletConfigInfo.setAgentId(agentInfo.getId());
                walletConfigInfo.setConfigTypeCode("WALLET");
                walletConfigInfo.setConfig(configJSON.toString());
                agentConfigInfoService.save(walletConfigInfo);
            }
            // 获取钱包详情
            QueryWalletInfoListReqVo queryWalletInfoListReqVo = new QueryWalletInfoListReqVo();
            queryWalletInfoListReqVo.setAccessToken(token);
            queryWalletInfoListReqVo.setAccountId(acctTypeInfo.get(0).getAcctId());
            queryWalletInfoListReqVo.setAccountType("AGENT");
            queryWalletInfoListReqVo.setWalletIdList(data.getSubWalletIds());
            Result<List<OceanWalletInfoRespVo>> walletInfoList = oceanWalletFeigenService.getWalletInfoList(queryWalletInfoListReqVo);
            if (!walletInfoList.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取钱包信息失败");
            }
            if (CollectionUtils.isEmpty(walletInfoList.getData())) {
                return;
            }
            log.info("获取钱包信息成功，钱包信息：{}", walletInfoList.getData());
            List<WalletAcctInfo> walletAcctInfos = new ArrayList<>();
            List<WalletAcctInfo> updateWalletAcctInfos = new ArrayList<>();
            // 存在钱包,便利钱包
            walletInfoList.getData().forEach(walletInfo -> {
                // 判断钱包是否存在
                LambdaQueryWrapper<WalletAcctInfo> query = new LambdaQueryWrapper<>();
                query.eq(WalletAcctInfo::getAgentId, agentInfo.getId());
                query.eq(WalletAcctInfo::getWalletId, walletInfo.getSubWalletId());
                query.eq(WalletAcctInfo::getDeleted, 1);
                if (this.count(query) <= 0) {
                    WalletAcctInfo walletAcctInfo = new WalletAcctInfo();
                    walletAcctInfo.setAgentId(agentInfo.getId());
                    walletAcctInfo.setWalletName(walletInfo.getSubWalletName());
                    walletAcctInfo.setWalletId(walletInfo.getSubWalletId());
                    if (StringUtils.isEmpty(walletInfo.getCreateTime())) {
                        walletAcctInfo.setCreateTime(new Date());
                    } else {
                        walletAcctInfo.setCreateTime(DateUtils.strToDateTime(walletInfo.getCreateTime(), DateUtils.DATETIME_FORMAT));
                    }
                    JSONArray businessLines = new JSONArray();
                    for (int i = 0; i < walletInfo.getAccountPlatformList().size(); i++) {
                        businessLines.put(walletInfo.getAccountPlatformList().get(i));
                    }
                    walletAcctInfo.setBusinessLines(businessLines.toString());
                    walletAcctInfos.add(walletAcctInfo);
                } else {
                    WalletAcctInfo walletAcctInfo  = this.getOne(query);
                    JSONArray businessLines = new JSONArray();
                    for (int i = 0; i < walletInfo.getAccountPlatformList().size(); i++) {
                        businessLines.put(walletInfo.getAccountPlatformList().get(i));
                    }
                    walletAcctInfo.setWalletName(walletInfo.getSubWalletName());
                    walletAcctInfo.setBusinessLines(businessLines.toString());
                    walletAcctInfo.setUpdateTime(new Date());
                    updateWalletAcctInfos.add(walletAcctInfo);
                }
            });
            if (!CollectionUtils.isEmpty(walletAcctInfos)) {
                this.saveBatch(walletAcctInfos);
            }
            if (!CollectionUtils.isEmpty(updateWalletAcctInfos)) {
                this.updateBatchById(updateWalletAcctInfos);
            }
        });
        return true;
    }

    @Override
    public String findSyncTime(Long corporateId) {
        return redisUtils.get(String.format(RedisKeyConstant.OceanWalletSyncTime, corporateId));
    }

    @Override
    public Boolean bindCust(WalletAcctInfoBindCustReqVo walletAcctInfoBindCustReqVo) {
        WalletAcctInfo walletAcctInfo = this.getById(walletAcctInfoBindCustReqVo.getWalletId());
        if (walletAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "钱包不存在");
        }
        if (walletAcctInfo.getCustId() != null && !walletAcctInfo.getCustId().equals(walletAcctInfoBindCustReqVo.getCustId())) {
            // 获取待审批或者审批通过生效时间大于当前时间的记录
            List<WalletRebateInsertApproval> byPendingApprovalOrPendingEffectiveness = walletRebateInsertApprovalMapper.findByPendingApproval( walletAcctInfo.getId());
            if (!CollectionUtils.isEmpty(byPendingApprovalOrPendingEffectiveness)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "换绑或解绑失败，存在待审批新增返点审批记录");
            }
            List<WalletRebateUpdateApproval> byPendingApprovalOrPendingEffectiveness1 = walletRebateUpdateApprovalMapper.findByPendingApproval( walletAcctInfo.getId());
            if (!CollectionUtils.isEmpty(byPendingApprovalOrPendingEffectiveness1)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "换绑或解绑失败，存在待审批更新返点审批记录");
            }
            List<WalletRebateInfo> byInEffect = walletRebateInfoMapper.findByInEffect(walletAcctInfo.getId());
            if (StringUtils.isEmpty(walletAcctInfoBindCustReqVo.getCustId())) {
                // 解绑客户
                if (!CollectionUtils.isEmpty(byInEffect)) {
                    //修改为已失效
                    byInEffect.forEach(item -> {
                        item.setEffectiveStatusCode("EXPIRED_EFFECTIVE");
                        item.setEndTime(new Date());
                        walletRebateInfoMapper.updateById(item);
                    });
                }
            } else {
                if (!CollectionUtils.isEmpty(byInEffect)) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "换绑或解绑失败，存在生效中或待生效的返点记录");
                }
            }
        }
        LambdaUpdateWrapper<WalletAcctInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(WalletAcctInfo::getId, walletAcctInfoBindCustReqVo.getWalletId()).eq(WalletAcctInfo::getDeleted, 1)
                .set(WalletAcctInfo::getCustId, walletAcctInfoBindCustReqVo.getCustId());
        return this.update(updateWrapper);
    }

    @Override
    public Page<WalletAcctInfoRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String
            walletName, String custId, String acctTypeId, Long agentId) {
        Page<WalletAcctInfoRespVo> page = walletAcctInfoMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, walletName, custId, agentId);
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            page.getRecords().forEach(walletAcctInfoRespVo -> {
                if (StringUtils.isEmpty(walletAcctInfoRespVo.getBusinessLinesStr())){
                    return;
                }
                JSONArray businessLinesJA = new JSONArray(walletAcctInfoRespVo.getBusinessLinesStr());
                List<String> businessLines = new ArrayList<>();
                for (int i = 0; i < businessLinesJA.length(); i++){
                    if (businessLinesJA.getString(i).equals("AD")){
                        businessLines.add("巨量广告");
                    } else if (businessLinesJA.getString(i).equals("ECP")){
                        businessLines.add("巨量千川");
                    } else if (businessLinesJA.getString(i).equals("LOCAL_ADS")){
                        businessLines.add("巨量本地推");
                    }
                }
                walletAcctInfoRespVo.setBusinessLines(businessLines);
            });
        }
        return page;
    }

    @Override
    public List<WalletAcctInfoRespVo> findListByCustId(String custId) {
        List<WalletAcctInfoRespVo> listByCustId = walletAcctInfoMapper.findListByCustId(custId);
        if (CollectionUtil.isNotEmpty(listByCustId)){
            listByCustId.forEach(walletAcctInfoRespVo -> {
                if (StringUtils.isEmpty(walletAcctInfoRespVo.getBusinessLinesStr())){
                    return;
                }
                JSONArray businessLinesJA = new JSONArray(walletAcctInfoRespVo.getBusinessLinesStr());
                List<String> businessLines = new ArrayList<>();
                for (int i = 0; i < businessLinesJA.length(); i++){
                    if (businessLinesJA.getString(i).equals("AD")){
                        businessLines.add("巨量广告");
                    } else if (businessLinesJA.getString(i).equals("ECP")){
                        businessLines.add("巨量千川");
                    } else if (businessLinesJA.getString(i).equals("LOCAL_ADS")){
                        businessLines.add("巨量本地推");
                    }
                }
                walletAcctInfoRespVo.setBusinessLines(businessLines);
            });
        }
        return listByCustId;    }


    @Override
    public Map<String, GetWalletInfoRespVo> queryByWalletIds(List<Long> walletIds) {
        Map<String, GetWalletInfoRespVo> resultMap = new HashMap<>();
        if (CollectionUtil.isEmpty(walletIds)) {
            return resultMap;
        }
        List<GetWalletInfoRespVo> walletInfoList = walletAcctInfoMapper.queryByWalletIds(walletIds);
        for (GetWalletInfoRespVo item : walletInfoList) {
            List<String> businessLines = new ArrayList<>();
            if (org.apache.commons.lang3.StringUtils.isNotBlank(item.getBusinessLinesStr())) {
                JSONArray values = new JSONArray(item.getBusinessLinesStr());
                for (int i = 0; i < values.length(); i++) {
                    businessLines.add(values.getString(i));
                }
            }
            item.setBusinessLines(businessLines);
            resultMap.put(String.valueOf(item.getWalletId()), item);
        }
        return resultMap;
    }
}
