package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.bean.tx.TxWalletRebateUpdateApprovalDetail;
import org.apache.ibatis.annotations.Param;

/**
 * @author feilong
 * @date 2025年11月03日 14:11
 * @description
 */
public interface TxWalletRebateUpdateApprovalDetailMapper extends BaseMapper<TxWalletRebateUpdateApprovalDetail> {

    Long findCount(@Param(Constants.WRAPPER) Wrapper<TxWalletRebateUpdateApprovalDetail> wrapper);
}
