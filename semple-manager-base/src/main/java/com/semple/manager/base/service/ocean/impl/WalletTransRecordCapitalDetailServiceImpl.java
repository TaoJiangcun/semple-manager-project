package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.WalletTransRecordCapitalDetail;
import com.semple.manager.base.mapper.ocean.WalletTransRecordCapitalDetailMapper;
import com.semple.manager.base.service.ocean.WalletTransRecordCapitalDetailService;
import com.semple.manager.base.vo.resp.WalletTransRecordCapitalDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月11日 15:41
 * @description
 */
@Service
public class WalletTransRecordCapitalDetailServiceImpl extends ServiceImpl<WalletTransRecordCapitalDetailMapper, WalletTransRecordCapitalDetail> implements WalletTransRecordCapitalDetailService {
    @Autowired
    private WalletTransRecordCapitalDetailMapper walletTransRecordCapitalDetailMapper;
    @Override
    public List<WalletTransRecordCapitalDetailRespVo> findListByTranId(String tranId) {
        return walletTransRecordCapitalDetailMapper.findListByTranId(tranId);
    }
}
