package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.TransRecordDetail;
import com.semple.manager.base.bean.ocean.TransRecordOceanDetailNewSecondary;
import com.semple.manager.base.mapper.ocean.TransRecordOceanDetailNewSecondaryMapper;
import com.semple.manager.base.service.ocean.TransRecordOceanDetailNewSecondaryService;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TransRecordOceanDetailNewSecondaryServiceImpl extends ServiceImpl<TransRecordOceanDetailNewSecondaryMapper, TransRecordOceanDetailNewSecondary>  implements TransRecordOceanDetailNewSecondaryService {


    @Override
    public void batchInsert(List<AddTransRecordDetailReqVo> detailList) {
        List<TransRecordOceanDetailNewSecondary> list = new ArrayList<>();
        for (AddTransRecordDetailReqVo addTransDetail : detailList) {
            TransRecordOceanDetailNewSecondary transRecordDetail = new TransRecordOceanDetailNewSecondary();
            BeanUtils.copyProperties(addTransDetail, transRecordDetail);
            transRecordDetail.setTranTime(DateUtils.strToDateTime(addTransDetail.getTranTime(), DateUtils.DATETIME_FORMAT));
            list.add(transRecordDetail);
        }
        this.baseMapper.insert(list);
    }

    @Override
    public void insert(List<TransRecordOceanDetailNewSecondary> list) {
        this.baseMapper.insert(list);
    }

    @Override
    public void updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo> list) {
        this.baseMapper.batchUpdate(list);
    }
}
