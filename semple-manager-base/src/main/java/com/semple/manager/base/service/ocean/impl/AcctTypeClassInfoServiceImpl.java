package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AcctTypeClassInfo;
import com.semple.manager.base.mapper.ocean.AcctTypeClassInfoMapper;
import com.semple.manager.base.service.ocean.AcctTypeClassInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className AcctTypeClassInfoServiceImpl
 * @date 2024/8/12
 * @description 账户分类类型Service实现类
 */
@Service
public class AcctTypeClassInfoServiceImpl extends ServiceImpl<AcctTypeClassInfoMapper, AcctTypeClassInfo> implements AcctTypeClassInfoService {

    @Autowired
    private AcctTypeClassInfoMapper acctTypeClassInfoMapper;

    @Override
    public List<AcctTypeClassInfo> findAll(String platformId) {
        LambdaQueryWrapper<AcctTypeClassInfo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasLength(platformId)){
            lambdaQueryWrapper.eq(AcctTypeClassInfo::getPlatformId,platformId);
        }
        lambdaQueryWrapper.orderByAsc(AcctTypeClassInfo::getCreateTime);
        return acctTypeClassInfoMapper.selectList(lambdaQueryWrapper);
    }
}
