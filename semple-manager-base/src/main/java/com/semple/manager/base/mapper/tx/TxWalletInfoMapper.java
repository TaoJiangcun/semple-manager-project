package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxWalletInfo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月03日 10:48
 * @description
 */
@Mapper
public interface TxWalletInfoMapper extends BaseMapper<TxWalletInfo> {
    @DataPermission
    Page<QueryTxWalletInfoRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId, @Param("custId") String custId, @Param("walletName") String walletName);

    List<QueryTxWalletInfoRespVo> findListByCustId(@Param("custId") String custId, @Param("agentId") Long agentId);
}
