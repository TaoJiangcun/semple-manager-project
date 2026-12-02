package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxRebateUpdateSecondApproval;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateSecondApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxUpdateRebateApprovalRespVo;

/**
 * @ClassName TxRebateUpdateSecondApprovalService
 * @Author feilong
 * @Date 2026/4/28 13:50
 * @Description
 */
public interface TxRebateUpdateSecondApprovalService extends IService<TxRebateUpdateSecondApproval> {
    Boolean submitApproval(Long corporateId, String userId, UpdateTxRebateSecondApprovalReqVo updateTxRebateSecondApprovalReqVo);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryTxUpdateRebateApprovalRespVo> findPage(Long corporateId, String approvalStatusCode, Long applicantId, Integer pageIndex, Integer pageSize);

    Page<QueryTxRebateSecondInfoRespVo> findUpdateRebateInfoById(Long id, Integer pageIndex, Integer pageSize);
}
