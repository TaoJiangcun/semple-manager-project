package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxWalletRebateUpdateApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateUpdateApprovalRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TxWalletRebateUpdateApprovalMapper extends BaseMapper<TxWalletRebateUpdateApproval> {
    @DataPermission(alias = "twi",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<QueryTxWalletRebateUpdateApprovalRespVo> findPage(Page<QueryTxWalletRebateUpdateApprovalRespVo> page,
                                                           @Param("corporateId") Long corporateId, @Param("approvalStatusCode") String approvalStatusCode,
                                                           @Param("applicantId") Long applicantId);
    List<TxWalletRebateUpdateApproval> findByPendingApproval(@Param("walletId") Long walletId);

}
