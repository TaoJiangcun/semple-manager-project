package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxRebateInsertSecondApproval;
import com.semple.manager.base.vo.req.tx.AddTxRebateSecondApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInsertSecondApprovalRespVo;

/**
 * @ClassName TxRebateInsertSecondApprovalService
 * @Author feilong
 * @Date 2026/4/28 13:46
 * @Description
 */
public interface TxRebateInsertSecondApprovalService extends IService<TxRebateInsertSecondApproval> {
    Boolean submitApproval(Long corporateId, String userId, AddTxRebateSecondApprovalReqVo addTxRebateSecondApprovalReqVo);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryTxRebateInsertSecondApprovalRespVo> findPage(Long corporateId, String approvalStatusCode, Long agentId, Integer pageIndex, Integer pageSize);

}
