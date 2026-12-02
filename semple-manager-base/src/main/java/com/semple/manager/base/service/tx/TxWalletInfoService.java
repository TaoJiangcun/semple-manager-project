package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxWalletInfo;
import com.semple.manager.base.vo.req.WalletAcctInfoBindCustReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;

import java.util.List;

public interface TxWalletInfoService extends IService<TxWalletInfo> {
     /**
       * @author feilong
       * @date 2025/11/4 18:05
      * @param corporateId
      * @return null
       * @description 同步钱包信息
       */
    void syncTxWalletAcctInfo(Long corporateId);

    String findSyncTime(Long corporateId);

    List<QueryTxWalletInfoRespVo> findListByCustId(String custId, Long agentId);


     /**
       * @author feilong
       * @date 2025/11/4 18:05
      * @param walletAcctInfoBindCustReqVo
      * @return null
       * @description 绑定客户
       */
    boolean bindCust(WalletAcctInfoBindCustReqVo walletAcctInfoBindCustReqVo);

    Page<QueryTxWalletInfoRespVo> findPage(Integer pageIndex, Integer pageSize, Long corporateId, String custId, String walletName);
}
