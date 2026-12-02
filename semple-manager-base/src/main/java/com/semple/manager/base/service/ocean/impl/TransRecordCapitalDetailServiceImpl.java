package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.TransRecordCapitalDetail;
import com.semple.manager.base.mapper.ocean.TransRecordCapitalDetailMapper;
import com.semple.manager.base.service.ocean.TransRecordCapitalDetailService;
import com.semple.manager.base.vo.resp.TransRecordCapitalDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransRecordCapitalDetailServiceImpl extends ServiceImpl<TransRecordCapitalDetailMapper, TransRecordCapitalDetail> implements TransRecordCapitalDetailService {

    @Autowired
    private  TransRecordCapitalDetailMapper transRecordCapitalDetailMapper;
    @Override
    public List<TransRecordCapitalDetailRespVo> findListByTranId(String tranId) {
        return transRecordCapitalDetailMapper.findListByTranId(tranId);
    }
}
