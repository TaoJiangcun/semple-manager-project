package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.WalletAcctInfo;
import com.semple.manager.base.vo.req.WalletAcctInfoBindCustReqVo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.WalletAcctInfoRespVo;
import java.util.List;
import java.util.Map;

public interface WalletAcctInfoService extends IService<WalletAcctInfo> {

     /**
       * @author feilong
       * @date 2025/3/10 10:37
      * @param corporateId
      * @return Boolean
       * @description  同步钱包信息
       */
    Boolean syncWalletInfo(Long corporateId);
    String findSyncTime(Long corporateId);

     /**
       * @author feilong
       * @date 2025/3/10 10:44
      * @param walletId
      * @param custId
      * @return Boolean
       * @description 绑定客户
       */
    Boolean bindCust(WalletAcctInfoBindCustReqVo walletAcctInfoBindCustReqVo);

    Page<WalletAcctInfoRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String walletName, String custId, String acctTypeId,Long agentId);

    List<WalletAcctInfoRespVo> findListByCustId(String custId);



    /***
     * 通过钱包id查询钱包信息
     * @param walletId
     * @return
     */
    Map<String,GetWalletInfoRespVo> queryByWalletIds(List<Long> walletIds);
}
