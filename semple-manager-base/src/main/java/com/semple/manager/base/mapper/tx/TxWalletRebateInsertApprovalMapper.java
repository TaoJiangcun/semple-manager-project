package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxWalletRebateInsertApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateInsertApprovalRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TxWalletRebateInsertApprovalMapper extends BaseMapper<TxWalletRebateInsertApproval> {
    @DataPermission(alias = "twria",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<QueryTxWalletRebateInsertApprovalRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId, @Param("approvalStatusCode") String approvalStatusCode, @Param("custId") String custId);
    List<TxWalletRebateInsertApproval> findByPendingApproval(@Param("walletId") Long walletId);
}
