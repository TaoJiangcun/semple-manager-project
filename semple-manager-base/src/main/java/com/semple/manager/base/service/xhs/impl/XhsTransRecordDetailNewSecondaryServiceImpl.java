package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxTransRecordDetailNewSecondary;
import com.semple.manager.base.bean.xhs.XhsTransRecordDetailNewSecondary;
import com.semple.manager.base.mapper.xhs.XhsTransRecordDetailNewSecondaryMapper;
import com.semple.manager.base.service.xhs.XhsTransRecordDetailNewSecondaryService;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class XhsTransRecordDetailNewSecondaryServiceImpl extends ServiceImpl<XhsTransRecordDetailNewSecondaryMapper, XhsTransRecordDetailNewSecondary> implements XhsTransRecordDetailNewSecondaryService {


    @Override
    public void insert(List<XhsTransRecordDetailNewSecondary> list) {
        this.baseMapper.insert(list);
    }


    @Override
    public void updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo> list) {
        this.baseMapper.batchUpdate(list);
    }
}
