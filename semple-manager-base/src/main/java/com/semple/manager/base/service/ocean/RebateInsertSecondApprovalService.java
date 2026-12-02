package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RebateInsertSecondApproval;
import com.semple.manager.base.vo.req.AddRebateApprovalReqVo;
import com.semple.manager.base.vo.req.AddRebateSecondApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAddRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryAddRebateSecondApprovalRespVo;

/**
 * @ClassName RebateInsertSecondApprovalService
 * @Author feilong
 * @Date 2026/4/28 11:13
 * @Description
 */
public interface RebateInsertSecondApprovalService extends IService<RebateInsertSecondApproval> {
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    /**
     *
     * @param corporateId
     * @param addRebateApprovalReqVo
     * @return
     * @description 新增返点审批
     */
    Boolean submitApproval(Long corporateId, AddRebateSecondApprovalReqVo addRebateApprovalReqVo);

    Page<QueryAddRebateSecondApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long agentId);

}
