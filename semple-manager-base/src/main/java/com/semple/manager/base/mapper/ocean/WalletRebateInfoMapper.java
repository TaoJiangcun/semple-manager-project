package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.WalletRebateInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;

import java.util.Date;
import java.util.List;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.WalletRebateInfoRespVo;
import org.apache.ibatis.annotations.Param;


public interface WalletRebateInfoMapper extends BaseMapper<WalletRebateInfo> {
    List<WalletRebateInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<WalletRebateInfo> wrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("ew") Wrapper<WalletRebateInfo> wrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<WalletRebateInfoRespVo> findPage(Page<WalletRebateInfoRespVo> page, @Param("ew")Wrapper<WalletRebateInfo> wrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<WalletRebateInfoRespVo> findUpdateRebate(@Param(Constants.WRAPPER) Wrapper<WalletRebateInfo> wrapper);
    /***
     * 根据条件获取返点信息
     * @param reqVo
     * @return
     */
    List<GetWalletRebateInfoRespVo> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo);

    List<WalletRebateInfo> findByInEffect(
            @Param("walletId") Long walletId);

    /**
     * 查询生效时间之前的返点
     * @param walletIds
     * @return
     */
    List<WalletRebateInfo> findLastHistoryByWalletIds(@Param("walletIds") List<Long> walletIds,@Param("effectiveTime") Date effectiveTime);

}
