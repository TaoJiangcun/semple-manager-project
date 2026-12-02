package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.RecipientContentType;
import com.semple.manager.base.mapper.ocean.RecipientContentTypeMapper;
import com.semple.manager.base.service.ocean.RecipientContentTypeService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @ClassName RecipientContentTypeServiceImpl
 * @Author feilong
 * @Date 2026/5/13 16:18
 * @Description
 */
@Service
public class RecipientContentTypeServiceImpl extends ServiceImpl<RecipientContentTypeMapper, RecipientContentType> implements RecipientContentTypeService {
    @Override
    public List<RecipientContentType> queryList() {
        return this.list(new LambdaQueryWrapper<>(RecipientContentType.class).eq(RecipientContentType::getDeleted, 1).orderByAsc(RecipientContentType::getId));
    }
}
