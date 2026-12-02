package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.WalletTransRecordCapitalDetail;
import com.semple.manager.base.vo.resp.WalletTransRecordCapitalDetailRespVo;

import java.util.List;

public interface WalletTransRecordCapitalDetailService extends IService<WalletTransRecordCapitalDetail> {

    List<WalletTransRecordCapitalDetailRespVo> findListByTranId(String tranId);
}
