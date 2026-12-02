package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import com.semple.manager.base.enums.AdvancesTypeEnum;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.CustomerReserveAcctService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddCustomerReserveAcctReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.DateUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName CustomerReserveAcctServiceImpl
 * @Description 客户备款账户service
 * @Author aofaming
 * @Date 2024/7/26 17:27
 * @Version 1.0
 */
@Service
@Slf4j
public class CustomerReserveAcctServiceImpl extends ServiceImpl<CustomerReserveAcctMapper, CustomerReserveAcct> implements CustomerReserveAcctService {


    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;


    @Autowired
    private CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;

    @Autowired
    private AdvancesApprovalMapper advancesApprovalMapper;

    @Autowired
    private AdvancesDelayApprovalMapper advancesDelayApprovalMapper;



    @Autowired(required = true)
    private HttpServletRequest request;


    @Autowired
    private CustomerPayAcctMapper customerPayAcctMapper;

    @Autowired
    private ReserveAcctCalculateService reserveAcctCalculateService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addCustomerReserveAcct(AddCustomerReserveAcctReqVo reqVo) {
        CustomerReserveAcct customerReserveAcct = new CustomerReserveAcct();
        customerReserveAcct.setCustId(reqVo.getCustId());
        customerReserveAcct.setBusinessType(reqVo.getBusinessType());
        customerReserveAcct.setName(reqVo.getName());
        LambdaQueryWrapper<CustomerReserveAcct> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(CustomerReserveAcct::getName, customerReserveAcct.getName());
        queryWrapper.eq(CustomerReserveAcct::getDeleted, BaseConstant.ENABLE);
        if (customerReserveAcctMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "备款名称已存在");
        }
        LambdaQueryWrapper<CustomerReserveAcct> qWrapper = new LambdaQueryWrapper();
        qWrapper.eq(CustomerReserveAcct::getDeleted, BaseConstant.ENABLE);
        qWrapper.eq(CustomerReserveAcct::getCustId, reqVo.getCustId());
        qWrapper.eq(CustomerReserveAcct::getBusinessType, reqVo.getBusinessType());
        if (customerReserveAcctMapper.selectCount(qWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "该客户的备款类型重复，请确认后再添加");
        }
        customerReserveAcct.setReserveAmount(BigDecimal.ZERO);
        customerReserveAcct.setUsedAdvancesAmount(BigDecimal.ZERO);
        customerReserveAcct.setFrozenAmount(BigDecimal.ZERO);
        customerReserveAcct.setCreateBy(request.getHeader("userId"));
        try {
            customerReserveAcctMapper.insert(customerReserveAcct);
            CustomerReserveAcctTranDetail customerReserveAcctTranDetail = new CustomerReserveAcctTranDetail();
            customerReserveAcctTranDetail.setReserveFundId(customerReserveAcct.getId());
            customerReserveAcctTranDetail.setReserveBalance(BigDecimal.ZERO);
            customerReserveAcctTranDetail.setTranAmount(BigDecimal.ZERO);
            customerReserveAcctTranDetail.setTotalAmount(BigDecimal.ZERO);
            customerReserveAcctTranDetail.setAdvancesUsedAmount(BigDecimal.ZERO);
            customerReserveAcctTranDetail.setReserveModifiedAmount(BigDecimal.ZERO);
            customerReserveAcctTranDetail.setAdvancesModifiedAmount(BigDecimal.ZERO);
            customerReserveAcctTranDetail.setTranType(ReserveTranType.INIT.getCode());
            customerReserveAcctTranDetail.setCreateBy(request.getHeader("userId"));
            return customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
        } catch (Exception e) {
            log.error("添加客户备款异常，异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public int updateName(String id, String name) {
        CustomerReserveAcct customerReserveAcct = new CustomerReserveAcct();
        customerReserveAcct.setId(id);
        customerReserveAcct.setName(name);
        customerReserveAcct.setUpdateBy(request.getHeader("userId"));
        customerReserveAcct.setUpdateTime(new Date());
        LambdaQueryWrapper<CustomerReserveAcct> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(CustomerReserveAcct::getName, customerReserveAcct.getName());
        queryWrapper.eq(CustomerReserveAcct::getDeleted, BaseConstant.ENABLE);
        if (customerReserveAcctMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "备款名称已存在");
        }
        return customerReserveAcctMapper.updateById(customerReserveAcct);
    }


    @Override
    @Deprecated
    @Transactional(rollbackFor = Exception.class)
    public int updatAmount(String id, BigDecimal amount) {
        /*if(amount.compareTo(BigDecimal.ZERO)<0){
            throw new BaseServiceException(ExceptionEnum.AMOUNT_ERROR);
        }
        LambdaQueryWrapper<CustomerReserveAcct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerReserveAcct::getId, id);
        wrapper.eq(CustomerReserveAcct::getDeleted, BaseConstant.ENABLE);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(wrapper);
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = new CustomerReserveAcctTranDetail();
        customerReserveAcctTranDetail.setTranAmount(amount.subtract(customerReserveAcct.getReserveAmount()));
        customerReserveAcctTranDetail.setReserveModifiedAmount(amount.subtract(customerReserveAcct.getReserveAmount()));
        CustomerReserveAcct updateCustomerReserveAcct = new CustomerReserveAcct();
        updateCustomerReserveAcct.setId(id);
        updateCustomerReserveAcct.setReserveAmount(amount.setScale(2, RoundingMode.HALF_EVEN));
        updateCustomerReserveAcct.setUpdateBy(request.getHeader("userId"));
        try {
            customerReserveAcctMapper.updateById(updateCustomerReserveAcct);

            customerReserveAcct = customerReserveAcctMapper.selectById(id);

            customerReserveAcctTranDetail.setReserveFundId(id);
            customerReserveAcctTranDetail.setReserveBalance(customerReserveAcct.getActualReserveAmount());
            customerReserveAcctTranDetail.setAdvancesUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
            customerReserveAcctTranDetail.setTotalAmount(customerReserveAcct.getActualAvailableAmount());
            customerReserveAcctTranDetail.setAdvancesModifiedAmount(BigDecimal.ZERO);
            customerReserveAcctTranDetail.setTranType(ReserveTranType.MANUAL.getCode());
            customerReserveAcctTranDetail.setCreateBy(request.getHeader("userId"));
            customerReserveAcctTranDetail.setUpdateBy(request.getHeader("userId"));
            return customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
        } catch (Exception e) {
            log.error("更新客户备款金额异常，异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }*/
        return 0;
    }

    @Override
    @Deprecated
    public int updateUsedAdvancesAmount(String id, BigDecimal amount) {
        /*LambdaQueryWrapper<CustomerReserveAcct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerReserveAcct::getId, id);
        wrapper.eq(CustomerReserveAcct::getDeleted, BaseConstant.ENABLE);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(wrapper);
        if (customerReserveAcct == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "资金账户不存在");
        }
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = new CustomerReserveAcctTranDetail();
        customerReserveAcctTranDetail.setTranAmount(amount.abs().subtract(customerReserveAcct.getUsedAdvancesAmount()));
//        customerReserveAcctTranDetail.setAdvancesModifiedAmount(amount.abs().subtract(customerReserveAcct.getUsedAdvancesAmount()));
        CustomerReserveAcct updateCustomerReserveAcct = new CustomerReserveAcct();
        updateCustomerReserveAcct.setId(id);
        updateCustomerReserveAcct.setUsedAdvancesAmount(amount.setScale(2, RoundingMode.HALF_EVEN).abs());
        updateCustomerReserveAcct.setUpdateBy(request.getHeader("userId"));
        customerReserveAcctMapper.updateById(updateCustomerReserveAcct);
        customerReserveAcctTranDetail.setReserveFundId(id);
        customerReserveAcctTranDetail.setReserveBalance(customerReserveAcct.getActualReserveAmount());
        customerReserveAcctTranDetail.setAdvancesUsedAmount(updateCustomerReserveAcct.getUsedAdvancesAmount());
        customerReserveAcctTranDetail.setTotalAmount(customerReserveAcct.getActualAvailableAmount());
        customerReserveAcctTranDetail.setReserveModifiedAmount(BigDecimal.ZERO);
        customerReserveAcctTranDetail.setTranType(ReserveTranType.MANUAL_UPDATE_ADVANCE.getCode());
        customerReserveAcctTranDetail.setCreateBy(request.getHeader("userId"));
        customerReserveAcctTranDetail.setUpdateBy(request.getHeader("userId"));
        return customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);*/
        return 0;
    }

    @Override
    public Page<QueryCustomerReserveAcctListRespVo> queryList(Long corporateId, Integer pageIndex, Integer pageSize, String custId, String reserveAcctName, String mediumId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);

        Page<QueryCustomerReserveAcctListRespVo> listRespVoPage = customerReserveAcctMapper.queryList(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), corporateId, custId, reserveAcctName, mediumId,null);
        if (CollectionUtil.isNotEmpty(listRespVoPage.getRecords())) {
            CustomerReserveAcct customerReserveAcct = null;
            for (QueryCustomerReserveAcctListRespVo record : listRespVoPage.getRecords()) {
                customerReserveAcct = BeanUtil.copyProperties(record, CustomerReserveAcct.class);
                //备款余额
                record.setReserveAmount(customerReserveAcct.getDetailReserveAmount());
                //垫款余额
                record.setUsedAdvancesAmount(customerReserveAcct.getDetailUsedAdvancesAmount());
                //可用余额 = 总金额
                record.setAvailableAmount(customerReserveAcct.getActualAvailableAmount());
                //总资产 = 备款 - 已垫款
                record.setTotalAmount(customerReserveAcct.getAvailableReserveAmount());
            }
        }
        return listRespVoPage;
    }


    @Override
    public Page<QueryCustReserveAcctTranDetailRespVo> queryTranDetailList(String id, Long corporateId, Integer pageIndex, Integer pageSize, String tranType,
                                                                          LocalDate startTime, LocalDate endTime) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailQueryWrapper = new QueryWrapper();
        customerReserveAcctTranDetailQueryWrapper.eq("t.deleted", 1).eq("t.reserve_fund_id", id)
                .orderByDesc("t.create_time").orderByDesc("t.id");
        if (StringUtils.hasLength(tranType)) {
            customerReserveAcctTranDetailQueryWrapper.eq("t.tran_type", tranType);
        }
        if (startTime != null) {
            customerReserveAcctTranDetailQueryWrapper.ge("t.create_time", DateUtils.localDateTimeToDate(startTime.atStartOfDay()));
        }
        if (endTime != null) {
            customerReserveAcctTranDetailQueryWrapper.lt("t.create_time", DateUtils.localDateTimeToDate(endTime.atTime(LocalTime.MAX)));
        }
        return customerReserveAcctTranDetailMapper.queryList(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), customerReserveAcctTranDetailQueryWrapper);
    }

    @Override
    public List<GetCustReserveAcctRespVo> getCustReserveAcct(String custId, String businessType) {
        return customerReserveAcctMapper.queryByCustId(custId, businessType);
    }

    @Override
    public GetReserveAcctRespVo getReserveAcct(String reserveId) {
        if (StringUtils.isEmpty(reserveId)) {
            return null;
        }
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(reserveId);
        GetReserveAcctRespVo getReserveAcctRespVo = new GetReserveAcctRespVo();
        BeanUtils.copyProperties(customerReserveAcct, getReserveAcctRespVo);
        return getReserveAcctRespVo;
    }

    @Override
    public GetReserveAcctRespVo getReserveAcctByRechargeId(Long advertiserId, Long agentId) {
        if (StringUtils.isEmpty(advertiserId)) {
            return null;
        }
        return customerReserveAcctMapper.getReserveAcctByRechargeId(advertiserId, agentId);
    }


    @Override
    public GetReserveAcctRespVo getSecondReserveAcctByRechargeId(Long advertiserId, Long agentId) {
        if (StringUtils.isEmpty(advertiserId)) {
            return null;
        }
        return customerReserveAcctMapper.getSecondReserveAcctByRechargeId(advertiserId, agentId);
    }

    @Override
    public GetReserveAmoutRespVo getReserveAmount(String id) {
        // 获取备款账户
        LambdaQueryWrapper<CustomerReserveAcct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerReserveAcct::getId, id).eq(CustomerReserveAcct::getDeleted, 1);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(wrapper);
        if (customerReserveAcct == null) {
            log.error("未获取到备款账户信息，id={}", id);
            return null;
        }
        BigDecimal availableAmout = customerReserveAcct.getActualAvailableAmount();
        // 获取备款账户关联的垫款信息
        LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getReserveAcctId, id)
                .eq(AdvancesApproval::getDeleted, 1)
                .eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode())
                .orderByDesc(AdvancesApproval::getCreateTime);
        List<AdvancesApproval> advancesApprovals = advancesApprovalMapper.selectList(advancesApprovalLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(advancesApprovals)) {
            // 判断垫款类型, 当为临时垫款时,需统计所有生效中的临时垫款额度
            if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
                // 判断临时垫款是否存在逾期,存在逾期,不可使用垫款额度
                LambdaQueryWrapper<AdvancesApproval> tempAdvancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
                tempAdvancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getAdvancesType, AdvancesTypeEnum.TEMPORARY.getCode())
                        .eq(AdvancesApproval::getReserveAcctId, id)
                        .eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.OVERDUE.getCode());
                Long count = advancesApprovalMapper.selectCount(tempAdvancesApprovalLambdaQueryWrapper);
                if (count == 0) {
                    // 获取所有临时垫款额度
                    LambdaQueryWrapper<AdvancesApproval> tempAdvancesApprovalLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                    tempAdvancesApprovalLambdaQueryWrapper1.eq(AdvancesApproval::getAdvancesType, AdvancesTypeEnum.TEMPORARY.getCode())
                            .eq(AdvancesApproval::getReserveAcctId, id)
                            .eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode())
                            .orderByAsc(AdvancesApproval::getCreateTime);
                    List<AdvancesApproval> temAdvancesApprovals = advancesApprovalMapper.selectList(tempAdvancesApprovalLambdaQueryWrapper1);
                    BigDecimal totalAmount = BigDecimal.ZERO;
                    for (int i = 0; i < temAdvancesApprovals.size(); i++) {
                        totalAmount = totalAmount.add(temAdvancesApprovals.get(i).getAmount());
                    }
                    availableAmout = availableAmout.add(totalAmount);
                }
            } else {
                // 不为临时垫款时,获取临时垫款额度
                LambdaQueryWrapper<AdvancesDelayApproval> advancesDelayApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
                advancesDelayApprovalLambdaQueryWrapper.eq(AdvancesDelayApproval::getAdvancesId, advancesApprovals.get(0).getId())
                        .eq(AdvancesDelayApproval::getDeleted, 1)
                        .eq(AdvancesDelayApproval::getStatus, 1)
                        .ge(AdvancesDelayApproval::getDelayReturnTime, new Date())
                        .orderByDesc(AdvancesDelayApproval::getCreateTime)
                        .last("limit 1");
                AdvancesDelayApproval advancesDelayApproval = advancesDelayApprovalMapper.selectOne(advancesDelayApprovalLambdaQueryWrapper);
                if (advancesDelayApproval != null && advancesDelayApproval.getAddAmount() != null) {
                    availableAmout = availableAmout.add(advancesApprovals.get(0).getAmount()).add(advancesDelayApproval.getAddAmount());
                } else {
                    availableAmout = availableAmout.add(advancesApprovals.get(0).getAmount());
                }
            }
        }
        GetReserveAmoutRespVo respVo = new GetReserveAmoutRespVo();
        respVo.setAvailableAmout(availableAmout);
        respVo.setId(id);
        respVo.setCustId(customerReserveAcct.getCustId());
        respVo.setName(customerReserveAcct.getName());
        return respVo;
    }

    @Override
    public BigDecimal getReserveAmount(String custId, String businessType) {
        LambdaQueryWrapper<CustomerReserveAcct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerReserveAcct::getCustId, custId).eq(CustomerReserveAcct::getBusinessType, businessType).eq(CustomerReserveAcct::getDeleted, 1);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(wrapper);
        if (customerReserveAcct == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"未获取到客户对应的资金账户");
        }
        return customerReserveAcct.getActualAvailableAmount();
    }

    @Override
    @Deprecated
    public int updateIncrFrozenAmount(String id, BigDecimal amount) {
        return customerReserveAcctMapper.updateIncrFrozenAmount(id, amount);
    }

    @Override
    @Deprecated
    public int updateReduceFrozenAmount(String id, BigDecimal amount) {
        return customerReserveAcctMapper.updateReduceFrozenAmount(id, amount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal updateReduceTotalAmount(String id, BigDecimal amount, String tranNo, String tranType, Boolean isbulu) {
        //执行资金账户扣款逻辑
        CustomerReserveAcct customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(id, amount, tranNo, tranType, !isbulu);
        return customerReserveAcct.getActualAvailableAmount();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal updateIncrTotalAmount(String id, BigDecimal amount, String transNo, String tranType) {

        //执行资金账户加款逻辑
        CustomerReserveAcct customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(id, amount, transNo, tranType);
        return customerReserveAcct.getActualAvailableAmount();
    }


    @Override
    public Boolean remove(String id) {
        Integer verification = this.removeVerification(id);
        if (verification != null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "提示：1、请确保该资金账户余额为0，2、未绑定任何打款账户，3、没有审批中或生效中的垫款记录，否则无法删除");
        }
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public List<ReserceAcctTranDetailGroupRespVo> groupTranTypeAmount(String id, String startTime, String endTime, String tranType) {
        startTime = org.apache.commons.lang3.StringUtils.isNotBlank(startTime) ? startTime + " 00:00:00" : null;
        endTime = org.apache.commons.lang3.StringUtils.isNotBlank(endTime) ? endTime + " 23:59:59" : null;

        //打款、充值、退备款、退现金、转账退回
        List<String> tranTypes = Arrays.asList(ReserveTranType.CUST_PAY.getCode(), ReserveTranType.ADV_RECHARGE.getCode(), ReserveTranType.REFUND_RESERVE.getCode(), ReserveTranType.FREEZE.getCode(), ReserveTranType.THAW.getCode(), ReserveTranType.TRANS_RESERVE.getCode(), ReserveTranType.REFUND_CASH.getCode());

        List<String> queryTranTypes = org.apache.commons.lang3.StringUtils.isNotBlank(tranType) ? Arrays.asList(tranType) : tranTypes;

        List<CustomerReserveAcctTranDetail> tranDetailList = customerReserveAcctTranDetailMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>()
                .eq(CustomerReserveAcctTranDetail::getReserveFundId, id)
                .in(CustomerReserveAcctTranDetail::getTranType, queryTranTypes)
                .between(org.apache.commons.lang3.StringUtils.isNoneEmpty(startTime, endTime), CustomerReserveAcctTranDetail::getCreateTime, startTime, endTime));

        Map<String, BigDecimal> tranTypeAmountMap = CollectionUtil.isNotEmpty(tranDetailList) ? tranDetailList.stream().collect(Collectors.groupingBy(CustomerReserveAcctTranDetail::getTranType, Collectors.mapping(x -> x.getTranAmount().abs(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)))) : new HashMap<>();

        //计算退现金 = 退现金（冻结）- 退现金（解冻）+ 退现金（兼容旧数据）
        BigDecimal amount = tranTypeAmountMap.getOrDefault(ReserveTranType.FREEZE.getCode(), BigDecimal.ZERO).subtract(tranTypeAmountMap.getOrDefault(ReserveTranType.THAW.getCode(), BigDecimal.ZERO)).add(tranTypeAmountMap.getOrDefault(ReserveTranType.REFUND_CASH.getCode(), BigDecimal.ZERO));
        tranTypeAmountMap.put(ReserveTranType.REFUND_CASH.getCode(), amount);

        List<ReserceAcctTranDetailGroupRespVo> retList = new ArrayList<>();

        List<String> types = new ArrayList<>(tranTypes);
        types.remove(ReserveTranType.FREEZE.getCode());
        types.remove(ReserveTranType.THAW.getCode());
//        types.add(ReserveTranType.REFUND_CASH.getCode());
        for (String type : types) {
            retList.add(new ReserceAcctTranDetailGroupRespVo(type, tranTypeAmountMap.getOrDefault(type, BigDecimal.ZERO).toPlainString()));
        }
        return retList;
    }


    @Override
    public Integer removeVerification(String reserveAcctId) {

        //判断资金账户余额是否是0
        CustomerReserveAcct customerReserveAcct = baseMapper.selectById(reserveAcctId);
        if (customerReserveAcct == null || customerReserveAcct.getReserveAmount().compareTo(BigDecimal.ZERO) != 0 || customerReserveAcct.getUsedAdvancesAmount().compareTo(BigDecimal.ZERO) != 0 || customerReserveAcct.getFrozenAmount().compareTo(BigDecimal.ZERO) != 0) {
            return 1;
        }

        //判断是否绑定打款账户
        Long count = customerPayAcctMapper.selectCount(new LambdaQueryWrapper<CustomerPayAcct>()
                .eq(CustomerPayAcct::getReserveFundId, reserveAcctId));
        if (count > 0) {
            return 1;
        }

        //判断是否存在 审批中 的垫款记录
        Long advancesApprovalCount = advancesApprovalMapper.selectCount(new LambdaQueryWrapper<AdvancesApproval>()
                .eq(AdvancesApproval::getReserveAcctId, reserveAcctId)
                .eq(AdvancesApproval::getApprovalStatusCode, ApprovalStatusEnum.PENDING_APPROVAL.getCode()));
        if (advancesApprovalCount > 0) {
            return 1;
        }

        //判断是否存在 已同意+生效中/已逾期/待生效 的垫款记录
        advancesApprovalCount = advancesApprovalMapper.selectCount(new LambdaQueryWrapper<AdvancesApproval>()
                .eq(AdvancesApproval::getReserveAcctId, reserveAcctId)
                .eq(AdvancesApproval::getApprovalStatusCode, ApprovalStatusEnum.APPROVED_APPROVAL.getCode())
                .in(AdvancesApproval::getAdvancesStatus, Arrays.asList(AdvancesStatusEnum.IN_EFFECT.getCode(), AdvancesStatusEnum.OVERDUE.getCode(), AdvancesStatusEnum.PENDING.getCode()))
        );
        if (advancesApprovalCount > 0) {
            return 1;
        }

        return null;
    }
}
