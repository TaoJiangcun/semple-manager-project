package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AdvancesStatusRecord;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.mapper.ocean.AdvancesStatusRecordMapper;
import com.semple.manager.base.service.ocean.AdvancesStatusRecordService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.resp.QueryAdvancesStatusRecordRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author longfei
 * @classname AdvancesStatusRecordServiceImpl
 * @date 2024-10-15 11:05
 * @description 垫款变更记录serviceImpl
 */
@Service
public class AdvancesStatusRecordServiceImpl extends ServiceImpl<AdvancesStatusRecordMapper, AdvancesStatusRecord> implements AdvancesStatusRecordService {
    @Autowired
    private AdvancesStatusRecordMapper advancesStatusRecordMapper;
    @Override
    public Page<QueryAdvancesStatusRecordRespVo> findAdvancesStatusRecordPage(Long advancesId, Integer pageIndex, Integer pageSize) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<AdvancesStatusRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).orderByDesc("t.create_time");
        if (advancesId != null){
            queryWrapper.eq("t.advances_id", advancesId);
        }
        return advancesStatusRecordMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }
}
