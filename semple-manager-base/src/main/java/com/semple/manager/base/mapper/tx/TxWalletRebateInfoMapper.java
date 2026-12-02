package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface TxWalletRebateInfoMapper extends BaseMapper<TxWalletRebateInfo> {


    List<GetWalletRebateInfoRespVo> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo);

    List<TxWalletRebateInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<TxWalletRebateInfo> wrapper);
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<TxWalletRebateInfoRespVo> findUpdateRebate(@Param(Constants.WRAPPER) Wrapper<TxWalletRebateInfo> wrapper);
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<TxWalletRebateInfoRespVo> findPage(Page<TxWalletRebateInfoRespVo> page, @Param("ew")Wrapper<TxWalletRebateInfo> wrapper);
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("ew") Wrapper<TxWalletRebateInfo> wrapper);

    List<TxWalletRebateInfo> findByInEffect(@Param("walletId") Long walletId);
}
