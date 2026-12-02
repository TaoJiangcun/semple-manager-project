package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.WalletAcctInfo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.WalletAcctInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WalletAcctInfoMapper extends BaseMapper<WalletAcctInfo> {


    /***
     * 通过钱包id查询钱包信息
     * @param walletId
     * @return
     */
    List<GetWalletInfoRespVo> queryByWalletIds(List<Long> walletIds);

    @DataPermission
    Page<WalletAcctInfoRespVo> findPage(Page<WalletAcctInfoRespVo> page,
                                        @Param("corporateId")Long corporateId,
                                       @Param("walletName") String walletName,
                                        @Param("custId") String custId,
                                        @Param("agentId")Long agentId);

    List<WalletAcctInfoRespVo> findListByCustId(@Param("custId") String custId);
}
