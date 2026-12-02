package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxWalletRebateInsertApproval;
import com.semple.manager.base.vo.req.AddWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.req.tx.AddTxWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAddWalletRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateInsertApprovalRespVo;

public interface TxWalletRebateInsertApprovalService extends IService<TxWalletRebateInsertApproval> {


    /**
     *
     * @param corporateId
     * @param addTxWalletRebateApproval
     * @return
     * @description 新增返点审批
     */
    Boolean submit(Long corporateId, AddTxWalletRebateApprovalReqVo addTxWalletRebateApproval);

    /**
     * @author feilong
     * @date 2025/3/5 14:51
     * @param corporateId
     * @param pageIndex
     * @param pageSize
     * @param approvalStatusCode
     * @param custId
     * @return Page<QueryAddWalletRebateApprovalRespVo>
     * @description 钱包返点分页查询
     */
    Page<QueryTxWalletRebateInsertApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String custId);

    /**
     * @author feilong
     * @date 2025/3/5 14:52
     * @param approvalCode
     * @param approvalStatus
     * @return Boolean
     * @description 飞书更新审批状态回调接口
     */
    Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus);
}
