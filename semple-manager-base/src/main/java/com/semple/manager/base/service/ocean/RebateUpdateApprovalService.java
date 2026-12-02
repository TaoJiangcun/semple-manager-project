package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RebateUpdateApproval;
import com.semple.manager.base.vo.req.UpdateRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateUpdateApprovalService
 * @date 2024/8/19
 * @description 更新返点审批
 */
public interface RebateUpdateApprovalService extends IService<RebateUpdateApproval> {
    Boolean updateUpdateRebateApproval(String approvalCode, String approvalStatus);

    Boolean updateRebateApproval(Long corporateId, UpdateRebateApprovalReqVo updateRebateApprovalReqVo);

    Page<QueryUpdateRebateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode,Long applicantId);

    /*
    * 通过返点更新审批id 查询关联更新前的返点信息
     */
    Page<RebateInfoRespVo> findUpdateRebateApprovalRelationHistoryRebateInfo(Long corporateId, Long id, Integer pageIndex, Integer pageSize);
}
