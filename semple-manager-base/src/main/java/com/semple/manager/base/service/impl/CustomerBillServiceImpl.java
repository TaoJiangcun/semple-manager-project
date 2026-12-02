package com.semple.manager.base.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctTranDetail;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctTranDetailMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.CustomerBillService;
import com.semple.manager.base.vo.req.GetCustBillReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerBillRespVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerBillServiceImpl extends ServiceImpl<CustomerBillMapper, CustomerBill> implements CustomerBillService {


    private final SysUserMapper sysUserMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;

    @Override
    public Page<QueryCustomerBillRespVo> queryList(GetCustBillReqVo reqVo) {

        if(!StringUtils.isEmpty(reqVo.getTranStartTime())){
            reqVo.setTranStartTime(reqVo.getTranStartTime() + " 00:00:00");
        }
        if(!StringUtils.isEmpty(reqVo.getTranEndTime())){
            reqVo.setTranEndTime(reqVo.getTranEndTime() + " 23:59:59");
        }

        Page<QueryCustomerBillRespVo> page =this.baseMapper.queryList(new Page<>(reqVo.getPageIndex(),reqVo.getPageSize()),reqVo);


        //客户负责人
        List<String> responsIds = page.getRecords().stream().map(QueryCustomerBillRespVo::getResponsId).collect(Collectors.toList());
        List<SysUser> sysUserList = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectBatchIds(responsIds) : Collections.EMPTY_LIST;
        Map<String, String> userNameMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        //资金账户
        List<String> reserveFundIds = page.getRecords().stream().map(QueryCustomerBillRespVo::getReserveFundId).collect(Collectors.toList());
        List<CustomerReserveAcct> reserveAcctList =  CollectionUtil.isNotEmpty(reserveFundIds) ? customerReserveAcctMapper.selectBatchIds(reserveFundIds): Collections.EMPTY_LIST;
        Map<String, String> reserveFundMap = reserveAcctList.stream().collect(Collectors.toMap(CustomerReserveAcct::getId, CustomerReserveAcct::getName));


        //剩余金额
        List<String> ids = page.getRecords().stream().map(QueryCustomerBillRespVo::getTranId).collect(Collectors.toList());
        log.info("ids:{}",ids);
        Map<String, BigDecimal> remainAmountmap = CollectionUtil.isNotEmpty(ids)?
                customerReserveAcctTranDetailMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>().in(CustomerReserveAcctTranDetail::getTranNo, ids)).stream().collect(Collectors.toMap(CustomerReserveAcctTranDetail::getTranNo, s -> Optional.ofNullable(s.getTotalAmount()).orElse(BigDecimal.ZERO), (k1, k2) -> k2)):Collections.EMPTY_MAP;


        page.getRecords().forEach(queryCustomerBillRespVo -> {
            queryCustomerBillRespVo.setResponsName(userNameMap.get(queryCustomerBillRespVo.getResponsId()));
            queryCustomerBillRespVo.setReserveFundName(reserveFundMap.get(queryCustomerBillRespVo.getReserveFundId()));
            queryCustomerBillRespVo.setRemainAmount(remainAmountmap.get(queryCustomerBillRespVo.getTranId()));
        });
        return page;
    }
}
