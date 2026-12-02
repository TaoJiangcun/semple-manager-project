package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxWalletAcctInfo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletAcctInfoRespVo;

import java.util.List;
import java.util.Map;

public interface TxWalletAcctInfoService extends IService<TxWalletAcctInfo> {



    Map<String, GetWalletInfoRespVo> queryByWalletIds(List<Long> walletIds);

    Page<QueryTxWalletAcctInfoRespVo> findPage(List<Long> associatedWalletId,Long corporateId, Integer pageIndex, Integer pageSize);
}
