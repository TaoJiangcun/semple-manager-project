package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.WalletRebateInfo;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.WalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;

import java.util.List;
import java.util.Map;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.WalletRebateInfoRespVo;


public interface WalletRebateInfoService extends IService<WalletRebateInfo> {


    WalletRebateInfo insert(AddWalletRebateInfoReqVo addWalletRebateInfoReqVo);

    Long update(UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo);

    Boolean delete(Long id, String updateUserId);


     /**
       * @author feilong
       * @date 2025/3/6 14:23
      * @param id
      * @return Boolean
       * @description 更新指定返点信息的生效状态为生效中
       */
    Boolean updateEffectiveStatusById(Long id);

    List<WalletRebateInfoRespVo> findList(Wrapper<WalletRebateInfo> wrapper);

    Page<WalletRebateInfoRespVo> findPage(WalletRebateInfoReqVo reqVo);
    List<WalletRebateInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, String walletName, String id, String custId);



    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long custId, String id);
    /***
     * 获取返点信息
     * @param list
     * @return
     */
    Map<String,GetWalletRebateInfoRespVo> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo);
}
