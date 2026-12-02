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
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.WalletSecondTransRecordDetailService;
import com.semple.manager.base.vo.req.ocean.WalletSecondTransRecordPageReqVo;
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
 * 巨量二代钱包转账交易记录表 服务实现类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Service
@RequiredArgsConstructor
public class WalletSecondTransRecordDetailServiceImpl extends ServiceImpl<WalletSecondTransRecordDetailMapper, WalletSecondTransRecordDetail> implements WalletSecondTransRecordDetailService {

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final SysDeptMapper sysDeptMapper;

    private final WalletSecondAcctInfoMapper walletSecondAcctInfoMapper;

    private final WalletSecondAcctTypeRelationMapper walletSecondAcctTypeRelationMapper;


    @Override
    public Page<QueryTransDetailRespVo> queryPage(WalletSecondTransRecordPageReqVo reqVo) {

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
        Map<String, CustomerReserveAcct> reserveAcctMap = CollectionUtil.isNotEmpty(customerReserveIds) ? customerReserveAcctMapper.queryByIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity())) : Collections.EMPTY_MAP;

        //系统标签
        List<Long> walletIds = respVoPage.getRecords().stream().map(x->Long.valueOf(x.getAdvertiserId())).distinct().collect(Collectors.toList());
        Map<Long, Integer> walletTagMap = walletSecondAcctInfoMapper.selectList(new LambdaQueryWrapper<WalletSecondAcctInfo>().in(WalletSecondAcctInfo::getWalletId, walletIds)).stream().collect(Collectors.toMap(WalletSecondAcctInfo::getWalletId, WalletSecondAcctInfo::getTag));

        //账户分类
        Map<Long, List<Integer>> walletAcctTypeMap = walletSecondAcctTypeRelationMapper.selectList(new LambdaQueryWrapper<WalletSecondAcctTypeRelation>().in(WalletSecondAcctTypeRelation::getWalletId, walletIds)).stream().collect(Collectors.groupingBy(WalletSecondAcctTypeRelation::getWalletId, Collectors.mapping(WalletSecondAcctTypeRelation::getAcctTypeId, Collectors.toList())));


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

            Long walletId = Long.valueOf(x.getAdvertiserId());
            x.setSystemTagName(WalletSecondAcctInfoServiceImpl.TAG_MAP.get(walletTagMap.get(walletId)));

            String acctTypes = walletAcctTypeMap.get(walletId).stream().map(acctId -> WalletSecondAcctInfoServiceImpl.ACCT_TYPE_MAP.get(acctId)).collect(Collectors.joining(","));
            x.setAcctTypeClassName(acctTypes);
        });

        return respVoPage;
    }
}
