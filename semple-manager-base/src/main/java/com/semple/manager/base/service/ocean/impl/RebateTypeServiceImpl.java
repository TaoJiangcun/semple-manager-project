package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.RebateType;
import com.semple.manager.base.mapper.ocean.RebateTypeMapper;
import com.semple.manager.base.service.ocean.RebateTypeService;
import com.semple.manager.base.vo.resp.QueryRebateTypeRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className RebateTypeServiceImpl
 * @date 2024/8/16
 * @description 返点类型服务实现类
 */
@Service
public class RebateTypeServiceImpl extends ServiceImpl<RebateTypeMapper, RebateType> implements RebateTypeService {
    @Autowired
    private RebateTypeMapper rebateTypeMapper;

    @Override
    public List<QueryRebateTypeRespVo> findAll(String rebateTypeName, Long id) {
        LambdaQueryWrapper<RebateType> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.select(RebateType::getId, RebateType::getRebateTypeName);
        if (id != null && id > 0L){
            lambdaQueryWrapper.eq(RebateType::getId, id);
        }
        if (StringUtils.hasLength(rebateTypeName)){
            lambdaQueryWrapper.likeRight(RebateType::getRebateTypeName, rebateTypeName);
        }
        List<QueryRebateTypeRespVo> list = new ArrayList<>();
        rebateTypeMapper.selectList(lambdaQueryWrapper).forEach(rebateType -> {
            QueryRebateTypeRespVo queryRebateTypeRespVo = new QueryRebateTypeRespVo();
            queryRebateTypeRespVo.setId(rebateType.getId());
            queryRebateTypeRespVo.setRebateTypeName(rebateType.getRebateTypeName());
            list.add(queryRebateTypeRespVo);
        });
        return list;
    }
}
