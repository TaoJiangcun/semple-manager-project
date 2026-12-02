package com.semple.manager.payrecord.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.semple.manager.payrecord.bean.CustomerGroupInfo;
import com.semple.manager.payrecord.mapper.CustomerGroupInfoMapper;
import com.semple.manager.payrecord.service.CustomerGroupInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerGroupInfoServiceImpl
 * @date 2024/6/28
 * @description 客户群信息
 */

@Service
public class CustomerGroupInfoServiceImpl extends ServiceImpl<CustomerGroupInfoMapper, CustomerGroupInfo> implements CustomerGroupInfoService {
    @Autowired
    private CustomerGroupInfoMapper customerGroupInfoMapper;

    @Override
    public List<CustomerGroupInfo> getCustGroup(String custId, String messagePlatformCode) {
        LambdaQueryWrapper<CustomerGroupInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CustomerGroupInfo::getMessagePlatformCode,messagePlatformCode);
        queryWrapper.eq(CustomerGroupInfo::getCustId,custId);
        return customerGroupInfoMapper.selectList(queryWrapper);
    }
}
