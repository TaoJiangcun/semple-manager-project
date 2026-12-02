package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.tx.*;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.tx.*;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.service.tx.TxWalletInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.WalletAcctInfoBindCustReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;
import com.semple.manager.feign.out.TencentApiFeignService;
import com.semple.manager.out.vo.resp.TxGetAdvApiRespVo;
import com.semple.manager.out.vo.resp.TxGetWalletBindingAdvertiser;
import com.semple.manager.out.vo.resp.TxGetWalletInfo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年11月03日 14:49
 * @description
 */
@Slf4j
@Service
public class TxWalletInfoServiceImpl extends ServiceImpl<TxWalletInfoMapper, TxWalletInfo> implements TxWalletInfoService {
    @Autowired
    private AgentInfoService agentInfoService;
    @Autowired
    private TencentApiFeignService tencentApiFeignService;
    @Autowired
    private TxWalletAcctInfoMapper txWalletAcctInfoMapper;
    @Autowired
    private TxWalletRebateInfoMapper txWalletRebateInfoMapper;
    @Autowired
    private TxWalletRebateInsertApprovalMapper txWalletRebateInsertApprovalMapper;
    @Autowired
    private TxWalletRebateUpdateApprovalMapper txWalletRebateUpdateApprovalMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Override
    @Async
    public void syncTxWalletAcctInfo(Long corporateId) {
        // 同步信息上锁
        redisUtils.set(String.format(RedisKeyConstant.TxWalletSync, corporateId), "1", 60*20);
        LocalDateTime currentDate = LocalDateTime.now();
        redisUtils.set(String.format(RedisKeyConstant.TxWalletSyncTime, corporateId), DateUtils.localDateTimeToStr(currentDate));
        // 获取腾讯代理商列表
        List<Long> agentIdList = agentInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, GlobalConstant.PLATFORM_TENCENT_ID);
        if (CollectionUtils.isEmpty(agentIdList)){
            log.info("腾讯代理商列表为空,公司id{}", corporateId);
            redisUtils.delete(String.format(RedisKeyConstant.TxWalletSync, corporateId));
            return;
        }
        for (Long agentId : agentIdList) {
            // 获取腾讯token
            String accessToken = redisUtils.hget(String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentId),"access_token");
            Long cursor = null;
            while (true){
                // 获取代理商下全部广告账户
                Result<TxGetAdvApiRespVo> txGetAdvApiRespVo = tencentApiFeignService.getAdvertiser(accessToken, cursor);
                if (!txGetAdvApiRespVo.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("获取腾讯代理商下全部广告账户失败,公司id{},代理商id{}", corporateId, agentId);
                    break;
                }
                if (txGetAdvApiRespVo.getData() == null){
                    log.error("获取腾讯代理商下全部广告账户为空,公司id{},代理商id{}", corporateId, agentId);
                    break;
                }
                List<Long> accountIdList = txGetAdvApiRespVo.getData().getAccountIds();
                if (CollectionUtils.isEmpty(accountIdList)){
                    log.error("获取腾讯代理商下全部广告账户为空,公司id{},代理商id{}", corporateId, agentId);
                    break;
                }
                for (Long accountId : accountIdList) {
                    // 获取钱包信息
                    Result<TxGetWalletInfo> txGetWalletInfo = tencentApiFeignService.getWalletInfo(accessToken, accountId);
                    if (!txGetWalletInfo.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("获取钱包信息失败,公司id{},代理商id{},钱包id{}", corporateId, agentId, accountId);
                        continue;
                    }
                    if (txGetWalletInfo.getData() == null){
                        log.error("获取钱包信息为空,公司id{},代理商id{},钱包id{}", corporateId, agentId, accountId);
                        continue;
                    }
                    TxWalletInfo txWalletInfo = this.getOne(new LambdaQueryWrapper<TxWalletInfo>()
                            .eq(TxWalletInfo::getDeleted, 1)
                            .eq(TxWalletInfo::getWalletId, txGetWalletInfo.getData().getWalletId()));
                    if (txWalletInfo == null){
                        // 保存钱包信息
                        txWalletInfo = new TxWalletInfo();
                        txWalletInfo.setAgentId(agentId);
                        txWalletInfo.setWalletId(txGetWalletInfo.getData().getWalletId());
                        txWalletInfo.setWalletName(txGetWalletInfo.getData().getWalletName());
                        txWalletInfo.setTxAgentName(txGetWalletInfo.getData().getAgencyName());
                        txWalletInfo.setBindAdvertiserCnt(txGetWalletInfo.getData().getBindAdvertiserCnt());
                        this.save(txWalletInfo);
                    } else {
                        txWalletInfo.setAgentId(agentId);
                        txWalletInfo.setWalletId(txGetWalletInfo.getData().getWalletId());
                        txWalletInfo.setWalletName(txGetWalletInfo.getData().getWalletName());
                        txWalletInfo.setTxAgentName(txGetWalletInfo.getData().getAgencyName());
                        txWalletInfo.setBindAdvertiserCnt(txGetWalletInfo.getData().getBindAdvertiserCnt());
                        this.updateById(txWalletInfo);
                    }
                    if (txWalletInfo.getBindAdvertiserCnt()<1){
                        continue;
                    }
                    // 获取钱包绑定的广告账户
                    Result<List<TxGetWalletBindingAdvertiser>> txGetWalletBindingAdvertisers = tencentApiFeignService.getWalletBindingAdvertiser(accessToken, txGetWalletInfo.getData().getAgencyId(), txGetWalletInfo.getData().getWalletId());
                    if (!txGetWalletBindingAdvertisers.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("获取钱包绑定的广告账户失败,公司id{},代理商id{},钱包id{}", corporateId, agentId, accountId);
                        continue;
                    }
                    if (txGetWalletBindingAdvertisers.getData() == null){
                        log.error("获取钱包绑定的广告账户为空,公司id{},代理商id{},钱包id{}", corporateId, agentId, accountId);
                        continue;
                    }

                    for (TxGetWalletBindingAdvertiser txGetWalletBindingAdvertiser : txGetWalletBindingAdvertisers.getData()) {
                        // 判断账户是否存在，存在则更新
                        TxWalletAcctInfo txWalletAcctInfo = txWalletAcctInfoMapper.selectOne(new LambdaQueryWrapper<TxWalletAcctInfo>().eq(TxWalletAcctInfo::getAccountId, txGetWalletBindingAdvertiser.getUid()).eq(TxWalletAcctInfo::getDeleted, 1));
                        if (txWalletAcctInfo == null){
                            // 保存钱包和账户信息
                            txWalletAcctInfo = new TxWalletAcctInfo();
                            txWalletAcctInfo.setAssociatedWalletId(txWalletInfo.getId());
                            txWalletAcctInfo.setAccountId(txGetWalletBindingAdvertiser.getUid());
                            txWalletAcctInfo.setAccountName(txGetWalletBindingAdvertiser.getUname());
                            txWalletAcctInfo.setTxIndustryId(txGetWalletBindingAdvertiser.getIndustryId());
                            txWalletAcctInfo.setTxIndustryName(txGetWalletBindingAdvertiser.getIndustryName());
                            txWalletAcctInfoMapper.insert(txWalletAcctInfo);
                        } else  {
                            txWalletAcctInfo.setAssociatedWalletId(txWalletInfo.getId());
                            txWalletAcctInfo.setAccountId(txGetWalletBindingAdvertiser.getUid());
                            txWalletAcctInfo.setAccountName(txGetWalletBindingAdvertiser.getUname());
                            txWalletAcctInfo.setTxIndustryId(txGetWalletBindingAdvertiser.getIndustryId());
                            txWalletAcctInfo.setTxIndustryName(txGetWalletBindingAdvertiser.getIndustryName());
                            txWalletAcctInfoMapper.updateById(txWalletAcctInfo);
                        }
                    }
                }
                cursor = txGetAdvApiRespVo.getData().getCursor();
                if (cursor==null || cursor==0L){
                    break;
                }
            }
        }
        redisUtils.delete(String.format(RedisKeyConstant.TxWalletSync, corporateId));
    }

    @Override
    public String findSyncTime(Long corporateId) {
        return redisUtils.get(String.format(RedisKeyConstant.TxWalletSyncTime, corporateId));
    }

    @Override
    public List<QueryTxWalletInfoRespVo> findListByCustId(String custId, Long agentId) {
        return baseMapper.findListByCustId(custId, agentId);
    }

    @Override
    public boolean bindCust(WalletAcctInfoBindCustReqVo walletAcctInfoBindCustReqVo) {
        TxWalletInfo txWalletInfo = this.getById(walletAcctInfoBindCustReqVo.getWalletId());
        if (txWalletInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "钱包不存在");
        }
        if (txWalletInfo.getCustId() != null && !txWalletInfo.getCustId().equals(walletAcctInfoBindCustReqVo.getCustId())) {
            // 获取待审批或者审批通过生效时间大于当前时间的记录
            List<TxWalletRebateInsertApproval> byPendingApprovalOrPendingEffectiveness = txWalletRebateInsertApprovalMapper.findByPendingApproval( txWalletInfo.getId());
            if (!CollectionUtils.isEmpty(byPendingApprovalOrPendingEffectiveness)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "换绑或解绑失败，存在待审批新增返点审批记录");
            }
            List<TxWalletRebateUpdateApproval> byPendingApprovalOrPendingEffectiveness1 = txWalletRebateUpdateApprovalMapper.findByPendingApproval( txWalletInfo.getId());
            if (!CollectionUtils.isEmpty(byPendingApprovalOrPendingEffectiveness1)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "换绑或解绑失败，存在待审批更新返点审批记录");
            }
            List<TxWalletRebateInfo> byInEffect = txWalletRebateInfoMapper.findByInEffect(txWalletInfo.getId());
            if (StringUtils.isEmpty(walletAcctInfoBindCustReqVo.getCustId())) {
                // 解绑客户
                if (!CollectionUtils.isEmpty(byInEffect)) {
                    //修改为已失效
                    byInEffect.forEach(item -> {
                        item.setEffectiveStatusCode("EXPIRED_EFFECTIVE");
                        item.setEndTime(new Date());
                        txWalletRebateInfoMapper.updateById(item);
                    });
                }
            } else {
                if (!CollectionUtils.isEmpty(byInEffect)) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "换绑或解绑失败，存在生效中或待生效的返点记录");
                }
            }
        }
        LambdaUpdateWrapper<TxWalletInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TxWalletInfo::getId, walletAcctInfoBindCustReqVo.getWalletId()).eq(TxWalletInfo::getDeleted, 1)
                .set(TxWalletInfo::getCustId, walletAcctInfoBindCustReqVo.getCustId());
        return this.update(updateWrapper);
    }

    @Override
    public Page<QueryTxWalletInfoRespVo> findPage(Integer pageIndex, Integer pageSize, Long corporateId, String custId, String walletName) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, custId, walletName);
    }
}
