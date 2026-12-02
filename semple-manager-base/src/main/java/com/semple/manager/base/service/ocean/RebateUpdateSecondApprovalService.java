package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RebateUpdateSecondApproval;
import com.semple.manager.base.vo.req.UpdateRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;

/**
 * @ClassName RebateUpdateSecondApproval
 * @Author feilong
 * @Date 2026/5/5 20:53
 * @Description
 */
public interface RebateUpdateSecondApprovalService extends IService<RebateUpdateSecondApproval> {

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Boolean submitApproval(Long corporateId, UpdateRebateApprovalReqVo updateRebateApprovalReqVo);

    Page<QueryUpdateRebateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId);

    /*
     * 通过返点更新审批id 查询关联更新前的返点信息
     */
    Page<RebateSecondInfoRespVo> findUpdateRebateApprovalRelationHistoryRebateInfo(Long corporateId, Long id, Integer pageIndex, Integer pageSize);


}
