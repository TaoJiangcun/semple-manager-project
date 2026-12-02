package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;

import java.util.List;
import java.util.Map;

public interface TxWalletRebateInfoService extends IService<TxWalletRebateInfo> {


    Boolean updateEffectiveStatusById(Long id);

    /***
     * 获取返点信息
     * @param list
     * @return
     */
    Map<String, GetWalletRebateInfoRespVo> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo);

    List<TxWalletRebateInfoRespVo> findList(Wrapper<TxWalletRebateInfo> wrapper);

    Page<TxWalletRebateInfoRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize,
                                          String custId, String effectiveStatus, String id);


    TxWalletRebateInfo insert(AddWalletRebateInfoReqVo addWalletRebateInfoReqVo);

    Long update(UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo);


    Boolean delete(Long id, String userId);

    List<TxWalletRebateInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, String walletName, String id, String custId);



    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, String custId, String id);


}
