package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.TransRecordOceanDetailSecondaryService;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/10/29 11:58
 * @description: 巨量二代订单详情
 */
@Service
@RequiredArgsConstructor
public class TransRecordOceanDetailSecondaryServiceImpl extends ServiceImpl<TransRecordOceanDetailSecondaryMapper, TransRecordOceanDetailSecondary> implements TransRecordOceanDetailSecondaryService {

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final SysDeptMapper sysDeptMapper;


    @Override
    public Page<QueryTransDetailRespVo> queryPage(SupplementOceanPageReqVo reqVo) {
        reqVo.setStartTime(StringUtils.isNotBlank(reqVo.getStartTime()) ? reqVo.getStartTime() + " 00:00:00" : null);
        reqVo.setEndTime(StringUtils.isNotBlank(reqVo.getEndTime()) ? reqVo.getEndTime() + " 23:59:59" : null);
        Page<QueryTransDetailRespVo> respVoPage = baseMapper.queryPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }

        //客户
        List<String> custIds = respVoPage.getRecords().stream().map(QueryTransDetailRespVo::getCustId).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custIds)) {
            return respVoPage;
        }
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIds);
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = sysUserMapper.selectBatchIds(responsIds);
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

        //负责人部门
        List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
        Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectBatchIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        //资金账户
        List<String> customerReserveIds = respVoPage.getRecords().stream().map(QueryTransDetailRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
        Map<String, CustomerReserveAcct> reserveAcctMap = CollectionUtil.isNotEmpty(customerReserveIds)?customerReserveAcctMapper.queryByIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity())):Collections.EMPTY_MAP;

        respVoPage.getRecords().forEach(x -> {
            if (StringUtils.isNotBlank(x.getCustId())) {
                x.setCustName(custMap.get(x.getCustId()));
                String responsId = custResponseMap.get(x.getCustId());
                x.setResponsName(userMap.get(responsId));
                String deptId = userDeptMap.get(responsId);
                x.setDeptName(deptMap.get(deptId));
            }
            CustomerReserveAcct customerReserveAcct = reserveAcctMap.get(x.getCustomerReserveId());
            if (customerReserveAcct != null) {
                x.setCustomerReserveName(customerReserveAcct.getName());
                x.setCustomerReserveType(ObjectUtil.equals(customerReserveAcct.getBusinessType(), "BUSINESS_TO_BUSINESS") ? "对公" : "对私");
            }
        });

        return respVoPage;
    }
}
