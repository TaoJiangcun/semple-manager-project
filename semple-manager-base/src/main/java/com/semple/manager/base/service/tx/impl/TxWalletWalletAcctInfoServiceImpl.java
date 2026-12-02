package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxWalletAcctInfo;
import com.semple.manager.base.mapper.tx.TxWalletAcctInfoMapper;
import com.semple.manager.base.service.tx.TxWalletAcctInfoService;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletAcctInfoRespVo;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年11月03日 14:47
 * @description
 */
@Service
public class TxWalletWalletAcctInfoServiceImpl extends ServiceImpl<TxWalletAcctInfoMapper, TxWalletAcctInfo> implements TxWalletAcctInfoService {


    @Override
    public Map<String, GetWalletInfoRespVo> queryByWalletIds(List<Long> walletIds) {
        Map<String, GetWalletInfoRespVo> resultMap = new HashMap<>();
        List<GetWalletInfoRespVo> walletInfoList = this.baseMapper.queryByWalletIds(walletIds);
        for (GetWalletInfoRespVo item : walletInfoList) {
            resultMap.put(String.valueOf(item.getWalletId()), item);
        }
        return resultMap;
    }

    @Override
    public Page<QueryTxWalletAcctInfoRespVo> findPage(List<Long> associatedWalletId,Long corporateId, Integer pageIndex, Integer pageSize) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), associatedWalletId,corporateId);
    }
}
