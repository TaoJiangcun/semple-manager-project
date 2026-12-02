package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxWalletRebateUpdateApproval;
import com.semple.manager.base.vo.req.UpdateWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateWalletRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateUpdateApprovalRespVo;

public interface TxWalletRebateUpdateApprovalService extends IService<TxWalletRebateUpdateApproval> {
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Boolean submit(Long corporateId, UpdateWalletRebateApprovalReqVo updateWalletRebateApproval);

    Page<QueryTxWalletRebateUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId);

}
