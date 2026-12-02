package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.CustFollowUpOperationTypeEnum;
import com.semple.manager.base.enums.OceanTransferStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.OceanTransferFeginService;
import com.semple.manager.out.vo.req.QueryCanTransferReqVo;
import com.semple.manager.out.vo.resp.QueryCanTransferResultRespVo;
import com.semple.manager.out.vo.resp.RemitterCapitalDetailRespVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @ClassName TransRecordServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 9:38
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TransRecordServiceImpl extends ServiceImpl<TransRecordMapper, TransRecord> implements TransRecordService {

    private final TransRecordMapper transRecordMapper;

    private final TransRecordDetailMapper transRecordDetailMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;


    private final CustomerReserveAcctService customerReserveAcctService;

    private final BaseConfig baseConfig;

    private final RedisUtils redisUtils;

    @Autowired(required = false)
    private HttpServletRequest request;

    private final OneStopAuthInfoService oneStopAuthInfoService;

    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    private final AcctTypeInfoMapper acctTypeInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final AdvertiserAcctInfoService advertiserAcctInfoService;

    private final AcctTypeClassInfoMapper acctTypeClassInfoMapper;

    private final TransRecordCapitalDetailMapper transRecordCapitalDetailMapper;

    private final ReserveAcctCalculateService reserveAcctCalculateService;

    private final AgentInfoMapper agentInfoMapper;

    private final AgentInfoService agentInfoService;

    private final SysDeptMapper sysDeptMapper;

    private final CustomerBillMapper customerBillMapper;

    private final CustFollowUpRecordService custFollowUpRecordService;

    private final OceanTransferFeginService oceanTransferFeginService;

    private final AgentConfigInfoService agentConfigInfoService;

    private final RabbitTemplate rabbitTemplate;

    private final RebateInfoService rebateInfoService;

    @Override
    public void add(List<AddTransRecordReqVo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        List<TransRecord> transRecordList = new ArrayList<TransRecord>();
        for (AddTransRecordReqVo reqVo : list) {
            TransRecord transRecord = new TransRecord();
            BeanUtils.copyProperties(reqVo, transRecord);
            transRecordList.add(transRecord);
        }
        transRecordMapper.insert(transRecordList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateFailStatus(UpdateTransRecordFailStatusReqVo reqVo) {
        try {
            TransRecord transRecord = new TransRecord();
            transRecord.setTranStatus(reqVo.getTranStatus());
            transRecord.setReason(reqVo.getReason());
            transRecord.setTranTime(new Date());
            QueryWrapper<TransRecord> queryWrapperDetail = new QueryWrapper<>();
            queryWrapperDetail.in("id", Arrays.asList(reqVo.getIds()));
            transRecordMapper.update(transRecord, queryWrapperDetail);
            if ((reqVo.getTransType() == TransferTypeEnum.RECHARGE.getType() || reqVo.getTransType() == TransferTypeEnum.TRANS.getType()) && !StringUtils.isBlank(reqVo.getCustomerReserveId())) {
                //更新冻结金额 = 冻结金额 - 充值金额
                reserveAcctCalculateService.toFrozen(reqVo.getCustomerReserveId(), reqVo.getRebateAmount().negate(), null, null, false);
//                    customerReserveAcctMapper.updateReduceFrozenAmount(reqVo.getCustomerReserveId(), reqVo.getRebateAmount());
            }
            //如果不为空则添加 资金类型列表
            if (!CollectionUtils.isEmpty(reqVo.getCapitalList())) {
                List<TransRecordCapitalDetail> capitalList = new ArrayList<>();
                for (AddTransRecordCapitalReqVo capitalReqVo : reqVo.getCapitalList()) {
                    TransRecordCapitalDetail capitalDetail = new TransRecordCapitalDetail();
                    BeanUtils.copyProperties(capitalReqVo, capitalDetail);
                    capitalDetail.setTranTime(new Date());
                    capitalList.add(capitalDetail);
                }
                transRecordCapitalDetailMapper.insert(capitalList);
            }
            return 1;
        } catch (Exception e) {
            log.error("交易失败，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateTransSuccessRespVo updateSuccessStatus(UpdateTransStatusReqVo updateReqVo) {
        UpdateTransSuccessRespVo updateTransSuccessRespVo = null;
        CustomerReserveAcct customerReserveAcct = null;
        try {
            for (UpdateTransStatusSuccessReqVo reqVo : updateReqVo.getList()) {
                updateTransSuccessRespVo = new UpdateTransSuccessRespVo();
                TransRecord transRecord = new TransRecord();
                transRecord.setId(reqVo.getId());
                transRecord.setTranStatus(reqVo.getTranStatus());
                transRecord.setTranTime(DateUtils.strToDateTime(reqVo.getTranTime(), DateUtils.DATETIME_FORMAT));
                transRecord.setTranVoucher(reqVo.getTranVoucher());
                transRecord.setRebateAmount(reqVo.getReabteAmount());
                transRecord.setTruthAmount(reqVo.getTruthAmount());
                transRecord.setTransNo(reqVo.getTransNo());
                transRecordMapper.updateById(transRecord);
                if (!CollectionUtils.isEmpty(reqVo.getCapitalList())) {
                    List<TransRecordCapitalDetail> capitalList = new ArrayList<>();
                    for (AddTransRecordCapitalReqVo capitalReqVo : reqVo.getCapitalList()) {
                        TransRecordCapitalDetail capitalDetail = new TransRecordCapitalDetail();
                        BeanUtils.copyProperties(capitalReqVo, capitalDetail);
                        capitalDetail.setTranTime(DateUtils.strToDateTime(capitalReqVo.getTranTime(), DateUtils.DATETIME_FORMAT));
                        capitalList.add(capitalDetail);
                    }
                    transRecordCapitalDetailMapper.insert(capitalList);
                }
                if (reqVo.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || reqVo.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    List<TransRecordDetail> detailList = new ArrayList<TransRecordDetail>();
                    for (AddTransRecordDetailReqVo addTransDetail : reqVo.getDetailList()) {
                        TransRecordDetail transRecordDetail = new TransRecordDetail();
                        BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                        transRecordDetail.setTranTime(DateUtils.strToDateTime(addTransDetail.getTranTime(), DateUtils.DATETIME_FORMAT));
                        detailList.add(transRecordDetail);
                    }
                    transRecordDetailMapper.batchInsert(detailList);

                    if (reqVo.getTransType() == TransferTypeEnum.RECHARGE.getType()) {
                        //执行资金账户扣款逻辑
                        customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(reqVo.getCustomerReserveId(), reqVo.getReabteAmount().abs(), reqVo.getId(), ReserveTranType.ADV_RECHARGE.getCode(), true);

                    } else if (reqVo.getTransType() == TransferTypeEnum.REFUND.getType()) {
                        //执行资金账户加款逻辑
                        customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(reqVo.getCustomerReserveId(), reqVo.getReabteAmount().abs(), reqVo.getId(), ReserveTranType.REFUND_RESERVE.getCode());

                    } else if (reqVo.getTransType() == TransferTypeEnum.TRANS.getType()) {
                        //如果转款账户返点后的金额大于收款方返点后的金额，则多余的金额自动转到该客户的备款账户中，
                        if (reqVo.getPayRebateAmount().compareTo(reqVo.getCollectRebateAmount()) > 0) {
                            BigDecimal amount = reqVo.getPayRebateAmount().subtract(reqVo.getCollectRebateAmount());

                            //执行资金账户加款逻辑
                            customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(reqVo.getCustomerReserveId(), amount, reqVo.getId(), ReserveTranType.TRANS_RESERVE.getCode());

                        } else if (reqVo.getPayRebateAmount().compareTo(reqVo.getCollectRebateAmount()) == 0) {
                            customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getCustomerReserveId());

                            CustomerReserveAcctTranDetail customerReserveAcctTranDetail = reserveAcctCalculateService.buildTranDetail(customerReserveAcct, BigDecimal.ZERO, reqVo.getId(), ReserveTranType.TRANS_RESERVE.getCode(), "无");
                            customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
                        } else if (reqVo.getPayRebateAmount().compareTo(reqVo.getCollectRebateAmount()) < 0) {
                            //如果转款账户返点后的金额小于收款方返点后的金额，则资金账户需要扣减 收款方返点后的金额减去转账账户返点后的 金额 ，
                            BigDecimal amount = reqVo.getCollectRebateAmount().subtract(reqVo.getPayRebateAmount());

                            //执行资金账户扣款逻辑
                            customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(reqVo.getCustomerReserveId(), amount, reqVo.getId(), ReserveTranType.TRANS_SUPPLY.getCode(), true);
                        }
                    }
                }
            }

            //校验客户绑定商机是否首次充值，同步状态
            if (updateReqVo.getList().get(0).getTransType() == TransferTypeEnum.RECHARGE.getType()) {
                CustomerReserveAcct finalCustomerReserveAcct = customerReserveAcct;
                CompletableFuture.runAsync(() -> custFollowUpRecordService.syncFirstState(finalCustomerReserveAcct.getCustId(), CustFollowUpOperationTypeEnum.PAY.getType(), new Date()));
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
    public int updateStatus(String[] ids, int tranStatus, String reason) {
        TransRecord transRecord = new TransRecord();
        transRecord.setTranStatus(tranStatus);
        transRecord.setReason(reason);
        transRecord.setTranTime(new Date());
        QueryWrapper<TransRecord> queryWrapperDetail = new QueryWrapper<>();
        queryWrapperDetail.in("id", Arrays.asList(ids));
        return transRecordMapper.update(transRecord, queryWrapperDetail);
    }

    @Override
    public Map<String, List<GetAdvRechargeRespVo>> queryAdvRechagreList(List<Long> advertiserIds, Long agentId) {
        Map<String, List<GetAdvRechargeRespVo>> resultMap = new HashMap<>();
        for (Long advertiserId : advertiserIds) {
            List<GetAdvRechargeRespVo> list = transRecordMapper.queryByAdvId(advertiserId, agentId);
            if (!CollectionUtils.isEmpty(list)) {
                resultMap.put(advertiserId + "", list);
            }
        }
        return resultMap;
    }

    @Override
    public Page<QueryTransRecordRespVo> queryList(QueryTransRecordListReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getTranOutAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranOutAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranOutAdvId(Long.parseLong(reqVo.getTranOutAcct()));
            } else {
                reqVo.setTranOutName(reqVo.getTranOutAcct());
            }
        }
        if (!StringUtils.isEmpty(reqVo.getTranInAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranInAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranInAdvId(Long.parseLong(reqVo.getTranInAcct()));
            } else {
                reqVo.setTranInName(reqVo.getTranInAcct());
            }
        }

        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }
        List<Long> agentIdList = agentInfoService.queryAgentIdByCorporateIdAndPlatform(reqVo.getCorporateId(), null);
        reqVo.setAgents(agentIdList);
        Page<QueryTransRecordListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        Page<QueryTransRecordRespVo> respVoPage = transRecordMapper.queryList(page, reqVo);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }

        //客户信息
        List<String> custIds = respVoPage.getRecords().stream().map(QueryTransRecordRespVo::getCustId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        List<CustomerInfo> customerInfoList = CollectionUtil.isNotEmpty(custIds) ? customerInfoMapper.selectBatchIds(custIds) : Collections.EMPTY_LIST;
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectBatchIds(responsIds) : Collections.EMPTY_LIST;
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

        //负责人部门
        List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
        Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectBatchIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        //剩余金额
        List<String> ids = respVoPage.getRecords().stream().map(QueryTransRecordRespVo::getId).collect(Collectors.toList());
        Map<String, BigDecimal> map = customerReserveAcctTranDetailMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>().in(CustomerReserveAcctTranDetail::getTranNo, ids)).stream().collect(Collectors.toMap(CustomerReserveAcctTranDetail::getTranNo, s -> Optional.ofNullable(s.getTotalAmount()).orElse(BigDecimal.ZERO), (k1, k2) -> k2));

        //代理商类型
        List<Long> agentIds = respVoPage.getRecords().stream().map(QueryTransRecordRespVo::getAgentId).distinct().collect(Collectors.toList());
        Map<Long, Integer> agentTypeMap = agentInfoMapper.selectBatchIds(agentIds).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentType));

        respVoPage.getRecords().forEach(x -> {
            x.setRemainAmount(map.get(x.getId()));
            x.setAgentType(agentTypeMap.get(x.getAgentId()));
            x.setCustName(custMap.get(x.getCustId()));
            String responsId = custResponseMap.get(x.getCustId());
            x.setResponsName(userMap.get(responsId));
            String deptId = userDeptMap.get(responsId);
            x.setDeptName(deptMap.get(deptId));
        });

        return respVoPage;
    }


    @Override
    public List<QueryRechargeListRespVo> queryRechargeList(Long advertiserId, String custId, String customerReserveId) {
        List<QueryRechargeListRespVo> page = transRecordMapper.queryRechargeList(advertiserId, custId, customerReserveId);
        page.forEach(x -> {
            x.setCanRefundAmount(x.getAmount().subtract(x.getRefundAmount()));
        });
        return page;
    }


    @Override
    public BigDecimal getReabteAmount(List<GetReabteAmountReqVo> reqVoList) {
        if (CollectionUtil.isEmpty(reqVoList)) {
            return BigDecimal.ZERO;
        }
        return reqVoList.stream()
                .map(reqVo -> ReturnPointUtil.getPostReturnAmount(
                        reqVo.getRebateTypeName(),
                        reqVo.getRebatePolicy(),
                        reqVo.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal queryCanTransferAmount(Long advertiserId, Long corporateId) {
        List<Long> advertiserIds = new ArrayList<>();
        advertiserIds.add(advertiserId);
        Map<String, GetAdvertiserInfoRespVo> advertiserInfoMap = advertiserAcctInfoService.queryByAdvId(advertiserIds, corporateId, TransferTypeEnum.RECHARGE.getType());
        if (CollectionUtil.isEmpty(advertiserInfoMap)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id不存在！");
        }
        GetAdvertiserInfoRespVo getAdvertiserInfoRespVo = advertiserInfoMap.get(advertiserId.toString());
        String acctTypeClassName = getAdvertiserInfoRespVo.getAcctTypeClassName();
        String acctId = getAdvertiserInfoRespVo.getAcctId();
        String agentTypeOcean = null;
        if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        } else if (acctTypeClassName.equals("巨量千川")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
        } else {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        }
        List<OneStopAuthInfoRespVo> oneStopAuthInfos = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(getAdvertiserInfoRespVo.getAgentId(), agentTypeOcean);
        if (oneStopAuthInfos == null || oneStopAuthInfos.size() == 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "授权信息不存在！");
        }
        String authOwner = oneStopAuthInfos.get(0).getAccountOwnerId();
        QueryCanTransferReqVo reqVo = new QueryCanTransferReqVo();
        reqVo.setAcctTypeClassName(getAdvertiserInfoRespVo.getAcctTypeClassName());
        reqVo.setAuthOwner(authOwner);
        reqVo.setAgentId(getAdvertiserInfoRespVo.getAgentId());
        reqVo.setAccountId(Long.parseLong(acctId));
        reqVo.setTargetAccountIdList(advertiserIds);
        reqVo.setTransferDirection("TRANSFER_OUT");
        reqVo.setRetryCount(0);
        Result<List<QueryCanTransferResultRespVo>> result = oceanTransferFeginService.queryCanTransferBlance(reqVo);
        if (result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && result.getData() != null) {
            QueryCanTransferResultRespVo queryCanTransferResultRespVo = result.getData().get(0);
            RemitterCapitalDetailRespVo remitterCapitalDetail = queryCanTransferResultRespVo.getRemitterCapitalDetail();
            BigDecimal creditBidding = remitterCapitalDetail.getCreditBidding();
            BigDecimal creditGeneral = remitterCapitalDetail.getCreditGeneral();
            BigDecimal prepayBidding = remitterCapitalDetail.getPrepayBidding();
            BigDecimal prepayGeneral = remitterCapitalDetail.getPrepayGeneral();
            return creditGeneral.add(creditBidding).add(prepayGeneral).add(prepayBidding);
        } else {
            return BigDecimal.ZERO;
        }
    }


    @Override
    public boolean submitRefund(SubmitRefundReqVo reqVo) {
        if (CollectionUtils.isEmpty(reqVo.getRefundList())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "请选择退款记录！");
        }
        List<Long> ids = reqVo.getRefundList().stream()
                .map(RefundReqVo::getId)
                .filter(StringUtils::isNotBlank)
                .map(Long::parseLong)
                .collect(Collectors.toList());
        Map<String, BigDecimal> refundReqMap = CollectionUtils.isEmpty(reqVo.getRefundList()) ? Collections.EMPTY_MAP : reqVo.getRefundList().stream().collect(Collectors.toMap(RefundReqVo::getId, RefundReqVo::getRefundAmount));
        List<GetAdvRechargeRespVo> getRefundsList = transRecordMapper.getRefundAmount(ids);
        Map<String, BigDecimal> refundMap = CollectionUtils.isEmpty(getRefundsList) ? Collections.EMPTY_MAP : getRefundsList.stream().collect(Collectors.toMap(GetAdvRechargeRespVo::getId, GetAdvRechargeRespVo::getAmount));
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (RefundReqVo refundReqVo : reqVo.getRefundList()) {
            if (refundReqVo.getRefundAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "退款金额不能小于0！");
            }
            if (refundReqVo.getRefundAmount().compareTo(refundMap.get(refundReqVo.getId())) > 0) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "退款金额不能大于剩余可退金额！");
            }
            totalAmount = totalAmount.add(refundReqVo.getRefundAmount());
        }
        //调用巨量接口查询广告账户可转账金额
        List<Long> advertiserIds = new ArrayList<>();
        advertiserIds.add(reqVo.getAdvertiserId());
        Map<String, GetAdvertiserInfoRespVo> advertiserInfoMap = advertiserAcctInfoService.queryByAdvId(advertiserIds, reqVo.getCorporateId(), TransferTypeEnum.REFUND.getType());
        if (CollectionUtil.isEmpty(advertiserInfoMap)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id不存在！");
        }
        GetAdvertiserInfoRespVo advInfo = advertiserInfoMap.get(reqVo.getAdvertiserId().toString());
        String acctTypeClassName = advInfo.getAcctTypeClassName();
        String acctId = advInfo.getAcctId();
        String agentTypeOcean = null;
        if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        } else if (acctTypeClassName.equals("巨量千川")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
        } else {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        }
        List<OneStopAuthInfoRespVo> oneStopAuthInfos = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(advInfo.getAgentId(), agentTypeOcean);
        if (oneStopAuthInfos == null || oneStopAuthInfos.size() == 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "授权信息不存在！");
        }
        String authOwner = oneStopAuthInfos.get(0).getAccountOwnerId();
        QueryCanTransferReqVo queryCanTransferReqVo = new QueryCanTransferReqVo();
        queryCanTransferReqVo.setAcctTypeClassName(advInfo.getAcctTypeClassName());
        queryCanTransferReqVo.setAuthOwner(authOwner);
        queryCanTransferReqVo.setAgentId(advInfo.getAgentId());
        queryCanTransferReqVo.setAccountId(Long.parseLong(acctId));
        queryCanTransferReqVo.setTargetAccountIdList(advertiserIds);
        queryCanTransferReqVo.setTransferDirection("TRANSFER_OUT");
        queryCanTransferReqVo.setRetryCount(0);
        Result<List<QueryCanTransferResultRespVo>> result = oceanTransferFeginService.queryCanTransferBlance(queryCanTransferReqVo);
        if (!result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) ||
                (result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && result.getData() == null)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "提交退款失败！");
        }
        QueryCanTransferResultRespVo queryCanTransferResultRespVo = result.getData().get(0);
        RemitterCapitalDetailRespVo remitterCapitalDetail = queryCanTransferResultRespVo.getRemitterCapitalDetail();
        BigDecimal creditBidding = remitterCapitalDetail.getCreditBidding();
        BigDecimal creditGeneral = remitterCapitalDetail.getCreditGeneral();
        BigDecimal prepayBidding = remitterCapitalDetail.getPrepayBidding();
        BigDecimal prepayGeneral = remitterCapitalDetail.getPrepayGeneral();
        BigDecimal noBrandAmountLimit = creditGeneral.add(creditBidding).add(prepayGeneral).add(prepayBidding);
        if (totalAmount.compareTo(remitterCapitalDetail.getTotalAmountLimit()) > 0 || totalAmount.compareTo(noBrandAmountLimit) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "无法提交，退款金额不能大于账户可退余额！");
        }
        Map<String, Object> transferMap = new HashMap<>();
        transferMap.put("corporateId", reqVo.getCorporateId());
        transferMap.put("tranType", TransferTypeEnum.REFUND.getType());
        transferMap.put("totalTranAmount", totalAmount);
        transferMap.put("agentId", advInfo.getAgentId());
        transferMap.put("acctTypeName", advInfo.getAcctTypeName());
        transferMap.put("acctTypeClassName", acctTypeClassName);
        transferMap.put("acctId", Long.parseLong(acctId));
        transferMap.put("accountIds", advertiserIds);
        transferMap.put("authOwner", authOwner);
        transferMap.put("customerReserveId", reqVo.getCustomerReserveId());
        transferMap.put("optType", "1");


        List<Map<String, Object>> transRecordList = new ArrayList<>();
        Map<String, Object> transefRecord = new HashMap<>();
        String tranId = String.valueOf(IdWorker.getId());
        transefRecord.put("id", tranId);
        transefRecord.put("acctTypeId", advInfo.getAcctTypeId());
        transefRecord.put("acctId", advInfo.getAcctId());
        transefRecord.put("agentId", advInfo.getAgentId());
        transefRecord.put("acctTypeName", advInfo.getAcctTypeName());
        transefRecord.put("acctTypeClassName", advInfo.getAcctTypeClassName());
        transefRecord.put("tranOutAdvName", advInfo.getAdvertiserName());
        transefRecord.put("tranOutAdvId", advInfo.getAdvertiserId());
        transefRecord.put("custId", advInfo.getCustId());
        transefRecord.put("amount", totalAmount);
        transefRecord.put("tranInAdvId", Long.parseLong(advInfo.getAcctId()));
        transefRecord.put("tranInAdvName", advInfo.getAcctTypeName());
        transefRecord.put("agentId", advInfo.getAgentId());
        transefRecord.put("tranType", TransferTypeEnum.REFUND.getType());
        transefRecord.put("customerReserveId", reqVo.getCustomerReserveId());
        transefRecord.put("isBrand", "0");
        BigDecimal transferOutReturnAmount = new BigDecimal(0);
        List<Map<String, Object>> transferOutDetailList = new ArrayList<>();
        for (GetAdvRechargeRespVo rechargeRespVo : getRefundsList) {
            Map<String, Object> transferOutDetailMap = new HashMap<>();
            BigDecimal pointAmount =
                    ReturnPointUtil.getPostReturnAmount(rechargeRespVo.getRebateTypeName(), rechargeRespVo.getRebatePolicy(), refundReqMap.get(rechargeRespVo.getId()));
            transferOutDetailMap.put("tranOutId", rechargeRespVo.getTransNo());
            transferOutDetailMap.put("rebatePolicy", rechargeRespVo.getRebatePolicy());
            transferOutDetailMap.put("rebateTypeName", rechargeRespVo.getRebateTypeName());
            transferOutDetailMap.put("amount", refundReqMap.get(rechargeRespVo.getId()));
            rechargeRespVo.setAmount(refundReqMap.get(rechargeRespVo.getId()));
            rechargeRespVo.setRefundAmount(BigDecimal.ZERO);
            transferOutDetailMap.put("rebateAmount", pointAmount);
            transferOutDetailMap.put("customerReserveId", rechargeRespVo.getCustomerReserveId());
            transferOutDetailMap.put("customerReserveName", rechargeRespVo.getCustomerReserveName());
            transferOutDetailMap.put("custId", rechargeRespVo.getCustId());
            transferOutDetailMap.put("advertiserId", Long.parseLong(advInfo.getAdvertiserId()));
            transferOutDetailMap.put("advertiserName", advInfo.getAdvertiserName());
            transferOutDetailMap.put("systemTagName", advInfo.getSystemTagName());
            transferOutDetailMap.put("systemTagId", advInfo.getSystemTagId());
            transferOutDetailMap.put("acctTypeName", advInfo.getAcctTypeName());
            transferOutDetailMap.put("acctTypeId", advInfo.getAcctTypeId());
            transferOutDetailMap.put("industryClassName", advInfo.getIndustryTypeName());
            transferOutDetailMap.put("industryClassId", advInfo.getIndustryTypeId());
            transferOutDetailMap.put("agentName", advInfo.getAgentName());
            transferOutDetailMap.put("agentId", advInfo.getAgentId());
            transferOutDetailMap.put("platformName", advInfo.getPlatformName());
            transferOutDetailMap.put("tranId", tranId);
            transferOutDetailMap.put("tranType", TransferTypeEnum.REFUND.getType());
            transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
            transferOutDetailList.add(transferOutDetailMap);
        }
        transefRecord.put("rebateAmount", transferOutReturnAmount);
        transefRecord.put("transferDetail", transferOutDetailList);
        transRecordList.add(transefRecord);
        Map<String, List<GetAdvRechargeRespVo>> rechargeMap = new HashMap<>();
        rechargeMap.put("" + advInfo.getAdvertiserId(), getRefundsList);
        transferMap.put("rechargeList", rechargeMap);

        transferMap.put("transferRecordList", transRecordList);
        transferMap.put("totalRebateAmount", transferOutReturnAmount);
        List<AgentConfigInfoRespVo> agentConfigResult = agentConfigInfoService.findList(advInfo.getAgentId(), "DOMAIN");
        String agentDomain = agentConfigResult.get(0).getConfig();
        transferMap.put("agentDomain", agentDomain);
        String key = "work:wechat:cust:refund:".concat(String.valueOf(IdWorker.getId())).concat(":").concat("1").concat(":").concat(System.currentTimeMillis() + "").concat(":").concat(advInfo.getAgentType() + "").concat(":").concat(advInfo.getAgentId() + "");
        CorrelationData correlationData = new CorrelationData();
        correlationData.setId(key);
        rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_REFUND_EXCHANGE, RabbitMqConstant.WECHAT_REFUND_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
        return Boolean.TRUE;
    }

    @Override
    public String exportData(QueryTransRecordListReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getTranOutAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranOutAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranOutAdvId(Long.parseLong(reqVo.getTranOutAcct()));
            } else {
                reqVo.setTranOutName(reqVo.getTranOutAcct());
            }
        }
        if (!StringUtils.isEmpty(reqVo.getTranInAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranInAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranInAdvId(Long.parseLong(reqVo.getTranInAcct()));
            } else {
                reqVo.setTranInName(reqVo.getTranInAcct());
            }
        }
        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }
        try {
            reqVo.setCorporateId(Long.valueOf(request.getHeader("corporateId")));
            List<ExportTransRecordVo> exportList = transRecordMapper.queryAll(reqVo);
            String name = System.currentTimeMillis() + ".xlsx";
            String path = "file".concat(File.separator).concat("downloadfile").concat(File.separator).concat("transrecord").concat(File.separator);
            File filePath = new File(baseConfig.customerDownloadPath.concat(path));
            if (!filePath.exists()) {
                filePath.mkdirs();
            }
            String allPath = baseConfig.customerDownloadPath.concat(path).concat(name);
            FileOutputStream fileOutputStream = new FileOutputStream(new File(allPath));
            ExcelUtils.writeExcel(exportList, ExportTransRecordVo.class, fileOutputStream);
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "transRecord".concat("/").concat(name);
            FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出交易记录excel 异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Integer getRecordStatus(String id) {
        TransRecord record = transRecordMapper.selectById(id);
        return record.getTranStatus();
    }

    @Override
    public EnterOrderRespVo queryTransferInfo(QueryTransferInfoReqVo reqVo) {
        EnterOrderRespVo enterOrderRespVo = new EnterOrderRespVo();

        Long count = transRecordMapper.selectCount(new LambdaQueryWrapper<TransRecord>().eq(TransRecord::getTransNo, reqVo.getTransferSerial()));
        if (count > 0) {
            //转账编号是否重复录入
            enterOrderRespVo.setErrorType(2);
            return enterOrderRespVo;
        }

        //调用巨量接口 查询转账单详情
        List<QueryTargetRecordRespVo> targetRecordRespVoList = this.sendForTransferDetail(reqVo);
        if (CollectionUtil.isEmpty(targetRecordRespVoList)) {
            //巨量接口未查询到转账记录
            enterOrderRespVo.setErrorType(1);
            return enterOrderRespVo;
        }

        //转账场景，没查到充值记录的时候，计算充值记录信息需要指定资金账户id
        if (CollectionUtil.isNotEmpty(reqVo.getTargetAccountIdMap())) {
            for (QueryTargetRecordRespVo targetRecordRespVo : targetRecordRespVoList) {
                targetRecordRespVo.setFundAccountId(reqVo.getTargetAccountIdMap().getOrDefault(targetRecordRespVo.getTransOutAccountID().concat("-").concat(targetRecordRespVo.getTransInAccountID()), null));
            }
        }

        //已计算扣费的转账记录
        Map<String, BigDecimal> chargedMap = new HashMap<>();
        List<EnterOrderTransferRecordRespVo> transferRecordList = new ArrayList<>();
        for (QueryTargetRecordRespVo targetRecordRespVo : targetRecordRespVoList) {
            //根据每条转账单 查询交易明细
            transferRecordList.add(this.buildEnterOrderByRecord(targetRecordRespVo, chargedMap, reqVo.getUserId(), reqVo.getCorporateId()));
        }

        //任意一条的类型（批量订单都是同一种类型）
        String type = transferRecordList.get(0).getType();

        enterOrderRespVo.setType(TransferTypeEnum.getByName(type).getType());
        enterOrderRespVo.setTransferSerial(reqVo.getTransferSerial());
        enterOrderRespVo.setTransferRecordList(transferRecordList);
        return enterOrderRespVo;
    }

    /**
     * 根据转账单单条记录查询对应的交易信息
     *
     * @param queryTargetRecord
     * @return
     */
    public EnterOrderTransferRecordRespVo buildEnterOrderByRecord(QueryTargetRecordRespVo queryTargetRecord, Map<String, BigDecimal> chargedMap, String userId, Long corporateId) {

        //支付账户
        String payAccountId = queryTargetRecord.getTransOutAccountID();
        //收款账户
        String receiceAccountId = queryTargetRecord.getTransInAccountID();

        //获取公司下代理商id列表
        List<Long> agentIdList = agentInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, null);

        //代理商分类账户id列表
        Map<String, AcctTypeInfo> acctTypeInfoMap = acctTypeInfoMapper.selectList(new LambdaQueryWrapper<AcctTypeInfo>()
                        .in(AcctTypeInfo::getAcctId, Arrays.asList(payAccountId, receiceAccountId))
                        .in(AcctTypeInfo::getAgentId, agentIdList))
                .stream().collect(Collectors.toMap(AcctTypeInfo::getAcctId, Function.identity()));

        //广告账户列表<广告账户id,客户id>
        Map<Long, AdvertiserAcctInfo> advertiserMap = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>()
                        .select(AdvertiserAcctInfo::getAdvertiserId, AdvertiserAcctInfo::getCustId, AdvertiserAcctInfo::getAdvertiserName, AdvertiserAcctInfo::getAgentId)
                        .in(AdvertiserAcctInfo::getAdvertiserId, Arrays.asList(Long.valueOf(payAccountId), Long.valueOf(receiceAccountId)))
                        .in(AdvertiserAcctInfo::getAgentId, agentIdList))
                .stream().collect(Collectors.toMap(AdvertiserAcctInfo::getAdvertiserId, Function.identity()));

        //转账类型 1:充值（代理商账户转账到客户广告账户） 2：退款（客户广告账户转账到代理商账户） 3：转账（客户广告账户A转账到客户广告账户B）
        TransferTypeEnum typeEnum = null;
        //客户id
        String custId = null;
        Long agentId = null;
        if (acctTypeInfoMap.containsKey(payAccountId) && advertiserMap.containsKey(Long.valueOf(receiceAccountId))) {
            //充值：代理商账户转账到客户广告账户
            typeEnum = TransferTypeEnum.RECHARGE;
            custId = advertiserMap.get(Long.valueOf(receiceAccountId)).getCustId();
            agentId = advertiserMap.get(Long.valueOf(receiceAccountId)).getAgentId();
        } else if (acctTypeInfoMap.containsKey(receiceAccountId) && advertiserMap.containsKey(Long.valueOf(payAccountId))) {
            //退款：客户广告账户转账到代理商账户
            typeEnum = TransferTypeEnum.REFUND;
            custId = advertiserMap.get(Long.valueOf(payAccountId)).getCustId();
            agentId = advertiserMap.get(Long.valueOf(payAccountId)).getAgentId();
        } else if (CollectionUtil.isNotEmpty(advertiserMap) && advertiserMap.size() == 2 && advertiserMap.values().stream().map(AdvertiserAcctInfo::getCustId).distinct().count() == 1) {
            //转账：同客户id下的广告账户A转广告账户B
            typeEnum = TransferTypeEnum.TRANS;
            custId = advertiserMap.get(Long.valueOf(receiceAccountId)).getCustId();
            agentId = advertiserMap.get(Long.valueOf(receiceAccountId)).getAgentId();
        } else if (CollectionUtil.isNotEmpty(advertiserMap) && advertiserMap.size() == 2 && advertiserMap.values().stream().map(AdvertiserAcctInfo::getCustId).distinct().count() == 2) {
            //2个广告账号 但不属于同一个客户
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "补录失败，当前转账交易转出转入账户属于不同客户，请确认后再补录");
        } else if (CollectionUtil.isNotEmpty(acctTypeInfoMap) && acctTypeInfoMap.size() == 2) {
            //2个代理商
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "补录失败，转入转出账户不属于客户，请确认后再补录");
        } else {
            //账户没查到
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "补录失败，转出账户：" + payAccountId + "，转入账户：" + receiceAccountId + "，转出账户或转入账户未录入，请查询后再补录");
        }

        //广告账号id（接收方账户。退款时的接收方是我司收款账户 但是退款时不会用到这个字段）
        Long advertiserId = Long.valueOf(receiceAccountId);

        //所属客户
        CustomerInfo customerInfo = customerInfoMapper.selectById(custId);
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户信息未找到");
        }
        //负责人
        SysUser sysUser = customerInfo != null ? sysUserMapper.selectById(customerInfo.getResponsId()) : null;

        //转账记录
        EnterOrderTransferRecordRespVo transferRecord = new EnterOrderTransferRecordRespVo();
        transferRecord.setId(IdUtil.getSnowflake().nextId());
        transferRecord.setTransactionTime(queryTargetRecord.getTransferFinishTime());
        transferRecord.setType(typeEnum.getName());
        transferRecord.setUserId(userId);
        //充值找代理商 退款转账找广告账户
        transferRecord.setPayAccountName(typeEnum == TransferTypeEnum.RECHARGE ? acctTypeInfoMap.get(payAccountId).getAcctTypeName() : advertiserMap.get(Long.valueOf(payAccountId)).getAdvertiserName());
        transferRecord.setPayAccountId(payAccountId);
        //退款找代理商 充值转账找广告账户
        transferRecord.setReceiveAccountName(typeEnum == TransferTypeEnum.REFUND ? acctTypeInfoMap.get(receiceAccountId).getAcctTypeName() : advertiserMap.get(Long.valueOf(receiceAccountId)).getAdvertiserName());
        transferRecord.setReceiveAccountId(receiceAccountId);
        transferRecord.setAmount(queryTargetRecord.getTransferAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
        //transferRecord.setCapitalType(OceanTransferCapitalTypeEnum.getByType(queryTargetRecord.getCapitalType()).getName());
        transferRecord.setCustName(customerInfo.getCustName());
        transferRecord.setCustId(customerInfo.getId());
        transferRecord.setResponName(sysUser != null ? sysUser.getUserName() : null);
        transferRecord.setTransferStatus(OceanTransferStatusEnum.getByType(queryTargetRecord.getTransferStatus()).getName());
        transferRecord.setAgentId(agentId);
        //目标账户id，1:N的N 用于前端标记是哪条记录
        transferRecord.setTargetAccountId(queryTargetRecord.getTransOutAccountID().concat("-").concat(queryTargetRecord.getTransInAccountID()));
        //查询明细项
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = this.buildDetails(typeEnum, custId, advertiserId, corporateId, transferRecord, queryTargetRecord.getFundAccountId(), chargedMap, 1);
        transferRecord.setChildren(transactionDetailList);
        return transferRecord;
    }

    /**
     * 请求 转账-查询转账单信息（代理） 接口，查询转账详情
     *
     * @return
     */
    public List<QueryTargetRecordRespVo> sendForTransferDetail(QueryTransferInfoReqVo reqVo) {

        /*if (true) {
            String redisKey = "transferSerial:" + transferSerial;
            if (!redisUtils.exists(redisKey)) {
                return null;
            }
            return jsonToTargetRecordRespVo(new JSONObject(redisUtils.get(redisKey)));
        }*/

        //accid 获取数据库 agenid
        List<AcctTypeInfo> acctTypeInfoList = acctTypeInfoMapper.selectList(new LambdaQueryWrapper<AcctTypeInfo>().eq(AcctTypeInfo::getAcctId, reqVo.getAcctId()));
        if (CollectionUtil.isEmpty(acctTypeInfoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商信息获取失败");
        }

        //获取账户分类
        AcctTypeInfo acctTypeInfo = acctTypeInfoList.get(0);
        AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.selectById(acctTypeInfo.getAcctClassTypeId());
        if (acctTypeClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户分类信息失败");
        }

        //千川、ad的token key
        String tokenKey = null;
        //千川、ad的配置类型
        String authTypeCode = null;
        String acctTypeClassName = acctTypeClassInfo.getAcctTypeClassName();
        if ("巨量千川".equals(acctTypeClassName)) {
            tokenKey = RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY;
            authTypeCode = BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
        } else if ("巨量广告".equals(acctTypeClassName) || "信息流".equals(acctTypeClassName) || "本地推".equals(acctTypeClassName) || "巨量星图".equals(acctTypeClassName)) {
            tokenKey = RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY;
            authTypeCode = BaseConstant.AGENT_TYPE_OCEAN_AD;
        } else {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "暂不支持的账户分类类型：" + acctTypeClassName);
        }

        //根据数据库agenid获取授权用户id
        List<OneStopAuthInfoRespVo> authInfoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(acctTypeInfo.getAgentId(), authTypeCode);
        if (CollectionUtils.isEmpty(authInfoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取授权人信息失败");
        }

        String accountOwner = authInfoList.get(0).getAccountOwnerId();
        String accessTokenKey = String.format(tokenKey, acctTypeInfo.getAgentId(), accountOwner);

        String accessToken = null;
        if (redisUtils.exists(accessTokenKey)) {
            accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        } else {
            log.error("调用巨量查询转账单信息时，获取巨量千川token失败，key:{}", accessTokenKey);
            throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
        }

        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        //接口文档地址 https://open.oceanengine.com/labels/7/docs/1795124749017235?origin=left_nav
        String url = "https://api.oceanengine.com/open_api/2/agent/transfer/transaction_record/?agent_id={AGENT_ID}&start_date={DATE_STR}&end_date={DATE_STR}&page=1&page_size=999&filtering={\"transfer_order_serial\":\"{TRANSFER_SERIAL}\",\"transfer_type\":\"{TRANSFER_TYPE}\"}";
        url = url.replace("{AGENT_ID}", reqVo.getAcctId().toString()).replace("{DATE_STR}", reqVo.getQueryDateStr()).replace("{TRANSFER_SERIAL}", reqVo.getTransferSerial()).replace("{TRANSFER_TYPE}", reqVo.getTransferType());
        String result = null;
        try {
            result = HttpClientUtils.doGet(url, header);
        } catch (IOException e) {
            e.printStackTrace();
        }
        JSONObject resultJson = new JSONObject(result);
        int code = resultJson.getInt("code");
        String message = resultJson.getString("message");
        if (code == 40000 && ObjectUtil.equal(message, "转账单不存在")) {
            return null;
        }
        if (code != 0) {
            //请求失败
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "查询交易记录异常 " + code + "：" + message);
        }
        return jsonToTargetRecordRespVo(resultJson);
    }

    /**
     * 解析接口返回json
     *
     * @param resultJson
     * @return
     */
    public List<QueryTargetRecordRespVo> jsonToTargetRecordRespVo(JSONObject resultJson) {
        JSONObject dataJson = resultJson.getJSONObject("data");
        if (dataJson == null) {
            return Collections.EMPTY_LIST;
        }

        //账户信息列表
        JSONArray jsonArray = dataJson.getJSONArray("records");
        if (jsonArray.length() == 0) {
            return Collections.EMPTY_LIST;
        }

        List<QueryTargetRecordRespVo> retList = new ArrayList<>();
        QueryTargetRecordRespVo targetRecordRespVo = null;
        JSONObject jsonObject = null;
        for (int i = 0; i < jsonArray.length(); i++) {
            jsonObject = jsonArray.getJSONObject(i);
            targetRecordRespVo = new QueryTargetRecordRespVo();
            targetRecordRespVo.setTransferSerial(jsonObject.getString("transfer_order_serial"));
            targetRecordRespVo.setTransferFinishTime(jsonObject.getString("modify_time"));
            targetRecordRespVo.setTransOutAccountID(jsonObject.getString("remitter"));
            targetRecordRespVo.setTransInAccountID(jsonObject.getString("payee"));
            targetRecordRespVo.setTransferAmount(jsonObject.getBigDecimal("amount").abs());
            targetRecordRespVo.setTransferStatus(jsonObject.getString("transfer_target_pay_status"));
            retList.add(targetRecordRespVo);
        }


        //只保留已成功数据
        retList = retList.stream().filter(x -> ObjectUtil.equals(x.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_SUCCESS.getType()) || ObjectUtil.equals(x.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_PART.getType())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(retList)) {
            return Collections.EMPTY_LIST;
        }

        retList = retList.stream().collect(Collectors.toMap(x -> x.getTransOutAccountID().concat("-").concat(x.getTransInAccountID()), Function.identity(), (a, b) -> {
            b.setTransferAmount(b.getTransferAmount().add(a.getTransferAmount()));
            return b;
        })).values().stream().collect(Collectors.toList());

        return retList;
    }

    /**
     * 构建交易明细
     *
     * @param typeEnum       交易类型 {@link TransferTypeEnum}
     * @param custId         客户id
     * @param advertiserId   广告账户id（充值时-只有唯一的广告账户id，转账时-传接收方广告账户id，总得来说 充值和转账都是接收方转账id 退款用不到）
     * @param transferRecord 转账记录
     * @param fundAccountId  资金账户id
     * @param type           1:一代 2：二代
     * @return
     */
    public List<EnterOrderTransactionDetailsRespVo> buildDetails(TransferTypeEnum typeEnum, String custId, Long advertiserId, Long corporateId, EnterOrderTransferRecordRespVo transferRecord, String fundAccountId, Map<String, BigDecimal> chargedMap, Integer type) {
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
            QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(advertiserId, corporateId);

            //查询客户的资金账户（对公、对私）
            List<CustomerReserveAcct> reserveAcctList = customerReserveAcctService.list(new LambdaQueryWrapper<CustomerReserveAcct>().eq(CustomerReserveAcct::getCustId, custId));
            if (type == 2) {
                //二代指定资金账户
                String finalFundAccountId = fundAccountId;
                reserveAcctList = reserveAcctList.stream().filter(x -> ObjectUtil.equal(x.getId(), finalFundAccountId)).collect(Collectors.toList());
            }
            if (CollectionUtil.isEmpty(reserveAcctList)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
            }

            //返点 金额相关信息
            pointInfoList = new ArrayList<>();
            for (CustomerReserveAcct customerReserveAcct : reserveAcctList) {
                //返点
                BigDecimal rebatePoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? queryAdvAcctRespVo.getPublicPolicy() : queryAdvAcctRespVo.getPrivatePolicy();
                pointInfoList.add(this.buildPointInfo(rebatePoint.toPlainString(), queryAdvAcctRespVo.getRebateTypeName(), customerReserveAcct.getName(), customerReserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
            }
            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            fillAccInfo(detailsRespVo, queryAdvAcctRespVo);

            detailsRespVo.setRelationTransNo(null);
            list.add(detailsRespVo);
            return list;
        }

        //===============退款、转账场景===============
        //查询广告账户对应的支付记录+已退款金额
        List<GetAdvRechargeRespVo> respVoList = transRecordMapper.queryByAdvId(Long.valueOf(transferRecord.getPayAccountId()), transferRecord.getAgentId());
        if (CollectionUtil.isEmpty(respVoList)) {
            respVoList = new ArrayList<>();
        } else {
            respVoList = respVoList.stream()
                    .map(x -> BeanUtil.copyProperties(x, GetAdvRechargeRespVo.class))
                    .collect(Collectors.toList());
        }
        //多笔转账记录场景处理，对逻辑里已进行扣减的转账金额进行处理
        if (CollectionUtil.isNotEmpty(chargedMap) && CollectionUtil.isNotEmpty(respVoList)) {
            respVoList.forEach(x -> {
                if (chargedMap.containsKey(x.getId())) {
                    x.setRefundAmount(x.getRefundAmount().add(chargedMap.get(x.getId())));
                }
            });
        }
        //过滤已全退，只查询在交易时间之前
        respVoList = respVoList.stream().filter(x -> x.getAmount().compareTo(x.getRefundAmount()) > 0 && x.getTranTime().before(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT))).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(respVoList) && typeEnum.getType() == TransferTypeEnum.REFUND.getType()) {
            //没查到交易记录时 退款场景直接返回null，转账时需要返回一条充值信息
            return Collections.EMPTY_LIST;
        }

        //查到交易记录就处理
        if (CollectionUtil.isNotEmpty(respVoList)) {
            //按交易时倒序
            Collections.sort(respVoList, Comparator.comparing(GetAdvRechargeRespVo::getTranTime).reversed());

            //过滤逻辑 这里获取最新一条可退单记录，只取和最新记录相同资金账户id的记录，就是保证统一，最新一条是对公就都是对公，最新一条是对私就都是对私
            String customerReserveId = respVoList.get(0).getCustomerReserveId();
            respVoList = respVoList.stream().filter(x -> ObjectUtil.equals(x.getCustomerReserveId(), customerReserveId)).collect(Collectors.toList());

            //遍历充值记录，计算充值记录可退款金额正好满足退款金额的数据索引
            int index = -1;
            BigDecimal amount = BigDecimal.ZERO;
            GetAdvRechargeRespVo advRechargeRespVo = null;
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

            for (GetAdvRechargeRespVo respVo : respVoList) {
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

                detailsRespVo.setAgentName(respVo.getAgentName());
                detailsRespVo.setAcctTypeName(respVo.getAcctTypeName());
                detailsRespVo.setAcctTypeId(respVo.getAcctTypeId());
                detailsRespVo.setIndustryTypeName(respVo.getIndustryClassName());
                detailsRespVo.setIndustryTypeId(respVo.getIndustryClassId());
                detailsRespVo.setSystemTagName(respVo.getSystemTagName());
                detailsRespVo.setSystemTagId(respVo.getSystemTagId());
                detailsRespVo.setRelationTransNo(respVo.getTransNo());
                list.add(detailsRespVo);

                //已扣减的记录进行缓存<记录id,扣减金额>
                chargedMap.put(respVo.getId(), chargedMap.containsKey(respVo.getId()) ? chargedMap.get(respVo.getId()).add(new BigDecimal(detailsRespVo.getTransactionAmount())) : new BigDecimal(detailsRespVo.getTransactionAmount()));

            }
        }

        //转账时，多一条充值记录
        if (typeEnum == TransferTypeEnum.TRANS) {
            detailsRespVo = new EnterOrderTransactionDetailsRespVo();
            detailsRespVo.setType(TransferTypeEnum.RECHARGE.getName());
            //转账时，充值记录的广告账号是收款方
            detailsRespVo.setAccountId(transferRecord.getReceiveAccountId());
            detailsRespVo.setAccountName(transferRecord.getReceiveAccountName());
            detailsRespVo.setTransactionAmount(transferRecord.getAmount());

            //广告账户信息
            QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(advertiserId, corporateId);

            //查询资金账户
            pointInfoList = new ArrayList<>();

            //资金账户id 如果上面有查到充值记录，就拿对应的资金账户id，如果没查到就获取接口传入的资金账户id
            fundAccountId = CollectionUtil.isNotEmpty(list) ? list.get(0).getPointInfoList().get(0).getFundAccountId() : fundAccountId;
            if (StringUtils.isBlank(fundAccountId)) {
                return Collections.EMPTY_LIST;
            }
            CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
            }
            BigDecimal rebatePoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? queryAdvAcctRespVo.getPublicPolicy() : queryAdvAcctRespVo.getPrivatePolicy();
            pointInfoList.add(this.buildPointInfo(rebatePoint.toPlainString(), queryAdvAcctRespVo.getRebateTypeName(), customerReserveAcct.getName(), customerReserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));

            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            fillAccInfo(detailsRespVo, queryAdvAcctRespVo);

            detailsRespVo.setRelationTransNo(null);
            list.add(detailsRespVo);
        }

        list.forEach(x -> {
            x.setId(IdUtil.getSnowflake().nextId());
            x.setTransactionAmount(new BigDecimal(x.getTransactionAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        });
        return list;
    }

    @Override
    public List<EnterOrderTransactionDetailsRespVo> findFillInfo(TransactionDetailsReqVo transactionDetailsReqVo, Long corporateId) {

        CustomerReserveAcct reserveAcct = customerReserveAcctMapper.selectById(transactionDetailsReqVo.getFundAccountId());
        if (reserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
        }

        //查询广告账户详情
        QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(transactionDetailsReqVo.getAdvertiserId(), corporateId);

        List<TransactionDetailsPointReqVo> pointInfoList = null;

        List<EnterOrderTransactionDetailsRespVo> detailsList = new ArrayList<>();
        EnterOrderTransactionDetailsRespVo detailsRespVo = null;
        for (TransactionDetailsPointReqVo point : transactionDetailsReqVo.getPointReqVoList()) {
            detailsRespVo = new EnterOrderTransactionDetailsRespVo();
            //交易类型
            detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
            //广告账户
            detailsRespVo.setAccountId(queryAdvAcctRespVo.getAdvertiserId());
            detailsRespVo.setAccountName(queryAdvAcctRespVo.getAdvertiserName());
            //交易金额
            detailsRespVo.setTransactionAmount(new BigDecimal(point.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());

            pointInfoList = new ArrayList<>();
            pointInfoList.add(this.buildPointInfo(point.getRebatePoint(), point.getRebateTypeName(), reserveAcct.getName(), reserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));

            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            fillAccInfo(detailsRespVo, queryAdvAcctRespVo);

            detailsList.add(detailsRespVo);
        }

        detailsList.forEach(x -> x.setId(IdUtil.getSnowflake().nextId()));

        return detailsList;
    }

    /**
     * 根据广告账户id，查询广告账户详情
     *
     * @param advertiserId 广告账户id
     */
    private QueryAdvAcctRespVo queryByAdvertiserId(Long advertiserId, Long corporateId) {
        QueryAdvAcctRespVo advAcctRespVo = advertiserAcctInfoService.queryById(advertiserId, corporateId);
        if (advAcctRespVo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到广告账户相关信息");
        }
        if (advAcctRespVo.getPublicPolicy() == null || advAcctRespVo.getPrivatePolicy() == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未查询到该广告账户返点，请检查账户是否已配置返点政策");
        }

        return advAcctRespVo;
    }

    /**
     * 构建返点明细
     *
     * @param rebatePoint       返点政策
     * @param rebateTypeName    返点类型名称
     * @param fundAccount       资金账户名称
     * @param fundAccountId     资金账户ID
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

    /**
     * 填充信息 代理商名称、账户分类、行业分类、系统标签
     *
     * @param detailsRespVo      被填充对象
     * @param queryAdvAcctRespVo 广告账号详情
     */
    private void fillAccInfo(EnterOrderTransactionDetailsRespVo detailsRespVo, QueryAdvAcctRespVo queryAdvAcctRespVo) {
        detailsRespVo.setAgentName(queryAdvAcctRespVo.getAgentName());
        detailsRespVo.setAcctTypeId(queryAdvAcctRespVo.getAcctTypeId());
        detailsRespVo.setAcctTypeName(queryAdvAcctRespVo.getAcctTypeName());
        detailsRespVo.setIndustryTypeName(queryAdvAcctRespVo.getIndustryTypeName());
        detailsRespVo.setIndustryTypeId(queryAdvAcctRespVo.getIndustryTypeId());
        detailsRespVo.setSystemTagName(queryAdvAcctRespVo.getSystemTagName());
        detailsRespVo.setSystemTagId(queryAdvAcctRespVo.getSystemTagId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveTransRecord(SaveTransRecordReqVo param) {

        //存放目标账户id对应的资金账户id
        Map<String, String> targetAccountIdMap = Collections.EMPTY_MAP;
        if (CollectionUtil.isNotEmpty(param.getPointReqVoListMap())) {
            targetAccountIdMap = new HashMap<>();
            for (Map.Entry<String, List<TransactionDetailsPointReqVo>> entry : param.getPointReqVoListMap().entrySet()) {
                //资金账户id，仅用在转账场景，没查到充值记录的时候，计算充值记录信息需要指定资金账户id
                targetAccountIdMap.put(entry.getKey(), entry.getValue().get(0).getFundAccountId());
            }
        }

        QueryTransferInfoReqVo reqVo = new QueryTransferInfoReqVo();
        reqVo.setAcctId(param.getAcctId());
        reqVo.setTransferSerial(param.getTransferSerial());
        reqVo.setQueryDateStr(param.getQueryDateStr());
        reqVo.setTransferType(param.getTransferType());
        reqVo.setTargetAccountIdMap(targetAccountIdMap);
        reqVo.setUserId(param.getUserId());
        reqVo.setCorporateId(param.getCorporateId());

        EnterOrderRespVo enterOrderRespVo = this.queryTransferInfo(reqVo);
        if (enterOrderRespVo == null || enterOrderRespVo.getErrorType() != null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易记录表已存在同转账编号的交易记录");
        }

        for (EnterOrderTransferRecordRespVo transferRecordRespVo : enterOrderRespVo.getTransferRecordList()) {
            //目标账户id
            String targetAccountId = transferRecordRespVo.getTargetAccountId();

            //参数转换
            paramFitter(param, enterOrderRespVo.getType(), targetAccountId);

            //执行数据入库
            TransRecordService proxy = (TransRecordService) AopContext.currentProxy();
            proxy.executeSaveRecord(transferRecordRespVo, param, enterOrderRespVo.getType(), param.getCorporateId());
        }

        return true;
    }

    /**
     * 执行保存
     *
     * @param transferRecord 转账记录
     * @param param          入参
     * @param type           交易类型 {@link TransferTypeEnum}
     */
    @Override
    public void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, SaveTransRecordReqVo param, Integer type, Long corporateId) {

        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        if (!ObjectUtil.equals(transferRecord.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_SUCCESS.getName())
                && !ObjectUtil.equals(transferRecord.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_PART.getName())) {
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
            if (detailsRespVo.getPointInfoList().size() > 1 && StringUtils.isBlank(param.getFundAccountId())) {
                //未选择资金账户
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单信息不完整，请补充后再补录该订单");
            }
            //返点信息 只有一个资金账户就是默认取，有2个就是用户选择
            TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().size() == 1 ? detailsRespVo.getPointInfoList().get(0) :
                    detailsRespVo.getPointInfoList().stream().collect(Collectors.toMap(TransactionDetailsPointReqVo::getFundAccountId, Function.identity())).get(param.getFundAccountId());
            //前端传入的动态返点政策
            pointReqVo.setRebatePoint(param.getRebatePoint());
            //根据传入返点，重新计算实付金额
            pointReqVo.setPaymentAmount(ReturnPointUtil.getPostReturnAmount(pointReqVo.getRebateTypeName(), new BigDecimal(pointReqVo.getRebatePoint()), amount).toPlainString());

            //充值 资金账户用户自己选的时候 这里把选定的值放进去，后面会用
            detailsRespVo.getPointInfoList().clear();
            detailsRespVo.getPointInfoList().add(pointReqVo);

        } else if (type == TransferTypeEnum.REFUND.getType()) {
            //===============退款场景===============

            //是否正常订单（可以查询到交易明细就是正常单）
            if (CollectionUtil.isEmpty(transactionDetailList) && param.getTransactionDetailsReqVo() == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未补充退款单");
            }
            if (CollectionUtil.isEmpty(transactionDetailList)) {
                transactionDetailList = new ArrayList<>();
            }

            //补录信息
            if (param.getTransactionDetailsReqVo() != null) {
                transactionDetailList.addAll(this.findFillInfo(param.getTransactionDetailsReqVo(), corporateId));
            }
            //判断明细交易金额 == 交易金额
            BigDecimal transactionAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getTransactionAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (transactionAmount.compareTo(amount) != 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "明细中的交易金额相加需等于交易记录的交易金额");
            }

            //退款的实际到账金额取支付金额相加
            changeAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            changeAmount = changeAmount.abs();

        } else {
            //===============转账场景===============

            if (CollectionUtil.isEmpty(transactionDetailList) && param.getTransactionDetailsReqVo() == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未补充退款单");
            }

            //补录信息
            if (param.getTransactionDetailsReqVo() != null) {
                transactionDetailList.addAll(this.findFillInfo(param.getTransactionDetailsReqVo(), corporateId));
            }
            //正常查询到交易明细：明细交易金额 == 交易金额
            BigDecimal transactionAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> new BigDecimal(x.getTransactionAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (transactionAmount.compareTo(amount) != 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "退款记录金额与交易明细交易金额不匹配");
            }

            //退款记录的交易金额
            BigDecimal refundAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            //退款记录的实付金额
            BigDecimal refundPayAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            //充值记录的实付金额
            BigDecimal rechargePayAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.RECHARGE.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            //判断退款记录的交易金额 == 转账记录金额
            if (refundAmount.compareTo(amount) != 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "补录失败，交易金额不正确");
            }

            //退款记录的实付金额 >= 充值记录的实付金额
            transferAmountEnough = refundPayAmount.compareTo(rechargePayAmount) >= 0;

            //差额，转账多出部分，需要充资金账户
            BigDecimal difference = refundPayAmount.subtract(rechargePayAmount);
            //取绝对值，保证是正数（可能不够抵扣是负数）
            changeAmount = difference.abs();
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
            uuid = changeReserveAcct(fundAccountId, param.getTransferSerial(), transferRecord.getCustId(), changeAmount, type, pointInfo, transferAmountEnough);
        }

        //2.保存交易记录和交易记录详情 返回交易记录id 此时转账记录的金额就是转账单金额（转账只算差额）
        TransRecordService proxy = (TransRecordService) AopContext.currentProxy();
        String recordId = proxy.saveRecords(param.getTransferSerial(), type, transferRecord, getRemainAmount(fundAccountId), String.valueOf(param.getAcctId()), param.getChangeFundAccount(), param.getDeductFundRemark());

        //开启改变资金账户余额
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, recordId);
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, recordId);
            customerBillMapper.update(customerBillUpdateWrapper);
        }

        //校验客户绑定商机是否首次充值，同步状态
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            CompletableFuture.runAsync(() -> custFollowUpRecordService.syncFirstState(transferRecord.getCustId(), CustFollowUpOperationTypeEnum.PAY.getType(), DateUtil.parseDateTime(transferRecord.getTransactionTime())));
        }
    }

    /**
     * 校验数据有效性（同一笔单（子单），退款记录的广告账户和资金账户应该是唯一）
     *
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
     *
     * @param fundAccountId 资金账户id
     * @return
     */
    public BigDecimal getRemainAmount(String fundAccountId) {
        //剩余金额 （账户余额-垫款已用-已冻结）
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
        return customerReserveAcct.getActualAvailableAmount();
    }

    /**
     * 参数适配
     *
     * @param param
     * @param type            交易类型 {@link TransferTypeEnum}
     * @param targetAccountId 目标账户id
     */
    public void paramFitter(SaveTransRecordReqVo param, Integer type, String targetAccountId) {
        param.setFundAccountId(null);
        param.setRebatePoint(null);
        param.setTransactionDetailsReqVo(null);
        if (CollectionUtil.isNotEmpty(param.getPointReqVoListMap()) && param.getPointReqVoListMap().containsKey(targetAccountId)) {
            List<TransactionDetailsPointReqVo> pointReqVoList = param.getPointReqVoListMap().get(targetAccountId);
            if (type == TransferTypeEnum.RECHARGE.getType()) {
                //充值场景 填充资金账户ID
                param.setFundAccountId(pointReqVoList.get(0).getFundAccountId());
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

                pointReqVoList.forEach(x -> {
                    x.setFundAccountId(null);
                    x.setAdvertiserId(null);
                });

                TransactionDetailsReqVo transactionDetailsReqVo = new TransactionDetailsReqVo();
                transactionDetailsReqVo.setAdvertiserId(advertiserIds.get(0));
                transactionDetailsReqVo.setFundAccountId(fundAccountIds.get(0));
                transactionDetailsReqVo.setPointReqVoList(pointReqVoList);

                param.setTransactionDetailsReqVo(transactionDetailsReqVo);
            }
        }
    }


    /**
     * 资金账户余额变更
     *
     * @param fundAccountId 资金账户id
     * @param amount        变更金额（正数）
     * @param type          交易类型 {@link TransferTypeEnum}
     * @param pointInfo     返点相关信息
     */
    public String changeReserveAcct(String fundAccountId, String transferSerial, String custId, BigDecimal amount, Integer type, TransactionDetailsPointReqVo pointInfo, boolean transferAmountEnough) {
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
            customerBill.setTranNo(transferSerial);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_ORDER_INCRE.getCode());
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
            customerBill.setTranNo(transferSerial);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        return uuid;

        /*//查备款账户
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);

        //备款变更金额
        BigDecimal reserveModifiedAmount = BigDecimal.ZERO;
        //垫款变更金额
        BigDecimal advancesModifiedAmount = BigDecimal.ZERO;
        if (type != TransferTypeEnum.RECHARGE.getType()) {
            //===============资金账户加钱===============
            if (customerReserveAcct.getUsedAdvancesAmount().compareTo(BigDecimal.ZERO) > 0) {
                //有使用垫款时，优先冲到垫款
                double min = Math.min(customerReserveAcct.getUsedAdvancesAmount().doubleValue(), amount.doubleValue());
                //垫款变更金额
                advancesModifiedAmount = new BigDecimal(min).negate();
                //备款变更金额
                reserveModifiedAmount = customerReserveAcct.getUsedAdvancesAmount().compareTo(amount) < 0 ? amount.subtract(customerReserveAcct.getUsedAdvancesAmount()) : reserveModifiedAmount;
            } else {
                //备款变更金额
                reserveModifiedAmount = amount;
            }
        } else {
            //===============资金账户扣钱===============
            //先扣了垫款
            //查询备款账户可用金额
            GetReserveAmoutRespVo reserveAmount = customerReserveAcctService.getReserveAmount(fundAccountId);
            if (reserveAmount.getAvailableAmout().compareTo(amount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户余额不足，该笔订单无法补录");
            }

            if (customerReserveAcct.getReserveAmount().compareTo(amount) < 0) {
                //如果资金账户余额不够扣减充值金额，那超出部分从垫款账户扣

                //备款变更金额
                reserveModifiedAmount = customerReserveAcct.getReserveAmount().negate();
                //垫款变更金额
                advancesModifiedAmount = amount.subtract(customerReserveAcct.getReserveAmount());
            } else {
                //资金账户金额够扣减就直接扣除
                reserveModifiedAmount = amount.negate();
            }
        }

        //计算返点后的金额
        amount = ReturnPointUtil.getPostReturnAmount(pointInfo.getRebateTypeName(), new BigDecimal(pointInfo.getRebatePoint()), amount);
        advancesModifiedAmount = ReturnPointUtil.getPostReturnAmount(pointInfo.getRebateTypeName(), new BigDecimal(pointInfo.getRebatePoint()), advancesModifiedAmount);
        reserveModifiedAmount = ReturnPointUtil.getPostReturnAmount(pointInfo.getRebateTypeName(), new BigDecimal(pointInfo.getRebatePoint()), reserveModifiedAmount);

        customerReserveAcct.setUsedAdvancesAmount(customerReserveAcct.getUsedAdvancesAmount().add(advancesModifiedAmount));
        customerReserveAcct.setReserveAmount(customerReserveAcct.getReserveAmount().add(reserveModifiedAmount));

        //更新资金账户余额
        customerReserveAcctService.updateById(customerReserveAcct);

        //资金账户明细
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = new CustomerReserveAcctTranDetail();
        customerReserveAcctTranDetail.setReserveFundId(customerReserveAcct.getId());
        customerReserveAcctTranDetail.setTranType(type == TransferTypeEnum.RECHARGE.getType() ? ReserveTranType.ADV_RECHARGE.getCode() : type == TransferTypeEnum.REFUND.getType() ? ReserveTranType.REFUND_RESERVE.getCode() : ReserveTranType.TRANS_RESERVE.getCode());
        //交易金额为变更金额（转账的话，先出后入 多余部分才是这个交易金额）
        customerReserveAcctTranDetail.setTranAmount(type != TransferTypeEnum.RECHARGE.getType() ? amount : amount.negate());
        customerReserveAcctTranDetail.setReserveBalance(customerReserveAcct.getReserveAmount());
        customerReserveAcctTranDetail.setAdvancesUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
        customerReserveAcctTranDetail.setReserveModifiedAmount(reserveModifiedAmount);
        customerReserveAcctTranDetail.setAdvancesModifiedAmount(advancesModifiedAmount);
        customerReserveAcctTranDetail.setTotalAmount(customerReserveAcctTranDetail.getReserveBalance().subtract(customerReserveAcctTranDetail.getAdvancesUsedAmount()));
        //customerReserveAcctTranDetail.setTranNo(tranNo);
        customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
        return customerReserveAcctTranDetail.getId();*/
    }

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     *
     * @param transferSerial 资金账户剩余金额
     * @param type           交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount   资金账户剩余金额
     * @param acctId         实际代理商id acct_type_info表acct_id
     */
    @Override
    public String saveRecords(String transferSerial, int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, String acctId, Integer changeFundAccount, String deductFundRemark) {
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();
        String tranNo = transferSerial;

        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);

        //转账记录
        TransRecord transRecord = new TransRecord();
        transRecord.setCustId(transferRecord.getCustId());
        transRecord.setAgentId(transferRecord.getAgentId());
        transRecord.setAcctTypeName(detailsRespVo.getAcctTypeName());
        transRecord.setAcctTypeId(detailsRespVo.getAcctTypeId());
        //代理商id acct_type_info表acct_id
        transRecord.setAcctId(acctId);
        transRecord.setTransNo(tranNo);
        transRecord.setTranVoucher(transferRecord.getPayVoucher());
        //transRecord.setTranCapitalType(OceanTransferCapitalTypeEnum.getByName(transferRecord.getCapitalType()).getType());
        //交易金额
        transRecord.setAmount(new BigDecimal(transferRecord.getAmount()));
        //实付金额，补录时就是交易金额
        transRecord.setTruthAmount(transRecord.getAmount());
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
        transRecord.setRemainAmount(remainAmount);
        //充值时 返点政策和返点类型才赋值，因为关联的多条充值单返点和类型可能不同
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            transRecord.setRebatePolicy(new BigDecimal(pointReqVo.getRebatePoint()));
            transRecord.setRebateTypeName(pointReqVo.getRebateTypeName());
            //充值时取负数
            transRecord.setRebateAmount(transRecord.getRebateAmount().negate());
        }

        AgentInfo agentInfo = agentInfoMapper.selectById(transRecord.getAgentId());
        if (agentInfo.getAgentType() == 2) {
            //二代时，因为指定了资金账户 所以是有固定返点的
            transRecord.setRebatePolicy(new BigDecimal(pointReqVo.getRebatePoint()));
            transRecord.setRebateTypeName(pointReqVo.getRebateTypeName());
        }

        transRecord.setCustomerReserveId(pointReqVo.getFundAccountId());

        transRecord.setTranInAdvId(Long.valueOf(transferRecord.getReceiveAccountId()));
        transRecord.setTranInAdvName(transferRecord.getReceiveAccountName());
        transRecord.setTranOutAdvId(Long.valueOf(transferRecord.getPayAccountId()));
        transRecord.setTranOutAdvName(transferRecord.getPayAccountName());
        transRecord.setTranType(type);
        transRecord.setTranTime(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT));
        transRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        transRecord.setOrderType(2);
        transRecord.setChangeReserve(changeFundAccount);
        transRecord.setDeductFundRemark(deductFundRemark);
        transRecord.setCreateBy(transferRecord.getUserId());
        transRecordMapper.insert(transRecord);

        List<TransRecordDetail> transRecordDetailList = new ArrayList<>();
        TransRecordDetail transRecordDetail = null;
        for (EnterOrderTransactionDetailsRespVo respVo : transactionDetailList) {
            //返点、实付金额相关
            TransactionDetailsPointReqVo point = respVo.getPointInfoList().get(0);

            transRecordDetail = new TransRecordDetail();
            transRecordDetail.setId(null);
            transRecordDetail.setCustId(transRecord.getCustId());
            transRecordDetail.setAdvertiserId(Long.valueOf(respVo.getAccountId()));
            transRecordDetail.setAdvertiserName(respVo.getAccountName());
            transRecordDetail.setSystemTagName(respVo.getSystemTagName());
            transRecordDetail.setSystemTagId(respVo.getSystemTagId());
            transRecordDetail.setAcctTypeName(respVo.getAcctTypeName());
            transRecordDetail.setAcctTypeId(respVo.getAcctTypeId());
            transRecordDetail.setCustomerReserveName(point.getFundAccount());
            transRecordDetail.setCustomerReserveId(point.getFundAccountId());
            transRecordDetail.setIndustryClassName(respVo.getIndustryTypeName());
            transRecordDetail.setIndustryClassId(respVo.getIndustryTypeId());
            transRecordDetail.setAgentName(respVo.getAgentName());
            transRecordDetail.setAgentId(transRecord.getAgentId());
            //营销平台
            transRecordDetail.setPlatformName("巨量引擎");
            transRecordDetail.setAmount(new BigDecimal(respVo.getTransactionAmount()));
            transRecordDetail.setRebateAmount(new BigDecimal(point.getPaymentAmount()));
            transRecordDetail.setRebatePolicy(new BigDecimal(point.getRebatePoint()));
            transRecordDetail.setRebateTypeName(point.getRebateTypeName());
            transRecordDetail.setTransNo(transRecord.getTransNo());
            //关联充值id
            transRecordDetail.setTranOutId(respVo.getRelationTransNo());
            transRecordDetail.setTranId(transRecord.getId());
            transRecordDetail.setTranType(ObjectUtil.equal(respVo.getType(), TransferTypeEnum.RECHARGE.getName()) ? TransferTypeEnum.RECHARGE.getType() : TransferTypeEnum.REFUND.getType());
            transRecordDetail.setTranTime(transRecord.getTranTime());
            transRecordDetail.setCreateBy(transferRecord.getUserId());
            transRecordDetailList.add(transRecordDetail);
        }
        transRecordDetailMapper.insert(transRecordDetailList);

        return transRecord.getId();
    }

    /**
     * 获取交易记录里的返点信息
     *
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


    /*@Override
    public EnterOrderRespVo queryTransferInfoBySecond(QueryTransferInfoBySecondReqVo reqVo, Long corporateId) {

        TransferTypeEnum typeEnum = TransferTypeEnum.getByCode(reqVo.getTransferType());

        EnterOrderRespVo enterOrderRespVo = new EnterOrderRespVo();

        //查询当前公司下的二级代理商列表
        List<Long> agentIds = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                .eq(AgentInfo::getCorporateId, reqVo.getCorporateId())
                .eq(AgentInfo::getPlatformId, GlobalConstant.PLATFORM_OCEAN_ID)
                .eq(AgentInfo::getAgentType, 2)).stream().map(AgentInfo::getId).collect(Collectors.toList());
        if (!agentIds.contains(reqVo.getAgentId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "二级代理商未找到");
        }

        //所属客户、和公司绑定关系
        CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getCustId());
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户信息未找到");
        }
        if (!ObjectUtil.equal(customerInfo.getCorporateId(), reqVo.getCorporateId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户所属公司不匹配");
        }

        //充值 校验资金账户、和客户绑定关系
        if (typeEnum == TransferTypeEnum.RECHARGE) {
            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getCustomerReserveId());
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户信息未找到");
            }
            if (!ObjectUtil.equal(customerReserveAcct.getCustId(), customerInfo.getId())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不属于当前客户");
            }
        }


        //广告账户、和代理商+客户的关系
        List<Long> advertisingIds = Arrays.asList(reqVo.getTranInAdvId(), reqVo.getTranOutAdvId());
        advertisingIds = advertisingIds.stream().filter(x -> x != null).collect(Collectors.toList());
        advertisingIds = advertisingIds.stream().distinct().collect(Collectors.toList());
        if (typeEnum == TransferTypeEnum.TRANS && advertisingIds.size() == 1) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "转入转出账户不能为同一个");
        }
        if (CollectionUtil.isEmpty(advertisingIds)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户不能为空");
        }

        List<AdvertiserAcctInfo> advertiserAcctInfoList = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>()
                .in(AdvertiserAcctInfo::getAdvertiserId, advertisingIds)
                .eq(AdvertiserAcctInfo::getAgentId, reqVo.getAgentId())
                .eq(AdvertiserAcctInfo::getCustId, customerInfo.getId()));
        if (advertiserAcctInfoList.size() - advertisingIds.size() != 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未找到");
        }

        //广告账户名称map
        Map<Long, String> advertiserNameMap = advertiserAcctInfoList.stream().collect(Collectors.toMap(AdvertiserAcctInfo::getAdvertiserId, AdvertiserAcctInfo::getAdvertiserName));


        //校验交易编号重复
        Long count = transRecordMapper.selectCount(new LambdaQueryWrapper<TransRecord>().eq(TransRecord::getTransNo, reqVo.getTransferSerial()));
        if (count > 0) {
            //转账编号是否重复录入
            enterOrderRespVo.setErrorType(2);
            return enterOrderRespVo;
        }

        // 交易金额正数
        if (new BigDecimal(reqVo.getAmount()).compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易金额不能为负数");
        }
        // 交易时间不能超过当前时间
        Date date = DateUtil.parse(reqVo.getTranTime(), "yyyy-MM-dd HH:mm:ss");
        if (new Date().toInstant().isBefore(date.toInstant())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易时间不可超过当前时间");
        }

        //负责人
        SysUser sysUser = customerInfo != null ? sysUserMapper.selectById(customerInfo.getResponsId()) : null;

        //锚定账户信息
        AcctTypeInfo acctTypeInfo = null;
        if (typeEnum != TransferTypeEnum.TRANS) {
            //获取广告账户行业类别（//充值 转账场景 只有一个广告账户）
            Long acctTypeId = advertiserAcctInfoList.get(0).getAcctTypeId();
            acctTypeInfo = acctTypeInfoMapper.selectById(acctTypeId);

            if (acctTypeInfo == null || acctTypeInfo.getFixedAcctId() == null || StringUtils.isBlank(acctTypeInfo.getFixedAcctName())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "对应账户分类下的锚定账户未设置，请设置后再补录");
            }
        }

        //转账记录
        EnterOrderTransferRecordRespVo transferRecord = new EnterOrderTransferRecordRespVo();
        transferRecord.setId(IdUtil.getSnowflake().nextId());
        transferRecord.setTransactionTime(reqVo.getTranTime());
        transferRecord.setType(typeEnum.getName());

        //充值时打款账户信息找锚定账户，退款时收款账户信息找锚定账户
        transferRecord.setPayAccountName(typeEnum != TransferTypeEnum.RECHARGE ? advertiserNameMap.get(reqVo.getTranOutAdvId()) : acctTypeInfo.getFixedAcctName());
        transferRecord.setPayAccountId(typeEnum != TransferTypeEnum.RECHARGE ? reqVo.getTranOutAdvId().toString() : acctTypeInfo.getFixedAcctId().toString());
        transferRecord.setReceiveAccountName(typeEnum != TransferTypeEnum.REFUND ? advertiserNameMap.get(reqVo.getTranInAdvId()) : acctTypeInfo.getFixedAcctName());
        transferRecord.setReceiveAccountId(typeEnum != TransferTypeEnum.REFUND ? reqVo.getTranInAdvId().toString() : acctTypeInfo.getFixedAcctId().toString());
        transferRecord.setAmount(new BigDecimal(reqVo.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        //transferRecord.setCapitalType(OceanTransferCapitalTypeEnum.getByType(queryTargetRecord.getCapitalType()).getName());
        transferRecord.setCustName(customerInfo.getCustName());
        transferRecord.setCustId(customerInfo.getId());
        transferRecord.setResponName(sysUser != null ? sysUser.getUserName() : null);
        transferRecord.setTransferStatus(OceanTransferStatusEnum.TRANSFER_SUCCESS.getName());
        transferRecord.setAgentId(reqVo.getAgentId());
        transferRecord.setPayVoucher(reqVo.getPayVoucher());
        //目标账户id，1:N的N 用于前端标记是哪条记录
        transferRecord.setTargetAccountId(transferRecord.getPayAccountId().concat("-").concat(transferRecord.getReceiveAccountId()));
        //查询明细项（正常是取收款账户 但是退款时收款账户是锚定账户 所以这里取打款账户）
        Long advertiserId = typeEnum == TransferTypeEnum.REFUND ? Long.valueOf(transferRecord.getPayAccountId()) : Long.valueOf(transferRecord.getReceiveAccountId());
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = this.buildDetails(typeEnum, reqVo.getCustId(), advertiserId, corporateId, transferRecord, reqVo.getCustomerReserveId(), new HashMap<>(), 2);
        transferRecord.setChildren(transactionDetailList);

        enterOrderRespVo.setType(typeEnum.getType());
        enterOrderRespVo.setTransferSerial(reqVo.getTransferSerial());
        enterOrderRespVo.setTransferRecordList(new ArrayList<EnterOrderTransferRecordRespVo>() {{
            add(transferRecord);
        }});
        return enterOrderRespVo;
    }*/

    /*@Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveTransRecordBySecond(SaveTransRecordBySecondReqVo param, Long corporateId) {

        QueryTransferInfoBySecondReqVo reqVo = new QueryTransferInfoBySecondReqVo();
        reqVo.setTransferType(param.getTransferType());
        reqVo.setTransferSerial(param.getTransferSerial());
        reqVo.setCustId(param.getCustId());
        reqVo.setAgentId(param.getAgentId());
        reqVo.setTranInAdvId(param.getTranInAdvId());
        reqVo.setTranOutAdvId(param.getTranOutAdvId());
        reqVo.setAmount(param.getAmount());
        reqVo.setTranTime(param.getTranTime());
        reqVo.setCustomerReserveId(param.getCustomerReserveId());
        reqVo.setPayVoucher(param.getPayVoucher());
        reqVo.setCorporateId(param.getCorporateId());

        EnterOrderRespVo enterOrderRespVo = this.queryTransferInfoBySecond(reqVo, corporateId);
        if (enterOrderRespVo == null || enterOrderRespVo.getErrorType() != null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易记录表已存在同转账编号的交易记录");
        }

        EnterOrderTransferRecordRespVo transferRecordRespVo = enterOrderRespVo.getTransferRecordList().get(0);

        //目标账户id
        String targetAccountId = transferRecordRespVo.getTargetAccountId();

        SaveTransRecordReqVo saveTransRecordReqVo = new SaveTransRecordReqVo();

        //获取广告账户类别
        TransferTypeEnum typeEnum = TransferTypeEnum.getByCode(reqVo.getTransferType());
        Long advertiserId = typeEnum == TransferTypeEnum.RECHARGE ? param.getTranInAdvId() : param.getTranOutAdvId();
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoService.getOne(new LambdaQueryWrapper<AdvertiserAcctInfo>().eq(AdvertiserAcctInfo::getAdvertiserId, advertiserId));
        String acctId = acctTypeInfoMapper.selectById(advertiserAcctInfo.getAcctTypeId()).getAcctId();
        saveTransRecordReqVo.setAcctId(Long.valueOf(acctId));
        saveTransRecordReqVo.setTransferSerial(param.getTransferSerial());
        saveTransRecordReqVo.setTransferType(param.getTransferType());
        saveTransRecordReqVo.setChangeFundAccount(param.getChangeFundAccount());
        saveTransRecordReqVo.setFundAccountId(param.getCustomerReserveId());
        saveTransRecordReqVo.setPointReqVoListMap(param.getPointReqVoListMap());

        //参数转换
        paramFitter(saveTransRecordReqVo, enterOrderRespVo.getType(), targetAccountId);

        //执行数据入库
        TransRecordService proxy = (TransRecordService) AopContext.currentProxy();
        proxy.executeSaveRecord(transferRecordRespVo, saveTransRecordReqVo, enterOrderRespVo.getType(), corporateId);
        return true;
    }*/

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSupplementOrder(String id) {
        TransRecord transRecord = baseMapper.selectById(id);
        if (transRecord == null || transRecord.getOrderType() != 2) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "非补录订单不支持删除");
        }

        if (transRecord.getChangeReserve() == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "旧的历史订单不支持删除");
        }

        TransRecordService proxy = (TransRecordService) AopContext.currentProxy();

        // 1、判断关联的充值单有没有被退款
        if (transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType() || transRecord.getTranType() == TransferTypeEnum.TRANS.getType()) {
            Long count = transRecordDetailMapper.selectCount(new LambdaQueryWrapper<TransRecordDetail>().eq(TransRecordDetail::getTranOutId, transRecord.getTransNo()));
            if (count > 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该充值单已退款，无法删除");
            }
        }

        // 2、不改变时资金余额时，删除记录就行
        if (transRecord.getChangeReserve() == 0) {
            //删除交易记录、交易明细
            return proxy.deleteByRecordId(id);
        }

        // 3、判断资金账户是否被删
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>()
                .eq(CustomerReserveAcctTranDetail::getTranNo, transRecord.getId()));
        if (customerReserveAcctTranDetail == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到相关资金变更记录，无法删除");
        }

        // 4、金额为0时不处理（转账时才有这种情况）
        if (customerReserveAcctTranDetail.getTranAmount().compareTo(BigDecimal.ZERO) == 0) {
            //删除交易记录、交易明细
            return proxy.deleteByRecordId(id);
        }

        // 5、判断资金账户是否被删
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(transRecord.getCustomerReserveId());
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单对应的资金账户不存在，无法删除");
        }

        //交易金额
        // “正数”时为退款单|转账退回  ——>  需要进行扣款操作
        // “负数”时为充值单|转账扣除  ——>  需要进行加款操作
        BigDecimal tranAmount = customerReserveAcctTranDetail.getTranAmount();

        // 6、进行实际加款或者扣款
        if (tranAmount.compareTo(BigDecimal.ZERO) > 0) {

            // 7、进行扣款操作时，需要判断资金账户余额够不够

            //资金账户可用金额
            GetReserveAmoutRespVo actualEffectiveAmount = reserveAcctCalculateService.getActualEffectiveAmount(customerReserveAcct.getId());
            //可用金额（垫款不可用时，可用总金额减去垫款额度）
            BigDecimal effectiveAmount = actualEffectiveAmount.getIsAvailableAdvances() ? actualEffectiveAmount.getAvailableAmout() : actualEffectiveAmount.getAvailableAmout().subtract(actualEffectiveAmount.getAvailableAdvances());
            if (effectiveAmount.compareTo(tranAmount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单对应的资金账户余额不足，无法删除");
            }
            //实际扣款
            reserveAcctCalculateService.reduceTotalAmount(customerReserveAcct.getId(), tranAmount, id, ReserveTranType.REMOVE_ORDER.getCode(), false);
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(tranAmount.abs());
            customerBill.setTruthAmount(tranAmount);
            customerBill.setTranId(String.valueOf(id));
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        } else {
            //实际加款
            reserveAcctCalculateService.incrTotalAmount(customerReserveAcct.getId(), tranAmount.abs(), id, ReserveTranType.REMOVE_ORDER.getCode());
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(tranAmount.abs());
            customerBill.setTruthAmount(tranAmount.abs());
            customerBill.setTranId(String.valueOf(id));
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_ORDER_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        //删除交易记录、交易明细
        return proxy.deleteByRecordId(id);
    }

    @Override
    public Boolean deleteByRecordId(String id) {
        //删除交易明细
        int b1 = transRecordDetailMapper.delete(new LambdaQueryWrapper<TransRecordDetail>()
                .eq(TransRecordDetail::getTranId, id));

        //删除交易记录
        int b2 = baseMapper.deleteById(id);
        return b1 > 0 && b2 > 0;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateSuccess(UpdateTransferStatusReqVo reqVo) {
        if (StringUtils.isBlank(reqVo.getId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "记录id为空");
        }
        if (StringUtils.isBlank(reqVo.getTransNo())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易编号为空");
        }
        if (StringUtils.isBlank(reqVo.getTranVoucher())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易凭证为空");
        }
        TransRecord transRecord = this.baseMapper.selectById(reqVo.getId());
        if (transRecord == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "记录id错误");
        }
        //如果不是交易中状态，则不能修改
        if (transRecord.getTranStatus() != TransferStatusEnum.TRANSFER_ING.getStatus()) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单不是交易中的状态");
        }
        //充值
        if (transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType()) {
            //返点政策
            BigDecimal rebatePolicy = transRecord.getRebatePolicy();
            //返点类型
            String rebateTypeName = transRecord.getRebateTypeName();
            //交易金额
            BigDecimal amount = transRecord.getAmount();
            //返点金额
            BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);

            //资金账户余额判断
            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(transRecord.getCustomerReserveId());
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
            }
            if (customerReserveAcct.getFrozenAmount().compareTo(rebateAmount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "冻结金额不足，无法修改");
            }
            //查询广告账户
            List<Long> advertiserIds = new ArrayList<>();
            advertiserIds.add(transRecord.getTranInAdvId());
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = advertiserAcctInfoService.queryByAdvId(advertiserIds, reqVo.getCorporateId(), transRecord.getTranType());
            if (CollectionUtils.isEmpty(advInfoMap) && !advInfoMap.containsKey(String.valueOf(transRecord.getTranInAdvId()))) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户不存在");
            }
            //查询返点
            List<QueryRebateInfoReqVo> queryRebateInfoReqList = new ArrayList<>();
            GetAdvertiserInfoRespVo advInfo = advInfoMap.get(String.valueOf(transRecord.getTranInAdvId()));
            //获取广告账户返点
            QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
            queryRebateInfoReqVo.setCustId(advInfo.getCustId());
            queryRebateInfoReqVo.setAcctTypeId(advInfo.getAcctTypeId());
            queryRebateInfoReqVo.setAgentId(advInfo.getAgentId());
            queryRebateInfoReqVo.setSystemTagId(advInfo.getSystemTagId());
            queryRebateInfoReqVo.setFirstIndustryId(advInfo.getFirstIndustryId());
            queryRebateInfoReqVo.setSecondIndustryId(advInfo.getSecondIndustryId());
            queryRebateInfoReqVo.setDistributionModeId(advInfo.getDistributionModeId());
            queryRebateInfoReqVo.setAdvertiserId(Long.parseLong(advInfo.getAdvertiserId()));
            queryRebateInfoReqList.add(queryRebateInfoReqVo);
            Map<String, GetRebateInfoRespVo> rebateInfoMap = rebateInfoService.queryRebateInfo(queryRebateInfoReqList);
            if (CollectionUtils.isEmpty(rebateInfoMap)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未查询到返点");
            }
            GetRebateInfoRespVo rebateInfo = rebateInfoMap.get(String.valueOf(transRecord.getTranInAdvId()));
            if (rebateInfo == null){
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未查询到返点");
            }

            //修改交易记录
            TransRecord updateTransRecord = new TransRecord();
            updateTransRecord.setId(reqVo.getId());
            updateTransRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
            updateTransRecord.setTransNo(reqVo.getTransNo());
            updateTransRecord.setTranVoucher(reqVo.getTranVoucher());
            updateTransRecord.setRebateAmount(rebateAmount.negate());
            updateTransRecord.setTruthAmount(amount);
            this.baseMapper.updateById(updateTransRecord);

            //新增交易详细
            TransRecordDetail transRecordDetail = new TransRecordDetail();
            transRecordDetail.setCustId(transRecord.getCustId());
            transRecordDetail.setTransNo(reqVo.getTransNo());
            transRecordDetail.setAdvertiserId(transRecord.getTranInAdvId());
            transRecordDetail.setAdvertiserName(transRecord.getTranInAdvName());
            transRecordDetail.setAcctTypeId(transRecord.getAcctTypeId());
            transRecordDetail.setAcctTypeName(transRecord.getAcctTypeName());
            transRecordDetail.setCustomerReserveId(transRecord.getCustomerReserveId());
            transRecordDetail.setCustomerReserveName(customerReserveAcct.getName());
            transRecordDetail.setAgentId(transRecord.getAgentId());
            transRecordDetail.setAgentName(advInfo.getAgentName());
            transRecordDetail.setAmount(amount);
            transRecordDetail.setSystemTagId(advInfo.getSystemTagId());
            transRecordDetail.setSystemTagName(advInfo.getSystemTagName());
            transRecordDetail.setIndustryClassId(rebateInfo.getIndustryTypeId());
            transRecordDetail.setIndustryClassName(rebateInfo.getIndustryTypeName());
            transRecordDetail.setRebateAmount(rebateAmount);
            transRecordDetail.setRebatePolicy(rebatePolicy);
            transRecordDetail.setRebateTypeName(rebateTypeName);
            transRecordDetail.setTranType(transRecord.getTranType());
            transRecordDetail.setTranTime(new Date());
            transRecordDetail.setTranId(transRecord.getId());
            transRecordDetail.setPlatformName("巨量引擎");
            transRecordDetailMapper.insert(transRecordDetail);
            //执行资金账户扣款逻辑
            reserveAcctCalculateService.reduceTotalAmount(transRecord.getCustomerReserveId(), rebateAmount.abs(), reqVo.getId(), ReserveTranType.ADV_RECHARGE.getCode(), true);

            //添加对账单
            CustomerBill bill = new CustomerBill();
            bill.setTranContent(BillType.ADV_RECHARGE.getDesc());
            bill.setTranCode(BillType.ADV_RECHARGE.getCode());
            bill.setTranOutId(String.valueOf(transRecord.getTranOutAdvId()));
            bill.setTranOutName(transRecord.getTranOutAdvName());
            bill.setReserveFundId(transRecord.getCustomerReserveId());
            bill.setTranAmount(transRecord.getAmount());
            bill.setTranInId(String.valueOf(transRecord.getTranInAdvId()));
            bill.setTranInName(transRecord.getTranInAdvName());
            bill.setTruthAmount(rebateAmount.negate());
            bill.setTranId(transRecord.getId());
            bill.setTranNo(reqVo.getTransNo());
            bill.setTranTime(new Date());
            bill.setCustId(transRecord.getCustId());
            bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBillMapper.insert(bill);
        } else if (transRecord.getTranType() == TransferTypeEnum.REFUND.getType()) {
            Long accountId = transRecord.getTranOutAdvId();
            //查询广告账户
            List<Long> advertiserIds = new ArrayList<>();
            advertiserIds.add(accountId);
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = advertiserAcctInfoService.queryByAdvId(advertiserIds, reqVo.getCorporateId(), transRecord.getTranType());
            if (CollectionUtils.isEmpty(advInfoMap)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户不存在");
            }
            GetAdvertiserInfoRespVo advInfo = advInfoMap.get(String.valueOf(accountId));
            Map<String, List<GetAdvRechargeRespVo>> advRechargeMap = queryAdvRechagreList(advertiserIds, transRecord.getAgentId());
            if (CollectionUtils.isEmpty(advRechargeMap)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户退款未查询到充值记录的返点");
            }
            List<GetAdvRechargeRespVo> advRechargeList = advRechargeMap.get(String.valueOf(accountId));
            BigDecimal transferOutAmount = transRecord.getAmount();
            List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
            for (GetAdvRechargeRespVo respVo : advRechargeList) {
                Map<String, Object> transferOutDetailMap = new HashMap<>();
                if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                    continue;
                } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                    //可转金额 = 返点前金额 - 已退总金额
                    BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                    if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                        continue;
                    }
                    // 如果转出金额大于可转金额
                    if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                        transferOutDetailMap.put("amount", canRefundAmount);
                        transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                        transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                        transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                        transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                        transferOutDetailMap.put("custId", respVo.getCustId());
                        transferOutDetailMap.put("id", respVo.getId());
                        transferOutDetailMap.put("transNo", respVo.getTransNo());
                        transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                        transferOutRefundDetailList.add(transferOutDetailMap);
                        continue;
                    } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                        // 如果转出金额小于等于可转金额
                        transferOutDetailMap.put("amount", transferOutAmount);
                        transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                        transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                        transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                        transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                        transferOutDetailMap.put("custId", respVo.getCustId());
                        transferOutDetailMap.put("id", respVo.getId());
                        transferOutDetailMap.put("transNo", respVo.getTransNo());
                        transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                        transferOutRefundDetailList.add(transferOutDetailMap);
                        break;
                    }
                } else {
                    log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                    continue;
                }
            }
            List<TransRecordDetail> transRecordDetailList = new ArrayList<>();
            BigDecimal transferOutReturnAmount = new BigDecimal(0);
            for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                String tranOutId = (String) transferOutRefundDetailMap.get("id");
                String transNo = (String) transferOutRefundDetailMap.get("transNo");
                String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                String custId = (String) transferOutRefundDetailMap.get("custId");
                BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                TransRecordDetail transferOutDetail = new TransRecordDetail();
                transferOutDetail.setTranOutId(transNo);
                transferOutDetail.setRebatePolicy(rebatePolicy);
                transferOutDetail.setRebateTypeName(rebateTypeName);
                transferOutDetail.setAmount(amount);
                transferOutDetail.setRebateAmount(pointAmount);
                transferOutDetail.setCustomerReserveId(customerReserveId);
                transferOutDetail.setCustomerReserveName(customerReserveName);
                transferOutDetail.setCustId(custId);
                transferOutDetail.setAdvertiserId(accountId);
                transferOutDetail.setAdvertiserName(advInfo.getAdvertiserName());
                transferOutDetail.setSystemTagName(advInfo.getSystemTagName());
                transferOutDetail.setSystemTagId(advInfo.getSystemTagId());
                transferOutDetail.setAcctTypeId(advInfo.getAcctTypeId());
                transferOutDetail.setIndustryClassName(advInfo.getIndustryTypeName());
                transferOutDetail.setIndustryClassId(advInfo.getIndustryTypeId());
                transferOutDetail.setAgentName(advInfo.getAgentName());
                transferOutDetail.setAgentId(advInfo.getAgentId());
                transferOutDetail.setPlatformName(advInfo.getPlatformName());
                transferOutDetail.setTranId(transRecord.getId());
                transferOutDetail.setTranType(TransferTypeEnum.REFUND.getType());
                transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
                transRecordDetailList.add(transferOutDetail);
            }
            TransRecord updateTransRecord = new TransRecord();
            updateTransRecord.setId(reqVo.getId());
            updateTransRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
            updateTransRecord.setTransNo(reqVo.getTransNo());
            updateTransRecord.setTranVoucher(reqVo.getTranVoucher());
            updateTransRecord.setRebateAmount(transferOutReturnAmount);
            updateTransRecord.setTruthAmount(transRecord.getAmount());
            this.baseMapper.updateById(updateTransRecord);
            if (!CollectionUtils.isEmpty(transRecordDetailList)) {
                transRecordDetailMapper.insert(transRecordDetailList);
            }
            //执行资金账户加款逻辑
            reserveAcctCalculateService.incrTotalAmount(transRecord.getCustomerReserveId(), transferOutReturnAmount.abs(), reqVo.getId(), ReserveTranType.REFUND_RESERVE.getCode());
            //添加对账单
            CustomerBill bill = new CustomerBill();
            bill.setTranContent(BillType.REFUND_RESERVE.getDesc());
            bill.setTranCode(BillType.REFUND_RESERVE.getCode());
            bill.setTranOutId(String.valueOf(transRecord.getTranOutAdvId()));
            bill.setTranOutName(transRecord.getTranOutAdvName());
            bill.setReserveFundId(transRecord.getCustomerReserveId());
            bill.setTranAmount(transRecord.getAmount());
            bill.setTranInId(String.valueOf(transRecord.getTranInAdvId()));
            bill.setTranInName(transRecord.getTranInAdvName());
            bill.setTruthAmount(transRecord.getAmount());
            bill.setTranId(transRecord.getId());
            bill.setTranNo(reqVo.getTransNo());
            bill.setTranTime(new Date());
            bill.setCustId(transRecord.getCustId());
            bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBillMapper.insert(bill);
        } else if (transRecord.getTranType() == TransferTypeEnum.TRANS.getType()) {
            Long transferOutId = transRecord.getTranOutAdvId();
            Long transferInId = transRecord.getTranInAdvId();
            List<Long> advertiserIds = new ArrayList<>();
            advertiserIds.add(transferOutId);
            advertiserIds.add(transferInId);
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = advertiserAcctInfoService.queryByAdvId(advertiserIds, reqVo.getCorporateId(), transRecord.getTranType());
            if (CollectionUtils.isEmpty(advInfoMap)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取转出转入广告账户信息失败");
            }

            GetAdvertiserInfoRespVo transferOutInfo = advInfoMap.get(transferOutId.toString());
            GetAdvertiserInfoRespVo transferInInfo = advInfoMap.get(transferInId.toString());
            List<QueryRebateInfoReqVo> queryRebateInfoReqList = new ArrayList<>();
            //获取转出广告账户返点
            QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
            queryRebateInfoReqVo.setCustId(transferInInfo.getCustId());
            queryRebateInfoReqVo.setAcctTypeId(transferInInfo.getAcctTypeId());
            queryRebateInfoReqVo.setAgentId(transferInInfo.getAgentId());
            queryRebateInfoReqVo.setSystemTagId(transferInInfo.getSystemTagId());
            queryRebateInfoReqVo.setFirstIndustryId(transferInInfo.getFirstIndustryId());
            queryRebateInfoReqVo.setSecondIndustryId(transferInInfo.getSecondIndustryId());
            queryRebateInfoReqVo.setDistributionModeId(transferInInfo.getDistributionModeId());
            queryRebateInfoReqVo.setAdvertiserId(Long.parseLong(transferInInfo.getAdvertiserId()));
            queryRebateInfoReqList.add(queryRebateInfoReqVo);
            Map<String, GetRebateInfoRespVo> rebateInfoMap = rebateInfoService.queryRebateInfo(queryRebateInfoReqList);
            if (CollectionUtils.isEmpty(rebateInfoMap) && rebateInfoMap.containsKey(transferInId.toString())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未查询到返点");
            }
            GetRebateInfoRespVo rebateInfo = rebateInfoMap.get(transferInId.toString());
            TransRecordDetail transferInDetail = new TransRecordDetail();
            transferInDetail.setCustId(transferInInfo.getCustId());
            transferInDetail.setAdvertiserId(transferInId);
            transferInDetail.setAdvertiserName(transferInInfo.getAdvertiserName());
            transferInDetail.setSystemTagId(transferInInfo.getSystemTagId());
            transferInDetail.setSystemTagName(transferInInfo.getSystemTagName());
            transferInDetail.setAcctTypeName(transferInInfo.getAcctTypeName());
            transferInDetail.setTranId(reqVo.getId());
            transferInDetail.setAgentName(transferInInfo.getAgentName());
            transferInDetail.setAgentId(transferInInfo.getAgentId());
            transferInDetail.setIndustryClassName(rebateInfo.getIndustryTypeName());
            transferInDetail.setIndustryClassId(rebateInfo.getIndustryTypeId());
            transferInDetail.setPlatformName("巨量引擎");
            transferInDetail.setAmount(transRecord.getAmount());
            transferInDetail.setAcctTypeId(transferInInfo.getAcctTypeId());
            transferInDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(transRecord.getCustomerReserveId());
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取资金账户信息失败");
            }
            BigDecimal transferInRebateAmount = null;
            BigDecimal transferInRebatePolicy = null;
            String transferInRebateName = null;
            if (customerReserveAcct.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                transferInRebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPublicPolicy(), transRecord.getAmount());
                transferInRebatePolicy = rebateInfo.getPublicPolicy();
                transferInRebateName = rebateInfo.getRebateTypeName();
            } else {
                transferInRebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPrivatePolicy(), transRecord.getAmount());
                transferInRebatePolicy = rebateInfo.getPrivatePolicy();
                transferInRebateName = rebateInfo.getRebateTypeName();
            }
            transferInDetail.setRebateAmount(transferInRebateAmount);
            transferInDetail.setRebatePolicy(transferInRebatePolicy);
            transferInDetail.setRebateTypeName(transferInRebateName);
            transferInDetail.setCustomerReserveId(transRecord.getCustomerReserveId());
            transferInDetail.setCustomerReserveName(customerReserveAcct.getName());
            transferInDetail.setIndustryClassName(transferInInfo.getIndustryTypeName());
            transferInDetail.setIndustryClassId(transferInInfo.getIndustryTypeId());

            List<Long> transferOutIds = new ArrayList<>();
            transferOutIds.add(transferOutId);
            Map<String, List<GetAdvRechargeRespVo>> advRechargeMap = queryAdvRechagreList(transferOutIds, transRecord.getAgentId());
            List<GetAdvRechargeRespVo> advRechargeList = advRechargeMap.get(transferOutId.toString());

            BigDecimal transferOutAmount = transRecord.getAmount();
            List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
            for (GetAdvRechargeRespVo respVo : advRechargeList) {
                Map<String, Object> transferOutDetailMap = new HashMap<>();
                if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                    continue;
                } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                    //可转金额 = 返点前金额 - 已退总金额
                    BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                    if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                        continue;
                    }
                    // 如果转出金额大于可转金额
                    if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                        transferOutDetailMap.put("amount", canRefundAmount);
                        transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                        transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                        transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                        transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                        transferOutDetailMap.put("custId", respVo.getCustId());
                        transferOutDetailMap.put("id", respVo.getId());
                        transferOutDetailMap.put("transNo", respVo.getTransNo());
                        transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                        transferOutRefundDetailList.add(transferOutDetailMap);
                        respVo.setRefundAmount(respVo.getAmount());
                        continue;
                    } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                        // 如果转出金额小于等于可转金额
                        transferOutDetailMap.put("amount", transferOutAmount);
                        transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                        transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                        transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                        transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                        transferOutDetailMap.put("custId", respVo.getCustId());
                        transferOutDetailMap.put("id", respVo.getId());
                        transferOutDetailMap.put("transNo", respVo.getTransNo());
                        transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                        transferOutRefundDetailList.add(transferOutDetailMap);
                        respVo.setRefundAmount(respVo.getRefundAmount().add(transferOutAmount));
                        break;
                    }
                } else {
                    log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                    continue;
                }
            }
            List<TransRecordDetail> transferOutDetailList = new ArrayList<>();
            BigDecimal transferOutRebateAmount = new BigDecimal(0);
            for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                String tranOutId = (String) transferOutRefundDetailMap.get("id");
                String transNo = (String) transferOutRefundDetailMap.get("transNo");
                String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                TransRecordDetail transferOutDetail = new TransRecordDetail();
                BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                transferOutDetail.setTranOutId(transNo);
                transferOutDetail.setTranId(reqVo.getId());
                transferOutDetail.setRebatePolicy(rebatePolicy);
                transferOutDetail.setRebateTypeName(rebateTypeName);
                transferOutDetail.setAmount(amount);
                transferOutDetail.setRebateAmount(pointAmount);
                transferOutDetail.setCustomerReserveId(customerReserveId);
                transferOutDetail.setCustomerReserveName(customerReserveName);
                transferOutDetail.setCustId((String) transferOutRefundDetailMap.get("custId"));
                transferOutDetail.setAdvertiserId(transferOutId);
                transferOutDetail.setAdvertiserName(transferOutInfo.getAdvertiserName());
                transferOutDetail.setSystemTagName(transferOutInfo.getSystemTagName());
                transferOutDetail.setSystemTagId(transferOutInfo.getSystemTagId());
                transferOutDetail.setAcctTypeId(transferOutInfo.getAcctTypeId());
                transferOutDetail.setAcctTypeName(transferOutInfo.getAcctTypeName());
                transferOutDetail.setIndustryClassName(transferOutInfo.getIndustryTypeName());
                transferOutDetail.setIndustryClassId(transferOutInfo.getIndustryTypeId());
                transferOutDetail.setAgentName(transferOutInfo.getAgentName());
                transferOutDetail.setAgentId(transferOutInfo.getAgentId());
                transferOutDetail.setPlatformName(transferOutInfo.getPlatformName());
                transferOutDetail.setTranType(TransferTypeEnum.REFUND.getType());
                transferOutRebateAmount = transferOutRebateAmount.add(pointAmount);
                transferOutDetailList.add(transferOutDetail);
            }
            CustomerBill bill = new CustomerBill();
            TransRecord updateTransRecord = new TransRecord();
            updateTransRecord.setId(reqVo.getId());
            updateTransRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
            updateTransRecord.setTransNo(reqVo.getTransNo());
            updateTransRecord.setTranVoucher(reqVo.getTranVoucher());
            updateTransRecord.setTruthAmount(transRecord.getAmount());
            if (transferOutRebateAmount.compareTo(transferInRebateAmount) >= 0) {
                updateTransRecord.setRebateAmount(transferOutRebateAmount.subtract(transferInRebateAmount));
                bill.setTranContent(BillType.TRANS_RESERVE.getDesc());
                bill.setTranCode(BillType.TRANS_RESERVE.getCode());
            } else {
                updateTransRecord.setRebateAmount(transferInRebateAmount.subtract(transferOutRebateAmount));
                bill.setTranContent(BillType.TRANS_SUPPLY.getDesc());
                bill.setTranCode(BillType.TRANS_SUPPLY.getCode());
            }
            this.baseMapper.updateById(updateTransRecord);

            List<TransRecordDetail> transRecordDetailList = new ArrayList<>();
            transRecordDetailList.add(transferInDetail);
            transRecordDetailList.addAll(transferOutDetailList);
            transRecordDetailMapper.insert(transRecordDetailList);
            if (transferOutRebateAmount.compareTo(transferInRebateAmount) > 0) {
                BigDecimal amount = transferOutRebateAmount.subtract(transferInRebateAmount);
                //执行资金账户加款逻辑
                reserveAcctCalculateService.incrTotalAmount(transRecord.getCustomerReserveId(), amount, reqVo.getId(), ReserveTranType.TRANS_RESERVE.getCode());
            } else if (transferOutRebateAmount.compareTo(transferInRebateAmount) == 0) {
                CustomerReserveAcctTranDetail customerReserveAcctTranDetail = reserveAcctCalculateService.buildTranDetail(customerReserveAcct, BigDecimal.ZERO, reqVo.getId(), ReserveTranType.TRANS_RESERVE.getCode(), "无");
                customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
            } else if (transferOutRebateAmount.compareTo(transferInRebateAmount) < 0) {
                //如果转款账户返点后的金额小于收款方返点后的金额，则资金账户需要扣减 收款方返点后的金额减去转账账户返点后的 金额 ，
                BigDecimal amount = transferOutRebateAmount.subtract(transferInRebateAmount);
                //执行资金账户扣款逻辑
                reserveAcctCalculateService.reduceTotalAmount(transRecord.getCustomerReserveId(), amount, reqVo.getId(), ReserveTranType.TRANS_SUPPLY.getCode(), true);
            }

            bill.setTranOutId(String.valueOf(transRecord.getTranOutAdvId()));
            bill.setTranOutName(transRecord.getTranOutAdvName());
            bill.setReserveFundId(transRecord.getCustomerReserveId());
            bill.setTranAmount(transRecord.getAmount());
            bill.setTranInId(String.valueOf(transRecord.getTranInAdvId()));
            bill.setTranInName(transRecord.getTranInAdvName());
            bill.setTranId(transRecord.getId());
            bill.setTranNo(reqVo.getTransNo());
            bill.setTranTime(new Date());
            bill.setCustId(transRecord.getCustId());
            bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBillMapper.insert(bill);
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateFail(String id, String reason, Long corporateId) {
        try {
            TransRecord transRecord = this.baseMapper.selectById(id);
            TransRecord updateRecord = new TransRecord();
            updateRecord.setId(id);
            updateRecord.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateRecord.setReason(reason);
            updateRecord.setTranTime(new Date());
            transRecordMapper.updateById(updateRecord);
            if ((transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType() || transRecord.getTranType() == TransferTypeEnum.TRANS.getType()) && !StringUtils.isBlank(transRecord.getCustomerReserveId())) {
                //更新冻结金额 = 冻结金额 - 充值金额
                reserveAcctCalculateService.toFrozen(transRecord.getCustomerReserveId(), transRecord.getRebateAmount().negate(), null, null, false);
//                    customerReserveAcctMapper.updateReduceFrozenAmount(reqVo.getCustomerReserveId(), reqVo.getRebateAmount());
            }
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("交易失败，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}
