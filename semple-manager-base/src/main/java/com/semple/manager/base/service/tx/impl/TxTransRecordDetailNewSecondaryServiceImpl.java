package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.TransRecordOceanDetailNewSecondary;
import com.semple.manager.base.bean.tx.TxTransRecordDetailNewSecondary;
import com.semple.manager.base.mapper.tx.TxTransRecordDetailNewSecondaryMapper;
import com.semple.manager.base.service.tx.TxTransRecordDetailNewSecondaryService;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class TxTransRecordDetailNewSecondaryServiceImpl extends ServiceImpl<TxTransRecordDetailNewSecondaryMapper, TxTransRecordDetailNewSecondary> implements TxTransRecordDetailNewSecondaryService {

    @Override
    public void insert(List<TxTransRecordDetailNewSecondary> list) {
        this.baseMapper.insert(list);
    }

    @Override
    public void updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo> list) {
        this.baseMapper.batchUpdate(list);
    }
}
