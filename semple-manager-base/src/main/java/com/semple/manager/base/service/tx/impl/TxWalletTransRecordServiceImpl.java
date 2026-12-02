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
package com.semple.manager.base.service.tx.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.tx.TxWalletInfo;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.bean.tx.TxWalletTransRecord;
import com.semple.manager.base.bean.tx.TxWalletTransRecordDetail;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.enums.OceanTransferStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.mapper.tx.TxWalletInfoMapper;
import com.semple.manager.base.mapper.tx.TxWalletRebateInfoMapper;
import com.semple.manager.base.mapper.tx.TxWalletTransRecordDetailMapper;
import com.semple.manager.base.mapper.tx.TxWalletTransRecordMapper;
import com.semple.manager.base.service.ocean.AgentConfigInfoService;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.service.ocean.CustomerReserveAcctService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.service.tx.TxWalletTransRecordService;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.req.tx.QueryTxWalletTransReqVo;
import com.semple.manager.base.vo.req.tx.TxWalletSupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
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
public class TxWalletTransRecordServiceImpl extends ServiceImpl<TxWalletTransRecordMapper, TxWalletTransRecord> implements TxWalletTransRecordService {

    private final ReserveAcctCalculateService reserveAcctCalculateService;

    private final TxWalletTransRecordDetailMapper txWalletTransRecordDetailMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;
    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;
    private final CustomerReserveAcctService customerReserveAcctService;
    private final CustomerInfoMapper customerInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;
    private final AgentInfoMapper agentInfoMapper;
    private final AgentConfigInfoService agentConfigInfoService;
    private final TxWalletInfoMapper txWalletInfoMapper;
    private final TxWalletRebateInfoMapper txWalletRebateInfoMapper;
    private final RebateTypeMapper rebateTypeMapper;


    private final AgentInfoService agentInfoService;

    private final CustomerBillMapper customerBillMapper;

    @Override
    public void batchAdd(List<AddWalletTransRecordReqVo> reqVo) {
        List<TxWalletTransRecord> list = new ArrayList<>();
        reqVo.forEach(item -> {
            TxWalletTransRecord walletTransRecord = new TxWalletTransRecord();
            BeanUtils.copyProperties(item, walletTransRecord);
            list.add(walletTransRecord);
        });
        this.baseMapper.insert(list);
    }


    @Override
    public void updateFailStatus(UpdateWalletTransRecordFailStatusReqVo reqVo) {
        try {
            TxWalletTransRecord transRecord = new TxWalletTransRecord();
            transRecord.setTranStatus(reqVo.getTranStatus());
            transRecord.setReason(reqVo.getReason());
            transRecord.setTranTime(new Date());
            QueryWrapper<TxWalletTransRecord> queryWrapperDetail = new QueryWrapper<>();
            queryWrapperDetail.in("id", Arrays.asList(reqVo.getIds()));
            this.baseMapper.update(transRecord, queryWrapperDetail);
            if (reqVo.getTransType() == TransferTypeEnum.RECHARGE.getType()) {
                //更新冻结金额 = 冻结金额 - 充值金额
                reserveAcctCalculateService.toFrozen(reqVo.getCustomerReserveId(), reqVo.getRebateAmount().negate(), null, null, false);
            }
        } catch (Exception e) {
            log.error("交易失败，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public int updateStatus(String[] ids, int tranStatus, String reason) {
        TxWalletTransRecord transRecord = new TxWalletTransRecord();
        transRecord.setTranStatus(tranStatus);
        transRecord.setReason(reason);
        transRecord.setTranTime(new Date());
        QueryWrapper<TxWalletTransRecord> queryWrapperDetail = new QueryWrapper<>();
        queryWrapperDetail.in("id", Arrays.asList(ids));
        return this.baseMapper.update(transRecord, queryWrapperDetail);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateTransSuccessRespVo updateSuccessStatus(UpdateWalletTransStatusReqVo updateReqVo) {
        UpdateTransSuccessRespVo updateTransSuccessRespVo = new UpdateTransSuccessRespVo();
        CustomerReserveAcct customerReserveAcct = null;
        try {
            for (UpdateWalletTransStatusSuccessReqVo reqVo : updateReqVo.getList()) {
                TxWalletTransRecord transRecord = new TxWalletTransRecord();
                transRecord.setId(reqVo.getId());
                transRecord.setTranStatus(reqVo.getTranStatus());
                transRecord.setTranTime(DateUtils.strToDateTime(reqVo.getTranTime(), DateUtils.DATETIME_FORMAT));
                transRecord.setRebateAmount(reqVo.getReabteAmount());
                transRecord.setTruthAmount(reqVo.getTruthAmount());
                transRecord.setTranVoucher(JsonUtils.toJson(reqVo.getTranVouchers()));
                transRecord.setTransNo(reqVo.getTransNo());
                transRecord.setBizRequestNo(reqVo.getBizRequestNo());
                transRecord.setReason(reqVo.getReason());
                this.baseMapper.updateById(transRecord);
                if (reqVo.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || reqVo.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    List<TxWalletTransRecordDetail> detailList = new ArrayList<TxWalletTransRecordDetail>();
                    for (AddWalletTransRecordDetailReqVo addTransDetail : reqVo.getDetailList()) {
                        TxWalletTransRecordDetail transRecordDetail = new TxWalletTransRecordDetail();
                        BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                        transRecordDetail.setTranTime(DateUtils.strToDateTime(addTransDetail.getTranTime(), DateUtils.DATETIME_FORMAT));
                        detailList.add(transRecordDetail);
                    }
                    txWalletTransRecordDetailMapper.insert(detailList);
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
            List<GetWalletRechargeRespVo>  rechargeList = this.baseMapper.queryByWalletId(walletId);
            resultMap.put(String.valueOf(walletId),rechargeList);
        }
        return resultMap;
    }


    @Override
    public EnterOrderTransferRecordRespVo queryTransferInfo(QueryTxWalletTransReqVo reqVo, boolean isImport) {
        TransferTypeEnum typeEnum = TransferTypeEnum.getByType(reqVo.getTransferType());
        if (typeEnum != TransferTypeEnum.RECHARGE && typeEnum != TransferTypeEnum.REFUND) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易类型只支持充值、退款");
        }
        //判断正数
        if (!isImport && new BigDecimal(reqVo.getAmount()).compareTo(BigDecimal.ZERO) < 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "金额只能为正数");
        }
        //判断时间
        if (!isValidDate(reqVo.getTranTime())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作时间格式异常");
        }
        return this.buildEnterOrderByRecord(reqVo);
    }


    /**
     * 验证 dateStr 是否符合 yyyy-MM-dd HH:mm:ss 格式
     * @return true 如果符合格式，否则 false
     */
    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return false;
        }
        try {
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }


    /**
     * 根据转账单单条记录查询对应的交易信息
     * @param reqVo
     * @return
     */
    public EnterOrderTransferRecordRespVo buildEnterOrderByRecord(QueryTxWalletTransReqVo reqVo) {
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<TxWalletTransRecord>().eq(TxWalletTransRecord::getTransNo, reqVo.getTransNo()));
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易编号已存在");
        }
        //钱包
        TxWalletInfo txWalletInfo = txWalletInfoMapper.selectOne(new LambdaQueryWrapper<TxWalletInfo>()
                .eq(TxWalletInfo::getWalletId, reqVo.getWalletId()));
        if (txWalletInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "钱包信息未找到");
        }
        //腾讯平台 一级代理商
        AgentInfo agentInfo = agentInfoMapper.selectById(txWalletInfo.getAgentId());
        if (agentInfo == null || !ObjectUtil.equal(agentInfo.getPlatformId(), GlobalConstant.PLATFORM_TENCENT_ID) || agentInfo.getAgentType() != 1) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商须为腾讯一级代理商");
        }
        //资金账户
        CustomerReserveAcct customerReserveAcct = null;
        String customerReserveId = null;
        if (reqVo.getTransferType() == 1) {
            customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getCustomerReserveId());
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户信息未找到");
            }
            customerReserveId = customerReserveAcct.getId();
        }

        //所属客户
        CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getCustId());
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户信息未找到");
        }
        //校验信息匹配
        if (!Objects.equals(customerInfo.getId(), txWalletInfo.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "钱包不属于当前客户");
        }
        if (customerReserveAcct != null && !Objects.equals(customerInfo.getId(), customerReserveAcct.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不属于当前客户");
        }

        //大钱包信息
        List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(agentInfo.getId(), "AGENT_ACCT_INFO");
        if (CollectionUtil.isEmpty(agentConfigInfo)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "大钱包配置为空");
        }
        JSONObject jsonObject = new JSONObject(agentConfigInfo.get(0).getConfig());

        //负责人
        SysUser sysUser = customerInfo != null ? sysUserMapper.selectById(customerInfo.getResponsId()) : null;

        //转账类型 1:充值（代理商账户转账到客户广告账户） 2：退款（客户广告账户转账到代理商账户） 3：转账（客户广告账户A转账到客户广告账户B）
        TransferTypeEnum typeEnum = TransferTypeEnum.getByType(reqVo.getTransferType());

        //转账记录
        EnterOrderTransferRecordRespVo transferRecord = new EnterOrderTransferRecordRespVo();
        transferRecord.setId(IdUtil.getSnowflake().nextId());
        transferRecord.setTransNo(reqVo.getTransNo());
        transferRecord.setTransactionTime(reqVo.getTranTime());
        transferRecord.setType(typeEnum.getName());

        //大钱包信息
        Long mainWalletId = Long.valueOf(jsonObject.getString("acctId"));
        String mainWalletName = jsonObject.getString("acctName");

        //充值 大钱包——>小钱包
        //退款 小钱包——>大钱包
        transferRecord.setPayAccountName(typeEnum == TransferTypeEnum.RECHARGE ? mainWalletName : txWalletInfo.getWalletName());
        transferRecord.setPayAccountId(typeEnum == TransferTypeEnum.RECHARGE ? String.valueOf(mainWalletId) : String.valueOf(txWalletInfo.getWalletId()));
        //退款找小钱包
        transferRecord.setReceiveAccountName(typeEnum == TransferTypeEnum.REFUND ? mainWalletName : txWalletInfo.getWalletName());
        transferRecord.setReceiveAccountId(typeEnum == TransferTypeEnum.REFUND ? String.valueOf(mainWalletId) : String.valueOf(txWalletInfo.getWalletId()));

        transferRecord.setAmount(new BigDecimal(reqVo.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        transferRecord.setCustName(customerInfo.getCustName());
        transferRecord.setCustId(customerInfo.getId());
        transferRecord.setResponName(sysUser != null ? sysUser.getUserName() : null);
        if (sysUser != null && StringUtils.isNotBlank(sysUser.getDeptId())) {
            SysDept sysDept = sysDeptMapper.selectById(sysUser.getDeptId());
            transferRecord.setResponDept(sysDept != null ? sysDept.getDeptName() : null);
        }
        transferRecord.setTransferStatus(OceanTransferStatusEnum.TRANSFER_SUCCESS.getName());
        transferRecord.setAgentId(agentInfo.getId());
        transferRecord.setPayVoucher(reqVo.getPayVoucher());
        transferRecord.setUserId(reqVo.getUserId());
        //查询明细项
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = this.buildDetails(typeEnum, String.valueOf(txWalletInfo.getWalletId()), transferRecord, customerReserveId);
        transferRecord.setChildren(transactionDetailList);
        return transferRecord;
    }


    /**
     * 构建交易明细
     * @param typeEnum 交易类型 {@link TransferTypeEnum}
     * @param walletId 广告账户id（充值时-只有唯一的广告账户id，转账时-传接收方广告账户id，总得来说 充值和转账都是接收方转账id 退款用不到）
     * @param transferRecord 转账记录
     * @param fundAccountId 资金账户id
     * @return
     */
    public List<EnterOrderTransactionDetailsRespVo> buildDetails(TransferTypeEnum typeEnum, String walletId, EnterOrderTransferRecordRespVo transferRecord, String fundAccountId) {
        List<EnterOrderTransactionDetailsRespVo> list = new ArrayList<>();
        List<TransactionDetailsPointReqVo> pointInfoList = null;
        EnterOrderTransactionDetailsRespVo detailsRespVo = null;
        //交易金额
        BigDecimal tradeAmount = new BigDecimal(transferRecord.getAmount());
        //===============充值场景===============
        if (typeEnum == TransferTypeEnum.RECHARGE) {
            detailsRespVo = new EnterOrderTransactionDetailsRespVo();
            detailsRespVo.setId(IdUtil.getSnowflake().nextId());
            detailsRespVo.setType(typeEnum.getName());
            detailsRespVo.setAccountId(transferRecord.getReceiveAccountId());
            detailsRespVo.setAccountName(transferRecord.getReceiveAccountName());
            detailsRespVo.setTransactionAmount(transferRecord.getAmount());

            //查询广告账户信息
            TxWalletRebateInfo txWalletRebateInfo = this.queryWalletRebateInfo(Long.valueOf(walletId));

            //查询客户的资金账户（对公、对私）
            CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
            }

            detailsRespVo.setCustomerReserveId(customerReserveAcct.getId());
            detailsRespVo.setCustomerReserveName(customerReserveAcct.getName());

            RebateType rebateType = rebateTypeMapper.selectById(txWalletRebateInfo.getRebateTypeId());
            AgentInfo agentInfo = agentInfoMapper.selectById(transferRecord.getAgentId());

            //返点 金额相关信息
            pointInfoList = new ArrayList<>();
            //返点
            BigDecimal rebatePoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? txWalletRebateInfo.getPublicPolicy() : txWalletRebateInfo.getPrivatePolicy();
            pointInfoList.add(this.buildPointInfo(rebatePoint.toPlainString(), rebateType.getRebateTypeName(), customerReserveAcct.getName(), customerReserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            detailsRespVo.setAgentName(agentInfo.getAgentName());

            detailsRespVo.setRelationTransNo(null);
            list.add(detailsRespVo);
            return list;
        }

        //===============退款场景===============
        //查询广告账户对应的支付记录+已退款金额
        List<GetWalletRechargeRespVo> respVoList = baseMapper.queryByWalletId(Long.valueOf(walletId));
        //过滤已全退，只查询在交易时间之前
        respVoList = respVoList.stream().filter(x -> x.getAmount().compareTo(x.getRefundAmount()) > 0 && x.getTranTime().before(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT))).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(respVoList) && typeEnum.getType() == TransferTypeEnum.REFUND.getType()) {
            //没查到交易记录时 退款场景直接返回null，转账时需要返回一条充值信息
            return Collections.EMPTY_LIST;
        }

        //查到交易记录就处理
        if (CollectionUtil.isNotEmpty(respVoList)) {
            //按交易时倒序
            Collections.sort(respVoList, Comparator.comparing(GetWalletRechargeRespVo::getTranTime).reversed());

            //过滤逻辑 这里获取最新一条可退单记录，只取和最新记录相同资金账户id的记录，就是保证统一，最新一条是对公就都是对公，最新一条是对私就都是对私
            String customerReserveId = respVoList.get(0).getCustomerReserveId();
            respVoList = respVoList.stream().filter(x -> ObjectUtil.equals(x.getCustomerReserveId(), customerReserveId)).collect(Collectors.toList());

            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(respVoList.get(0).getCustomerReserveId());

            //遍历充值记录，计算充值记录可退款金额正好满足退款金额的数据索引
            int index = -1;
            BigDecimal amount = BigDecimal.ZERO;
            GetWalletRechargeRespVo advRechargeRespVo = null;
            for (int i = 0; i < respVoList.size(); i++) {
                advRechargeRespVo = respVoList.get(i);
                //每笔充值记录的剩余可退金额
                amount = amount.add(advRechargeRespVo.getAmount().subtract(advRechargeRespVo.getRefundAmount()));
                if (amount.compareTo(tradeAmount) >= 0) {
                    //这里做处理 金额会正好到达预期金额
                    advRechargeRespVo.setAmount(advRechargeRespVo.getAmount().subtract(amount.subtract(tradeAmount)));
                    index = i;
                    break;
                }
            }
            respVoList = index != -1 ? respVoList.subList(0, index + 1) : respVoList;

            for (GetWalletRechargeRespVo respVo : respVoList) {
                detailsRespVo = new EnterOrderTransactionDetailsRespVo();
                detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
                detailsRespVo.setAccountId(transferRecord.getPayAccountId());
                detailsRespVo.setAccountName(transferRecord.getPayAccountName());
                //交易金额
                detailsRespVo.setTransactionAmount(respVo.getAmount().subtract(respVo.getRefundAmount()).toPlainString());

                pointInfoList = new ArrayList<>();
                pointInfoList.add(this.buildPointInfo(respVo.getRebatePolicy().toPlainString(), respVo.getRebateTypeName(), respVo.getCustomerReserveName(), respVo.getCustomerReserveId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
                //返点信息
                detailsRespVo.setPointInfoList(pointInfoList);

                detailsRespVo.setCustomerReserveId(customerReserveAcct.getId());
                detailsRespVo.setCustomerReserveName(customerReserveAcct.getName());

                detailsRespVo.setAgentName(respVo.getAgentName());
                //这里关联记录id
                detailsRespVo.setRelationTransNo(respVo.getTranRecordId().toString());
                detailsRespVo.setTranOutId(respVo.getId());
                list.add(detailsRespVo);
            }
        }


        list.forEach(x -> {
            x.setId(IdUtil.getSnowflake().nextId());
            x.setTransactionAmount(new BigDecimal(x.getTransactionAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        });
        return list;
    }

    @Override
    public List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionDetailsReqVo transactionDetailsReqVo) {

        CustomerReserveAcct reserveAcct = customerReserveAcctMapper.selectById(transactionDetailsReqVo.getFundAccountId());
        if (reserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
        }

        //钱包
        TxWalletInfo txWalletInfo = txWalletInfoMapper.selectOne(new LambdaQueryWrapper<TxWalletInfo>()
                .eq(TxWalletInfo::getWalletId, transactionDetailsReqVo.getAdvertiserId()));
        if (txWalletInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "钱包信息未找到");
        }

        List<TransactionDetailsPointReqVo> pointInfoList = null;

        List<EnterOrderTransactionDetailsRespVo> detailsList = new ArrayList<>();
        EnterOrderTransactionDetailsRespVo detailsRespVo = null;
        for (TransactionDetailsPointReqVo point : transactionDetailsReqVo.getPointReqVoList()) {
            detailsRespVo = new EnterOrderTransactionDetailsRespVo();
            //交易类型
            detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
            //广告账户
            detailsRespVo.setAccountId(String.valueOf(txWalletInfo.getWalletId()));
            detailsRespVo.setAccountName(txWalletInfo.getWalletName());
            //交易金额
            detailsRespVo.setTransactionAmount(new BigDecimal(point.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());

            pointInfoList = new ArrayList<>();
            pointInfoList.add(this.buildPointInfo(point.getRebatePoint(), point.getRebateTypeName(), reserveAcct.getName(), reserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));

            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            detailsRespVo.setAgentName(txWalletInfo.getTxAgentName());
            detailsRespVo.setCustomerReserveId(reserveAcct.getId());
            detailsRespVo.setCustomerReserveName(reserveAcct.getName());

            detailsList.add(detailsRespVo);
        }

        detailsList.forEach(x -> x.setId(IdUtil.getSnowflake().nextId()));

        return detailsList;
    }


    /**
     * 根据广告账户id，查询广告账户详情
     * @param advertiserId 广告账户id
     */
    /**
     * 根据钱包id，查询钱包返点详情
     * @param walletId 钱包账户id {@link WalletAcctInfo#getWalletId()}
     */
    private TxWalletRebateInfo queryWalletRebateInfo(Long walletId) {
        TxWalletInfo walletInfo = txWalletInfoMapper.selectOne(new LambdaQueryWrapper<TxWalletInfo>().eq(TxWalletInfo::getWalletId, walletId));
        if (walletInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "钱包不存在");
        }
        List<TxWalletRebateInfo> walletRebateInfos = txWalletRebateInfoMapper.selectList(new LambdaQueryWrapper<TxWalletRebateInfo>().eq(TxWalletRebateInfo::getWalletId, walletInfo.getWalletId())
                .eq(TxWalletRebateInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE));
        if (CollectionUtil.isEmpty(walletRebateInfos)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到钱包账户返点信息");
        }

        return walletRebateInfos.get(0);
    }


    /**
     * 构建返点明细
     * @param rebatePoint 返点政策
     * @param rebateTypeName 返点类型名称
     * @param fundAccount 资金账户名称
     * @param fundAccountId 资金账户ID
     * @param transactionAmount 交易金额
     * @return
     */
    private TransactionDetailsPointReqVo buildPointInfo(String rebatePoint, String rebateTypeName, String fundAccount, String fundAccountId, BigDecimal transactionAmount) {
        TransactionDetailsPointReqVo pointReqVo = new TransactionDetailsPointReqVo();
        //返点政策（保留2位小数）
        pointReqVo.setRebatePoint(new BigDecimal(rebatePoint).setScale(2, RoundingMode.HALF_UP).toPlainString());
        //返点类型名称
        pointReqVo.setRebateTypeName(rebateTypeName);
        //交易金额
        pointReqVo.setAmount(transactionAmount.toPlainString());
        //资金账户名称
        pointReqVo.setFundAccount(fundAccount);
        //资金账户ID
        pointReqVo.setFundAccountId(fundAccountId);
        //实付金额
        pointReqVo.setPaymentAmount(ReturnPointUtil.getPostReturnAmount(pointReqVo.getRebateTypeName(), new BigDecimal(pointReqVo.getRebatePoint()), transactionAmount).toPlainString());
        return pointReqVo;
    }


    @Override
    public Boolean saveTransRecord(QueryTxWalletTransReqVo param, boolean isImport) {

        Long count = baseMapper.selectCount(new LambdaQueryWrapper<TxWalletTransRecord>().eq(TxWalletTransRecord::getTransNo, param.getTransNo()));
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易编号已存在");
        }

        EnterOrderTransferRecordRespVo transferRecordRespVo = this.queryTransferInfo(param, isImport);

        paramFitter(param, param.getTransferType());

        TxWalletTransRecordService proxy = (TxWalletTransRecordService) AopContext.currentProxy();
        proxy.executeSaveRecord(transferRecordRespVo, param);
        return true;
    }

    /**
     * 参数适配
     * @param param
     * @param type 交易类型 {@link TransferTypeEnum}
     */
    public void paramFitter(QueryTxWalletTransReqVo param, Integer type) {
        param.setRebatePoint(null);
        if (CollectionUtil.isNotEmpty(param.getPointReqVoList())) {
            List<TransactionDetailsPointReqVo> pointReqVoList = param.getPointReqVoList();
            if (type == TransferTypeEnum.RECHARGE.getType()) {
                //填充返点
                param.setRebatePoint(pointReqVoList.get(0).getRebatePoint());
            } else {

                //前端校验 这里必须是退款的记录

                //广告账户ID去重数量
                List<Long> advertiserIds = pointReqVoList.stream().map(TransactionDetailsPointReqVo::getAdvertiserId).distinct().collect(Collectors.toList());
                //资金账户ID去重数量
                List<String> fundAccountIds = pointReqVoList.stream().map(TransactionDetailsPointReqVo::getFundAccountId).distinct().collect(Collectors.toList());
                if (advertiserIds.size() != 1 || fundAccountIds.size() != 1) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "数据异常，补入退款记录广告账户ID或资金账户ID不唯一");
                }

                param.setPointReqVoList(pointReqVoList);
            }
        }
    }


    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryTxWalletTransReqVo param) {

        Integer type = param.getTransferType();

        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        if (!ObjectUtil.equals(transferRecord.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_SUCCESS.getName())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "转账记录状态异常");
        }

        //交易金额
        BigDecimal amount = new BigDecimal(transferRecord.getAmount());
        //资金账户变更金额
        BigDecimal changeAmount = amount;
        //转账时 退款实付金额是否够充值实付金额
        boolean transferAmountEnough = true;

        if (type == TransferTypeEnum.RECHARGE.getType()) {
            //===============充值场景===============

            //交易明细
            EnterOrderTransactionDetailsRespVo detailsRespVo = transactionDetailList.get(0);

            if (StringUtils.isBlank(transferRecord.getCustName()) || CollectionUtil.isEmpty(detailsRespVo.getPointInfoList())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单信息不完整，请补充后再补录该订单");
            }
            //返点信息
            TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);
            //导入场景没有自定义返点
            if (StringUtils.isNotBlank(param.getRebatePoint())) {
                //前端传入的动态返点政策
                pointReqVo.setRebatePoint(param.getRebatePoint());
                //根据传入返点，重新计算实付金额
                pointReqVo.setPaymentAmount(ReturnPointUtil.getPostReturnAmount(pointReqVo.getRebateTypeName(), new BigDecimal(pointReqVo.getRebatePoint()), amount).toPlainString());
            }

            //充值 资金账户用户自己选的时候 这里把选定的值放进去，后面会用
            detailsRespVo.getPointInfoList().clear();
            detailsRespVo.getPointInfoList().add(pointReqVo);

        } else if (type == TransferTypeEnum.REFUND.getType()) {
            //===============退款场景===============

            //是否正常订单（可以查询到交易明细就是正常单）
            if (CollectionUtil.isEmpty(transactionDetailList) && CollectionUtil.isEmpty(param.getPointReqVoList())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未补充退款单");
            }
            if (CollectionUtil.isEmpty(transactionDetailList)) {
                transactionDetailList = new ArrayList<>();
            }

            //补录信息
            if (CollectionUtil.isNotEmpty(param.getPointReqVoList())) {
                XhsTransactionDetailsReqVo transactionDetailsReqVo = new XhsTransactionDetailsReqVo();
                transactionDetailsReqVo.setAdvertiserId(param.getWalletId());
                transactionDetailsReqVo.setFundAccountId(param.getPointReqVoList().get(0).getFundAccountId());
                transactionDetailsReqVo.setPointReqVoList(param.getPointReqVoList());
                transactionDetailList.addAll(this.findFillInfo(transactionDetailsReqVo));
            }
            //判断明细交易金额 == 交易金额
            BigDecimal transactionAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getTransactionAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (transactionAmount.compareTo(amount) != 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "明细中的交易金额相加需等于交易记录的交易金额");
            }

            //退款的实际到账金额取支付金额相加
            changeAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            changeAmount = changeAmount.abs();
        }

        //退款、转账时 校验退款记录的广告账户和资金账户是否唯一
        if (type != TransferTypeEnum.RECHARGE.getType() && !this.checkDataValidation(transactionDetailList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "退款记录广告账户和资金账户不唯一");
        }

        //这里将未查到交易明细，手动增加交易单时的数据也保存进去
        transferRecord.setChildren(transactionDetailList);

        //任意一条明细记录的资金账户id
        String fundAccountId = transactionDetailList.get(0).getPointInfoList().get(0).getFundAccountId();
        //开启改变资金账户余额
        String uuid = null;
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //1.变更资金账户余额，返回uuid(唯一值，和id类型)  此时资金账户的交易金额就是真实变更金额（转账只算差额）
            TransactionDetailsPointReqVo pointInfo = getPointInfo(type, transferRecord.getChildren());
            uuid = changeReserveAcct(fundAccountId, changeAmount, type, pointInfo, transferRecord.getCustId(), transferRecord.getTransNo(), transferAmountEnough);
        }

        //2.保存交易记录和交易记录详情 返回交易记录id 此时转账记录的金额就是转账单金额（转账只算差额）
        TxWalletTransRecordService proxy = (TxWalletTransRecordService) AopContext.currentProxy();
        String recordId = proxy.saveRecords(type, transferRecord, getRemainAmount(fundAccountId), param.getChangeFundAccount());

        //开启改变资金账户余额
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, recordId);
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            //4.更新资金变更记录id
            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, recordId);
            customerBillUpdateWrapper.set(CustomerBill::getTranNo, recordId);
            customerBillMapper.update(customerBillUpdateWrapper);
        }
    }


    /**
     * 校验数据有效性（同一笔单（子单），退款记录的广告账户和资金账户应该是唯一）
     * @param transactionDetailList
     * @return
     */
    public boolean checkDataValidation(List<EnterOrderTransactionDetailsRespVo> transactionDetailList) {
        long accountIdCount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(EnterOrderTransactionDetailsRespVo::getAccountId).distinct().count();
        Long fundAccountIdCount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> x.getPointInfoList().get(0).getFundAccountId()).distinct().count();
        return accountIdCount == 1 && fundAccountIdCount == 1;
    }


    /**
     * 返回资金账户的剩余金额
     * @param fundAccountId 资金账户id
     * @return
     */
    public BigDecimal getRemainAmount(String fundAccountId){
        //剩余金额 （账户余额-垫款已用-已冻结）
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
        return customerReserveAcct.getActualAvailableAmount();
    }


    /**
     * 资金账户余额变更
     * @param fundAccountId 资金账户id
     * @param amount 变更金额（正数）
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param pointInfo 返点相关信息
     */
    public String changeReserveAcct(String fundAccountId, BigDecimal amount, Integer type, TransactionDetailsPointReqVo pointInfo, String custId, String transNo, boolean transferAmountEnough) {
        //这里自己生成uuid作为transNo，后面根据这个uuid来更新真正的uuid
        String uuid = String.valueOf(IdUtil.getSnowflake().nextId());
        //交易类型
        String tranType = type == TransferTypeEnum.RECHARGE.getType() ? ReserveTranType.ADV_RECHARGE.getCode() : type == TransferTypeEnum.REFUND.getType() ? ReserveTranType.REFUND_RESERVE.getCode() : ReserveTranType.TRANS_RESERVE.getCode();
        //转账不够抵扣需要补差
        if (!transferAmountEnough) {
            tranType = ReserveTranType.TRANS_SUPPLY.getCode();
        }

        //充值需计算返点后金额，退款转账是在外面就已经计算好了
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            amount = ReturnPointUtil.getPostReturnAmount(pointInfo.getRebateTypeName(), new BigDecimal(pointInfo.getRebatePoint()), amount);
        }
        if (type == TransferTypeEnum.REFUND.getType() || (type == TransferTypeEnum.TRANS.getType() && transferAmountEnough)) {
            //退款或者转账时差额大于0
            //===============资金账户加钱===============
            customerReserveAcctService.updateIncrTotalAmount(fundAccountId, amount, uuid, tranType);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount);
            customerBill.setTranId(uuid);
            customerBill.setTranNo(transNo);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_WALLET_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_WALLET_ORDER_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);

        } else {
            //充值 或者转账时差额小于0
            //查询备款账户可用金额
            GetReserveAmoutRespVo reserveAmount = reserveAcctCalculateService.getActualEffectiveAmount(fundAccountId);
            if (reserveAmount.getAvailableAmout().compareTo(amount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法补录 资金账户余额不足");
            }
            //===============资金账户扣钱===============
            customerReserveAcctService.updateReduceTotalAmount(fundAccountId, amount, uuid, tranType, Boolean.TRUE);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount.negate());
            customerBill.setTranId(uuid);
            customerBill.setTranNo(null);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_WALLET_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_WALLET_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        return uuid;
    }


    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     */
    @Override
    public String saveRecords(int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, Integer changeFundAccount) {
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);

        //转账记录
        TxWalletTransRecord transRecord = new TxWalletTransRecord();
        transRecord.setCustId(transferRecord.getCustId());
        transRecord.setAgentId(transferRecord.getAgentId());
        //交易金额
        transRecord.setAmount(new BigDecimal(transferRecord.getAmount()));
        //返点后金额 转账场景取退款记录实付金额
        if (type == TransferTypeEnum.TRANS.getType()) {
            //退款实付金额
            BigDecimal refundAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            //充值实付金额
            BigDecimal payAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.RECHARGE.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            transRecord.setRebateAmount(refundAmount.subtract(payAmount));
        } else {
            transRecord.setRebateAmount(transactionDetailList.stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        //充值时 返点政策和返点类型才赋值，因为关联的多条充值单返点和类型可能不同
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            transRecord.setRebatePolicy(new BigDecimal(pointReqVo.getRebatePoint()));
            transRecord.setRebateTypeName(pointReqVo.getRebateTypeName());
            //充值时取负数
            transRecord.setRebateAmount(transRecord.getRebateAmount().negate());
        }
        transRecord.setCustomerReserveId(pointReqVo.getFundAccountId());

        transRecord.setTranInWalletId(Long.valueOf(transferRecord.getReceiveAccountId()));
        transRecord.setTranInWalletName(transferRecord.getReceiveAccountName());
        transRecord.setTranOutWalletId(Long.valueOf(transferRecord.getPayAccountId()));
        transRecord.setTranOutWalletName(transferRecord.getPayAccountName());
        transRecord.setTranType(type);
        transRecord.setTransNo(transferRecord.getTransNo());
        transRecord.setTranTime(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT));
        transRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        transRecord.setOrderType(2);
        transRecord.setTranVoucher(transferRecord.getPayVoucher());
        transRecord.setChangeReserve(changeFundAccount);
        transRecord.setCreateBy(transferRecord.getUserId());

        baseMapper.insert(transRecord);

        List<TxWalletTransRecordDetail> transRecordDetailList = new ArrayList<>();
        TxWalletTransRecordDetail transRecordDetail = null;
        for (EnterOrderTransactionDetailsRespVo respVo : transactionDetailList) {
            //返点、实付金额相关
            TransactionDetailsPointReqVo point = respVo.getPointInfoList().get(0);

            transRecordDetail = new TxWalletTransRecordDetail();
            transRecordDetail.setId(null);
            transRecordDetail.setCustId(transRecord.getCustId());
            transRecordDetail.setWalletId(Long.valueOf(respVo.getAccountId()));
            transRecordDetail.setWalletName(respVo.getAccountName());
            transRecordDetail.setCustomerReserveName(point.getFundAccount());
            transRecordDetail.setCustomerReserveId(point.getFundAccountId());
            transRecordDetail.setAgentName(respVo.getAgentName());
            transRecordDetail.setAgentId(transRecord.getAgentId());
            transRecordDetail.setTransNo(transRecord.getTransNo());
            //营销平台
            transRecordDetail.setAmount(new BigDecimal(respVo.getTransactionAmount()));
            transRecordDetail.setRebateAmount(new BigDecimal(point.getPaymentAmount()));
            transRecordDetail.setRebatePolicy(new BigDecimal(point.getRebatePoint()));
            transRecordDetail.setRebateTypeName(point.getRebateTypeName());
            //关联充值id
            transRecordDetail.setTranOutId(respVo.getTranOutId());
            transRecordDetail.setTranId(String.valueOf(transRecord.getId()));
            transRecordDetail.setTranType(ObjectUtil.equal(respVo.getType(), TransferTypeEnum.RECHARGE.getName()) ? TransferTypeEnum.RECHARGE.getType() : TransferTypeEnum.REFUND.getType());
            transRecordDetail.setTranTime(transRecord.getTranTime());
            transRecordDetail.setCreateBy(transferRecord.getUserId());
            transRecordDetailList.add(transRecordDetail);
        }
        txWalletTransRecordDetailMapper.insert(transRecordDetailList);
        return transRecord.getId().toString();
    }


    /**
     * 获取交易记录里的返点信息
     * @param type
     * @param transactionDetailList
     * @return
     */
    public TransactionDetailsPointReqVo getPointInfo(int type, List<EnterOrderTransactionDetailsRespVo> transactionDetailList) {
        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        return detailsRespVo.getPointInfoList().get(0);
    }


    @Override
    public Page<EnterXhsOrderTransferRecordRespVo> supplementPage(TxWalletSupplementOceanPageReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + ":00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + ":59" : null);
        param.setCorporateId(param.getCorporateId());
        Page<EnterXhsOrderTransferRecordRespVo> page = baseMapper.supplementPage(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }

        List<String> recordIds = page.getRecords().stream().map(x->String.valueOf(x.getId())).collect(Collectors.toList());
        Map<String, List<TxWalletTransRecordDetail>> tranDetailMap = txWalletTransRecordDetailMapper.selectList(new LambdaQueryWrapper<TxWalletTransRecordDetail>()
                .in(TxWalletTransRecordDetail::getTranId, recordIds)).stream().collect(Collectors.groupingBy(TxWalletTransRecordDetail::getTranId));

        //剩余金额
        List<String> ids = page.getRecords().stream().map(x -> String.valueOf(x.getId())).collect(Collectors.toList());
        Map<String, BigDecimal> map = customerReserveAcctTranDetailMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>().in(CustomerReserveAcctTranDetail::getTranNo, ids)).stream().collect(Collectors.toMap(CustomerReserveAcctTranDetail::getTranNo, s -> Optional.ofNullable(s.getTotalAmount()).orElse(BigDecimal.ZERO), (k1, k2) -> k2));

        page.getRecords().forEach(x -> {
            //交易金额
            x.setAmount(new BigDecimal(x.getAmount()).toPlainString());
            //实付金额
            BigDecimal paymentAmount = new BigDecimal(x.getPaymentAmount());
            if (x.getType() == TransferTypeEnum.RECHARGE.getType()) {
                paymentAmount = paymentAmount.negate();
            }
            x.setPaymentAmount(paymentAmount.toPlainString());
            //剩余金额
            if (x.getOrderType() == 1 && x.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus()) {
                x.setRemainAmount(map.getOrDefault(String.valueOf(x.getId()), BigDecimal.ZERO).toPlainString());
            } else {
                x.setRemainAmount("-");
            }

            if (ObjectUtil.equal(param.getPageSize(), AbstractExtendStrategy.EXPORT_MAX_PAGESIZE)) {
                return;
            }

            //详情
            x.setChildren(buildDetailsRespVo(tranDetailMap.getOrDefault(x.getId().toString(), Collections.EMPTY_LIST)));

            x.getChildren().forEach(xx -> {
                xx.setType(x.getType());
                xx.setAccountId(x.getType().equals(1) ? x.getTranInAdvId() : x.getTranOutAdvId());
                xx.setAccountName(x.getType().equals(1) ? x.getTranInAdvName() : x.getTranOutAdvName());
                xx.setCustName(x.getCustName());
                xx.setResponName(x.getResponName());
                xx.setResponseDept(x.getResponseDept());
            });
        });
        return page;
    }


    /**
     * 构建详情
     * @param recordDetailList
     * @return
     */
    public List<EnterXhsOrderTransactionDetailsRespVo> buildDetailsRespVo(List<TxWalletTransRecordDetail> recordDetailList) {
        List<EnterXhsOrderTransactionDetailsRespVo> children = new ArrayList<>();
        EnterXhsOrderTransactionDetailsRespVo detailsRespVo = null;

        List<String> transOutIds = recordDetailList.stream().map(TxWalletTransRecordDetail::getTranOutId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        //详情id - 交易单号
        Map<String, TxWalletTransRecordDetail> transDetailNoMap = CollectionUtil.isNotEmpty(transOutIds) ? txWalletTransRecordDetailMapper.selectBatchIds(transOutIds).stream().collect(Collectors.toMap(x->String.valueOf(x.getId()), Function.identity())) : Collections.EMPTY_MAP;

        for (TxWalletTransRecordDetail detail : recordDetailList) {
            detailsRespVo = new EnterXhsOrderTransactionDetailsRespVo();
            detailsRespVo.setId(detail.getId());
            detailsRespVo.setType(detail.getTranType());
            detailsRespVo.setTransactionAmount(detail.getAmount().toPlainString());
            detailsRespVo.setRebateTypeName(detail.getRebateTypeName());
            detailsRespVo.setRebatePoint(detail.getRebatePolicy().toPlainString());
            detailsRespVo.setPaymentAmount(detail.getRebateAmount().toPlainString());
            detailsRespVo.setFundAccountName(detail.getCustomerReserveName());
            detailsRespVo.setAgentName(detail.getAgentName());
            detailsRespVo.setRelationRechargeNo(StringUtils.isNotBlank(detail.getTranOutId()) ? transDetailNoMap.get(detail.getTranOutId()).getTransNo() : null);
            children.add(detailsRespVo);
        }
        return children;
    }

    @Override
    public Page<WalletTransRecordRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, Integer tranType, Integer tranStatus, Date tranStartTime, Date tranEndTime, String custId, String tranInWalletName, String tranOutWalletName, String transNo, Integer orderType) {
        List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, null);
        Page<WalletTransRecordRespVo> pageVo = this.baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, tranType, tranStatus, tranStartTime, tranEndTime, custId, tranInWalletName, tranOutWalletName, transNo, orderType,agentIds);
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


}
