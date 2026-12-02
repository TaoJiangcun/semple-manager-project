package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxWalletAcctInfo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletAcctInfoRespVo;
import org.apache.ibatis.annotations.Lang;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月03日 10:52
 * @description
 */
public interface TxWalletAcctInfoMapper extends BaseMapper<TxWalletAcctInfo> {



    List<GetWalletInfoRespVo> queryByWalletIds(@Param("list") List<Long> walletIds);
    @DataPermission
    Page<QueryTxWalletAcctInfoRespVo> findPage(Page<?> page, @Param("associatedWalletIds") List<Long> associatedWalletIds, @Param("corporateId")Long corporateId);
}
