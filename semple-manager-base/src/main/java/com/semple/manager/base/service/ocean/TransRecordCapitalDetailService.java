package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.TransRecordCapitalDetail;
import com.semple.manager.base.vo.resp.TransRecordCapitalDetailRespVo;

import java.util.List;

public interface TransRecordCapitalDetailService extends IService<TransRecordCapitalDetail> {

    List<TransRecordCapitalDetailRespVo> findListByTranId(String tranId);
}
