/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctTranDetailMapper;
import com.semple.manager.base.mapper.ocean.WalletTransRecordCapitalDetailMapper;
import com.semple.manager.base.mapper.ocean.WalletTransRecordDetailMapper;
import com.semple.manager.base.mapper.ocean.WalletTransRecordMapper;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.service.ocean.WalletTransRecordService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.base.vo.resp.WalletTransRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 钱包转账交易记录表 服务实现类
 *
 * @author ZZW
 * @since 2025-03-04
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WalletTransRecordServiceImpl extends ServiceImpl<WalletTransRecordMapper, WalletTransRecord> implements WalletTransRecordService {

    private final WalletTransRecordMapper walletTransRecordMapper;

    private final WalletTransRecordDetailMapper transRecordDetailMapper;

    private final WalletTransRecordCapitalDetailMapper walletTransRecordCapitalDetailMapper;

    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;

    private final AgentInfoService agentInfoService;

    private final ReserveAcctCalculateService reserveAcctCalculateService;


    private final CustomerBillMapper customerBillMapper;


    @Override
    public void batchAdd(List<AddWalletTransRecordReqVo> reqVo) {
        List<WalletTransRecord> list = new ArrayList<>();
        reqVo.forEach(item -> {
            WalletTransRecord walletTransRecord = new WalletTransRecord();
            BeanUtils.copyProperties(item, walletTransRecord);
            list.add(walletTransRecord);
        });
        walletTransRecordMapper.insert(list);
    }


    @Override
    public void updateFailStatus(UpdateWalletTransRecordFailStatusReqVo reqVo) {
        try {
            WalletTransRecord transRecord = new WalletTransRecord();
            transRecord.setTranStatus(reqVo.getTranStatus());
            transRecord.setReason(reqVo.getReason());
            transRecord.setTranTime(new Date());
            QueryWrapper<WalletTransRecord> queryWrapperDetail = new QueryWrapper<>();
            queryWrapperDetail.in("id", Arrays.asList(reqVo.getIds()));
            walletTransRecordMapper.update(transRecord, queryWrapperDetail);
            if (reqVo.getTransType() == TransferTypeEnum.RECHARGE.getType()) {
                //更新冻结金额 = 冻结金额 - 充值金额
                reserveAcctCalculateService.toFrozen(reqVo.getCustomerReserveId(), reqVo.getRebateAmount().negate(), null, null, false);
            }
            //如果不为空则添加 资金类型列表
            if (!CollectionUtils.isEmpty(reqVo.getCapitalList())) {
                List<WalletTransRecordCapitalDetail> capitalList = new ArrayList<>();
                for (AddWalletTransRecordCapitalReqVo capitalReqVo : reqVo.getCapitalList()) {
                    WalletTransRecordCapitalDetail capitalDetail = new WalletTransRecordCapitalDetail();
                    BeanUtils.copyProperties(capitalReqVo, capitalDetail);
                    capitalDetail.setTranTime(new Date());
                    capitalList.add(capitalDetail);
                }
                walletTransRecordCapitalDetailMapper.insert(capitalList);
            }
        } catch (Exception e) {
            log.error("交易失败，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public int updateStatus(String[] ids, int tranStatus, String reason) {
        WalletTransRecord transRecord = new WalletTransRecord();
        transRecord.setTranStatus(tranStatus);
        transRecord.setReason(reason);
        transRecord.setTranTime(new Date());
        QueryWrapper<WalletTransRecord> queryWrapperDetail = new QueryWrapper<>();
        queryWrapperDetail.in("id", Arrays.asList(ids));
        return walletTransRecordMapper.update(transRecord, queryWrapperDetail);
    }

    @Override
    public Page<WalletTransRecordRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, Integer tranType, Integer tranStatus, Date tranStartTime, Date tranEndTime, String custId, Long acctTypeId, String tranInWalletName, String tranOutWalletName, String transNo, Integer orderType) {
        List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, null);
        Page<WalletTransRecordRespVo> pageVo = walletTransRecordMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, tranType, tranStatus, tranStartTime, tranEndTime, custId, acctTypeId, tranInWalletName, tranOutWalletName, transNo, orderType,agentIds);
        this.fillWalletTransRecordRespVo(pageVo.getRecords());
        return pageVo;
    }

    @Override
    public Page<WalletTransRecordRespVo> exportList(WalletTransRecordExportReqVo reqVo) {
        List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(reqVo.getCorporateId(), null);
        Page<WalletTransRecordRespVo> pageVo = walletTransRecordMapper.findPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo.getCorporateId(), reqVo.getTranType(), reqVo.getTranStatus(), reqVo.getTranStartTime(), reqVo.getTranEndTime(), reqVo.getCustId(), reqVo.getAcctTypeId(), reqVo.getTranInWalletName(), reqVo.getTranOutWalletName(), reqVo.getTransNo(), reqVo.getOrderType(),agentIds);
        this.fillWalletTransRecordRespVo(pageVo.getRecords());
        return pageVo;
    }


    /**
     * 数据填充
     * @param list
     */
    public void fillWalletTransRecordRespVo(List<WalletTransRecordRespVo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }

        //填充剩余金额
        List<String> ids = list.stream().map(WalletTransRecordRespVo::getId).collect(Collectors.toList());
        Map<String, BigDecimal> map = customerReserveAcctTranDetailMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>()
                .in(CustomerReserveAcctTranDetail::getTranNo, ids)).stream().collect(Collectors.toMap(CustomerReserveAcctTranDetail::getTranNo, CustomerReserveAcctTranDetail::getTotalAmount));

        list.forEach(x -> x.setRemainAmount(map.get(x.getId())));
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateTransSuccessRespVo updateSuccessStatus(UpdateWalletTransStatusReqVo updateReqVo) {
        UpdateTransSuccessRespVo updateTransSuccessRespVo = new UpdateTransSuccessRespVo();
        CustomerReserveAcct customerReserveAcct = null;
        try {
            for (UpdateWalletTransStatusSuccessReqVo reqVo : updateReqVo.getList()) {
                WalletTransRecord transRecord = new WalletTransRecord();
                transRecord.setId(reqVo.getId());
                transRecord.setTranStatus(reqVo.getTranStatus());
                transRecord.setTranTime(DateUtils.strToDateTime(reqVo.getTranTime(), DateUtils.DATETIME_FORMAT));
                transRecord.setRebateAmount(reqVo.getReabteAmount());
                transRecord.setTruthAmount(reqVo.getTruthAmount());
                transRecord.setTranVoucher(reqVo.getTranVoucher());
                transRecord.setTransNo(reqVo.getTransNo());
                transRecord.setBizRequestNo(reqVo.getBizRequestNo());
                transRecord.setReason(reqVo.getReason());
                walletTransRecordMapper.updateById(transRecord);
                if (!CollectionUtils.isEmpty(reqVo.getCapitalList())) {
                    List<WalletTransRecordCapitalDetail> capitalList = new ArrayList<>();
                    for (AddWalletTransRecordCapitalReqVo capitalReqVo : reqVo.getCapitalList()) {
                        WalletTransRecordCapitalDetail capitalDetail = new WalletTransRecordCapitalDetail();
                        BeanUtils.copyProperties(capitalReqVo, capitalDetail);
                        capitalDetail.setTranTime(DateUtils.strToDateTime(capitalReqVo.getTranTime(), DateUtils.DATETIME_FORMAT));
                        capitalList.add(capitalDetail);
                    }
                    walletTransRecordCapitalDetailMapper.insert(capitalList);
                }
                if (reqVo.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || reqVo.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    List<WalletTransRecordDetail> detailList = new ArrayList<WalletTransRecordDetail>();
                    for (AddWalletTransRecordDetailReqVo addTransDetail : reqVo.getDetailList()) {
                        WalletTransRecordDetail transRecordDetail = new WalletTransRecordDetail();
                        BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                        transRecordDetail.setTranTime(DateUtils.strToDateTime(addTransDetail.getTranTime(), DateUtils.DATETIME_FORMAT));
                        detailList.add(transRecordDetail);
                    }
                    transRecordDetailMapper.insert(detailList);
                    if (reqVo.getTransType() == TransferTypeEnum.RECHARGE.getType()) {

                        //执行资金账户扣款逻辑
                        customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(reqVo.getCustomerReserveId(), reqVo.getTruthAmount().abs(), reqVo.getId(), ReserveTranType.WALLET_RECHARGE.getCode(), true);

                    } else if (reqVo.getTransType() == TransferTypeEnum.REFUND.getType()) {

                        //执行资金账户加款逻辑
                        customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(reqVo.getCustomerReserveId(), reqVo.getTruthAmount().abs(), reqVo.getId(), ReserveTranType.WALLET_REFUND.getCode());

                    }
                }
            }
            //批量插入客户账单信息
            if (!CollectionUtils.isEmpty(updateReqVo.getBillList())) {
                List<CustomerBill> custBillList = new ArrayList<>();
                for (CustBillReqVo bill : updateReqVo.getBillList()) {
                    CustomerBill custBill = new CustomerBill();
                    BeanUtils.copyProperties(bill, custBill);
                    custBillList.add(custBill);
                }
                customerBillMapper.insert(custBillList);
            }
            updateTransSuccessRespVo.setReserveName(customerReserveAcct.getName());
            updateTransSuccessRespVo.setReserveAmount(customerReserveAcct.getActualAvailableAmount());
            return updateTransSuccessRespVo;
        } catch (Exception e) {
            log.error("交易成功，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Map<String, List<GetWalletRechargeRespVo>> queryRechagreList(List<Long> walletIds) {
        Map<String, List<GetWalletRechargeRespVo>> resultMap = new HashMap<>();
        for (Long walletId : walletIds){
            List<GetWalletRechargeRespVo>  rechargeList = walletTransRecordMapper.queryByWalletId(walletId);
            if (!CollectionUtils.isEmpty(rechargeList)) {
                resultMap.put(String.valueOf(walletId), rechargeList);
            }
        }
        return resultMap;
    }
}
