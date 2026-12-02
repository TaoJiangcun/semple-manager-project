package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxRebateUpdateApproval;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxUpdateRebateApprovalRespVo;

public interface TxRebateUpdateApprovalService extends IService<TxRebateUpdateApproval> {

    Boolean submitApproval(Long corporateId, String userId, UpdateTxRebateApprovalReqVo updateTxRebateApproval);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryTxUpdateRebateApprovalRespVo> findPage(Long corporateId, String approvalStatusCode, Long applicantId, Integer pageIndex, Integer pageSize);

    Page<QueryTxRebateInfoRespVo> findUpdateRebateInfoById(Long id,Integer pageIndex, Integer pageSize);
}
