package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxRebateInsertApproval;
import com.semple.manager.base.vo.req.tx.AddTxRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInsertApprovalRespVo;

public interface TxRebateInsertApprovalService extends IService<TxRebateInsertApproval> {
    Boolean submitApproval(Long corporateId, String userId, AddTxRebateApprovalReqVo addRebateApprovalReqVo);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryTxRebateInsertApprovalRespVo> findPage(Long corporateId, String approvalStatusCode, String custId, Integer pageIndex, Integer pageSize);
}
